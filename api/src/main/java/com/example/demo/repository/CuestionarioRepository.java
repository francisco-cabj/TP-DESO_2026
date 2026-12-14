package com.example.demo.repository;

import com.example.demo.model.Cuestionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CuestionarioRepository extends JpaRepository<Cuestionario, Long> {

    @Query("""
        SELECT c FROM Cuestionario c
        WHERE UPPER(c.evaluacion.puesto.codigo) = UPPER(:codigoPuesto)
          AND c.candidato.eliminado = false
        ORDER BY c.candidato.apellido ASC, c.candidato.nombre ASC
    """)
    List<Cuestionario> findByCodigoPuesto(@Param("codigoPuesto") String codigoPuesto);

    @Query("""
        SELECT c FROM Cuestionario c
        WHERE UPPER(c.evaluacion.puesto.codigo) = UPPER(:codigoPuesto)
          AND c.evaluacion.id = :idEvaluacion
          AND c.candidato.eliminado = false
        ORDER BY c.candidato.apellido ASC, c.candidato.nombre ASC
    """)
    List<Cuestionario> findByCodigoPuestoAndEvaluacion(
            @Param("codigoPuesto") String codigoPuesto,
            @Param("idEvaluacion") Long idEvaluacion
    );

    List<Cuestionario> findByCandidatoNroCandidatoIn(List<Long> nrosCandidatos);

    boolean existsByClaveIngresoAndEstadoIn(String claveIngreso, List<String> estados);

    @Query("""
        SELECT DISTINCT c FROM Cuestionario c
        JOIN FETCH c.evaluacion e
        JOIN FETCH e.puesto p
        LEFT JOIN FETCH p.competenciasRequeridas cr
        LEFT JOIN FETCH cr.competencia
        WHERE UPPER(c.claveIngreso) = UPPER(:clave)
    """)
    Optional<Cuestionario> findByClaveIngresoWithEvaluacion(@Param("clave") String clave);
}
