package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.CategoriaRequestDto;
import com.logitrack.logitrack.dto.response.CategoriaResponseDto;

import java.util.List;

public interface CategoriaService {

    CategoriaResponseDto guardar(CategoriaRequestDto dto);

    List<CategoriaResponseDto> listar();

    CategoriaResponseDto buscarPorId(Long id);

    CategoriaResponseDto actualizar(Long id, CategoriaRequestDto dto);

    void eliminar(Long id);
}