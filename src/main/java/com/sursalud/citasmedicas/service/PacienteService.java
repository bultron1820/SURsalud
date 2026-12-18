package com.sursalud.citasmedicas.service;

import com.sursalud.citasmedicas.model.Paciente;
import com.sursalud.citasmedicas.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public Paciente guardar(Paciente paciente) {
        if (pacienteRepository.existsByDocumento(paciente.getDocumento())) {
            throw new IllegalArgumentException("El documento ya está registrado.");
        }

        return pacienteRepository.save(paciente);
    }

    @Transactional(readOnly = true)
    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Paciente> buscarPorId(Long id) {
        return pacienteRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Paciente> buscarPorDocumento(String documento) {
        return pacienteRepository.findByDocumento(documento);
    }

    public Paciente actualizar(Long id, Paciente datos) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado."));

        if (!paciente.getDocumento().equals(datos.getDocumento())
                && pacienteRepository.existsByDocumento(datos.getDocumento())) {
            throw new IllegalArgumentException("El documento ya está registrado.");
        }

        paciente.setDocumento(datos.getDocumento());
        paciente.setTelefono(datos.getTelefono());

        return pacienteRepository.save(paciente);
    }

    public void eliminar(Long id) {
        if (!pacienteRepository.existsById(id)) {
            throw new IllegalArgumentException("Paciente no encontrado.");
        }

        pacienteRepository.deleteById(id);
    }
}