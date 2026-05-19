package com.umg.microservicios.auth_service.servicio;

import java.util.List;

import org.springframework.stereotype.Service;

import com.umg.microservicios.auth_service.modelo.Usuario;
import com.umg.microservicios.auth_service.repositorio.UsuarioRepositorio;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioServicio{

    private final UsuarioRepositorio usuarioRepositorio;

    public List<Usuario> listaUsuarios(){
        return usuarioRepositorio.findAll();
    }
}
