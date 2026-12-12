package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.response.ProductoMasMovidoResponseDto;
import com.logitrack.logitrack.dto.response.ResumenBodegaResponseDto;

import java.util.List;

public interface ReporteService {

    List<ResumenBodegaResponseDto> resumenBodegas();

    ResumenBodegaResponseDto resumenPorBodega(Long bodegaId);

    List<ProductoMasMovidoResponseDto> productosMasMovidos();

}