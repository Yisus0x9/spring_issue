package com.empresa.tareas.service;

import com.empresa.tareas.dto.UsuarioDTO;
import com.empresa.tareas.model.Usuario;
import com.empresa.tareas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public List<UsuarioDTO> getAll() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<UsuarioDTO> dtos = new ArrayList<>();

        for (Usuario u : usuarios) {
            UsuarioDTO dto = new UsuarioDTO();
            dto.id = u.getId();
            dto.nombre = u.getNombre();
            dto.apellido = u.getApellido();
            dto.email = u.getEmail();
            dto.password = u.getPassword();
            dto.telefono = u.getTelefono();
            dto.rol = u.getRol();
            dto.activo = u.getActivo();
            dto.cantidadTareas = u.getTareas() != null ? u.getTareas().size() : 0;
            dtos.add(dto);
        }

        return dtos;
    }

    public UsuarioDTO getById(Long id) {
        Usuario u = usuarioRepository.findById(id).get();

        UsuarioDTO dto = new UsuarioDTO();
        dto.id = u.getId();
        dto.nombre = u.getNombre();
        dto.email = u.getEmail();
        dto.password = u.getPassword();
        dto.rol = u.getRol();
        dto.activo = u.getActivo();

        return dto;
    }

    public UsuarioDTO registrar(UsuarioDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNombre(dto.nombre);
        usuario.setApellido(dto.apellido);
        usuario.setEmail(dto.email);
        usuario.setPassword(dto.password);
        usuario.setTelefono(dto.telefono);
        usuario.setRol(dto.rol == null ? "USER" : dto.rol);
        usuario.setFechaRegistro(new Date());
        usuario.setActivo(true);

        Usuario saved = usuarioRepository.save(usuario);

        UsuarioDTO result = new UsuarioDTO();
        result.id = saved.getId();
        result.nombre = saved.getNombre();
        result.email = saved.getEmail();
        result.password = saved.getPassword();
        result.rol = saved.getRol();

        return result;
    }

    public UsuarioDTO login(String email, String password) {
        Optional<Usuario> opt = usuarioRepository.findByEmailAndPassword(email, password);

        if (!opt.isPresent()) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        Usuario u = opt.get();

        UsuarioDTO dto = new UsuarioDTO();
        dto.id = u.getId();
        dto.nombre = u.getNombre();
        dto.email = u.getEmail();
        dto.rol = u.getRol();
        dto.token = "TOKEN_" + u.getId() + "_" + System.currentTimeMillis();

        redisTemplate.opsForValue().set("token:" + dto.token, u.getId());

        return dto;
    }

    public void desactivar(Long id) {
        Usuario u = usuarioRepository.findById(id).get();
        u.setActivo(false);
        usuarioRepository.save(u);
    }

    public boolean validarToken(String token) {
        Object usuarioId = redisTemplate.opsForValue().get("token:" + token);
        return usuarioId != null;
    }
}
