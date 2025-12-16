package com.example.reservaciones.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.reservaciones.DTO.UsuarioDTO;
import com.example.reservaciones.entity.Reserva;
import com.example.reservaciones.entity.Usuario;
import com.example.reservaciones.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.repo = usuarioRepository;
    }

    // ================= LOGIN =================
    public UsuarioDTO login(String email, String password) {

        String e = (email == null) ? null : email.trim();
        Optional<Usuario> opt = repo.findByEmailIgnoreCase(e);

        if (opt.isEmpty()) {
            throw new EntityNotFoundException("No se encontro un usuario con este email");
        }

        Usuario u = opt.get();

        if (password == null || !u.getPassword().equals(password)) {
            throw new IllegalArgumentException("Contraseña equivocada");
        }

        return toDTO(u);
    }

    // ================= GET =================
    public UsuarioDTO getUserById(Integer id) {
        return repo.findById(id).map(this::toDTO).orElse(null);
    }

    public List<UsuarioDTO> getUsuarios() {
        List<Usuario> usuarios = repo.findAll();
        List<UsuarioDTO> usuariosDTO = new ArrayList<>();
        for (Usuario u : usuarios) {
            usuariosDTO.add(toDTO(u));
        }
        return usuariosDTO;
    }

    // ================= UPDATE =================
    public String saveUsuario(UsuarioDTO dto) {

        if (dto.getId() == null)
            return "Falta id de usuario";

        return repo.findById(dto.getId()).map(usuario -> {

            usuario.setUsername(dto.getUsername());
            usuario.setPassword(dto.getPassword());
            usuario.setNombre(dto.getNombre());
            usuario.setApellido(dto.getApellido());
            usuario.setTelefono(dto.getTelefono());
            usuario.setFecha_nacimiento(dto.getFecha_nacimiento());
            usuario.setPais(dto.getPais());
            usuario.setProvincia(dto.getProvincia());
            usuario.setLocalidad(dto.getLocalidad());
            usuario.setFechaModificacion(LocalDateTime.now());

            repo.save(usuario);
            return "El usuario se actualizo";

        }).orElse("No se encontro el usuario");
    }

    // ================= REGISTRO =================
    public String registerCliente(UsuarioDTO dto) {

        String error = validarUsuario(dto);
        if (error != null) return error;

        Usuario usuario = new Usuario();
        usuario.setUsername(dto.getUsername());
        usuario.setPassword(dto.getPassword());
        usuario.setEmail(dto.getEmail());
        usuario.setNombre(dto.getNombre());
        usuario.setApellido(dto.getApellido());
        usuario.setTelefono(dto.getTelefono());
        usuario.setFecha_nacimiento(dto.getFecha_nacimiento());
        usuario.setPais(dto.getPais());
        usuario.setProvincia(dto.getProvincia());
        usuario.setLocalidad(dto.getLocalidad());
        usuario.setTipo_usuario(dto.getTipo_usuario());
        usuario.setFechaCreacion(LocalDateTime.now());

        repo.save(usuario);
        return "El usuario fue creado exitosamente";
    }

    // ================= RESERVAS =================
    public List<Reserva> getReservasUser(Integer id) {
        UsuarioDTO usuario = getUserById(id);
        if (usuario == null) {
            throw new EntityNotFoundException("Usuario no encontrado");
        }
        return usuario.getReservas();
    }

    // ================= DTO =================
    private UsuarioDTO toDTO(Usuario usuario) {

        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setUsername(usuario.getUsername());
        dto.setPassword(usuario.getPassword());
        dto.setEmail(usuario.getEmail());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setTelefono(usuario.getTelefono());
        dto.setFecha_nacimiento(usuario.getFecha_nacimiento());
        dto.setPais(usuario.getPais());
        dto.setProvincia(usuario.getProvincia());
        dto.setLocalidad(usuario.getLocalidad());
        dto.setReservas(usuario.getReservas());
        dto.setHospedajes(usuario.getHospedajes());
        dto.setTipo_usuario(usuario.getTipo_usuario());

        return dto;
    }

    // ================= VALIDACIONES =================
    private String validarUsuario(UsuarioDTO usuario) {

        if (usuario.getUsername() == null || usuario.getUsername().isBlank())
            return "username requerido";

        if (usuario.getPassword() == null || usuario.getPassword().isBlank())
            return "password requerido";

        if (usuario.getEmail() == null || usuario.getEmail().isBlank())
            return "email requerido";

        if (repo.findByEmailIgnoreCase(usuario.getEmail()).isPresent())
            return "email ya registrado";

        if (usuario.getNombre() == null || usuario.getNombre().isBlank())
            return "nombre requerido";

        if (usuario.getApellido() == null || usuario.getApellido().isBlank())
            return "apellido requerido";

        if (usuario.getTelefono() == null || usuario.getTelefono().isBlank())
            return "telefono requerido";

        if (usuario.getFecha_nacimiento() == null)
            return "fecha_nacimiento requerida";

        if (usuario.getPais() == null || usuario.getPais().isBlank())
            return "pais requerido";

        if (usuario.getProvincia() == null || usuario.getProvincia().isBlank())
            return "provincia requerida";

        if (usuario.getLocalidad() == null || usuario.getLocalidad().isBlank())
            return "localidad requerida";

        // 🔥 ROL
        if (usuario.getTipo_usuario() == null || usuario.getTipo_usuario().isBlank())
            return "tipo_usuario requerido";

        String rol = usuario.getTipo_usuario().toLowerCase();
        if (!(rol.equals("huesped") || rol.equals("anfitrion") || rol.equals("cliente")))
            return "tipo_usuario invalido";

        return null;
    }
}
