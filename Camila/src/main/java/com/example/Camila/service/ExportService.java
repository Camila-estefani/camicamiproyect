package com.example.Camila.service;

// ── iTextPDF (PDF) ─────────────────────────────────────────────────────────
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

// ── Apache POI (Excel) ─────────────────────────────────────────────────────
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// ── Proyecto / Spring ──────────────────────────────────────────────────────
import com.example.Camila.dto.ProductoDTO;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Servicio de exportación de reportes.
 * Genera archivos Excel (.xlsx) con Apache POI
 * y PDF con iTextPDF.
 *
 * NOTA: Los imports son explícitos (sin wildcards) para evitar la colisión
 * entre org.apache.poi.ss.usermodel.Font y com.itextpdf.text.Font.
 */
@Service
public class ExportService {

    private final ProductoService productoService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ExportService(ProductoService productoService) {
        this.productoService = productoService;
    }

    // ── Exportar Excel ─────────────────────────────────────────────────────

    public byte[] exportarExcel() throws Exception {
        List<ProductoDTO> lista = productoService.listar();

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Productos");

            // Fuente encabezado (tipo POI Font, sin ambigüedad)
            org.apache.poi.ss.usermodel.Font hFont = wb.createFont();
            hFont.setBold(true);
            hFont.setColor(IndexedColors.WHITE.getIndex());

            // Estilo encabezado azul
            CellStyle hStyle = wb.createCellStyle();
            hStyle.setFont(hFont);
            hStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            hStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            hStyle.setAlignment(HorizontalAlignment.CENTER);

            // Fila encabezado
            String[] cols = {"ID", "Código", "Nombre", "Categoría", "Precio",
                             "Stock", "Fecha Creación", "Usuario"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(hStyle);
            }

            // Filas de datos
            int rn = 1;
            for (ProductoDTO p : lista) {
                Row row = sheet.createRow(rn++);
                row.createCell(0).setCellValue(p.getIdProducto() != null ? p.getIdProducto() : 0);
                row.createCell(1).setCellValue(p.getCodigo());
                row.createCell(2).setCellValue(p.getNombre());
                row.createCell(3).setCellValue(p.getNombreCategoria() != null ? p.getNombreCategoria() : "");
                row.createCell(4).setCellValue(p.getPrecio() != null ? p.getPrecio().doubleValue() : 0);
                row.createCell(5).setCellValue(p.getStock() != null ? p.getStock() : 0);
                row.createCell(6).setCellValue(p.getFechaCreacion() != null ? p.getFechaCreacion().format(FMT) : "");
                row.createCell(7).setCellValue(p.getUsuarioCreacion() != null ? p.getUsuarioCreacion() : "");
            }
            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }

    // ── Exportar PDF ───────────────────────────────────────────────────────

    public byte[] exportarPDF() throws Exception {
        List<ProductoDTO> lista = productoService.listar();
        Document doc = new Document(PageSize.A4.rotate());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(doc, out);
        doc.open();

        // Fuentes iText (com.itextpdf.text.Font, totalmente calificadas)
        com.itextpdf.text.Font tFont =
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.DARK_GRAY);
        com.itextpdf.text.Font hFont =
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
        com.itextpdf.text.Font dFont =
                FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.BLACK);

        // Título
        Paragraph titulo = new Paragraph("TechStore - Reporte de Productos", tFont);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(20);
        doc.add(titulo);

        // Tabla 7 columnas
        PdfPTable tabla = new PdfPTable(7);
        tabla.setWidthPercentage(100);

        String[] encabezados = {"Código", "Nombre", "Categoría", "Precio",
                                "Stock", "Fecha Creación", "Usuario"};
        for (String h : encabezados) {
            PdfPCell cell = new PdfPCell(new Phrase(h, hFont));
            cell.setBackgroundColor(new BaseColor(25, 118, 210));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            tabla.addCell(cell);
        }

        boolean alt = false;
        for (ProductoDTO p : lista) {
            BaseColor bg = alt ? new BaseColor(232, 244, 253) : BaseColor.WHITE;
            alt = !alt;
            String[] vals = {
                p.getCodigo(),
                p.getNombre(),
                p.getNombreCategoria() != null ? p.getNombreCategoria() : "",
                "S/ " + (p.getPrecio() != null ? p.getPrecio() : "0.00"),
                String.valueOf(p.getStock()),
                p.getFechaCreacion() != null ? p.getFechaCreacion().format(FMT) : "",
                p.getUsuarioCreacion() != null ? p.getUsuarioCreacion() : ""
            };
            for (String v : vals) {
                PdfPCell cell = new PdfPCell(new Phrase(v, dFont));
                cell.setBackgroundColor(bg);
                cell.setPadding(5);
                tabla.addCell(cell);
            }
        }
        doc.add(tabla);
        doc.close();
        return out.toByteArray();
    }
}
