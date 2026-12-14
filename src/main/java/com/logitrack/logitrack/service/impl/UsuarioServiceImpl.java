package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.AprobacionUsuarioRequestDto;
import com.logitrack.logitrack.dto.request.RegistroRequestDto;
import com.logitrack.logitrack.dto.request.UsuarioActualizarRequestDto;
import com.logitrack.logitrack.dto.response.UsuarioResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.BodegaMapper;
import com.logitrack.logitrack.mapper.UsuarioMapper;
import com.logitrack.logitrack.model.Bodega;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.UsuarioBodega;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.model.enums.Rol;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.BodegaRepository;
import com.logitrack.logitrack.repository.UsuarioBodegaRepository;
import com.logitrack.logitrack.repository.UsuarioRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;
import com.logitrack.logitrack.service.UsuarioService;
import com.logitrack.logitrack.util.JsonUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioBodegaRepository usuarioBodegaRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioMapper usuarioMapper;
    private final BodegaMapper bodegaMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final JsonUtil jsonUtil;

    // Registra una nueva solicitud de usuario.
    @Override
    public UsuarioResponseDto registrar(RegistroRequestDto dto) {

        if (usuarioRepository.existsByCorreo(dto.correo())) {

            throw new BadRequestException(
                    "El correo ya se encuentra registrado");
        }

        if (dto.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "La contrasena supera la longitud permitida");
        }

        String contrasenaCifrada =
                passwordEncoder.encode(dto.contrasena());

        Usuario usuario = usuarioMapper.toEntity(
                dto, contrasenaCifrada);

        Usuario usuarioGuardado =
                usuarioRepository.saveAndFlush(usuario);

        return usuarioMapper.toResponse(usuarioGuardado, null);
    }

    // Consulta todos los usuarios registrados.
    @Override
    public List<UsuarioResponseDto> listar() {

        usuarioAutenticado.obtenerAdmin();

        return usuarioRepository.findAll().stream()
                .map(this::obtenerRespuesta)
                .toList();
    }

    // Consulta un usuario segun los permisos del solicitante.
    @Override
    public UsuarioResponseDto buscarPorId(Long id) {

        Usuario responsable = usuarioAutenticado.obtener();

        if (responsable.getRol() != Rol.ADMIN
                && !responsable.getId().equals(id)) {

            throw new AccessDeniedException(
                    "No tienes acceso a este usuario");
        }

        Usuario usuario = buscarUsuario(id);

        return obtenerRespuesta(usuario);
    }

    // Consulta las solicitudes pendientes de aprobacion.
    @Override
    public List<UsuarioResponseDto> listarPendientes() {

        usuarioAutenticado.obtenerAdmin();

        return usuarioRepository
                .findByEstado(EstadoUsuario.PENDIENTE)
                .stream()
                .map(this::obtenerRespuesta)
                .toList();
    }

    // Aprueba una solicitud y asigna una bodega al empleado.
    @Override
    public UsuarioResponseDto aprobar(
            Long id, AprobacionUsuarioRequestDto dto) {

        Usuario responsable = usuarioAutenticado.obtenerAdmin();

        Usuario usuario = buscarUsuario(id);

        if (usuario.getEstado() != EstadoUsuario.PENDIENTE
                || usuario.getRol() != Rol.EMPLEADO) {

            throw new BadRequestException(
                    "Solo se pueden aprobar empleados pendientes");
        }

        if (usuarioBodegaRepository.existsByUsuarioId(id)) {

            throw new BadRequestException(
                    "El usuario ya tiene una bodega asignada");
        }

        Bodega bodega = buscarBodegaConBloqueo(dto.bodegaId());

        String valoresAnteriores = jsonUtil.convertir(
                obtenerRespuesta(usuario)
        );

        usuario.setEstado(EstadoUsuario.ACTIVO);

        usuarioRepository.save(usuario);

        UsuarioBodega asignacion = new UsuarioBodega();

        asignacion.setUsuario(usuario);
        asignacion.setBodega(bodega);

        usuarioBodegaRepository.save(asignacion);

        UsuarioResponseDto respuesta =
                usuarioMapper.toResponse(usuario, bodega);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                responsable,
                "Usuario",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Rechaza y elimina una solicitud pendiente.
    @Override
    public void rechazar(Long id) {

        Usuario responsable = usuarioAutenticado.obtenerAdmin();

        Usuario usuario = buscarUsuario(id);

        if (usuario.getEstado() != EstadoUsuario.PENDIENTE
                || usuario.getRol() != Rol.EMPLEADO) {

            throw new BadRequestException(
                    "Solo se pueden rechazar empleados pendientes");
        }

        String valoresAnteriores = jsonUtil.convertir(
                obtenerRespuesta(usuario)
        );

        usuarioRepository.delete(usuario);

        auditoriaService.registrar(
                TipoOperacionAuditoria.DELETE,
                responsable,
                "Usuario",
                id,
                valoresAnteriores,
                null
        );
    }

    // Actualiza los datos personales de un usuario.
    @Override
    public UsuarioResponseDto actualizar(
            Long id, UsuarioActualizarRequestDto dto) {

        Usuario responsable = usuarioAutenticado.obtener();

        if (responsable.getRol() != Rol.ADMIN
                && !responsable.getId().equals(id)) {

            throw new AccessDeniedException(
                    "No tienes permisos para modificar este usuario");
        }

        Usuario usuario = buscarUsuario(id);

        if (usuarioRepository.existsByCorreoAndIdNot(
                dto.correo(), id)) {

            throw new BadRequestException(
                    "El correo ya se encuentra registrado");
        }

        String valoresAnteriores = jsonUtil.convertir(
                obtenerRespuesta(usuario)
        );

        usuarioMapper.actualizarEntidad(usuario, dto);

        Usuario usuarioActualizado =
                usuarioRepository.save(usuario);

        UsuarioResponseDto respuesta =
                obtenerRespuesta(usuarioActualizado);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                responsable,
                "Usuario",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Cambia la bodega asignada a un empleado activo.
    @Override
    public UsuarioResponseDto reasignarBodega(
            Long id, AprobacionUsuarioRequestDto dto) {

        Usuario responsable = usuarioAutenticado.obtenerAdmin();

        Usuario usuario = buscarUsuario(id);

        validarEmpleadoActivo(usuario);

        UsuarioBodega asignacion = usuarioBodegaRepository
                .findByUsuarioId(id)
                .orElseThrow(() -> new BadRequestException(
                        "El empleado no tiene una bodega asignada"));

        Long bodegaAnteriorId = asignacion.getBodega().getId();
        Long bodegaNuevaId = dto.bodegaId();

        if (bodegaAnteriorId.equals(bodegaNuevaId)) {

            throw new BadRequestException(
                    "El empleado ya pertenece a esta bodega");
        }

        // Bloquea las bodegas involucradas en la reasignacion.
        buscarBodegaConBloqueo(
                Math.min(bodegaAnteriorId, bodegaNuevaId));

        buscarBodegaConBloqueo(
                Math.max(bodegaAnteriorId, bodegaNuevaId));

        Bodega bodegaNueva = buscarBodegaConBloqueo(bodegaNuevaId);

        String valoresAnteriores = jsonUtil.convertir(
                obtenerRespuesta(usuario)
        );

        retirarComoEncargado(id, responsable);

        usuarioBodegaRepository.delete(asignacion);
        usuarioBodegaRepository.flush();

        UsuarioBodega nuevaAsignacion = new UsuarioBodega();

        nuevaAsignacion.setUsuario(usuario);
        nuevaAsignacion.setBodega(bodegaNueva);

        usuarioBodegaRepository.save(nuevaAsignacion);

        UsuarioResponseDto respuesta =
                usuarioMapper.toResponse(usuario, bodegaNueva);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                responsable,
                "Usuario",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Desactiva un empleado y retira su asignacion de bodega.
    @Override
    public void desactivar(Long id) {

        Usuario responsable = usuarioAutenticado.obtenerAdmin();

        Usuario usuario = buscarUsuario(id);

        validarEmpleadoActivo(usuario);

        UsuarioBodega asignacion = usuarioBodegaRepository
                .findByUsuarioId(id)
                .orElseThrow(() -> new BadRequestException(
                        "El empleado no tiene una bodega asignada"));

        buscarBodegaConBloqueo(asignacion.getBodega().getId());

        String valoresAnteriores = jsonUtil.convertir(
                obtenerRespuesta(usuario)
        );

        retirarComoEncargado(id, responsable);

        usuarioBodegaRepository.delete(asignacion);

        usuario.setEstado(EstadoUsuario.INACTIVO);

        usuarioRepository.save(usuario);

        UsuarioResponseDto respuesta =
                usuarioMapper.toResponse(usuario, null);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                responsable,
                "Usuario",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );
    }

    // Busca un usuario registrado.
    private Usuario buscarUsuario(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Usuario no encontrado"));
    }

    // Busca y bloquea una bodega durante la operacion.
    private Bodega buscarBodegaConBloqueo(Long id) {

        return bodegaRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bodega no encontrada"));
    }

    // Obtiene los datos del usuario y su bodega asignada.
    private UsuarioResponseDto obtenerRespuesta(Usuario usuario) {

        Bodega bodega = usuarioBodegaRepository
                .findByUsuarioId(usuario.getId())
                .map(UsuarioBodega::getBodega)
                .orElse(null);

        return usuarioMapper.toResponse(usuario, bodega);
    }

    // Verifica que el usuario sea un empleado activo.
    private void validarEmpleadoActivo(Usuario usuario) {

        if (usuario.getRol() != Rol.EMPLEADO
                || usuario.getEstado() != EstadoUsuario.ACTIVO) {

            throw new BadRequestException(
                    "El usuario debe ser un empleado activo");
        }
    }

    // Retira al empleado como encargado de bodega.
    private void retirarComoEncargado(
            Long usuarioId, Usuario responsable) {

        List<Bodega> bodegas =
                bodegaRepository.findByEncargadoId(usuarioId);

        for (Bodega bodega : bodegas) {

            String valoresAnteriores = jsonUtil.convertir(
                    bodegaMapper.toResponse(bodega)
            );

            bodega.setEncargado(null);

            Bodega bodegaActualizada =
                    bodegaRepository.save(bodega);

            auditoriaService.registrar(
                    TipoOperacionAuditoria.UPDATE,
                    responsable,
                    "Bodega",
                    bodega.getId(),
                    valoresAnteriores,
                    jsonUtil.convertir(
                            bodegaMapper.toResponse(bodegaActualizada))
            );
        }
    }
}