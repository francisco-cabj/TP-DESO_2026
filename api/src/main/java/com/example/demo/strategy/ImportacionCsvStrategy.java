package com.example.demo.strategy;

import com.example.demo.dto.CandidatoImportadoCSVDTO;
import com.example.demo.exception.ReglaNegocioException;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.example.demo.strategy.EstrategiaImportacion.ErrorFila;
import static com.example.demo.strategy.EstrategiaImportacion.FilaValida;
import static com.example.demo.strategy.EstrategiaImportacion.ResultadoParseo;

@Component
public class ImportacionCsvStrategy implements EstrategiaImportacion {

    private static final String[] CABECERAS = {
            "nro candidato", "apellido", "nombre", "nro documento", "tipo documento",
            "fecha de nacimiento", "genero", "nacionalidad", "email", "escolaridad", "eliminado"
    };

    @Override
    public ResultadoParseo importar(InputStream archivo) throws IOException {
        List<RegistroCsv> registros = leerRegistros(archivo);
        if (registros.isEmpty()) {
            return new ResultadoParseo(0, List.of(), List.of());
        }

        int inicio = esCabecera(registros.get(0)) ? 1 : 0;
        if (inicio == 1) {
            validarCabecera(registros.get(0));
        }

        List<FilaValida> validas = new ArrayList<>();
        List<ErrorFila> errores = new ArrayList<>();
        int filasProcesadas = 0;

        for (int i = inicio; i < registros.size(); i++) {
            RegistroCsv registro = registros.get(i);
            if (esFilaVacia(registro.campos())) continue;

            filasProcesadas++;
            try {
                validas.add(new FilaValida(registro.linea(), convertirCandidato(registro.campos())));
            } catch (IllegalArgumentException ex) {
                errores.add(new ErrorFila(registro.linea(), ex.getMessage()));
            }
        }

        return new ResultadoParseo(filasProcesadas, validas, errores);
    }

