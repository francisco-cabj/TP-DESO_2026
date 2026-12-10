package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.FactorDAO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.Factor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GestorFactores {

    private final DAOFactory daoFactory;

    /**
     * CU 016 - Gestión de Factores: búsqueda parcial ("contiene") ordenada por nombre de factor.
     */
    @Transactional(readOnly = true)
    public List<Factor> buscarFactor(String nombreCompetencia, String nombreFactor) {
        String filtroComp = (nombreCompetencia == null || nombreCompetencia.isBlank()) ? null : nombreCompetencia.trim();
        String filtroFact = (nombreFactor == null || nombreFactor.isBlank()) ? null : nombreFactor.trim();
        return daoFactory.crearFactorDAO().buscarFactor(filtroComp, filtroFact);
    }

    /**
     * CU 017 - Dar de alta Factor.
     */
    @Transactional
    public Factor darDeAltaFactor(String codigo, String nombre, String descripcion,
                                  Competencia competencia, Integer nroOrden) {
        List<String> omisiones = new ArrayList<>();
        if (codigo == null || codigo.isBlank()) {
            omisiones.add("El campo Código es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            omisiones.add("El campo Nombre es obligatorio.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            omisiones.add("El campo Descripción es obligatorio.");
        }
        if (competencia == null || competencia.getId() == null) {
            omisiones.add("El campo Competencia es obligatorio.");
        }
        if (nroOrden == null || nroOrden <= 0) {
            omisiones.add("El campo Nro de orden es obligatorio.");
        }
        if (!omisiones.isEmpty()) {
            throw new ReglaNegocioException(omisiones);
        }

        String nombreMayus = nombre.trim().toUpperCase();
        String descripcionMayus = descripcion.trim().toUpperCase();

        FactorDAO factorDAO = daoFactory.crearFactorDAO();

        if (factorDAO.existePorNombre(nombreMayus)) {
            throw new ReglaNegocioException("El nombre de factor '" + nombreMayus + "' ya existe.");
        }

        if (factorDAO.existeNroOrdenEnCompetencia(competencia.getId(), nroOrden)) {
            throw new ReglaNegocioException(
                    "El nro de orden " + nroOrden + " ya existe para la competencia seleccionada."
            );
        }

        Factor nuevoFactor = Factor.builder()
                .nombre(nombreMayus)
                .descripcion(descripcionMayus)
                .nroOrden(nroOrden)
                .competencia(competencia)
                .activo(true)
                .build();

        factorDAO.crearFactor(nuevoFactor);
        return nuevoFactor;
    }

    @Transactional
    public void modificarFactor(Factor factor, String nombre, String descripcion,
                                Competencia competencia, Integer nroOrden) {
        if (factor == null || factor.getId() == null) {
            throw new ReglaNegocioException("Debe seleccionar un factor válido.");
        }
        factor.setNombre(nombre.trim().toUpperCase());
        factor.setDescripcion(descripcion.trim().toUpperCase());
        factor.setCompetencia(competencia);
        factor.setNroOrden(nroOrden);
        daoFactory.crearFactorDAO().modificarFactor(factor);
    }

    @Transactional
    public void darDeBajaFactor(Factor factor) {
        if (factor == null || factor.getId() == null) {
            throw new ReglaNegocioException("Debe seleccionar un factor válido.");
        }
        daoFactory.crearFactorDAO().eliminarFactor(factor.getId());
    }
}