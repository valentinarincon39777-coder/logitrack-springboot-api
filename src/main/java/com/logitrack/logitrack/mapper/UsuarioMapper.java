
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.request.RegistroRequestDto;
import com.logitrack.logitrack.dto.request.UsuarioActualizarRequestDto;
import com.logitrack.logitrack.dto.response.UsuarioResponseDto;
import com.logitrack.logitrack.model.Bodega;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.model.enums.Rol;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public Usuario toEntity(RegistroRequestDto dto, String contrasenaCifrada) {
        Usuario usuario = new Usuario();

        usuario.setNombre(dto.nombre());
        usuario.setApellido(dto.apellido());
        usuario.setDireccion(dto.direccion());
        usuario.setCorreo(dto.correo());
        usuario.setContrasena(contrasenaCifrada);
        usuario.setRol(Rol.EMPLEADO);
        usuario.setEstado(EstadoUsuario.PENDIENTE);

        return usuario;
    }

    public UsuarioResponseDto toResponse(Usuario usuario, Bodega bodega) {
        return new UsuarioResponseDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getDireccion(),
                usuario.getCorreo(),
                usuario.getRol().name(),
                usuario.getEstado().name(),
                usuario.getFechaRegistro(),
                bodega != null ? bodega.getId() : null,
                bodega != null ? bodega.getNombre() : null
        );
    }

    public void actualizarEntidad(Usuario usuario,
                                  UsuarioActualizarRequestDto dto) {
        usuario.setNombre(dto.nombre());
        usuario.setApellido(dto.apellido());
        usuario.setDireccion(dto.direccion());
        usuario.setCorreo(dto.correo());
    }
}

