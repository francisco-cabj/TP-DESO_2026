package com.example.demo.service;

import com.example.demo.dao.CompetenciaDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dto.AltaCompetenciaRequestDTO;
import com.example.demo.dto.CompetenciaDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GestorCompetencias {

    private final CompetenciaDAO competenciaDAO;

    public GestorCompetencias(DAOFactory daoFactory) {
        this.competenciaDAO = daoFactory.crearCompetenciaDAO();
    }

    /*
       CU 012 
       Si el filtro nombre llega vacío o nulo devuelve todas las competencias activas;
       caso contrario filtra y devuelve los resultados que lo contengan.
     */
    public List<CompetenciaDTO> buscarCompetencias(String nombre) {
        List<Competencia> resultados = (nombre == null || nombre.isBlank())
                ? competenciaDAO.buscarTodasActivas()
                : competenciaDAO.buscarPorNombreContiene(nombre.trim());

        return resultados.stream()
                .map(this::toDTO)
                .toList();
    }

    /*
       CU 013 - Dar de alta Competencia.
       Convierte datos literales a mayúsculas y valida campos
       verifica unicidad de código y nombre.
     */
    @Transactional
    public CompetenciaDTO darDeAltaCompetencia(AltaCompetenciaRequestDTO request) {
        if (request == null) {
            throw new ReglaNegocioException("Los datos de la competencia son obligatorios.");
        }

        String codigo = normalizar(request.getCodigo());
        String nombre = normalizar(request.getNombre());
        String descripcion = normalizar(request.getDescripcion());
        String tipo = normalizar(request.getTipo());
        String tecnologia = normalizar(request.getTecnologia());
        String comportamiento = normalizar(request.getComportamiento());

        List<String> errores = new ArrayList<>();

       // validamos que todos los campos obligatorios estén completados
        if (codigo == null) {
            errores.add("El código de la competencia es obligatorio.");
        } else if (codigo.length() > 20) {
            errores.add("El código no puede superar los 20 caracteres.");
        }

        if (nombre == null) {
            errores.add("El nombre de la competencia es obligatorio.");
        } else if (nombre.length() > 255) {
            errores.add("El nombre no puede superar los 255 caracteres.");
        }

        if (descripcion == null) {
            errores.add("La descripción de la competencia es obligatoria.");
        } else if (descripcion.length() > 500) {
            errores.add("La descripción no puede superar los 500 caracteres.");
        }

        if (tipo == null) {
            errores.add("El tipo de competencia es obligatorio.");
        } else if (!tipo.equals("TECNICA") && !tipo.equals("ACTITUDINAL")) {
            errores.add("El tipo de competencia debe ser TECNICA o ACTITUDINAL.");
        }
  
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores); //devolvemos la lista de todos los campos que faltaron completar
        }
  
        //validamos que no haya duplicados en la bd
        if (competenciaDAO.existePorCodigo(codigo)) {
            errores.add("El código '" + codigo + "' ya existe en el sistema.");
        }
        if (competenciaDAO.existePorNombre(nombre)) {
            errores.add("El nombre '" + nombre + "' ya existe en el sistema.");
        }

        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }

        Competencia nueva = Competencia.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion(descripcion)
                .tipo(tipo)
                .tecnologia("TECNICA".equals(tipo) ? tecnologia : null)
                .comportamiento("ACTITUDINAL".equals(tipo) ? comportamiento : null)
                .activo(true)
                .build();

        Competencia guardada = competenciaDAO.guardar(nueva);
        return toDTO(guardada);
    }

    private String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim().toUpperCase();
    }

    private CompetenciaDTO toDTO(Competencia c) {
        return CompetenciaDTO.builder()
                .id(c.getId())
                .codigo(c.getCodigo())
                .nombre(c.getNombre())
                .descripcion(c.getDescripcion())
                .tipo(c.getTipo())
                .tecnologia(c.getTecnologia())
                .comportamiento(c.getComportamiento())
                .build();
    }
}
