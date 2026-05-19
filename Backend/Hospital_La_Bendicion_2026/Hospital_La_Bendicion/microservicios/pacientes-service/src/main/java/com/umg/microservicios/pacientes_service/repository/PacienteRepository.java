package com.umg.microservicios.pacientes_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.umg.microservicios.pacientes_service.model.Paciente;

import java.util.Optional;
import java.util.List;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Integer>{
// Buscar por nÃºmero de identificaciÃ³n (DPI/CUI)
    Optional<Paciente> findByNumeroIdentificacion(String numeroIdentificacion);

    // Buscar por nombre o apellido (bÃºsqueda parcial)
    List<Paciente> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
            String nombre, String apellido);

    // Verificar si ya existe un paciente con ese nÃºmero de identificaciÃ³n
    boolean existsByNumeroIdentificacion(String numeroIdentificacion);

    // Buscar todos los pacientes atendidos por un recepcionista
    List<Paciente> findByRecepcionistaIdRecepcionista(Integer idRecepcionista);
 
}
