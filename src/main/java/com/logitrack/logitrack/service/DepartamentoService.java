package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.DepartamentoRequestDto;
import com.logitrack.logitrack.dto.response.DepartamentoResponseDto;

import java.util.List;

public interface DepartamentoService {

    DepartamentoResponseDto guardar(DepartamentoRequestDto dto);

    List<DepartamentoResponseDto> listar();

    DepartamentoResponseDto buscarPorId(Long id);

    DepartamentoResponseDto actualizar(Long id, DepartamentoRequestDto dto);

    void eliminar(Long id);
}