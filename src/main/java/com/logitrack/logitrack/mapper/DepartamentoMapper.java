
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.request.DepartamentoRequestDto;
import com.logitrack.logitrack.dto.response.DepartamentoResponseDto;
import com.logitrack.logitrack.model.Departamento;
import org.springframework.stereotype.Component;

@Component
public class DepartamentoMapper {

    public Departamento toEntity(DepartamentoRequestDto dto) {
        Departamento departamento = new Departamento();
        departamento.setNombre(dto.nombre());
        return departamento;
    }

    public DepartamentoResponseDto toResponse(Departamento departamento) {
        return new DepartamentoResponseDto(
                departamento.getId(),
                departamento.getNombre()
        );
    }

    public void actualizarEntidad(Departamento departamento,
                                  DepartamentoRequestDto dto) {
        departamento.setNombre(dto.nombre());
    }
}

