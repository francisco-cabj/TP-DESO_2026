package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.OpcionRespuestaDAO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.model.ItemConjunto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Gestión de opciones de respuesta (conjuntos con nombre): CU 029 (alta) y CU 024 (búsqueda).
 */
@Service
@RequiredArgsConstructor
public class GestorOpcionesRespuesta {

    private static final int MIN_OPCIONES = 2;
    private static final int MAX_NOMBRE = 150;
    private static final int MAX_DESCRIPCION = 500;

    private final DAOFactory daoFactory;

    /**
     * CU 024 - Búsqueda de opciones de respuesta: filtro "contiene" por nombre sobre los conjuntos activos.
     * Sin filtro devuelve todos.
     */
    @Transactional(readOnly = true)
    public List<ConjuntoOpciones> buscarOpciones(String nombre) {
        String filtro = (nombre == null || nombre.isBlank()) ? null : nombre.trim();
        return daoFactory.crearOpcionRespuestaDAO().buscarOpciones(filtro);
    }

    /**
     * CU 029 - Dar de alta opción de respuesta. Cada etapa de validación (flujos 2.A a 2.D)
     * corta con {@link ReglaNegocioException} antes de pasar a la siguiente.
     */
    @Transactional
    public ConjuntoOpciones darDeAltaOpcion(String nombre, String descripcion, List<ItemConjunto> opciones) {
        List<ItemConjunto> items = opciones == null ? List.of() : opciones;
        OpcionRespuestaDAO dao = daoFactory.crearOpcionRespuestaDAO();

        validarOmisiones(nombre, descripcion, items);
        validarLongitudes(nombre, descripcion, items);

        String nombreMayus = normalizar(nombre);
        if (dao.existePorNombre(nombreMayus)) {
            throw new ReglaNegocioException("El nombre de opción de respuesta '" + nombreMayus + "' ya existe.");
        }

        validarOrdenConsecutivo(items);
        validarDescripcionesNoRepetidas(items);

        ConjuntoOpciones conjunto = ConjuntoOpciones.builder()
                .nombre(nombreMayus)
                .descripcion(normalizar(descripcion))
                .activo(true)
                .build();
        items.stream()
                .sorted(Comparator.comparing(ItemConjunto::getOrden))
                .map(i -> ItemConjunto.builder()
                        .orden(i.getOrden())
                        .descripcion(normalizar(i.getDescripcion()))
                        .build())
                .forEach(conjunto::agregarItem);

        dao.crearOpcionRespuesta(conjunto);
        return conjunto;
    }

    /** Flujo 2.A: junta todas las omisiones. */
    private void validarOmisiones(String nombre, String descripcion, List<ItemConjunto> items) {
        List<String> omisiones = new ArrayList<>();
        if (esVacio(nombre)) {
            omisiones.add("El campo Nombre es obligatorio.");
        }
        if (esVacio(descripcion)) {
            omisiones.add("El campo Descripción es obligatorio.");
        }
        if (items.size() < MIN_OPCIONES) {
            omisiones.add("Debe cargar al menos " + MIN_OPCIONES + " opciones de respuesta.");
        }
        IntStream.range(0, items.size()).forEach(i -> {
            ItemConjunto item = items.get(i);
            int pos = i + 1;
            if (item == null || item.getOrden() == null) {
                omisiones.add("La opción " + pos + " no tiene orden de visualización.");
            }
            if (item == null || esVacio(item.getDescripcion())) {
                omisiones.add("La opción " + pos + " no tiene descripción.");
            }
        });
        if (!omisiones.isEmpty()) {
            throw new ReglaNegocioException(omisiones);
        }
    }

    /** Valida las longitudes máximas del esquema, medidas sobre el texto sin espacios de los extremos. */
    private void validarLongitudes(String nombre, String descripcion, List<ItemConjunto> items) {
        List<String> excesos = new ArrayList<>();
        if (nombre.trim().length() > MAX_NOMBRE) {
            excesos.add("El campo Nombre no puede superar los " + MAX_NOMBRE + " caracteres.");
        }
        if (descripcion.trim().length() > MAX_DESCRIPCION) {
            excesos.add("El campo Descripción no puede superar los " + MAX_DESCRIPCION + " caracteres.");
        }
        IntStream.range(0, items.size())
                .filter(i -> items.get(i).getDescripcion().trim().length() > MAX_DESCRIPCION)
                .forEach(i -> excesos.add("La descripción de la opción " + (i + 1)
                        + " no puede superar los " + MAX_DESCRIPCION + " caracteres."));
        if (!excesos.isEmpty()) {
            throw new ReglaNegocioException(excesos);
        }
    }

    /** Flujo 2.C: el orden debe ser exactamente 1..n, sin importar cómo lleguen los elementos. */
    private void validarOrdenConsecutivo(List<ItemConjunto> items) {
        List<Integer> ordenes = items.stream().map(ItemConjunto::getOrden).sorted().toList();
        boolean consecutivo = IntStream.range(0, ordenes.size()).allMatch(i -> ordenes.get(i) == i + 1);
        if (!consecutivo) {
            throw new ReglaNegocioException("El orden de visualización debe ser consecutivo, desde 1 hasta "
                    + items.size() + ", sin huecos ni valores repetidos.");
        }
    }

    /** Flujo 2.D: compara las descripciones ya normalizadas e indica cuáles se repiten. */
    private void validarDescripcionesNoRepetidas(List<ItemConjunto> items) {
        Set<String> vistas = new LinkedHashSet<>();
        List<String> errores = items.stream()
                .map(i -> normalizar(i.getDescripcion()))
                .filter(d -> !vistas.add(d))
                .distinct()
                .map(d -> "La descripción de opción '" + d + "' está repetida.")
                .collect(Collectors.toList());
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }
    }

    private boolean esVacio(String texto) {
        return Objects.isNull(texto) || texto.isBlank();
    }

    private String normalizar(String texto) {
        return texto.trim().toUpperCase();
    }
}
