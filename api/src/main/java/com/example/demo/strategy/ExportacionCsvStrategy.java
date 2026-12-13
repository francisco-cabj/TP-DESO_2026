package com.example.demo.strategy;

import com.example.demo.dto.CandidatoClaveDTO;
import com.example.demo.dto.EvaluacionCreadaDTO;
import java.nio.charset.StandardCharsets;

public class ExportacionCsvStrategy implements EstrategiaExportacion {

    @Override
    public byte[] exportar(EvaluacionCreadaDTO evaluacion) {
        StringBuilder sb = new StringBuilder();
        sb.append("Evaluación;").append(evaluacion.getNombreEvaluacion()).append("\n");
        sb.append("Puesto;").append(evaluacion.getCodigoPuesto()).append(" - ").append(evaluacion.getNombrePuesto()).append("\n");
        sb.append("Empresa;").append(evaluacion.getNombreEmpresa()).append("\n\n");
        sb.append("Nro. Candidato;Apellido;Nombre;Tipo Doc.;Nro. Doc.;Clave de Ingreso;Estado\n");

        for (CandidatoClaveDTO c : evaluacion.getCandidatos()) {
            sb.append(c.getNroCandidato()).append(";")
              .append(c.getApellido()).append(";")
              .append(c.getNombre()).append(";")
              .append(c.getTipoDocumento()).append(";")
              .append(c.getNroDocumento()).append(";")
              .append(c.getClaveIngreso()).append(";")
              .append(c.getEstado()).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getContentType() {
        return "text/csv; charset=UTF-8";
    }

    @Override
    public String getExtension() {
        return "csv";
    }
}
