package com.sursalud.citasmedicas.repository;

import com.sursalud.citasmedicas.model.Disponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Long> {

    List<Disponibilidad> findByMedicoIdAndFechaAndDisponibleTrueOrderByHoraInicioAsc(
            Long medicoId,
            LocalDate fecha
    );

    List<Disponibilidad> findByMedicoIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(
            Long medicoId,
            LocalDate inicio,
            LocalDate fin
    );

    boolean existsByMedicoIdAndFechaAndDisponibleTrue(
            Long medicoId,
            LocalDate fecha
    );
}