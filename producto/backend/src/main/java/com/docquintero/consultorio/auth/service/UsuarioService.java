package com.docquintero.consultorio.auth.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.auth.dto.UsuarioResponse;
import com.docquintero.consultorio.auth.dto.UsuarioUpdateRequest;
import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import com.docquintero.consultorio.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class UsuarioService {

    private static final Set<Rol> ROLES_ADMIN = Set.of(Rol.ADMINISTRADOR, Rol.ADMIN);

    @Autowired
    private UsuarioRepository repo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return repo.findAll(Sort.by("nombre")).stream().map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse obtener(String id) {
        return UsuarioResponse.from(buscar(id));
    }

    public UsuarioResponse actualizar(String id, UsuarioUpdateRequest request) {
        Usuario usuario = buscar(id);
        String email = request.email().trim();

        if (!email.equals(usuario.getEmail())) {
            repo.findByEmail(email).ifPresent(otro -> {
                throw new IllegalArgumentException("El correo ya está registrado en otra cuenta.");
            });
        }
        if (esAdmin(usuario.getRoles()) && !esAdmin(request.roles()) && usuario.isActive()) {
            if (esUsuarioActual(usuario)) {
                throw new IllegalArgumentException("No puede quitarse a sí mismo el rol de administrador.");
            }
            validarQueQuedaOtroAdmin();
        }

        usuario.setEmail(email);
        usuario.setNombre(request.nombre().trim());
        usuario.setRol(Rol.validarUnico(request.roles()));
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        usuario.setUpdatedAt(Reloj.ahora());
        return UsuarioResponse.from(repo.save(usuario));
    }

    public UsuarioResponse cambiarEstado(String id, boolean activo) {
        Usuario usuario = buscar(id);
        if (usuario.isActive() == activo) {
            return UsuarioResponse.from(usuario);
        }
        if (!activo) {
            if (esUsuarioActual(usuario)) {
                throw new IllegalArgumentException("No puede desactivar su propia cuenta.");
            }
            if (esAdmin(usuario.getRoles())) {
                validarQueQuedaOtroAdmin();
            }
        }
        usuario.setActive(activo);
        usuario.setUpdatedAt(Reloj.ahora());
        return UsuarioResponse.from(repo.save(usuario));
    }

    private Usuario buscar(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private void validarQueQuedaOtroAdmin() {
        if (repo.countByRolesInAndActiveTrue(ROLES_ADMIN) <= 1) {
            throw new IllegalArgumentException("Debe quedar al menos un administrador activo en el sistema.");
        }
    }

    private static boolean esAdmin(Set<Rol> roles) {
        return roles != null && roles.stream().anyMatch(ROLES_ADMIN::contains);
    }

    private static boolean esUsuarioActual(Usuario usuario) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        if (auth.getPrincipal() instanceof UserPrincipal up && up.getId() != null) {
            return up.getId().equals(usuario.getId());
        }
        return usuario.getEmail() != null && usuario.getEmail().equalsIgnoreCase(auth.getName());
    }
}
