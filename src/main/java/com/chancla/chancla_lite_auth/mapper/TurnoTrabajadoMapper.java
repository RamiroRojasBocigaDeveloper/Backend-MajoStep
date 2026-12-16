package com.chancla.chancla_lite_auth.mapper;

import com.chancla.chancla_lite_auth.dto.response.TurnoTrabajadoResponse;
import com.chancla.chancla_lite_auth.entity.TurnoTrabajadoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TurnoTrabajadoMapper {

    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "usuario.nombre", target = "nombreUsuario")
    @Mapping(source = "sueldoPagado.id", target = "sueldoPagadoId")
    @Mapping(source = "createdBy.nombre", target = "createdByNombre")
    TurnoTrabajadoResponse toResponse(TurnoTrabajadoEntity entity);

    List<TurnoTrabajadoResponse> toResponseList(List<TurnoTrabajadoEntity> entities);
}
