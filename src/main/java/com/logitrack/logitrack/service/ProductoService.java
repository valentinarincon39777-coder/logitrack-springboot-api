package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.logitrack.dto.response.ProductoResponseDto;

import java.util.List;

public interface ProductoService {

    ProductoResponseDto guardar(ProductoRequestDto dto);

    List<ProductoResponseDto> listar();

    ProductoResponseDto buscarPorId(Long id);

    List<ProductoResponseDto> listarPorCategoria(Long categoriaId);

    ProductoResponseDto actualizar(Long id, ProductoRequestDto dto);

    void eliminar(Long id);
}