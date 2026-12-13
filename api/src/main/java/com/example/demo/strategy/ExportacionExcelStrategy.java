package com.example.demo.strategy;

import com.example.demo.dto.CandidatoClaveDTO;
import com.example.demo.dto.EvaluacionCreadaDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class ExportacionExcelStrategy implements EstrategiaExportacion {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public byte[] exportar(EvaluacionCreadaDTO evaluacion) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Nómina Evaluación");

            Font fuenteNegrita = workbook.createFont();
            fuenteNegrita.setBold(true);

            CellStyle estiloHeader = workbook.createCellStyle();
            estiloHeader.setFont(fuenteNegrita);
            estiloHeader.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            estiloHeader.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Cabecera con datos de la evaluación
            Row r0 = sheet.createRow(0);
            r0.createCell(0).setCellValue("Evaluación:");
            r0.createCell(1).setCellValue(evaluacion.getNombreEvaluacion());

            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("Puesto:");
            r1.createCell(1).setCellValue(evaluacion.getCodigoPuesto() + " - " + evaluacion.getNombrePuesto());

            Row r2 = sheet.createRow(2);
            r2.createCell(0).setCellValue("Empresa:");
            r2.createCell(1).setCellValue(evaluacion.getNombreEmpresa());

            Row r3 = sheet.createRow(3);
            r3.createCell(0).setCellValue("Fecha Creación:");
            r3.createCell(1).setCellValue(evaluacion.getFechaCreacion() != null
                    ? evaluacion.getFechaCreacion().format(FORMATO_FECHA)
                    : "");

            // Encabezado de tabla de candidatos
            String[] columnas = {"Nro. Candidato", "Apellido", "Nombre", "Tipo Doc.", "Nro. Doc.", "Clave de Ingreso", "Estado"};
            Row headerRow = sheet.createRow(5);
            for (int i = 0; i < columnas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(estiloHeader);
            }

            int rowIdx = 6;
            for (CandidatoClaveDTO c : evaluacion.getCandidatos()) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(c.getNroCandidato() != null ? c.getNroCandidato() : 0);
                row.createCell(1).setCellValue(c.getApellido());
                row.createCell(2).setCellValue(c.getNombre());
                row.createCell(3).setCellValue(c.getTipoDocumento());
                row.createCell(4).setCellValue(c.getNroDocumento());
                row.createCell(5).setCellValue(c.getClaveIngreso());
                row.createCell(6).setCellValue(c.getEstado());
            }

            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Error al generar el archivo Excel de la evaluación.", e);
        }
    }

    @Override
    public String getContentType() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public String getExtension() {
        return "xlsx";
    }
}
