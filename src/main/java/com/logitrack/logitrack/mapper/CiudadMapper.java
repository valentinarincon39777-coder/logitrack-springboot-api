
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.request.CiudadRequestDto;
import com.logitrack.logitrack.dto.response.CiudadResponseDto;
import com.logitrack.logitrack.model.Ciudad;
import com.logitrack.logitrack.model.Departamento;
import org.springframework.stereotype.Component;

@Component
public class CiudadMapper {

    public Ciudad toEntity(CiudadRequestDto dto,
                           Departamento departamento) {
        Ciudad ciudad = new Ciudad();
        ciudad.setNombre(dto.nombre());
        ciudad.setDepartamento(departamento);
        return ciudad;
    }

    public CiudadResponseDto toResponse(Ciudad ciudad) {
        return new CiudadResponseDto(
                ciudad.getId(),
                ciudad.getNombre(),
                ciudad.getDepartamento().getId(),
                ciudad.getDepartamento().getNombre()
        );
    }

    public void actualizarEntidad(Ciudad ciudad,
                                  CiudadRequestDto dto,
                                  Departamento departamento) {
        ciudad.setNombre(dto.nombre());
        ciudad.setDepartamento(departamento);
    }
}
