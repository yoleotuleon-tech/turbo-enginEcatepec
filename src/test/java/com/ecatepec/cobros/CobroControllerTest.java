package com.ecatepec.cobros;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.mockito.ArgumentCaptor;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CobroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository users;

    @Autowired
    private PhoneVerificationCodeRepository verificationCodes;

    @Autowired
    private TaxiRideRepository rides;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SmsVerificationSender smsSender;

    @BeforeEach
    void limpiarDatos() {
        rides.deleteAll();
        verificationCodes.deleteAll();
        users.deleteAll();
        reset(smsSender);
        when(smsSender.isConfigured()).thenReturn(true);
    }

    @Test
    void rechazaAccesoSinToken() throws Exception {
        mockMvc.perform(get("/api/cobros"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Inicia sesión para continuar."));
    }

    @Test
    void muestraErroresDeValidacionEnEspanol() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phoneNumber": "+525500000006",
                                  "password": "corta"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "La longitud debe estar entre 12 y 72 caracteres."));
    }

    @Test
    void requiereServicioDeSmsParaRegistrarCuenta() throws Exception {
        when(smsSender.isConfigured()).thenReturn(false);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phoneNumber": "+525500000001",
                                  "password": "Contrasena-segura-123"
                                }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value(
                        "El servicio de SMS no está disponible en este momento"));
    }

    @Test
    void soloPermiteViajesPropiosYCalculaLaTarifaEnElServidor() throws Exception {
        String tokenA = registrarVerificarEIniciarSesion("+525500000001");
        String tokenB = registrarVerificarEIniciarSesion("+525500000002");

        mockMvc.perform(put("/api/tarifa")
                        .header("Authorization", bearer(tokenA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "baseFare": 20,
                                  "pricePerKm": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseFare").value(20))
                .andExpect(jsonPath("$.pricePerKm").value(10));

        mockMvc.perform(post("/api/cobros")
                        .header("Authorization", bearer(tokenA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "distanceKm": 4.5,
                                  "paymentMethod": "EFECTIVO"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fareAmount").value(65))
                .andExpect(jsonPath("$.distanceKm").value(4.5));

        mockMvc.perform(get("/api/cobros")
                        .header("Authorization", bearer(tokenB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/cobros")
                        .header("Authorization", bearer(tokenA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void noPermiteIniciarSesionAntesDeVerificarElTelefono() throws Exception {
        String phoneNumber = "+525500000003";
        String password = "Contrasena-segura-123";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phoneNumber": "+525500000003",
                                  "password": "Contrasena-segura-123"
                                }
                                """))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.LoginRequest(phoneNumber, password))))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazaDistanciaNoPositiva() throws Exception {
        String token = registrarVerificarEIniciarSesion("+525500000004");
        mockMvc.perform(post("/api/cobros")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "distanceKm": 0,
                                  "paymentMethod": "EFECTIVO"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bloqueaCodigoDespuesDeCincoIntentosIncorrectos() throws Exception {
        String phoneNumber = "+525500000005";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.RegisterRequest(
                                        phoneNumber, "Contrasena-segura-123"))))
                .andExpect(status().isAccepted());

        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        verify(smsSender).sendVerificationCode(eq(phoneNumber), codeCaptor.capture());
        String validCode = codeCaptor.getValue();
        assertTrue(validCode.matches("[0-9]{6}"));
        String wrongCode = validCode.equals("000000") ? "000001" : "000000";

        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(post("/api/auth/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    new AuthController.VerificationRequest(phoneNumber, wrongCode))))
                    .andExpect(status().isBadRequest());
        }

        mockMvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.VerificationRequest(phoneNumber, validCode))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void limitaElReenvioDelCodigoAUnMensajePorMinuto() throws Exception {
        String phoneNumber = "+525500000007";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.RegisterRequest(
                                        phoneNumber, "Contrasena-segura-123"))))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/api/auth/resend-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.ResendCodeRequest(phoneNumber))))
                .andExpect(status().isOk());

        verify(smsSender).sendVerificationCode(eq(phoneNumber), org.mockito.ArgumentMatchers.anyString());
    }

    private String registrarVerificarEIniciarSesion(String phoneNumber) throws Exception {
        String password = "Contrasena-segura-123";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.RegisterRequest(phoneNumber, password))))
                .andExpect(status().isAccepted());

        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        verify(smsSender).sendVerificationCode(eq(phoneNumber), codeCaptor.capture());
        mockMvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.VerificationRequest(
                                        phoneNumber, codeCaptor.getValue()))))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthController.LoginRequest(phoneNumber, password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("accessToken").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
