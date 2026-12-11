package com.example.demo.bridge;

import com.example.demo.dto.CandidatoOrdenMeritoDTO;
import com.example.demo.dto.OrdenMeritoDTO;

import java.util.List;
import java.util.Map;

public class FormatoCsvImplementor implements FormatoReporteImplementor<String> {

    @Override
    public String formatear(OrdenMeritoDTO r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Categoria;Posicion;NroCandidato;Apellido;Nombre;Documento;Evaluacion;Estado;PuntajeTotal;CantAccesos\n");

        if (r.getOrdenMerito() != null) {
            for (CandidatoOrdenMeritoDTO c : r.getOrdenMerito()) {
                sb.append("ORDEN_DE_MERITO;")
                  .append(c.getPosicion()).append(";")
                  .append(c.getNroCandidato()).append(";")
                  .append(c.getApellido()).append(";")
                  .append(c.getNombre()).append(";")
                  .append(c.getTipoDocumento()).append(" ").append(c.getNroDocumento()).append(";")
                  .append(c.getNombreEvaluacion()).append(";")
                  .append(c.getEstadoCuestionario()).append(";")
                  .append(c.getPuntajeTotal()).append(";")
                  .append(c.getCantAccesos()).append("\n");
            }
        }

        if (r.getOtrosEstados() != null) {
            for (Map.Entry<String, List<CandidatoOrdenMeritoDTO>> entry : r.getOtrosEstados().entrySet()) {
                for (CandidatoOrdenMeritoDTO c : entry.getValue()) {
                    sb.append(entry.getKey()).append(";")
                      .append("-;")
                      .append(c.getNroCandidato()).append(";")
                      .append(c.getApellido()).append(";")
                      .append(c.getNombre()).append(";")
                      .append(c.getTipoDocumento()).append(" ").append(c.getNroDocumento()).append(";")
                      .append(c.getNombreEvaluacion()).append(";")
                      .append(c.getEstadoCuestionario()).append(";")
                      .append(c.getPuntajeTotal() != null ? c.getPuntajeTotal() : "").append(";")
                      .append(c.getCantAccesos() != null ? c.getCantAccesos() : 0).append("\n");
                }
            }
        }

        return sb.toString();
    }
}