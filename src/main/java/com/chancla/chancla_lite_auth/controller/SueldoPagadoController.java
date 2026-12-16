package com.chancla.chancla_lite_auth.controller;

import com.chancla.chancla_lite_auth.dto.request.EditarPagoNominaRequest;
import com.chancla.chancla_lite_auth.dto.request.LiquidacionNominaRequest;
import com.chancla.chancla_lite_auth.dto.response.SueldoPagadoResponse;
import com.chancla.chancla_lite_auth.service.SueldoPagadoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sueldos-pagados")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class SueldoPagadoController {

    private final SueldoPagadoService sueldoPagadoService;

    @Autowired
    public SueldoPagadoController(SueldoPagadoService sueldoPagadoService) {
        this.sueldoPagadoService = sueldoPagadoService;
    }

    @GetMapping
    public ResponseEntity<List<SueldoPagadoResponse>> obtenerTodos() {
        return ResponseEntity.ok(sueldoPagadoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SueldoPagadoResponse> obtenerPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(sueldoPagadoService.obtenerPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<SueldoPagadoResponse>> obtenerPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(sueldoPagadoService.obtenerPorUsuario(usuarioId));
    }

    @PostMapping("/liquidar")
    public ResponseEntity<?> liquidar(@Valid @RequestBody LiquidacionNominaRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(sueldoPagadoService.liquidar(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarPago(@PathVariable Long id,
                                            @Valid @RequestBody EditarPagoNominaRequest request) {
        try {
            return ResponseEntity.ok(sueldoPagadoService.actualizarPago(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarPago(@PathVariable Long id) {
        try {
            sueldoPagadoService.eliminarPago(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
