package com.sursalud.citasmedicas.service;

import com.sursalud.citasmedicas.model.Medico;
import com.sursalud.citasmedicas.repository.MedicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MedicoService {

    private final MedicoRepository medicoRepository;

    public MedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    public Medico guardar(Medico medico) {
        if (medicoRepository.existsByRegistroProfesional(
                medico.getRegistroProfesional())) {
            throw new IllegalArgumentException(
                    "El registro profesional ya está registrado.");
        }

        return medicoRepository.save(medico);
    }

    @Transactional(readOnly = true)
    public List<Medico> listarTodos() {
        return medicoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Medico> listarActivos() {
        return medicoRepository.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public Optional<Medico> buscarPorId(Long id) {
        return medicoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Medico> buscarPorEspecialidad(String especialidad) {
        return medicoRepository.findByEspecialidadIgnoreCase(especialidad);
    }

    public Medico actualizar(Long id, Medico datos) {
        Medico medico = medicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico no encontrado."));

        if (!medico.getRegistroProfesional().equals(
                datos.getRegistroProfesional())
                && medicoRepository.existsByRegistroProfesional(
                        datos.getRegistroProfesional())) {
            throw new IllegalArgumentException(
                    "El registro profesional ya está registrado.");
        }

        medico.setEspecialidad(datos.getEspecialidad());
        medico.setRegistroProfesional(datos.getRegistroProfesional());
        medico.setActivo(datos.isActivo());

        return medicoRepository.save(medico);
    }

    public void eliminar(Long id) {
        Medico medico = medicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico no encontrado."));

        medico.setActivo(false);
        medicoRepository.save(medico);
    }
}