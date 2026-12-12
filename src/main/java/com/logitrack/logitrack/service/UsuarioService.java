package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.AprobacionUsuarioRequestDto;
import com.logitrack.logitrack.dto.request.RegistroRequestDto;
import com.logitrack.logitrack.dto.request.UsuarioActualizarRequestDto;
import com.logitrack.logitrack.dto.response.UsuarioResponseDto;

import java.util.List;

public interface UsuarioService {

    UsuarioResponseDto registrar(RegistroRequestDto dto);

    List<UsuarioResponseDto> listar();

    UsuarioResponseDto buscarPorId(Long id);

    List<UsuarioResponseDto> listarPendientes();

    UsuarioResponseDto aprobar(Long id, AprobacionUsuarioRequestDto dto);

    void rechazar(Long id);

    UsuarioResponseDto actualizar(Long id, UsuarioActualizarRequestDto dto);

    UsuarioResponseDto reasignarBodega(Long id, AprobacionUsuarioRequestDto dto);

    void desactivar(Long id);

}