package com.example.demo.service;

import com.example.demo.dao.AuditoriaDAO;
import com.example.demo.dao.ConsultorDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Consultor;
import com.example.demo.model.RegistroAuditoria;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** CU 023. Generación de registros de auditoría para el consultor responsable. */
@ExtendWith(MockitoExtension.class)
class ServicioAuditoriaTest {

    private static final String DETALLE = "Baja de la pregunta 'Asignación de tareas' (ID 4)";

    @Mock private DAOFactory daoFactory;
    @Mock private ConsultorDAO consultorDAO;
    @Mock private AuditoriaDAO auditoriaDAO;
    @InjectMocks private ServicioAuditoria servicio;

    private final Consultor consultor = Consultor.builder().id(7L).nombreUsuario("mgarcia").build();

    @Test
    void registrarAuditoria_generaUnRegistroConFechaHoraConsultorYDatosSinEspaciosExternos() {
        prepararRegistro();
        LocalDateTime antes = LocalDateTime.now();

        servicio.registrarAuditoria("  " + DETALLE + "  ", " Pregunta ", " mgarcia ");

        LocalDateTime despues = LocalDateTime.now();
        verify(consultorDAO).buscarPorNombreUsuario("mgarcia");
        ArgumentCaptor<RegistroAuditoria> captor = ArgumentCaptor.forClass(RegistroAuditoria.class);
        verify(auditoriaDAO).registrarAuditoria(captor.capture());
        verifyNoMoreInteractions(consultorDAO, auditoriaDAO);

        RegistroAuditoria registro = captor.getValue();
        assertEquals(DETALLE, registro.getDetalleOperacion());
        assertEquals("Pregunta", registro.getEntidadAfectada());
        assertSame(consultor, registro.getConsultor());
        assertNotNull(registro.getFechaHora());
        assertFalse(registro.getFechaHora().isBefore(antes));
        assertFalse(registro.getFechaHora().isAfter(despues));
    }

    @Test
    void registrarAuditoria_conservaElResponsableYElDetalleDeCadaOperacion() {
        prepararRegistro();
        Consultor otro = Consultor.builder().id(8L).nombreUsuario("alopez").build();
        when(consultorDAO.buscarPorNombreUsuario("alopez")).thenReturn(Optional.of(otro));
        String otroDetalle = "Baja de la pregunta 'Seguimiento' (ID 9)";

        servicio.registrarAuditoria(DETALLE, "Pregunta", "mgarcia");
        servicio.registrarAuditoria(otroDetalle, "Pregunta", "alopez");

        ArgumentCaptor<RegistroAuditoria> captor = ArgumentCaptor.forClass(RegistroAuditoria.class);
        verify(auditoriaDAO, times(2)).registrarAuditoria(captor.capture());
        List<RegistroAuditoria> registros = captor.getAllValues();
        assertNotSame(registros.get(0), registros.get(1));
        assertSame(consultor, registros.get(0).getConsultor());
        assertEquals(DETALLE, registros.get(0).getDetalleOperacion());
        assertSame(otro, registros.get(1).getConsultor());
        assertEquals(otroDetalle, registros.get(1).getDetalleOperacion());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrarAuditoria_rechazaLaFaltaDeUsuario(String usuario) {
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarAuditoria(DETALLE, "Pregunta", usuario));

        assertEquals("Debe indicar el usuario responsable de la operación.", error.getMessage());
        verifyNoInteractions(daoFactory, consultorDAO, auditoriaDAO);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrarAuditoria_rechazaLaFaltaDeDetalle(String detalle) {
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarAuditoria(detalle, "Pregunta", "mgarcia"));

        assertEquals("El detalle de la operación es obligatorio.", error.getMessage());
        verifyNoInteractions(daoFactory, consultorDAO, auditoriaDAO);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrarAuditoria_rechazaLaFaltaDeEntidadAfectada(String entidad) {
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarAuditoria(DETALLE, entidad, "mgarcia"));

        assertEquals("La entidad afectada es obligatoria.", error.getMessage());
        verifyNoInteractions(daoFactory, consultorDAO, auditoriaDAO);
    }

    @Test
    void registrarAuditoria_noGuardaElRegistroSiElConsultorNoExiste() {
        when(daoFactory.crearConsultorDAO()).thenReturn(consultorDAO);
        when(consultorDAO.buscarPorNombreUsuario("ausente")).thenReturn(Optional.empty());

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarAuditoria(DETALLE, "Pregunta", "ausente"));

        assertEquals("No se encontró al consultor responsable de la operación.", error.getMessage());
        verify(consultorDAO).buscarPorNombreUsuario("ausente");
        verify(daoFactory, never()).crearAuditoriaDAO();
        verifyNoInteractions(auditoriaDAO);
    }

    @Test
    void registrarAuditoria_propagaElErrorDePersistencia() {
        prepararRegistro();
        IllegalStateException fallo = new IllegalStateException("No se pudo guardar la auditoría.");
        doThrow(fallo).when(auditoriaDAO).registrarAuditoria(any(RegistroAuditoria.class));

        assertSame(fallo, assertThrows(IllegalStateException.class,
                () -> servicio.registrarAuditoria(DETALLE, "Pregunta", "mgarcia")));
    }

    private void prepararRegistro() {
        when(daoFactory.crearConsultorDAO()).thenReturn(consultorDAO);
        when(consultorDAO.buscarPorNombreUsuario("mgarcia")).thenReturn(Optional.of(consultor));
        when(daoFactory.crearAuditoriaDAO()).thenReturn(auditoriaDAO);
    }
}
