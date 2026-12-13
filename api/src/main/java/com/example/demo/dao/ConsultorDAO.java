package com.example.demo.dao;

import com.example.demo.model.Consultor;
import java.util.Optional;

public interface ConsultorDAO {
    Optional<Consultor> buscarPorId(Long idConsultor);
    Optional<Consultor> buscarPorNombreUsuario(String nombreUsuario);
    Optional<Consultor> obtenerConsultorPorDefecto();
}
