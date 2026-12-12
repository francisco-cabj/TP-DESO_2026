package com.example.demo.repository;

import com.example.demo.model.Puesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PuestoRepository extends JpaRepository<Puesto, String> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByNombreIgnoreCase(String nombre);

    @Query("""
        SELECT p FROM Puesto p
        WHERE p.activo = true
          AND LOWER(p.codigo) LIKE LOWER(CONCAT('%', :codigo, '%'))
          AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))
          AND LOWER(p.empresa.nombre) LIKE LOWER(CONCAT('%', :empresa, '%'))
        ORDER BY p.nombre ASC
    """)
    List<Puesto> buscarPorFiltros(
            @Param("codigo") String codigo,
            @Param("nombre") String nombre,
            @Param("empresa") String empresa
    );
}