package com.umg.microservicios.citas_service.controller;

import com.umg.microservicios.citas_service.dto.CitasResponseDTO;
import com.umg.microservicios.citas_service.dto.ReprogramarCitaRequest;
import com.umg.microservicios.citas_service.model.Cita;
import com.umg.microservicios.citas_service.service.CitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/v1/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    // GET /api/v1/citas?pacienteId=1
    @GetMapping
    public ResponseEntity<CitasResponseDTO> getMisCitas(
            @RequestParam(required = false, defaultValue = "1") Long pacienteId) {
        return ResponseEntity.ok(citaService.obtenerHistorialPaciente(pacienteId));
    }

    // POST /api/v1/citas
    @PostMapping
    public ResponseEntity<?> solicitarCita(@RequestBody Cita cita) {
        cita.setEstado("PENDIENTE");
        cita.setFechaHora(LocalDateTime.now().plusDays(1));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(citaService.guardarCita(cita));
    }

    // PATCH /api/v1/citas/{id}/reprogramar
    @PatchMapping("/{id}/reprogramar")
    public ResponseEntity<?> reprogramar(
            @PathVariable Long id,
            @RequestBody ReprogramarCitaRequest request,
            @RequestHeader("Authorization") String token
    ) {
        Long pacienteIdExtraido = extraerIdDelToken(token);
        Cita citaActualizada = citaService.reprogramarCita(id, request, pacienteIdExtraido);

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Cita reprogramada correctamente",
            "data", Map.of(
                "id_cita", citaActualizada.getId(),
                "nueva_fecha", citaActualizada.getFechaHora()
            )
        ));
    }

    private Long extraerIdDelToken(String token) {
        return 1L;
    }
}