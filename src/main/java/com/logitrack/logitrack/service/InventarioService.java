package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.response.InventarioResponseDto;

import java.util.List;
import com.logitrack.logitrack.dto.response.StockTotalProductoResponseDto;


public interface InventarioService {

    List<InventarioResponseDto> listar();

    List<InventarioResponseDto> listarPorBodega(Long bodegaId);

    List<InventarioResponseDto> listarPorProducto(Long productoId);

    List<InventarioResponseDto> listarStockBajo();


    List<StockTotalProductoResponseDto> stockTotalPorProducto();


}
