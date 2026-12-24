package com.pablo.usuario.business;

import org.springframework.stereotype.Service;

import com.pablo.usuario.business.DTO.UsuarioDTO;
import com.pablo.usuario.business.converter.UsuarioConverter;
import com.pablo.usuario.infrastructure.entity.Usuario;
import com.pablo.usuario.infrastructure.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;

    public UsuarioDTO salvarUsuario(UsuarioDTO usuarioDTO) {
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);

        return usuarioConverter.paraUsuarioDTO(
                usuarioRepository.save(usuario));
    }
}
