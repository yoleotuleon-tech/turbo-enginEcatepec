package com.ecatepec.cobros;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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

    private static final Set<String> METODOS_PAGO =
            Set.of("EFECTIVO", "TRANSFERENCIA", "TARJETA");

    private final AtomicLong seq = new AtomicLong(1);
    private final List<Map<String, Object>> cobros = new CopyOnWriteArrayList<>();

    @GetMapping
    public List<Map<String, Object>> listar() {
        return new ArrayList<>(cobros);
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody(required = false) CobroRequest body) {
        if (body == null) {
            return error("Se requiere un cuerpo JSON");
        }

        String unidad = limpiar(body.unidad());
        String concepto = limpiar(body.concepto());
        String metodoPago = limpiar(body.metodoPago());

        if (unidad.isEmpty()) {
            return error("La unidad es obligatoria");
        }
        if (concepto.isEmpty()) {
            return error("El concepto es obligatorio");
        }
        if (body.monto() == null
                || body.monto().compareTo(BigDecimal.ZERO) <= 0
                || body.monto().scale() > 2) {
            return error("El monto debe ser mayor que cero");
        }
        if (metodoPago.isEmpty()) {
            metodoPago = "EFECTIVO";
        } else {
            metodoPago = metodoPago.toUpperCase(Locale.ROOT);
        }
        if (!METODOS_PAGO.contains(metodoPago)) {
            return error("El metodoPago no es valido");
        }

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", seq.getAndIncrement());
        item.put("unidad", unidad);
        item.put("concepto", concepto);
        item.put("monto", body.monto());
        item.put("metodoPago", metodoPago);
        item.put("registradoEn", Instant.now().toString());
        cobros.add(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    private ResponseEntity<Map<String, String>> error(String mensaje) {
        return ResponseEntity.badRequest().body(Map.of("error", mensaje));
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public record CobroRequest(
            String unidad,
            String concepto,
            BigDecimal monto,
            String metodoPago) {
    }
}