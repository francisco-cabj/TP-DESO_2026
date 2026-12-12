package com.example.demo.service;

import com.example.demo.dao.CompetenciaDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.PuestoDAO;
import com.example.demo.dto.AltaPuestoRequestDTO;
import com.example.demo.dto.CompetenciaRequeridaDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.CompetenciaRequerida;
import com.example.demo.model.Empresa;
import com.example.demo.model.Puesto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class GestorPuestos {

    private final DAOFactory daoFactory;

    /**
     * CU 008 - Buscar puestos por coincidencia parcial en código, nombre y empresa.
     */
    @Transactional(readOnly = true)
    public List<Puesto> buscarPuestos(String codigo, String nombre, String empresa) {
        PuestoDAO puestoDAO = daoFactory.crearPuestoDAO();
        return puestoDAO.buscarPuestos(codigo, nombre, empresa);
    }

    /**
     * CU 009 - Dar de alta un nuevo puesto con sus competencias requeridas.
     */
    @Transactional
    public Puesto darDeAltaPuesto(AltaPuestoRequestDTO request) {
        PuestoDAO puestoDAO = daoFactory.crearPuestoDAO();
        CompetenciaDAO competenciaDAO = daoFactory.crearCompetenciaDAO();
        List<String> errores = new ArrayList<>();

        if (request == null) {
            throw new ReglaNegocioException("Los datos del puesto son obligatorios.");
        }

        String codigoNorm = (request.getCodigo() != null) ? request.getCodigo().trim().toUpperCase() : "";
        String nombreNorm = (request.getNombre() != null) ? request.getNombre().trim().toUpperCase() : "";
        String descripcionNorm = (request.getDescripcion() != null) ? request.getDescripcion().trim().toUpperCase() : "";

        if (codigoNorm.isEmpty()) {
            errores.add("El código del puesto es obligatorio.");
        } else if (puestoDAO.existePorCodigo(codigoNorm)) {
            errores.add("Ya existe un puesto con el código " + codigoNorm + ".");
        }

        if (nombreNorm.isEmpty()) {
            errores.add("El nombre del puesto es obligatorio.");
        } else if (puestoDAO.existePorNombre(nombreNorm)) {
            errores.add("Ya existe un puesto con el nombre " + nombreNorm + ".");
        }

        if (descripcionNorm.isEmpty()) {
            errores.add("La descripción del puesto es obligatoria.");
        }

        Empresa empresa = null;
        if (request.getIdEmpresa() == null) {
            errores.add("Debe seleccionar una empresa.");
        } else {
            empresa = puestoDAO.buscarEmpresaPorId(request.getIdEmpresa()).orElse(null);
            if (empresa == null) {
                errores.add("La empresa seleccionada no existe.");
            }
        }

        List<CompetenciaRequeridaDTO> itemsDTO = request.getCompetenciasRequeridas();
        List<CompetenciaRequerida> itemsValidados = new ArrayList<>();

        if (itemsDTO == null || itemsDTO.isEmpty()) {
            errores.add("Debe asociar al menos una competencia requerida al puesto.");
        } else {
            Set<Long> competenciasVistas = new HashSet<>();
            for (CompetenciaRequeridaDTO item : itemsDTO) {
                if (item == null || item.getIdCompetencia() == null) {
                    errores.add("Todas las competencias asociadas deben ser válidas.");
                    continue;
                }

                Long idComp = item.getIdCompetencia();
                if (!competenciasVistas.add(idComp)) {
                    errores.add("No se puede repetir una misma competencia en el puesto.");
                    continue;
                }

                Competencia comp = competenciaDAO.buscarPorId(idComp).orElse(null);
                if (comp == null || Boolean.FALSE.equals(comp.getActivo())) {
                    errores.add("Una de las competencias seleccionadas no existe o está inactiva.");
                    continue;
                }

                Double puntaje = item.getPuntajeMinimo();
                if (puntaje == null || puntaje < 0.0 || puntaje > 10.0) {
                    errores.add("El puntaje mínimo para " + comp.getNombre() + " debe estar entre 0 y 10.");
                    continue;
                }

                itemsValidados.add(CompetenciaRequerida.builder()
                        .competencia(comp)
                        .puntajeMinimo(puntaje)
                        .build());
            }
        }

        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }

        Puesto nuevoPuesto = Puesto.builder()
                .codigo(codigoNorm)
                .nombre(nombreNorm)
                .descripcion(descripcionNorm)
                .activo(true)
                .empresa(empresa)
                .competenciasRequeridas(new ArrayList<>())
                .build();

        for (CompetenciaRequerida cr : itemsValidados) {
            cr.setPuesto(nuevoPuesto);
            nuevoPuesto.getCompetenciasRequeridas().add(cr);
        }

        return puestoDAO.guardar(nuevoPuesto);
    }

    @Transactional(readOnly = true)
    public List<Empresa> listarEmpresas() {
        return daoFactory.crearPuestoDAO().listarEmpresas();
    }

    @Transactional(readOnly = true)
    public List<Competencia> listarCompetenciasActivas() {
        return daoFactory.crearCompetenciaDAO().listarActivas();
    }
}