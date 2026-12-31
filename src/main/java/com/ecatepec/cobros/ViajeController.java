package com.ecatepec.cobros;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viajes")
public class ViajeController {

    private final AtomicLong seq = new AtomicLong(1);
    private final List<Viaje> viajes = new CopyOnWriteArrayList<>();

    @GetMapping
    public List<Viaje> listar() {
        return new ArrayList<>(viajes);
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody(required = false) ViajeRequest body) {
        if (body == null || body.inicio() == null || body.fin() == null
                || body.iniciadoEn() == null || body.terminadoEn() == null) {
            return error("Se requieren los puntos GPS y las horas de inicio y fin");
        }
        if (!puntoValido(body.inicio()) || !puntoValido(body.fin())) {
            return error("Las coordenadas o su precisión no son válidas");
        }
        if (!body.terminadoEn().isAfter(body.iniciadoEn())) {
            return error("La hora de fin debe ser posterior al inicio");
        }

        Viaje viaje = new Viaje(
                seq.getAndIncrement(),
                body.inicio(),
                body.fin(),
                body.iniciadoEn(),
                body.terminadoEn(),
                Duration.between(body.iniciadoEn(), body.terminadoEn()).getSeconds());
        viajes.add(viaje);
        return ResponseEntity.status(HttpStatus.CREATED).body(viaje);
    }

    private boolean puntoValido(PuntoGps punto) {
        return punto.latitud() != null
                && Double.isFinite(punto.latitud())
                && punto.latitud() >= -90
                && punto.latitud() <= 90
                && punto.longitud() != null
                && Double.isFinite(punto.longitud())
                && punto.longitud() >= -180
                && punto.longitud() <= 180
                && punto.precisionMetros() != null
                && Double.isFinite(punto.precisionMetros())
                && punto.precisionMetros() >= 0;
    }

    private ResponseEntity<ErrorResponse> error(String mensaje) {
        return ResponseEntity.badRequest().body(new ErrorResponse(mensaje));
    }

    public record PuntoGps(Double latitud, Double longitud, Double precisionMetros) {
    }

    public record ViajeRequest(
            PuntoGps inicio,
            PuntoGps fin,
            Instant iniciadoEn,
            Instant terminadoEn) {
    }

    public record Viaje(
            long id,
            PuntoGps inicio,
            PuntoGps fin,
            Instant iniciadoEn,
            Instant terminadoEn,
            long duracionSegundos) {
    }

    public record ErrorResponse(String error) {
    }
}
