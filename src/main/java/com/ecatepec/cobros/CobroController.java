package com.ecatepec.cobros;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
@RequestMapping("/api/cobros")
public class CobroController {

    private final AtomicLong seq = new AtomicLong(1);
    private final List cobros = new CopyOnWriteArrayList();

    @GetMapping
    public List listar() {
        return new ArrayList(cobros);
    }

    @PostMapping
    public ResponseEntity registrar(@RequestBody Map body) {
        Map item = new LinkedHashMap();
        item.put("id", seq.getAndIncrement());
        item.put("unidad", body == null ? "" : body.getOrDefault("unidad", ""));
        item.put("concepto", body == null ? "" : body.getOrDefault("concepto", ""));
        item.put("monto", body == null ? 0 : body.getOrDefault("monto", 0));
        item.put("metodoPago", body == null ? "EFECTIVO" : body.getOrDefault("metodoPago", "EFECTIVO"));
        item.put("registradoEn", Instant.now().toString());
        cobros.add(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }
}