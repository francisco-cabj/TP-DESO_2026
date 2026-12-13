
package com.example.demo.service;

import com.example.demo.dao.ConsultorDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dto.ConsultorAutenticadoDTO;
import com.example.demo.dto.ConsultorLoginDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Consultor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GestorAutenticacionConsultor {

    private final ConsultorDAO consultorDAO;

    public GestorAutenticacionConsultor(DAOFactory daoFactory) {
        this.consultorDAO = daoFactory.crearConsultorDAO();
    }

    public ConsultorAutenticadoDTO iniciarSesion(ConsultorLoginDTO request) {
        if (request == null) {
            throw new ReglaNegocioException("El usuario y la contraseña son obligatorios.");
        }

        String usuario = normalizar(request.getUsuario());
        String password = normalizarConservarMayusculas(request.getPassword());
        List<String> errores = new ArrayList<>();

        if (usuario == null) {
            errores.add("El usuario es obligatorio.");
        }
        if (password == null) {
            errores.add("La contraseña es obligatoria.");
        }
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }

        Consultor consultor = consultorDAO.buscarPorNombreUsuario(usuario)
                .orElseThrow(() -> new ReglaNegocioException("Usuario o contraseña incorrectos."));

        if (!consultor.getContrasenia().equals(password)) {
            throw new ReglaNegocioException("Usuario o contraseña incorrectos.");
        }

        return ConsultorAutenticadoDTO.builder()
                .id(consultor.getId())
                .usuario(consultor.getNombreUsuario())
                .tipoAcceso(consultor.getTipoAcceso())
                .build();
    }

    private String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim().toUpperCase();
    }

    private String normalizarConservarMayusculas(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}

