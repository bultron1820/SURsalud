package com.sursalud.citasmedicas.repository;

import com.sursalud.citasmedicas.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    Optional<Medico> findByRegistroProfesional(String registroProfesional);

    boolean existsByRegistroProfesional(String registroProfesional);

    List<Medico> findByEspecialidadIgnoreCase(String especialidad);

    List<Medico> findByActivoTrue();

    Optional<Medico> findByUsuarioEmail(String email);
}