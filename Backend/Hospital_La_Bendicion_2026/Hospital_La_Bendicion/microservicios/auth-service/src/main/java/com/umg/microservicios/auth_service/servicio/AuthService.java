package com.umg.microservicios.auth_service.servicio;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.umg.microservicios.auth_service.exception.UsuarioNotFoundException;
import com.umg.microservicios.auth_service.modelo.AuthResponse;
import com.umg.microservicios.auth_service.modelo.LoginRequest;
import com.umg.microservicios.auth_service.modelo.RegistroRequest;
import com.umg.microservicios.auth_service.modelo.Rol;
import com.umg.microservicios.auth_service.modelo.Usuario;
import com.umg.microservicios.auth_service.repositorio.RolRepositorio;
import com.umg.microservicios.auth_service.repositorio.UsuarioRepositorio;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepositorio usuarioRepositorio;
    private final RolRepositorio rolRepositorio;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsuario(), request.getContraseña()));
        UserDetails usuario = usuarioRepositorio.findByUsuario(request.getUsuario()).orElseThrow(
            () -> new UsuarioNotFoundException(String.format("Usuario %s no encontrado", request.getUsuario()))
        );
        String token = jwtService.getToken(usuario);
        return AuthResponse.builder()
                .token(token)
                .build();
    }

    public AuthResponse registro(RegistroRequest request) {
        Rol rol = rolRepositorio.findById(request.getRol()).orElseThrow(() -> new RuntimeException("Rol no encontrado."));

        Usuario usuario = Usuario.builder()
        .usuario(request.getUsuario())
        .nombre(request.getNombre())
        .apellido(request.getApellido())
        .contraseña(passwordEncoder.encode(request.getContraseña()))
        .rol(rol)
        .build();

        usuarioRepositorio.save(usuario);

        return AuthResponse.builder()
            .token(jwtService.getToken(usuario))
            .id(usuario.getId())
            .build();
    }
}
