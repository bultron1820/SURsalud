
package com.sursalud.citasmedicas.controller;

import com.sursalud.citasmedicas.model.Paciente;
import com.sursalud.citasmedicas.model.Rol;
import com.sursalud.citasmedicas.model.Usuario;
import com.sursalud.citasmedicas.repository.PacienteRepository;
import com.sursalud.citasmedicas.repository.UsuarioRepository;
import com.sursalud.citasmedicas.service.PacienteService;
import com.sursalud.citasmedicas.service.UsuarioService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;
    private final PacienteService pacienteService;
    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UsuarioService usuarioService,
            PacienteService pacienteService,
            UsuarioRepository usuarioRepository,
            PacienteRepository pacienteRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioService = usuarioService;
        this.pacienteService = pacienteService;
        this.usuarioRepository = usuarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String documento,
            @RequestParam String telefono,
            Model model) {

        if (nombre.isBlank() || email.isBlank()
                || password.isBlank() || documento.isBlank()
                || telefono.isBlank()) {

            model.addAttribute("error", "Todos los campos son obligatorios.");
            return "registro";
        }

        if (usuarioRepository.existsByEmail(email)) {
            model.addAttribute("error", "Este correo ya está registrado.");
            return "registro";
        }

        if (pacienteRepository.existsByDocumento(documento)) {
            model.addAttribute("error", "Este documento ya está registrado.");
            return "registro";
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(Rol.PACIENTE);

        usuarioService.guardar(usuario);

        Paciente paciente = new Paciente();
        paciente.setUsuario(usuario);
        paciente.setDocumento(documento);
        paciente.setTelefono(telefono);

        pacienteService.guardar(paciente);

        return "redirect:/login?registroExitoso";
    }
}
