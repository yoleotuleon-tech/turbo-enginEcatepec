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

@WebMvcTest(ViajeController.class)
class ViajeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registraViajeConCoordenadasYCalculaDuracion() throws Exception {
        mockMvc.perform(post("/api/viajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inicio": {
                                    "latitud": 19.4326,
                                    "longitud": -99.1332,
                                    "precisionMetros": 8.5
                                  },
                                  "fin": {
                                    "latitud": 19.4270,
                                    "longitud": -99.1270,
                                    "precisionMetros": 12
                                  },
                                  "iniciadoEn": "2026-12-31T10:00:00Z",
                                  "terminadoEn": "2026-12-31T10:05:00Z"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inicio.latitud").value(19.4326))
                .andExpect(jsonPath("$.fin.longitud").value(-99.1270))
                .andExpect(jsonPath("$.duracionSegundos").value(300));
    }

    @Test
    void rechazaCoordenadasFueraDeRango() throws Exception {
        mockMvc.perform(post("/api/viajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inicio": {
                                    "latitud": 91,
                                    "longitud": -99,
                                    "precisionMetros": 8
                                  },
                                  "fin": {
                                    "latitud": 19,
                                    "longitud": -99,
                                    "precisionMetros": 8
                                  },
                                  "iniciadoEn": "2026-12-31T10:00:00Z",
                                  "terminadoEn": "2026-12-31T10:05:00Z"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Las coordenadas o su precisión no son válidas"));
    }

    @Test
    void rechazaFinAnteriorAlInicio() throws Exception {
        mockMvc.perform(post("/api/viajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inicio": {
                                    "latitud": 19,
                                    "longitud": -99,
                                    "precisionMetros": 8
                                  },
                                  "fin": {
                                    "latitud": 19,
                                    "longitud": -99,
                                    "precisionMetros": 8
                                  },
                                  "iniciadoEn": "2026-12-31T10:05:00Z",
                                  "terminadoEn": "2026-12-31T10:00:00Z"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La hora de fin debe ser posterior al inicio"));
    }

    @Test
    void listaViajes() throws Exception {
        mockMvc.perform(get("/api/viajes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
