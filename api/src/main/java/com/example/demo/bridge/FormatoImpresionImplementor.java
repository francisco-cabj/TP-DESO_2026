package com.example.demo.bridge;

import com.example.demo.dto.CandidatoOrdenMeritoDTO;
import com.example.demo.dto.OrdenMeritoDTO;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class FormatoImpresionImplementor implements FormatoReporteImplementor<String> {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public String formatear(OrdenMeritoDTO r) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================================\n");
        sb.append("                CAPIT@L HUMANO - ORDEN DE MERITO                    \n");
        sb.append("====================================================================\n");
        sb.append("Puesto:      ").append(r.getCodigoPuesto()).append(" - ").append(r.getNombrePuesto()).append("\n");
        sb.append("Empresa:     ").append(r.getNombreEmpresa()).append("\n");
        sb.append("Evaluacion:  ").append(r.getFiltroEvaluacion()).append("\n");
        sb.append("Emision:     ").append(r.getFechaGeneracion().format(FMT)).append("\n");
        sb.append("--------------------------------------------------------------------\n\n");

        sb.append("1. CANDIDATOS CALIFICADOS (ORDEN DE MERITO)\n");
        if (r.getOrdenMerito() == null || r.getOrdenMerito().isEmpty()) {
            sb.append("   Ningun candidato alcanzo los puntajes minimos requeridos.\n");
        } else {
            sb.append(String.format("   %-5s %-28s %-15s %-10s %-22s%n",
                    "POS", "APELLIDO Y NOMBRE", "DOCUMENTO", "PUNTAJE", "EVALUACION"));
            for (CandidatoOrdenMeritoDTO c : r.getOrdenMerito()) {
                String nombreCompleto = c.getApellido() + ", " + c.getNombre();
                String doc = c.getTipoDocumento() + " " + c.getNroDocumento();
                sb.append(String.format("   %-5s %-28s %-15s %-10.2f %-22s%n",
                        c.getPosicion() + "°",
                        nombreCompleto,
                        doc,
                        c.getPuntajeTotal(),
                        c.getNombreEvaluacion()));
            }
        }

        sb.append("\n2. OTROS PARTICIPANTES (AGRUPADOS POR ESTADO)\n");
        if (r.getOtrosEstados() == null || r.getOtrosEstados().isEmpty()) {
            sb.append("   Sin participantes en otros estados.\n");
        } else {
            for (Map.Entry<String, List<CandidatoOrdenMeritoDTO>> entry : r.getOtrosEstados().entrySet()) {
                sb.append("\n   [Estado: ").append(entry.getKey()).append("]\n");
                for (CandidatoOrdenMeritoDTO c : entry.getValue()) {
                    String puntajeTxt = (c.getPuntajeTotal() != null)
                            ? String.format("Puntaje: %.2f (No alcanza minimo)", c.getPuntajeTotal())
                            : "Sin puntaje";
                    String ultimoIng = (c.getUltimoIngreso() != null)
                            ? c.getUltimoIngreso().format(FMT)
                            : "-";
                    sb.append(String.format("   - %s, %s (%s %s) | %s | Accesos: %d | Ult. ingreso: %s%n",
                            c.getApellido(),
                            c.getNombre(),
                            c.getTipoDocumento(),
                            c.getNroDocumento(),
                            puntajeTxt,
                            c.getCantAccesos() != null ? c.getCantAccesos() : 0,
                            ultimoIng));
                }
            }
        }

        sb.append("\n====================================================================\n");
        return sb.toString();
    }
}