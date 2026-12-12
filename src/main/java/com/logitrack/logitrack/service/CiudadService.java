package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.CiudadRequestDto;
import com.logitrack.logitrack.dto.response.CiudadResponseDto;

import java.util.List;

public interface CiudadService {

    CiudadResponseDto guardar(CiudadRequestDto dto);

    List<CiudadResponseDto> listar();

    CiudadResponseDto buscarPorId(Long id);

    List<CiudadResponseDto> listarPorDepartamento(Long departamentoId);

    CiudadResponseDto actualizar(Long id, CiudadRequestDto dto);

    void eliminar(Long id);
}