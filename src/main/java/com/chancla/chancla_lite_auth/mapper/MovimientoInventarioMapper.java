package com.chancla.chancla_lite_auth.mapper;

import com.chancla.chancla_lite_auth.dto.request.MovimientoInventarioRequest;
import com.chancla.chancla_lite_auth.dto.response.MovimientoInventarioResponse;
import com.chancla.chancla_lite_auth.entity.MovimientoInventarioEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MovimientoInventarioMapper {

    @Mapping(target = "producto", ignore = true)
    @Mapping(target = "talla", ignore = true)
    @Mapping(target = "tipo", ignore = true)
    @Mapping(target = "costoUnitario", ignore = true)
    @Mapping(target = "esCompra", ignore = true)
    MovimientoInventarioEntity toEntity(MovimientoInventarioRequest request);

    @Mapping(source = "producto.id", target = "productoId")
    @Mapping(source = "producto.nombre", target = "productoNombre")
    @Mapping(source = "talla.id", target = "tallaId")
    @Mapping(source = "talla.talla", target = "talla")
    MovimientoInventarioResponse toResponse(MovimientoInventarioEntity entity);

    List<MovimientoInventarioResponse> toResponseList(List<MovimientoInventarioEntity> entities);
}
