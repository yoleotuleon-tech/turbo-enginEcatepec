package com.ecatepec.cobros;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CobroController.class)
class CobroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registraUnCobroValido() throws Exception {
        mockMvc.perform(post("/api/cobros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "unidad": "A-101",
                                  "concepto": "Cuota",
                                  "monto": 150.50,
                                  "metodoPago": "efectivo"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unidad").value("A-101"))
                .andExpect(jsonPath("$.concepto").value("Cuota"))
                .andExpect(jsonPath("$.monto").value(150.50))
                .andExpect(jsonPath("$.metodoPago").value("EFECTIVO"));
    }

    @Test
    void rechazaMontoNoPositivo() throws Exception {
        mockMvc.perform(post("/api/cobros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "unidad": "A-101",
                                  "concepto": "Cuota",
                                  "monto": -1,
                                  "metodoPago": "EFECTIVO"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El monto debe ser mayor que cero"));
    }

    @Test
    void rechazaMetodoDePagoDesconocido() throws Exception {
        mockMvc.perform(post("/api/cobros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "unidad": "A-101",
                                  "concepto": "Cuota",
                                  "monto": 100,
                                  "metodoPago": "CHEQUE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El metodoPago no es valido"));
    }

    @Test
    void listaCobrosRegistrados() throws Exception {
        mockMvc.perform(get("/api/cobros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
