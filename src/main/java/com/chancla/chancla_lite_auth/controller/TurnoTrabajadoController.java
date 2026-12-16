package com.chancla.chancla_lite_auth.controller;

import com.chancla.chancla_lite_auth.dto.request.TurnoTrabajadoRequest;
import com.chancla.chancla_lite_auth.dto.response.TurnoTrabajadoResponse;
import com.chancla.chancla_lite_auth.enums.EstadoTurno;
import com.chancla.chancla_lite_auth.service.TurnoTrabajadoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turnos-trabajados")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class TurnoTrabajadoController {

    private final TurnoTrabajadoService turnoTrabajadoService;

    @Autowired
    public TurnoTrabajadoController(TurnoTrabajadoService turnoTrabajadoService) {
        this.turnoTrabajadoService = turnoTrabajadoService;
    }

    @GetMapping
    public ResponseEntity<List<TurnoTrabajadoResponse>> obtenerTodos() {
        return ResponseEntity.ok(turnoTrabajadoService.obtenerTodos());
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<TurnoTrabajadoResponse>> obtenerPendientes() {
        return ResponseEntity.ok(turnoTrabajadoService.obtenerPendientes());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<TurnoTrabajadoResponse>> obtenerPorUsuario(
            @PathVariable Long usuarioId,
            @RequestParam(required = false) EstadoTurno estado) {
        return ResponseEntity.ok(turnoTrabajadoService.obtenerPorUsuario(usuarioId, estado));
    }

    @PostMapping
    public ResponseEntity<?> registrar(@Valid @RequestBody TurnoTrabajadoRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(turnoTrabajadoService.registrar(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @Valid @RequestBody TurnoTrabajadoRequest request) {
        try {
            return ResponseEntity.ok(turnoTrabajadoService.actualizar(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            turnoTrabajadoService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
