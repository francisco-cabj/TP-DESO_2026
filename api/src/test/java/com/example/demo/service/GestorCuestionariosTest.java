package com.example.demo.service;

import com.example.demo.dto.CuestionarioDTO.BloqueCuestionarioDTO;
import com.example.demo.dto.CuestionarioDTO.RespuestaPreguntaDTO;
import com.example.demo.exception.CuestionarioApiException;
import com.example.demo.model.*;
import com.example.demo.repository.CuestionarioRepository;
import com.example.demo.repository.FactorRepository;
import com.example.demo.repository.PreguntaRepository;
import com.example.demo.repository.RespuestaCuestionarioRepository;
import com.example.demo.repository.ResultadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorCuestionariosTest {

    @Mock private CuestionarioRepository cuestionarioRepository;
    @Mock private FactorRepository factorRepository;
    @Mock private PreguntaRepository preguntaRepository;
    @Mock private RespuestaCuestionarioRepository respuestaRepository;
    @Mock private ResultadoRepository resultadoRepository;

    private GestorCuestionarios gestor;
    private Cuestionario cuestionario;
    private RespuestaCuestionario respuestaAsignada;
    private OpcionRespuesta opcion;
    private Competencia competencia;

    @BeforeEach
    void setUp() {
        gestor = new GestorCuestionarios(
                cuestionarioRepository,
                factorRepository,
                preguntaRepository,
                respuestaRepository,
                resultadoRepository
        );

        competencia = Competencia.builder().id(10L).nombre("LEALTAD").activo(true).build();
        CompetenciaRequerida requerida = CompetenciaRequerida.builder()
                .competencia(competencia)
                .puntajeMinimo(7.0)
                .build();
        Puesto puesto = Puesto.builder()
                .codigo("DEV-01")
                .competenciasRequeridas(List.of(requerida))
                .build();
        Evaluacion evaluacion = Evaluacion.builder().id(20L).puesto(puesto).build();
        cuestionario = Cuestionario.builder()
                .id(30L)
                .claveIngreso("AB12CD34")
                .estado("ACTIVO")
                .cantAccesos(0)
                .cantPreguntasPorFactor(1)
                .cantPreguntasPorBloque(5)
                .bloqueActual(1)
                .evaluacion(evaluacion)
                .build();

        Factor factor = Factor.builder().id(40L).competencia(competencia).build();
        Pregunta pregunta = Pregunta.builder()
                .id(50L)
                .enunciado("¿Cumple el objetivo?")
                .factor(factor)
                .build();
        opcion = OpcionRespuesta.builder()
                .id(60L)
                .texto("Sí")
                .puntaje(10.0)
                .orden(1)
                .activo(true)
                .pregunta(pregunta)
                .build();
        pregunta.setOpciones(List.of(opcion));
        respuestaAsignada = RespuestaCuestionario.builder()
                .id(70L)
                .cuestionario(cuestionario)
                .pregunta(pregunta)
                .numero(1)
                .build();
    }

    @Test
    void validarClaveInvalidaRechazaAcceso() {
        CuestionarioApiException error = assertThrows(
                CuestionarioApiException.class,
                () -> gestor.validarClaveYObtenerBloque("!!!")
        );

        assertEquals("ACCESO_DENEGADO", error.getCode());
        verifyNoInteractions(cuestionarioRepository);
    }

    @Test
    void validarClaveDevuelvePreguntasYOpcionesAsignadas() {
        when(cuestionarioRepository.findByClaveIngresoWithEvaluacion("AB12CD34"))
                .thenReturn(Optional.of(cuestionario));
        when(respuestaRepository.findByCuestionarioId(30L)).thenReturn(List.of(respuestaAsignada));

        BloqueCuestionarioDTO bloque = gestor.validarClaveYObtenerBloque("AB12CD34");

        assertEquals(1, bloque.preguntas().size());
        assertEquals("¿Cumple el objetivo?", bloque.preguntas().get(0).enunciado());
        assertEquals(60L, bloque.preguntas().get(0).opciones().get(0).id());
        assertEquals(1, bloque.bloqueActual());
        assertFalse(bloque.retomado());
    }

    @Test
    void responderUltimoBloqueGuardaPuntajeYCompletaCuestionario() {
        cuestionario.setEstado("EN_CURSO");
        cuestionario.setFechaInicio(LocalDateTime.now().minusMinutes(1));
        when(cuestionarioRepository.findByClaveIngresoWithEvaluacion("AB12CD34"))
                .thenReturn(Optional.of(cuestionario));
        when(respuestaRepository.findByCuestionarioId(30L)).thenReturn(List.of(respuestaAsignada));
        when(resultadoRepository.save(any(Resultado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GestorCuestionarios.ResultadoAvance resultado = gestor.avanzarBloque(
                "AB12CD34",
                1,
                List.of(new RespuestaPreguntaDTO(50L, 60L))
        );

        assertNull(resultado.code());
        assertTrue(resultado.bloque().preguntas().isEmpty());
        assertEquals("COMPLETADO", cuestionario.getEstado());
        ArgumentCaptor<Resultado> captor = ArgumentCaptor.forClass(Resultado.class);
        verify(resultadoRepository).save(captor.capture());
        assertEquals(10.0, captor.getValue().getPuntajeTotal());
        assertTrue(captor.getValue().getCumplimiento());
        assertEquals(10L, captor.getValue().getDetallesCompetencia().get(0).getCompetencia().getId());
    }
}
