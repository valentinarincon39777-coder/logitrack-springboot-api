package com.logitrack.logitrack.service;

import com.logitrack.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditoriaService {

    void registrar(
            TipoOperacionAuditoria tipoOperacion,
            Usuario usuario,
            String entidadAfectada,
            Long registroAfectadoId,
            String valoresAnteriores,
            String valoresNuevos
    );

    List<AuditoriaResponseDto> listar();

    List<AuditoriaResponseDto> listarPorUsuario(Long usuarioId);

    List<AuditoriaResponseDto> listarPorOperacion(
            TipoOperacionAuditoria tipoOperacion
    );

    List<AuditoriaResponseDto> listarPorEntidad(String entidad);

    List<AuditoriaResponseDto> listarPorFechas(
            LocalDateTime inicio,
            LocalDateTime fin
    );

}
