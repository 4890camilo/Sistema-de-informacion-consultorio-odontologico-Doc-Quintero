package com.docquintero.consultorio.auth.service;

import com.docquintero.consultorio.auth.dto.LoginRequest;
import com.docquintero.consultorio.auth.dto.LoginResponse;
import com.docquintero.consultorio.auth.dto.RegisterRequest;
import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import com.docquintero.consultorio.security.JwtUtils;
import com.docquintero.consultorio.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService;

    private Usuario usuario;
    private UserPrincipal userPrincipal;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id("user1")
                .email("admin@docquintero.com")
                .password("$2a$10$hashedPassword")
                .nombre("Dr. Brian Quintero")
                .roles(Set.of(Rol.ADMINISTRADOR))
                .active(true)
                .build();

        userPrincipal = new UserPrincipal(
                "user1",
                "admin@docquintero.com",
                "$2a$10$hashedPassword",
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")),
                true
        );

        authentication = mock(Authentication.class);
    }

    @Test
    @DisplayName("Login exitoso devuelve token JWT y datos de usuario")
    void testAuthenticateUserExitoso() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt.token.valido");
        when(usuarioRepository.findByEmail("admin@docquintero.com")).thenReturn(Optional.of(usuario));

        LoginRequest request = new LoginRequest("admin@docquintero.com", "Password123!");
        LoginResponse response = authService.authenticateUser(request);

        assertNotNull(response);
        assertEquals("jwt.token.valido", response.token());
        assertEquals("admin@docquintero.com", response.email());
        assertEquals("Dr. Brian Quintero", response.nombre());
        assertTrue(response.roles().contains("ADMINISTRADOR"));
    }

    @Test
    @DisplayName("Login falla ante credenciales inválidas")
    void testAuthenticateUserCredencialesInvalidas() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        LoginRequest request = new LoginRequest("admin@docquintero.com", "ClaveErronea");
        assertThrows(BadCredentialsException.class, () -> authService.authenticateUser(request));
    }

    @Test
    @DisplayName("Registro exitoso de usuario cifra contraseña con BCrypt")
    void testRegisterUserExitoso() {
        when(usuarioRepository.existsByEmail("nuevo@docquintero.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("$2a$10$encodedClave");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        RegisterRequest request = new RegisterRequest("nuevo@docquintero.com", "Password123!", "Nuevo User", Set.of(Rol.ODONTOLOGO));
        Usuario registrado = authService.registerUser(request);

        assertNotNull(registrado);
        verify(passwordEncoder, times(1)).encode("Password123!");
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Registro falla si el correo ya existe")
    void testRegisterUserEmailYaExiste() {
        when(usuarioRepository.existsByEmail("admin@docquintero.com")).thenReturn(true);

        RegisterRequest request = new RegisterRequest("admin@docquintero.com", "Password123!", "Admin", Set.of(Rol.ADMINISTRADOR));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.registerUser(request));
        assertTrue(ex.getMessage().contains("El correo ya está registrado"));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Obtener usuario actual logueado")
    void testGetCurrentUser() {
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(usuarioRepository.findByEmail("admin@docquintero.com")).thenReturn(Optional.of(usuario));

        SecurityContextHolder.setContext(securityContext);

        Usuario actual = authService.getCurrentUser();
        assertNotNull(actual);
        assertEquals("admin@docquintero.com", actual.getEmail());
    }
}