    private List<RegistroCsv> leerRegistros(InputStream archivo) throws IOException {
        List<RegistroCsv> registros = new ArrayList<>();
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        int linea = 1;
        int inicioLinea = 1;
        boolean entreComillas = false;
        boolean comillaCerrada = false;

        try (PushbackReader reader = new PushbackReader(
                new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8)), 1
        )) {
            int valor;
            while ((valor = reader.read()) != -1) {
                char caracter = (char) valor;
                if (entreComillas) {
                    if (caracter == '"') {
                        int siguiente = reader.read();
                        if (siguiente == '"') {
                            campo.append('"');
                        } else {
                            entreComillas = false;
                            comillaCerrada = true;
                            if (siguiente != -1) reader.unread(siguiente);
                        }
                    } else {
                        campo.append(caracter);
                        if (caracter == '\n') linea++;
                    }
                    continue;
                }

                if (comillaCerrada && caracter != ';' && caracter != '\r' && caracter != '\n'
                        && !Character.isWhitespace(caracter)) {
                    throw new ReglaNegocioException(
                            "El CSV contiene comillas mal formadas en la fila " + linea + "."
                    );
                }

                if (caracter == '"') {
                    if (!campo.toString().isBlank()) {
                        throw new ReglaNegocioException(
                                "El CSV contiene comillas mal formadas en la fila " + linea + "."
                        );
                    }
                    campo.setLength(0);
                    entreComillas = true;
                } else if (caracter == ';') {
                    campos.add(campo.toString().trim());
                    campo.setLength(0);
                    comillaCerrada = false;
                } else if (caracter == '\n' || caracter == '\r') {
                    if (caracter == '\r') {
                        int siguiente = reader.read();
                        if (siguiente != '\n' && siguiente != -1) reader.unread(siguiente);
                    }
                    campos.add(campo.toString().trim());
                    agregarRegistro(registros, campos, inicioLinea);
                    campos = new ArrayList<>();
                    campo.setLength(0);
                    comillaCerrada = false;
                    linea++;
                    inicioLinea = linea;
                } else {
                    campo.append(caracter);
                }
            }
        }

        if (entreComillas) {
            throw new ReglaNegocioException("El CSV termina con un campo entre comillas sin cerrar.");
        }
        if (!campos.isEmpty() || !campo.toString().isBlank()) {
            campos.add(campo.toString().trim());
            agregarRegistro(registros, campos, inicioLinea);
        }
        return registros;
    }

    private void agregarRegistro(List<RegistroCsv> registros, List<String> campos, int linea) {
        if (!esFilaVacia(campos)) {
            registros.add(new RegistroCsv(linea, List.copyOf(campos)));
        }
    }

    private CandidatoImportadoCSVDTO convertirCandidato(List<String> campos) {
        if (campos.size() != CABECERAS.length) {
            throw new IllegalArgumentException("Se esperaban 11 columnas separadas por punto y coma.");
        }

        CandidatoImportadoCSVDTO candidato = new CandidatoImportadoCSVDTO();
        String numero = valor(campos, 0);
        try {
            candidato.setNroCandidato(Long.parseLong(numero));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El número de candidato debe ser un entero.");
        }
        if (candidato.getNroCandidato() <= 0) {
            throw new IllegalArgumentException("El número de candidato debe ser mayor que cero.");
        }

        candidato.setApellido(validarLongitud(requerido(campos, 1, "apellido"), "apellido", 100));
        candidato.setNombre(validarLongitud(requerido(campos, 2, "nombre"), "nombre", 100));
        candidato.setNroDocumento(validarLongitud(
                requerido(campos, 3, "número de documento"), "número de documento", 20
        ));
        candidato.setTipoDocumento(validarLongitud(
                requerido(campos, 4, "tipo de documento"), "tipo de documento", 10
        ));
        try {
            candidato.setFechaNacimiento(
                    LocalDate.parse(requerido(campos, 5, "fecha de nacimiento")).toString()
            );
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("La fecha de nacimiento debe tener formato AAAA-MM-DD.");
        }
        candidato.setGenero(validarLongitud(requerido(campos, 6, "género"), "género", 10));
        candidato.setNacionalidad(validarLongitud(valor(campos, 7), "nacionalidad", 80));
        candidato.setEmail(validarLongitud(valor(campos, 8), "email", 150));
        candidato.setEscolaridad(validarLongitud(valor(campos, 9), "escolaridad", 100));

        String eliminado = valor(campos, 10);
        if (eliminado.isBlank()) {
            candidato.setEliminado(false);
        } else if (eliminado.equalsIgnoreCase("true") || eliminado.equals("1")) {
            candidato.setEliminado(true);
        } else if (eliminado.equalsIgnoreCase("false") || eliminado.equals("0")) {
            candidato.setEliminado(false);
        } else {
            throw new IllegalArgumentException("El campo Eliminado debe ser True o False.");
        }
        return candidato;
    }

    private String validarLongitud(String valor, String nombre, int maxima) {
        if (valor.length() > maxima) {
            throw new IllegalArgumentException(
                    "El campo " + nombre + " no puede superar " + maxima + " caracteres."
            );
        }
        return valor;
    }

    private String requerido(List<String> campos, int indice, String nombre) {
        String valor = valor(campos, indice);
        if (valor.isBlank()) {
            throw new IllegalArgumentException("El campo " + nombre + " es obligatorio.");
        }
        return valor;
    }

    private String valor(List<String> campos, int indice) {
        return campos.get(indice).replace("\uFEFF", "").trim();
    }

    private boolean esCabecera(RegistroCsv registro) {
        return !registro.campos().isEmpty()
                && normalizar(registro.campos().get(0)).equals(CABECERAS[0]);
    }

    private void validarCabecera(RegistroCsv registro) {
        List<String> cabecera = registro.campos();
        if (cabecera.size() != CABECERAS.length) {
            throw new ReglaNegocioException("La cabecera del CSV no coincide con la plantilla de candidatos.");
        }
        for (int i = 0; i < CABECERAS.length; i++) {
            if (!normalizar(cabecera.get(i)).equals(CABECERAS[i])) {
                throw new ReglaNegocioException("La cabecera del CSV no coincide con la plantilla de candidatos.");
            }
        }
    }

    private String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.replace("\uFEFF", "").trim().toLowerCase(Locale.ROOT);
    }

    private boolean esFilaVacia(List<String> campos) {
        return campos.stream().allMatch(String::isBlank);
    }

    private record RegistroCsv(int linea, List<String> campos) {}
}
