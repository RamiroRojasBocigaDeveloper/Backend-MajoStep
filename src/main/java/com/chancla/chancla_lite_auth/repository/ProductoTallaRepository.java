package com.chancla.chancla_lite_auth.repository;

import com.chancla.chancla_lite_auth.entity.ProductoTallaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoTallaRepository extends JpaRepository<ProductoTallaEntity, Long> {

    List<ProductoTallaEntity> findByProductoId(Long productoId);

    List<ProductoTallaEntity> findByProductoIdAndActivoTrue(Long productoId);

    Optional<ProductoTallaEntity> findByProductoIdAndTallaIgnoreCase(Long productoId, String talla);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ProductoTallaEntity t WHERE t.id = :id")
    Optional<ProductoTallaEntity> findByIdForUpdate(@Param("id") Long id);
}
