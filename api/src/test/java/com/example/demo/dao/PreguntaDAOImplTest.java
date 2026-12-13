package com.example.demo.dao;

import com.example.demo.model.Pregunta;
import com.example.demo.repository.PreguntaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreguntaDAOImplTest {

    @Mock
    private PreguntaRepository repository;

    @InjectMocks
    private PreguntaDAOImpl dao;

    @Test
    void sinIdentificadorNoConsultaNiModificaDatos() {
        assertTrue(dao.obtenerPorId(null).isEmpty());
        assertTrue(dao.obtenerPreguntasPorFactor(null).isEmpty());
        assertTrue(dao.obtenerPreguntasActivasPorFactor(null).isEmpty());
        assertEquals(0, dao.contarPreguntasActivasPorFactor(null));
        dao.eliminarPregunta(null);
        verifyNoInteractions(repository);
    }

    @Test
    void ambasConsultasPorFactorConservanLasMismasPreguntasActivas() {
        List<Pregunta> activas = List.of(Pregunta.builder().id(7L).build());
        when(repository.findByFactorIdAndActivoTrue(3L)).thenReturn(activas);

        assertSame(activas, dao.obtenerPreguntasPorFactor(3L));
        assertSame(activas, dao.obtenerPreguntasActivasPorFactor(3L));
    }

    @Test
    void laBajaLogicaConservaElRegistroYRepetirlaNoVuelveAGuardar() {
        Pregunta pregunta = Pregunta.builder().id(7L).build();
        when(repository.findById(7L)).thenReturn(Optional.of(pregunta));

        dao.eliminarPregunta(7L);
        dao.eliminarPregunta(7L);

        assertFalse(pregunta.getActivo());
        verify(repository, times(2)).findById(7L);
        verify(repository).save(pregunta);
        verifyNoMoreInteractions(repository);
    }
}
