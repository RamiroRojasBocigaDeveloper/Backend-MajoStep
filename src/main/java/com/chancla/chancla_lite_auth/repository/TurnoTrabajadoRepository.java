package com.chancla.chancla_lite_auth.repository;

import com.chancla.chancla_lite_auth.entity.TurnoTrabajadoEntity;
import com.chancla.chancla_lite_auth.enums.EstadoTurno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TurnoTrabajadoRepository extends JpaRepository<TurnoTrabajadoEntity, Long> {

    List<TurnoTrabajadoEntity> findAllByOrderByFechaDescCreatedAtDesc();

    List<TurnoTrabajadoEntity> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    List<TurnoTrabajadoEntity> findByEstadoOrderByFechaDesc(EstadoTurno estado);

    List<TurnoTrabajadoEntity> findByEstadoAndUsuarioIdOrderByFechaDesc(EstadoTurno estado, Long usuarioId);

    List<TurnoTrabajadoEntity> findBySueldoPagadoId(Long sueldoPagadoId);

    Optional<TurnoTrabajadoEntity> findByUsuarioIdAndFecha(Long usuarioId, LocalDate fecha);
}
