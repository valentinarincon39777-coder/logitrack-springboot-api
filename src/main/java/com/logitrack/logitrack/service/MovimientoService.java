package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.MovimientoRequestDto;
import com.logitrack.logitrack.dto.response.MovimientoResponseDto;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoService {

    MovimientoResponseDto registrar(
            MovimientoRequestDto dto,
            String correoUsuario
    );

    List<MovimientoResponseDto> listar();

    MovimientoResponseDto buscarPorId(Long id);

    List<MovimientoResponseDto> listarPorBodega(Long bodegaId);

    List<MovimientoResponseDto> listarPorFechas(
            LocalDateTime inicio,
            LocalDateTime fin
    );

}
