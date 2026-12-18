package com.sursalud.citasmedicas.service;

import com.sursalud.citasmedicas.model.Disponibilidad;
import com.sursalud.citasmedicas.model.Medico;
import com.sursalud.citasmedicas.repository.DisponibilidadRepository;
import com.sursalud.citasmedicas.repository.MedicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class DisponibilidadService {

    private final DisponibilidadRepository disponibilidadRepository;
    private final MedicoRepository medicoRepository;

    public DisponibilidadService(
            DisponibilidadRepository disponibilidadRepository,
            MedicoRepository medicoRepository) {
        this.disponibilidadRepository = disponibilidadRepository;
        this.medicoRepository = medicoRepository;
    }

    public Disponibilidad guardar(Disponibilidad disponibilidad) {
        Medico medico = medicoRepository.findById(
                disponibilidad.getMedico().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico no encontrado."));

        validarHorario(disponibilidad.getFecha(),
                disponibilidad.getHoraInicio(),
                disponibilidad.getHoraFin());

        disponibilidad.setMedico(medico);
        disponibilidad.setDisponible(true);

        return disponibilidadRepository.save(disponibilidad);
    }

    @Transactional(readOnly = true)
    public List<Disponibilidad> consultarPorMedicoYFecha(
            Long medicoId, LocalDate fecha) {

        if (!medicoRepository.existsById(medicoId)) {
            throw new IllegalArgumentException("Médico no encontrado.");
        }

        return disponibilidadRepository
                .findByMedicoIdAndFechaAndDisponibleTrueOrderByHoraInicioAsc(
                        medicoId, fecha);
    }

    @Transactional(readOnly = true)
    public List<Disponibilidad> consultarPorPeriodo(
            Long medicoId, LocalDate inicio, LocalDate fin) {

        if (!medicoRepository.existsById(medicoId)) {
            throw new IllegalArgumentException("Médico no encontrado.");
        }

        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new IllegalArgumentException("El período de fechas no es válido.");
        }

        return disponibilidadRepository
                .findByMedicoIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(
                        medicoId, inicio, fin);
    }

    public void eliminar(Long id) {
        Disponibilidad disponibilidad = disponibilidadRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Disponibilidad no encontrada."));

        disponibilidadRepository.delete(disponibilidad);
    }

    private void validarHorario(
            LocalDate fecha, LocalTime inicio, LocalTime fin) {

        if (fecha == null || inicio == null || fin == null) {
            throw new IllegalArgumentException(
                    "La fecha y las horas son obligatorias.");
        }

        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "No se puede registrar disponibilidad en fechas pasadas.");
        }

        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException(
                    "La hora de finalización debe ser posterior a la inicial.");
        }
    }
}