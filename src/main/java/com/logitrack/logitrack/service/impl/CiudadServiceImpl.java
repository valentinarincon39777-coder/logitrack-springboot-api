package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.CiudadRequestDto;
import com.logitrack.logitrack.dto.response.CiudadResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.CiudadMapper;
import com.logitrack.logitrack.model.Ciudad;
import com.logitrack.logitrack.model.Departamento;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.BodegaRepository;
import com.logitrack.logitrack.repository.CiudadRepository;
import com.logitrack.logitrack.repository.DepartamentoRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;
import com.logitrack.logitrack.service.CiudadService;
import com.logitrack.logitrack.util.JsonUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CiudadServiceImpl implements CiudadService {

    private final CiudadRepository ciudadRepository;
    private final DepartamentoRepository departamentoRepository;
    private final BodegaRepository bodegaRepository;
    private final CiudadMapper ciudadMapper;
    private final AuditoriaService auditoriaService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final JsonUtil jsonUtil;

    // Registra una ciudad en un departamento.
    @Override
    public CiudadResponseDto guardar(CiudadRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Departamento departamento = departamentoRepository
                .findById(dto.departamentoId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Departamento no encontrado"));

        if (ciudadRepository.existsByNombreAndDepartamentoId(
                dto.nombre(), dto.departamentoId())) {

            throw new BadRequestException(
                    "La ciudad ya existe en este departamento");
        }

        Ciudad ciudad = ciudadMapper.toEntity(dto, departamento);

        Ciudad ciudadGuardada = ciudadRepository.save(ciudad);

        CiudadResponseDto respuesta =
                ciudadMapper.toResponse(ciudadGuardada);

        auditoriaService.registrar(
                TipoOperacionAuditoria.INSERT,
                usuario,
                "Ciudad",
                ciudadGuardada.getId(),
                null,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Consulta todas las ciudades.
    @Override
    public List<CiudadResponseDto> listar() {

        usuarioAutenticado.obtenerAdmin();

        return ciudadRepository.findAll().stream()
                .map(ciudadMapper::toResponse)
                .toList();
    }

    // Busca una ciudad por su ID.
    @Override
    public CiudadResponseDto buscarPorId(Long id) {

        usuarioAutenticado.obtenerAdmin();

        Ciudad ciudad = ciudadRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ciudad no encontrada"));

        return ciudadMapper.toResponse(ciudad);
    }

    // Consulta las ciudades de un departamento.
    @Override
    public List<CiudadResponseDto> listarPorDepartamento(
            Long departamentoId) {

        usuarioAutenticado.obtenerAdmin();

        if (!departamentoRepository.existsById(departamentoId)) {
            throw new EntityNotFoundException(
                    "Departamento no encontrado");
        }

        return ciudadRepository.findByDepartamentoId(departamentoId)
                .stream()
                .map(ciudadMapper::toResponse)
                .toList();
    }

    // Actualiza los datos de una ciudad.
    @Override
    public CiudadResponseDto actualizar(
            Long id, CiudadRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Ciudad ciudad = ciudadRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ciudad no encontrada"));

        Departamento departamento = departamentoRepository
                .findById(dto.departamentoId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Departamento no encontrado"));

        if (ciudadRepository.existsByNombreAndDepartamentoIdAndIdNot(
                dto.nombre(), dto.departamentoId(), id)) {

            throw new BadRequestException(
                    "La ciudad ya existe en este departamento");
        }

        String valoresAnteriores = jsonUtil.convertir(
                ciudadMapper.toResponse(ciudad)
        );

        ciudadMapper.actualizarEntidad(ciudad, dto, departamento);

        Ciudad ciudadActualizada = ciudadRepository.save(ciudad);

        CiudadResponseDto respuesta =
                ciudadMapper.toResponse(ciudadActualizada);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                usuario,
                "Ciudad",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Elimina una ciudad sin bodegas asociadas.
    @Override
    public void eliminar(Long id) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Ciudad ciudad = ciudadRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ciudad no encontrada"));

        if (bodegaRepository.existsByCiudadId(id)) {

            throw new BadRequestException(
                    "No se puede eliminar una ciudad con bodegas asociadas");
        }

        String valoresAnteriores = jsonUtil.convertir(
                ciudadMapper.toResponse(ciudad)
        );

        ciudadRepository.delete(ciudad);

        auditoriaService.registrar(
                TipoOperacionAuditoria.DELETE,
                usuario,
                "Ciudad",
                id,
                valoresAnteriores,
                null
        );
    }
}