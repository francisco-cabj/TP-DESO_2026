package com.example.demo.repository;

import com.example.demo.model.Pregunta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    @Query("""
           SELECT p FROM Pregunta p
           JOIN p.factor f JOIN f.competencia c
           WHERE f.id = :idFactor AND p.activo = true AND f.activo = true AND c.activo = true
           ORDER BY p.nombre, p.id
           """)
    List<Pregunta> findByFactorIdAndActivoTrue(@Param("idFactor") Long idFactor);

    @Query("""
           SELECT COUNT(p) FROM Pregunta p
           JOIN p.factor f JOIN f.competencia c
           WHERE f.id = :idFactor AND p.activo = true AND f.activo = true AND c.activo = true
           """)
    long countByFactorIdAndActivoTrue(@Param("idFactor") Long idFactor);

    @EntityGraph(attributePaths = {"factor", "factor.competencia", "opciones"})
    @Query("""
           SELECT DISTINCT p FROM Pregunta p
           WHERE p.activo = true
             AND p.factor.activo = true
             AND p.factor.competencia.activo = true
             AND p.factor.competencia.id IN :competenciaIds
           ORDER BY p.factor.nroOrden, p.factor.id, p.id
           """)
    List<Pregunta> findCuestionarioQuestions(@Param("competenciaIds") List<Long> competenciaIds);

    @Query("""
           SELECT COUNT(p) > 0 FROM Pregunta p
           WHERE p.factor.id = :idFactor AND p.activo = true
             AND UPPER(TRIM(p.nombre)) = UPPER(TRIM(:nombre))
           """)
    boolean existsByFactorIdAndNombreIgnoreCaseAndActivoTrue(
            @Param("idFactor") Long idFactor, @Param("nombre") String nombre);

    @Query("""
           SELECT COUNT(p) > 0 FROM Pregunta p
           WHERE p.factor.id = :idFactor AND p.activo = true
             AND UPPER(TRIM(p.enunciado)) = UPPER(TRIM(:enunciado))
           """)
    boolean existsByFactorIdAndEnunciadoIgnoreCaseAndActivoTrue(
            @Param("idFactor") Long idFactor, @Param("enunciado") String enunciado);

    /** CU 022. Permite conservar el nombre de la pregunta que se está modificando. */
    @Query("""
           SELECT COUNT(p) > 0 FROM Pregunta p
           WHERE p.factor.id = :idFactor AND p.activo = true
             AND p.id <> :idPregunta
             AND UPPER(TRIM(p.nombre)) = UPPER(TRIM(:nombre))
           """)
    boolean existeOtraConNombreEnFactor(
            @Param("idFactor") Long idFactor,
            @Param("nombre") String nombre,
            @Param("idPregunta") Long idPregunta);

    /** CU 022. Valida el enunciado por separado para identificar el campo duplicado. */
    @Query("""
           SELECT COUNT(p) > 0 FROM Pregunta p
           WHERE p.factor.id = :idFactor AND p.activo = true
             AND p.id <> :idPregunta
             AND UPPER(TRIM(p.enunciado)) = UPPER(TRIM(:enunciado))
           """)
    boolean existeOtraConEnunciadoEnFactor(
            @Param("idFactor") Long idFactor,
            @Param("enunciado") String enunciado,
            @Param("idPregunta") Long idPregunta);

    /** Los ids usan 0 como "sin filtro" para evitar parámetros null sin tipo en PostgreSQL. */
    @Query("""
           SELECT p FROM Pregunta p
           JOIN FETCH p.factor f
           JOIN FETCH f.competencia c
           WHERE p.activo = true AND f.activo = true AND c.activo = true
             AND (:idCompetencia = 0 OR c.id = :idCompetencia)
             AND (:idFactor = 0 OR f.id = :idFactor)
             AND LOCATE(LOWER(:nombre), LOWER(p.nombre)) > 0
           ORDER BY p.nombre, p.id
           """)
    List<Pregunta> buscarPregunta(@Param("idCompetencia") Long idCompetencia,
                                  @Param("idFactor") Long idFactor,
                                  @Param("nombre") String nombre);

    /**
     * CU 020. Combina los filtros por nombre e ignora los que llegan nulos o vacíos.
     * LOCATE busca el texto literal, incluso si contiene % o _.
     */
    @Query("""
           SELECT p FROM Pregunta p
           JOIN FETCH p.factor f
           JOIN FETCH f.competencia c
           WHERE p.activo = true AND f.activo = true AND c.activo = true
             AND LOCATE(LOWER(TRIM(COALESCE(:competencia, ''))), LOWER(c.nombre)) > 0
             AND LOCATE(LOWER(TRIM(COALESCE(:factor, ''))), LOWER(f.nombre)) > 0
             AND LOCATE(LOWER(TRIM(COALESCE(:nombrePregunta, ''))), LOWER(p.nombre)) > 0
           ORDER BY c.nombre, f.nombre, p.nombre, p.id
           """)
    List<Pregunta> buscarPreguntaPorTexto(
            @Param("competencia") String competencia,
            @Param("factor") String factor,
            @Param("nombrePregunta") String nombrePregunta
    );
}
