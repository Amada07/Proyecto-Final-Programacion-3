package com.umg.microservicios.citas_service.service;

import com.umg.microservicios.citas_service.dto.CitasResponseDTO;
import com.umg.microservicios.citas_service.dto.ReprogramarCitaRequest;
import com.umg.microservicios.citas_service.exception.ConflictException;
import com.umg.microservicios.citas_service.exception.PolicyException;
import com.umg.microservicios.citas_service.model.Cita;
import com.umg.microservicios.citas_service.repository.CitaRepository;
import com.umg.microservicios.citas_service.repository.MedicosClient;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CitaService {

    private final CitaRepository repository;
    private final MedicosClient medicosClient;
    private final NotificacionService notificacionService;

    @Transactional
    public Cita reprogramarCita(Long idCita, ReprogramarCitaRequest request, Long pacienteIdFromToken) {

        Cita cita = repository.findById(idCita)
            .orElseThrow(() -> new EntityNotFoundException("NOT_FOUND: La cita solicitada no existe."));

        if (!cita.getPacienteId().equals(pacienteIdFromToken)) {
            throw new RuntimeException("No tiene permisos para modificar esta cita.");
        }

        if (Duration.between(LocalDateTime.now(), cita.getFechaHora()).toHours() < 24) {
            throw new PolicyException("POLICY_ERROR: Citas con menos de 24h no admiten cambios.");
        }

        String slotViejoId = cita.getSlotId();

        medicosClient.reservarSlot(request.nuevoSlotId());

        cita.setSlotId(request.nuevoSlotId());
        cita.setFechaHora(request.nuevaFechaHora());
        Cita citaActualizada = repository.save(cita);

        notificacionService.enviarNotificacionReprogramacion(
            pacienteIdFromToken,
            citaActualizada.getFechaHora()
        );

        try {
            medicosClient.liberarSlot(slotViejoId);
        } catch (Exception e) {
            System.err.println("Advertencia: No se pudo liberar el slot anterior: " + slotViejoId);
        }

        return citaActualizada;
    }

    public CitasResponseDTO obtenerHistorialPaciente(Long pacienteId) {
        List<Cita> todas = repository.findByPacienteId(pacienteId);

        LocalDateTime ahora = LocalDateTime.now();

        List<Cita> futuras = todas.stream()
                .filter(c -> c.getFechaHora().isAfter(ahora))
                .toList();

        List<Cita> pasadas = todas.stream()
                .filter(c -> c.getFechaHora().isBefore(ahora))
                .toList();

        return new CitasResponseDTO(futuras, pasadas);
    }

    public List<Cita> obtenerTodasLasCitas() {
        return repository.findAll();
    }

    public Cita guardarCita(Cita cita) {
    return repository.save(cita);
 }
}