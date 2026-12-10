
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.logitrack.dto.response.BodegaResponseDto;
import com.logitrack.logitrack.model.Bodega;
import com.logitrack.logitrack.model.Ciudad;
import com.logitrack.logitrack.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class BodegaMapper {

    public Bodega toEntity(BodegaRequestDto dto,
                           Ciudad ciudad,
                           Usuario encargado) {
        Bodega bodega = new Bodega();
        bodega.setNombre(dto.nombre());
        bodega.setDireccion(dto.direccion());
        bodega.setCapacidad(dto.capacidad());
        bodega.setCiudad(ciudad);
        bodega.setEncargado(encargado);
        return bodega;
    }

    public BodegaResponseDto toResponse(Bodega bodega) {

        Usuario encargado = bodega.getEncargado();

        return new BodegaResponseDto(
                bodega.getId(),
                bodega.getNombre(),
                bodega.getDireccion(),
                bodega.getCapacidad(),
                bodega.getCiudad().getId(),
                bodega.getCiudad().getNombre(),
                bodega.getCiudad().getDepartamento().getNombre(),
                encargado != null ? encargado.getId() : null,
                encargado != null
                        ? encargado.getNombre() + " " + encargado.getApellido()
                        : null
        );
    }

    public void actualizarEntidad(Bodega bodega,
                                  BodegaRequestDto dto,
                                  Ciudad ciudad,
                                  Usuario encargado) {
        bodega.setNombre(dto.nombre());
        bodega.setDireccion(dto.direccion());
        bodega.setCapacidad(dto.capacidad());
        bodega.setCiudad(ciudad);
        bodega.setEncargado(encargado);
    }
}
