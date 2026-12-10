
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.logitrack.model.Auditoria;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaMapper {

    public AuditoriaResponseDto toResponse(Auditoria auditoria) {

        return new AuditoriaResponseDto(
                auditoria.getId(),
                auditoria.getTipoOperacion().name(),
                auditoria.getFecha(),
                auditoria.getUsuario().getId(),
                auditoria.getUsuario().getNombre() + " "
                        + auditoria.getUsuario().getApellido(),
                auditoria.getEntidadAfectada(),
                auditoria.getRegistroAfectadoId(),
                auditoria.getValoresAnteriores(),
                auditoria.getValoresNuevos()
        );
    }
}
