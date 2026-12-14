package com.example.demo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
class CuestionarioControllerIntegrationTest {

    private static final String CLAVE_PRUEBA = "YZ55AA66";

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void candidatoPuedeValidarIniciarYCompletarCuestionario() throws Exception {
        MvcResult validacion = mockMvc.perform(post("/api/cuestionarios/validar-clave")
                        .header("Origin", "http://localhost:3000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveAcceso\":\"" + CLAVE_PRUEBA + "\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(jsonPath("$.totalBloques").value(2))
                .andExpect(jsonPath("$.preguntas.length()").value(5))
                .andReturn();

        JsonNode primerBloque = objectMapper.readTree(validacion.getResponse().getContentAsString());
        assertEquals(1, primerBloque.path("bloqueActual").asInt());

        MvcResult inicio = mockMvc.perform(post("/api/cuestionarios/iniciar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveAcceso\":\"" + CLAVE_PRUEBA + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preguntas.length()").value(5))
                .andReturn();

        JsonNode bloqueActual = objectMapper.readTree(inicio.getResponse().getContentAsString());
        for (int numeroBloque = 1; numeroBloque <= 2; numeroBloque++) {
            List<JsonNode> respuestas = new ArrayList<>();
            for (JsonNode pregunta : bloqueActual.path("preguntas")) {
                long preguntaId = pregunta.path("id").asLong();
                long opcionId = pregunta.path("opciones").get(0).path("id").asLong();
                respuestas.add(objectMapper.createObjectNode()
                        .put("preguntaId", preguntaId)
                        .put("opcionId", opcionId));
            }

            String request = objectMapper.createObjectNode()
                    .put("claveAcceso", CLAVE_PRUEBA)
                    .put("numeroBloque", numeroBloque)
                    .set("respuestas", objectMapper.valueToTree(respuestas))
                    .toString();
            MvcResult avance = mockMvc.perform(post("/api/cuestionarios/siguiente-bloque")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isOk())
                    .andReturn();
            bloqueActual = objectMapper.readTree(avance.getResponse().getContentAsString());
        }

        assertEquals(0, bloqueActual.path("preguntas").size());
    }
}
