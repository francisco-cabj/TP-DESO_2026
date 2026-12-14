package com.example.demo.dao;

import com.example.demo.model.Competencia;
import com.example.demo.model.Factor;
import com.example.demo.model.Pregunta;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de {@link Pregunta}. */
public interface PreguntaDAO {
    void crearPregunta(Pregunta p);
    void modificarPregunta(Pregunta p);
    /** Baja lógica. */
    void eliminarPregunta(Long id);
    Optional<Pregunta> obtenerPorId(Long id);
    List<Pregunta> obtenerPreguntasPorFactor(Long idFactor);
    List<Pregunta> obtenerPreguntasActivasPorFactor(Long idFactor);
    long contarPreguntasActivasPorFactor(Long idFactor);
    /** Preguntas activas filtradas por competencia, factor y nombre (todos opcionales), con factor y competencia cargados. */
    List<Pregunta> buscarPregunta(Competencia competencia, Factor factor, String nombrePregunta);
    boolean existePorNombreEnFactor(Long idFactor, String nombre);
    boolean existePorEnunciadoEnFactor(Long idFactor, String enunciado);

    /** CU 022. Indica si otra pregunta activa del mismo factor tiene ese nombre. */
    boolean existeOtraConNombreEnFactor(Long idFactor, String nombre, Long idPregunta);

    /** CU 022. Indica si otra pregunta activa del mismo factor tiene ese enunciado. */
    boolean existeOtraConEnunciadoEnFactor(Long idFactor, String enunciado, Long idPregunta);

    /** Busca preguntas activas por coincidencia parcial de los nombres (CU 020). */
    List<Pregunta> buscarPreguntaPorTexto(String competencia, String factor, String nombrePregunta);
}
