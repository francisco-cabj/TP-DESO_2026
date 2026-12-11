package com.example.demo.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DAOFactory {

    private final FactorDAO factorDAO;
    private final CompetenciaDAO competenciaDAO;

    public FactorDAO crearFactorDAO() {
        return factorDAO;
    }
    public CompetenciaDAO crearCompetenciaDAO(){
        return competenciaDAO;
    }
}
