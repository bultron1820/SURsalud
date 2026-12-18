package com.sursalud.citasmedicas.service;

import com.sursalud.citasmedicas.model.Cita;
import com.sursalud.citasmedicas.model.Disponibilidad;
import com.sursalud.citasmedicas.model.EstadoCita;
import com.sursalud.citasmedicas.model.Medico;
import com.sursalud.citasmedicas.model.Paciente;
import com.sursalud.citasmedicas.repository.CitaRepository;
import com.sursalud.citasmedicas.repository.DisponibilidadRepository;
import com.sursalud.citasmedicas.repository.MedicoRepository;
import com.sursalud.citasmedicas.repository.PacienteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CitaService {

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final DisponibilidadRepository disponibilidadRepository;

    public CitaService(
            CitaRepository citaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository,
            DisponibilidadRepository disponibilidadRepository) {

        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.disponibilidadRepository = disponibilidadRepository;
    }

    public Cita solicitarCita(Cita cita) {

        if (cita.getPaciente() == null || cita.getMedico() == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un paciente y un médico.");
        }

        if (cita.getFechaHora() == null) {
            throw new IllegalArgumentException(
                    "La fecha y hora de la cita son obligatorias.");
        }

        if (cita.getMotivo() == null || cita.getMotivo().isBlank()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el motivo de la consulta.");
        }

        if (!cita.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "La cita debe programarse para una fecha futura.");
        }

        Paciente paciente = pacienteRepository.findById(
                cita.getPaciente().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Paciente no encontrado."));

        Medico medico = medicoRepository.findById(
                cita.getMedico().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico no encontrado."));

        if (!medico.isActivo()) {
            throw new IllegalArgumentException(
                    "El médico seleccionado no está activo.");
        }

        LocalDate fecha = cita.getFechaHora().toLocalDate();
        LocalTime hora = cita.getFechaHora().toLocalTime();

        List<Disponibilidad> horarios =
                disponibilidadRepository
                        .findByMedicoIdAndFechaAndDisponibleTrueOrderByHoraInicioAsc(
                                medico.getId(), fecha);

        boolean horarioDisponible = horarios.stream().anyMatch(
                disponibilidad ->
                        !hora.isBefore(disponibilidad.getHoraInicio())
                        && hora.isBefore(disponibilidad.getHoraFin())
        );

        if (!horarioDisponible) {
            throw new IllegalArgumentException(
                    "El médico no tiene disponibilidad en ese horario.");
        }

        boolean citaOcupada =
                citaRepository.existsByMedicoIdAndFechaHoraAndEstadoNot(
                        medico.getId(),
                        cita.getFechaHora(),
                        EstadoCita.CANCELADA
                );

        if (citaOcupada) {
            throw new IllegalArgumentException(
                    "El médico ya tiene una cita en ese horario.");
        }

        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setEstado(EstadoCita.PENDIENTE);

        return citaRepository.save(cita);
    }

    @Transactional(readOnly = true)
    public List<Cita> listarTodas() {
        return citaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Cita> buscarPorId(Long id) {
        return citaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Cita> consultarCitasPaciente(Long pacienteId) {
        return citaRepository
                .findByPacienteIdOrderByFechaHoraDesc(pacienteId);
    }

    @Transactional(readOnly = true)
    public List<Cita> consultarAgendaMedico(Long medicoId) {
        return citaRepository
                .findByMedicoIdOrderByFechaHoraAsc(medicoId);
    }

    @Transactional(readOnly = true)
    public List<Cita> consultarPorEstado(EstadoCita estado) {
        return citaRepository.findByEstado(estado);
    }

    public Cita cancelarCita(Long id) {

        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cita no encontrada."));

        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalArgumentException(
                    "Esta cita ya está cancelada.");
        }

        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalArgumentException(
                    "No se puede cancelar una cita que ya fue atendida.");
        }

        cita.setEstado(EstadoCita.CANCELADA);

        return citaRepository.save(cita);
    }

    public Cita cambiarEstado(Long id, EstadoCita estado) {

        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cita no encontrada."));

        if (estado == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un estado.");
        }

        if (cita.getEstado() == EstadoCita.CANCELADA
                || cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalArgumentException(
                    "No se puede modificar el estado de esta cita.");
        }

        cita.setEstado(estado);

        return citaRepository.save(cita);
    }
}