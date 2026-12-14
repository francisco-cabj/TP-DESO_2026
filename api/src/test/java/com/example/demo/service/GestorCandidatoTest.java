package com.example.demo.service;

import com.example.demo.dao.CandidatoDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dto.ResultadoImportacionCsvDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Candidato;
import com.example.demo.strategy.ImportacionCsvStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorCandidatoTest {

    private static final String CABECERA =
            "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado\n";

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private CandidatoDAO candidatoDAO;

    private GestorCandidatos gestorCandidatos;

    @BeforeEach
    void setUp() {
        when(daoFactory.crearCandidatoDAO()).thenReturn(candidatoDAO);
        gestorCandidatos = new GestorCandidatos(daoFactory, new ImportacionCsvStrategy());
    }

    @Test
    void importarCsv_filasValidas_guardaCandidatos() {
        when(candidatoDAO.buscarExistentesPorNumeros(List.of(1001L))).thenReturn(List.of());
        when(candidatoDAO.guardarTodos(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        MockMultipartFile archivo = csv("\uFEFF" + CABECERA
                + "1001;\"Pérez; López\";Juan;30123456;DNI;1994-05-18;H;Argentina;juan@example.com;Universitario;False\n");

        ResultadoImportacionCsvDTO resultado = gestorCandidatos.importarCsv(archivo);

        assertEquals(1, resultado.getTotalFilasProcesadas());
        assertEquals(1, resultado.getImportadosExitosos());
        assertEquals(0, resultado.getFilasConError());
        verify(candidatoDAO).guardarTodos(argThat(candidatos ->
                candidatos.size() == 1
                        && candidatos.get(0).getNroCandidato().equals(1001L)
                        && candidatos.get(0).getApellido().equals("Pérez; López")
                        && candidatos.get(0).getFechaNacimiento().toString().equals("1994-05-18")
                        && !candidatos.get(0).getEliminado()
        ));
    }

    @Test
    void importarCsv_filasDuplicadasInvalidasYExistentes_importaSoloLaValida() {
        when(candidatoDAO.buscarExistentesPorNumeros(List.of(1001L, 1003L)))
                .thenReturn(List.of(Candidato.builder().nroCandidato(1003L).build()));
        when(candidatoDAO.guardarTodos(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        MockMultipartFile archivo = csv(CABECERA
                + "1001;Pérez;Juan;30123456;DNI;1994-05-18;H;Argentina;;;False\n"
                + "1001;Gómez;Ana;30123457;DNI;1995-05-18;M;Argentina;;;False\n"
                + "1002;López;Luis;30123458;DNI;fecha-inválida;H;Argentina;;;False\n"
                + "1003;Díaz;Eva;30123459;DNI;1996-05-18;M;Argentina;;;False\n");

        ResultadoImportacionCsvDTO resultado = gestorCandidatos.importarCsv(archivo);

        assertEquals(4, resultado.getTotalFilasProcesadas());
        assertEquals(1, resultado.getImportadosExitosos());
        assertEquals(3, resultado.getFilasConError());
        assertEquals(List.of(3, 4, 5), resultado.getErrores().stream()
                .map(ResultadoImportacionCsvDTO.ErrorFilaDTO::getFila)
                .toList());
        verify(candidatoDAO).guardarTodos(argThat(candidatos ->
                candidatos.size() == 1 && candidatos.get(0).getNroCandidato().equals(1001L)
        ));
    }

    @Test
    void importarCsv_archivoVacio_lanzaErrorYNoGuarda() {
        MockMultipartFile archivo = csv("");

        assertThrows(ReglaNegocioException.class, () -> gestorCandidatos.importarCsv(archivo));

        verify(candidatoDAO, never()).guardarTodos(anyList());
        verify(candidatoDAO, never()).buscarExistentesPorNumeros(anyList());
    }

    private MockMultipartFile csv(String contenido) {
        return new MockMultipartFile(
                "archivo",
                "candidatos.csv",
                "text/csv",
                contenido.getBytes(StandardCharsets.UTF_8)
        );
    }
}
