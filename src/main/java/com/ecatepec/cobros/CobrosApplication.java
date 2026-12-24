package com.ecatepec.cobros;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@SpringBootApplication
@RestController
public class CobrosApplication {

    public static void main(String[] args) {
        SpringApplication.run(CobrosApplication.class, args);
    }

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
            "sistema", "Turbo Engine Cobros Ecatepec",
            "estado", "Activo en Azure Container Apps",
            "version", "1.0.0"
        );
    }
}
