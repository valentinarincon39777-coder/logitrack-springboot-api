package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.response.ProductoMasMovidoResponseDto;
import com.logitrack.logitrack.dto.response.ResumenBodegaResponseDto;
import com.logitrack.logitrack.model.Bodega;
import com.logitrack.logitrack.repository.BodegaRepository;
import com.logitrack.logitrack.repository.InventarioRepository;
import com.logitrack.logitrack.repository.DetalleMovimientoRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.ReporteService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final BodegaRepository bodegaRepository;
    private final InventarioRepository inventarioRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;
    private final UsuarioAutenticado usuarioAutenticado;

    // Genera un resumen de todas las bodegas.
    @Override
    public List<ResumenBodegaResponseDto> resumenBodegas() {

        usuarioAutenticado.obtenerAdmin();

        return bodegaRepository.findAll().stream()
                .map(this::generarResumen)
                .toList();
    }

    // Genera el resumen de una bodega especifica.
    @Override
    public ResumenBodegaResponseDto resumenPorBodega(Long bodegaId) {

        usuarioAutenticado.obtenerAdmin();

        Bodega bodega = bodegaRepository.findById(bodegaId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bodega no encontrada"));

        return generarResumen(bodega);
    }

    // Consulta los productos con mayor cantidad de unidades movilizadas.
    @Override
    public List<ProductoMasMovidoResponseDto> productosMasMovidos() {

        usuarioAutenticado.obtenerAdmin();

        return detalleMovimientoRepository.productosMasMovidos();
    }

    // Calcula las existencias y la capacidad disponible de una bodega.
    private ResumenBodegaResponseDto generarResumen(Bodega bodega) {

        Long unidadesAlmacenadas =
                inventarioRepository.sumarCantidadPorBodega(
                        bodega.getId());

        Long capacidadDisponible =
                bodega.getCapacidad().longValue() - unidadesAlmacenadas;

        Long productosDiferentes =
                inventarioRepository.findByBodegaId(bodega.getId())
                        .stream()
                        .filter(inventario -> inventario.getCantidad() > 0)
                        .count();

        return new ResumenBodegaResponseDto(
                bodega.getId(),
                bodega.getNombre(),
                bodega.getCiudad().getNombre(),
                bodega.getCapacidad(),
                unidadesAlmacenadas,
                capacidadDisponible,
                productosDiferentes
        );
    }
}