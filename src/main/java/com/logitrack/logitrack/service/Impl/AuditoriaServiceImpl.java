package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.AuditoriaMapper;
import com.logitrack.logitrack.model.Auditoria;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.AuditoriaRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditoriaServiceImpl implements AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final AuditoriaMapper auditoriaMapper;
    private final UsuarioAutenticado usuarioAutenticado;

    // Registra una operacion realizada sobre una entidad.
    @Override
    public void registrar(
            TipoOperacionAuditoria tipoOperacion,
            Usuario usuario,
            String entidadAfectada,
            Long registroAfecadoId,
            String valoresAnteriores,
            String valoresNuevos) {

        Auditoria auditoria = new Auditoria();

        auditoria.setTipoOperacion(tipoOperacion);
        auditoria.setUsuario(usuario);
        auditoria.setEntidadAfectada(entidadAfectada);
        auditoria.setRegistroAfectadoId(registroAfecadoId);
        auditoria.setValoresAnteriores(valoresAnteriores);
        auditoria.setValoresNuevos(valoresNuevos);

        auditoriaRepository.save(auditoria);
    }

    // Consulta todas las auditorias registradas.
    @Override
    public List<AuditoriaResponseDto> listar() {

        usuarioAutenticado.obtenerAdmin();

        return auditoriaRepository.findAll().stream()
                .map(auditoriaMapper::toResponse)
                .toList();
    }

    // Consulta las auditorias realizadas por un usuario.
    @Override
    public List<AuditoriaResponseDto> listarPorUsuario(Long usuarioId) {

        usuarioAutenticado.obtenerAdmin();

        return auditoriaRepository.findByUsuarioId(usuarioId).stream()
                .map(auditoriaMapper::toResponse)
                .toList();
    }

    // Filtra las auditorias por tipo de operacion.
    @Override
    public List<AuditoriaResponseDto> listarPorOperacion(
            TipoOperacionAuditoria tipoOperacion) {

        usuarioAutenticado.obtenerAdmin();

        return auditoriaRepository.findByTipoOperacion(tipoOperacion).stream()
                .map(auditoriaMapper::toResponse)
                .toList();
    }

    // Consulta las auditorias de una entidad especifica.
    @Override
    public List<AuditoriaResponseDto> listarPorEntidad(String entidad) {

        usuarioAutenticado.obtenerAdmin();

        return auditoriaRepository.findByEntidadAfectada(entidad).stream()
                .map(auditoriaMapper::toResponse)
                .toList();
    }

    // Consulta las auditorias dentro de un rango de fechas.
    @Override
    public List<AuditoriaResponseDto> listarPorFechas(
            LocalDateTime inicio,
            LocalDateTime fin) {

        usuarioAutenticado.obtenerAdmin();

        if (inicio == null || fin == null || inicio.isAfter(fin)) {
            throw new BadRequestException("El rango de fechas no es valido");
        }

        return auditoriaRepository.findByFechaBetween(inicio, fin).stream()
                .map(auditoriaMapper::toResponse)
                .toList();
    }
}