package com.example.demo.service;

import com.example.demo.dao.CandidatoDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dto.CandidatoImportadoCSVDTO;
import com.example.demo.dto.ResultadoImportacionCsvDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Candidato;
import com.example.demo.strategy.EstrategiaImportacion;
import com.example.demo.strategy.ImportacionCsvStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class GestorCandidatos {

    private final CandidatoDAO candidatoDAO;
    private final EstrategiaImportacion estrategiaImportacion;

    public GestorCandidatos(DAOFactory daoFactory, ImportacionCsvStrategy estrategiaImportacion) {
        this.candidatoDAO = daoFactory.crearCandidatoDAO();
        this.estrategiaImportacion = estrategiaImportacion;
    }

    @Transactional
    public ResultadoImportacionCsvDTO importarCsv(MultipartFile archivo) {
        long inicio = System.nanoTime();
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Seleccione un archivo CSV no vacío.");
        }

        String nombreArchivo = archivo.getOriginalFilename();
        if (nombreArchivo != null && !nombreArchivo.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new ReglaNegocioException("El archivo seleccionado debe tener extensión .csv.");
        }

        EstrategiaImportacion.ResultadoParseo parseo;
        try {
            parseo = estrategiaImportacion.importar(archivo.getInputStream());
        } catch (IOException ex) {
            throw new ReglaNegocioException("No se pudo leer el archivo CSV: " + ex.getMessage());
        }

        List<EstrategiaImportacion.ErrorFila> errores = new ArrayList<>(parseo.errores());
        List<EstrategiaImportacion.FilaValida> filasParaGuardar = quitarDuplicados(parseo.filasValidas(), errores);

        if (!filasParaGuardar.isEmpty()) {
            Set<Long> numerosExistentes = new HashSet<>();
            candidatoDAO.buscarExistentesPorNumeros(
                            filasParaGuardar.stream()
                                    .map(fila -> fila.candidato().getNroCandidato())
                                    .toList()
                    )
                    .forEach(candidato -> numerosExistentes.add(candidato.getNroCandidato()));

            filasParaGuardar.removeIf(fila -> {
                if (!numerosExistentes.contains(fila.candidato().getNroCandidato())) return false;
                errores.add(new EstrategiaImportacion.ErrorFila(
                        fila.fila(),
                        "Ya existe un candidato con ese número."
                ));
                return true;
            });
        }

        List<Candidato> candidatos = filasParaGuardar.stream()
                .map(fila -> convertirCandidato(fila.candidato()))
                .toList();
        if (!candidatos.isEmpty()) {
            candidatoDAO.guardarTodos(candidatos);
        }

        List<ResultadoImportacionCsvDTO.ErrorFilaDTO> erroresDto = errores.stream()
                .sorted((a, b) -> Integer.compare(a.fila(), b.fila()))
                .map(error -> ResultadoImportacionCsvDTO.ErrorFilaDTO.builder()
                        .fila(error.fila())
                        .detalle(error.detalle())
                        .build())
                .toList();

        return ResultadoImportacionCsvDTO.builder()
                .totalFilasProcesadas(parseo.totalFilasProcesadas())
                .importadosExitosos(candidatos.size())
                .filasConError(erroresDto.size())
                .duracionMs((System.nanoTime() - inicio) / 1_000_000)
                .errores(erroresDto)
                .build();
    }

    private List<EstrategiaImportacion.FilaValida> quitarDuplicados(
            List<EstrategiaImportacion.FilaValida> filas,
            List<EstrategiaImportacion.ErrorFila> errores
    ) {
        Set<Long> vistos = new HashSet<>();
        List<EstrategiaImportacion.FilaValida> unicos = new ArrayList<>();
        for (EstrategiaImportacion.FilaValida fila : filas) {
            Long numero = fila.candidato().getNroCandidato();
            if (vistos.add(numero)) {
                unicos.add(fila);
            } else {
                errores.add(new EstrategiaImportacion.ErrorFila(
                        fila.fila(),
                        "El número de candidato está duplicado en el archivo."
                ));
            }
        }
        return unicos;
    }

    private Candidato convertirCandidato(CandidatoImportadoCSVDTO dto) {
        return Candidato.builder()
                .nroCandidato(dto.getNroCandidato())
                .apellido(dto.getApellido())
                .nombre(dto.getNombre())
                .nroDocumento(dto.getNroDocumento())
                .tipoDocumento(dto.getTipoDocumento())
                .fechaNacimiento(LocalDate.parse(dto.getFechaNacimiento()))
                .genero(dto.getGenero())
                .nacionalidad(dto.getNacionalidad())
                .email(dto.getEmail())
                .escolaridad(dto.getEscolaridad())
                .eliminado(Boolean.TRUE.equals(dto.getEliminado()))
                .build();
    }
}
