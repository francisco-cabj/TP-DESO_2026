package com.example.demo.repository;

import com.example.demo.model.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    List<Pregunta> findByFactorIdAndActivoTrue(Long idFactor);

    long countByFactorIdAndActivoTrue(Long idFactor);

    boolean existsByFactorIdAndNombreIgnoreCaseAndActivoTrue(Long idFactor, String nombre);

    boolean existsByFactorIdAndEnunciadoIgnoreCaseAndActivoTrue(Long idFactor, String enunciado);

    /** Los ids usan 0 como "sin filtro" para evitar parámetros null sin tipo en PostgreSQL. */
    @Query("""
           SELECT p FROM Pregunta p
           JOIN FETCH p.factor f
           JOIN FETCH f.competencia c
           WHERE p.activo = true
             AND (:idCompetencia = 0 OR c.id = :idCompetencia)
             AND (:idFactor = 0 OR f.id = :idFactor)
             AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))
           ORDER BY p.nombre ASC
           """)
    List<Pregunta> buscarPregunta(@Param("idCompetencia") Long idCompetencia,
                                  @Param("idFactor") Long idFactor,
                                  @Param("nombre") String nombre);
}
