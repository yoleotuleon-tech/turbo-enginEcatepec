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

    private final AtomicLong secuencia = new AtomicLong(1);
    private final List> cobros = new CopyOnWriteArrayList<>();

    @GetMapping
    public List> listar() {
        return new ArrayList<>(cobros);
    }

    @PostMapping
    public ResponseEntity> registrar(@RequestBody Map<String, Object> payload) {
        Map<String, Object> registro = new LinkedHashMap<>();
        registro.put("id", secuencia.getAndIncrement());
        registro.put("unidad", payload.getOrDefault("unidad", ""));
        registro.put("concepto", payload.getOrDefault("concepto", ""));
        registro.put("monto", payload.getOrDefault("monto", 0));
        registro.put("metodoPago", payload.getOrDefault("metodoPago", "EFECTIVO"));
        registro.put("registradoEn", Instant.now().toString());

        cobros.add(registro);
        return ResponseEntity.status(HttpStatus.CREATED).body(registro);
    }
}
cat <<'EOF' > src/main/java/com/ecatepec/cobros/CobroController.java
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

    private final AtomicLong secuencia = new AtomicLong(1);
    private final List> cobros = new CopyOnWriteArrayList<>();

    @GetMapping
    public List> listar() {
        return new ArrayList<>(cobros);
    }

    @PostMapping
    public ResponseEntity> registrar(@RequestBody Map<String, Object> payload) {
        Map<String, Object> registro = new LinkedHashMap<>();
        registro.put("id", secuencia.getAndIncrement());
        registro.put("unidad", payload.getOrDefault("unidad", ""));
        registro.put("concepto", payload.getOrDefault("concepto", ""));
        registro.put("monto", payload.getOrDefault("monto", 0));
        registro.put("metodoPago", payload.getOrDefault("metodoPago", "EFECTIVO"));
        registro.put("registradoEn", Instant.now().toString());

        cobros.add(registro);
        return ResponseEntity.status(HttpStatus.CREATED).body(registro);
    }
}
EOF
