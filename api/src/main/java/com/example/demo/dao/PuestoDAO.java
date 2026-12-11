package com.example.demo.dao;

import com.example.demo.model.Empresa;
import com.example.demo.model.Puesto;

import java.util.List;
import java.util.Optional;

public interface PuestoDAO {
    List<Puesto> buscarPuestos(String codigo, String nombre, String empresa);
    Optional<Puesto> buscarPorCodigo(String codigo);
    boolean existePorCodigo(String codigo);
    boolean existePorNombre(String nombre);
    Puesto guardar(Puesto puesto);
    List<Empresa> listarEmpresas();
    Optional<Empresa> buscarEmpresaPorId(Long idEmpresa);
}