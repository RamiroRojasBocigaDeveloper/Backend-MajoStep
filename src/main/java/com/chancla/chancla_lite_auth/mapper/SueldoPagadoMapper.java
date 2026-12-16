package com.chancla.chancla_lite_auth.mapper;

import com.chancla.chancla_lite_auth.dto.response.SueldoPagadoResponse;
import com.chancla.chancla_lite_auth.entity.SueldoPagadoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SueldoPagadoMapper {

    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "usuario.nombre", target = "nombreUsuario")
    @Mapping(source = "createdBy.nombre", target = "createdByNombre")
    @Mapping(target = "turnos", ignore = true)
    SueldoPagadoResponse toResponse(SueldoPagadoEntity entity);

    List<SueldoPagadoResponse> toResponseList(List<SueldoPagadoEntity> entities);
}
