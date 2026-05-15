package com.empresa.tareas.controller;

import com.empresa.tareas.dto.UsuarioDTO;
import com.empresa.tareas.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin("*")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public List<UsuarioDTO> getAll() {
        return usuarioService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(usuarioService.getById(id));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody UsuarioDTO dto) {
        if (dto.email == null || dto.email.isEmpty()) {
            return ResponseEntity.badRequest().body("Email requerido");
        }
        if (dto.password == null || dto.password.length() < 3) {
            return ResponseEntity.badRequest().body("Password muy corta");
        }
        if (dto.nombre == null) {
            return ResponseEntity.badRequest().body("Nombre requerido");
        }

        List<String> roles = Arrays.asList("ADMIN", "USER", "SUPERVISOR");
        if (dto.rol != null && !roles.contains(dto.rol)) {
            return ResponseEntity.badRequest().body("Rol invalido");
        }

        try {
            return ResponseEntity.ok(usuarioService.registrar(dto));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        try {
            UsuarioDTO dto = usuarioService.login(email, password);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/desactivar")
    public ResponseEntity<?> desactivar(@PathVariable Long id) {
        try {
            usuarioService.desactivar(id);
            return ResponseEntity.ok("Desactivado");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/validar-token")
    public ResponseEntity<?> validarToken(@RequestParam String token) {
        boolean valido = usuarioService.validarToken(token);
        if (valido) {
            return ResponseEntity.ok("Token valido");
        }
        return ResponseEntity.status(401).body("Token invalido");
    }
}
