package com.example.demo.dao;

import com.example.demo.model.Empresa;
import com.example.demo.model.Puesto;
import com.example.demo.repository.EmpresaRepository;
import com.example.demo.repository.PuestoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PuestoDAOImpl implements PuestoDAO {

    private final PuestoRepository puestoRepository;
    private final EmpresaRepository empresaRepository;

    @Override
    public List<Puesto> buscarPuestos(String codigo, String nombre, String empresa) {
        String filtroCodigo = (codigo == null) ? "" : codigo.trim();
        String filtroNombre = (nombre == null) ? "" : nombre.trim();
        String filtroEmpresa = (empresa == null) ? "" : empresa.trim();
        return puestoRepository.buscarPorFiltros(filtroCodigo, filtroNombre, filtroEmpresa);
    }

    @Override
    public Optional<Puesto> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return puestoRepository.findById(codigo.trim().toUpperCase());
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return codigo != null && puestoRepository.existsByCodigoIgnoreCase(codigo.trim());
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return nombre != null && puestoRepository.existsByNombreIgnoreCase(nombre.trim());
    }

    @Override
    public Puesto guardar(Puesto puesto) {
        return puestoRepository.save(puesto);
    }

    @Override
    public List<Empresa> listarEmpresas() {
        return empresaRepository.findAllByOrderByNombreAsc();
    }

    @Override
    public Optional<Empresa> buscarEmpresaPorId(Long idEmpresa) {
        if (idEmpresa == null) {
            return Optional.empty();
        }
        return empresaRepository.findById(idEmpresa);
    }
}