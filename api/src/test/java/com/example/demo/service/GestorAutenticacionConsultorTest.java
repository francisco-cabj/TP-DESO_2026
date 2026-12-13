package com.example.demo.service;

import com.example.demo.dao.ConsultorDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dto.ConsultorAutenticadoDTO;
import com.example.demo.dto.ConsultorLoginDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Consultor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorAutenticacionConsultorTest {

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private ConsultorDAO consultorDAO;

    private GestorAutenticacionConsultor gestor;

    @BeforeEach
    void setUp() {
        when(daoFactory.crearConsultorDAO()).thenReturn(consultorDAO);
        gestor = new GestorAutenticacionConsultor(daoFactory);
    }

    @Test
    void iniciarSesion_credencialesValidas_devuelveConsultor() {
        Consultor consultor = Consultor.builder()
                .id(1L)
                .nombreUsuario("FAGUIRRE")
                .contrasenia("utn2026")
                .tipoAcceso("CONSULTOR")
                .build();
        when(consultorDAO.buscarPorNombreUsuario("FAGUIRRE"))
                .thenReturn(Optional.of(consultor));

        ConsultorAutenticadoDTO resultado = gestor.iniciarSesion(
                ConsultorLoginDTO.builder().usuario(" faguirre ").password("utn2026").build());

        assertEquals(1L, resultado.getId());
        assertEquals("FAGUIRRE", resultado.getUsuario());
        assertEquals("CONSULTOR", resultado.getTipoAcceso());
        verify(consultorDAO).buscarPorNombreUsuario("FAGUIRRE");
    }

    @Test
    void iniciarSesion_camposVacios_acumulaErrores() {
        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> gestor.iniciarSesion(
                        ConsultorLoginDTO.builder().usuario(" ").password("").build()));

        assertEquals(2, ex.getErrores().size());
    }

    @Test
    void iniciarSesion_passwordIncorrecta_lanzaExcepcion() {
        Consultor consultor = Consultor.builder()
                .id(1L)
                .nombreUsuario("ADMIN")
                .contrasenia("admin123")
                .tipoAcceso("CONSULTOR")
                .build();
        when(consultorDAO.buscarPorNombreUsuario("ADMIN"))
                .thenReturn(Optional.of(consultor));

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> gestor.iniciarSesion(
                        ConsultorLoginDTO.builder().usuario("ADMIN").password("incorrecta").build()));

        assertEquals("Usuario o contraseña incorrectos.", ex.getMessage());
    }
}
