package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.DepartamentoRequestDto;
import com.logitrack.logitrack.dto.response.DepartamentoResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.DepartamentoMapper;
import com.logitrack.logitrack.model.Departamento;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.CiudadRepository;
import com.logitrack.logitrack.repository.DepartamentoRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;
import com.logitrack.logitrack.service.DepartamentoService;
import com.logitrack.logitrack.util.JsonUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartamentoServiceImpl implements DepartamentoService {

    private final DepartamentoRepository departamentoRepository;
    private final DepartamentoMapper departamentoMapper;
    private final CiudadRepository ciudadRepository;
    private final AuditoriaService auditoriaService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final JsonUtil jsonUtil;

    // Registra un nuevo departamento.
    @Override
    public DepartamentoResponseDto guardar(DepartamentoRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        if (departamentoRepository.existsByNombre(dto.nombre())) {
            throw new BadRequestException("El departamento ya existe");
        }

        Departamento departamento = departamentoMapper.toEntity(dto);

        Departamento departamentoGuardado =
                departamentoRepository.save(departamento);

        DepartamentoResponseDto respuesta =
                departamentoMapper.toResponse(departamentoGuardado);

        auditoriaService.registrar(
                TipoOperacionAuditoria.INSERT,
                usuario,
                "Departamento",
                departamentoGuardado.getId(),
                null,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Consulta todos los departamentos.
    @Override
    public List<DepartamentoResponseDto> listar() {

        usuarioAutenticado.obtenerAdmin();

        return departamentoRepository.findAll().stream()
                .map(departamentoMapper::toResponse)
                .toList();
    }

    // Busca un departamento por su ID.
    @Override
    public DepartamentoResponseDto buscarPorId(Long id) {

        usuarioAutenticado.obtenerAdmin();

        Departamento departamento = departamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Departamento no encontrado"));

        return departamentoMapper.toResponse(departamento);
    }

    // Actualiza los datos de un departamento.
    @Override
    public DepartamentoResponseDto actualizar(
            Long id, DepartamentoRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Departamento departamento = departamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Departamento no encontrado"));

        if (departamentoRepository.existsByNombreAndIdNot(dto.nombre(), id)) {
            throw new BadRequestException("El nombre del departamento ya existe");
        }

        String valoresAnteriores = jsonUtil.convertir(
                departamentoMapper.toResponse(departamento)
        );

        departamentoMapper.actualizarEntidad(departamento, dto);

        Departamento departamentoActualizado =
                departamentoRepository.save(departamento);

        DepartamentoResponseDto respuesta =
                departamentoMapper.toResponse(departamentoActualizado);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                usuario,
                "Departamento",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Elimina un departamento sin ciudades asociadas.
    @Override
    public void eliminar(Long id) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Departamento departamento = departamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Departamento no encontrado"));

        if (ciudadRepository.existsByDepartamentoId(id)) {
            throw new BadRequestException(
                    "No se puede eliminar un departamento con ciudades asociadas");
        }

        String valoresAnteriores = jsonUtil.convertir(
                departamentoMapper.toResponse(departamento)
        );

        departamentoRepository.delete(departamento);

        auditoriaService.registrar(
                TipoOperacionAuditoria.DELETE,
                usuario,
                "Departamento",
                id,
                valoresAnteriores,
                null
        );
    }
}