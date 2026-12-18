package com.sursalud.citasmedicas.repository;

import com.sursalud.citasmedicas.model.Cita;
import com.sursalud.citasmedicas.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByPacienteIdOrderByFechaHoraDesc(Long pacienteId);

    List<Cita> findByMedicoIdOrderByFechaHoraAsc(Long medicoId);

    List<Cita> findByEstado(EstadoCita estado);

    List<Cita> findByMedicoIdAndFechaHoraBetween(
            Long medicoId,
            LocalDateTime inicio,
            LocalDateTime fin
    );

    boolean existsByMedicoIdAndFechaHoraAndEstadoNot(
            Long medicoId,
            LocalDateTime fechaHora,
            EstadoCita estado
    );
}