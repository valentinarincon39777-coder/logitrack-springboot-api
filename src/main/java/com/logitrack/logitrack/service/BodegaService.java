package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.logitrack.dto.response.BodegaResponseDto;

import java.util.List;
import com.logitrack.logitrack.dto.response.BodegaDestinoResponseDto;

public interface BodegaService {

    BodegaResponseDto guardar(BodegaRequestDto dto);

    List<BodegaResponseDto> listar();

    BodegaResponseDto buscarPorId(Long id);

    List<BodegaResponseDto> listarPorCiudad(Long ciudadId);

    BodegaResponseDto actualizar(Long id, BodegaRequestDto dto);

    void eliminar(Long id);


    List<BodegaDestinoResponseDto> listarDestinos();
}
