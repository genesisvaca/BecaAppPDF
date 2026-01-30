package util;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import model.SolicitudBeca;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PdfBecaWriter {

    private PdfBecaWriter() {}

    public static void generarJustificante(SolicitudBeca s, File file) throws Exception {

        Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();

        // ---- TÍTULO ----
        Font title = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font h2 = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font normal = new Font(Font.HELVETICA, 11, Font.NORMAL);

        Paragraph pTitle = new Paragraph("Justificante de Solicitud de Beca", title);
        pTitle.setSpacingAfter(10);
        doc.add(pTitle);

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        doc.add(new Paragraph("Fecha de generación: " + fecha, normal));
        doc.add(Chunk.NEWLINE);

        // ---- RESULTADO ----
        boolean apta = s.isApta();
        Font resFont = new Font(Font.HELVETICA, 12, Font.BOLD, apta ? new Color(31, 122, 58) : new Color(176, 0, 32));
        Paragraph res = new Paragraph(apta ? "Resultado: APTO" : "Resultado: NO APTO", resFont);
        res.setSpacingAfter(10);
        doc.add(res);

        // ---- DATOS PERSONALES ----
        doc.add(new Paragraph("Datos personales", h2));
        doc.add(tabla2col(
                "Nombre", safe(s.getPersonales().getNombre()),
                "Apellidos", safe(s.getPersonales().getApellidos()),
                "DNI/NIE", safe(s.getPersonales().getDni()),
                "Dirección", safe(s.getPersonales().getDireccion()),
                "Correo", safe(s.getPersonales().getCorreo()),
                "Teléfono", safe(s.getPersonales().getTelefono()),
                "Fecha nacimiento", (s.getPersonales().getFechaNacimiento() == null ? "—" : s.getPersonales().getFechaNacimiento().toString())
        ));
        doc.add(Chunk.NEWLINE);

        // ---- DATOS ACADÉMICOS ----
        doc.add(new Paragraph("Datos académicos", h2));
        doc.add(tabla2col(
                "Centro", safe(s.getAcademicos().getCentro()),
                "Titulación", safe(s.getAcademicos().getTitulacion()),
                "Año", safe(s.getAcademicos().getAnio())
        ));
        doc.add(Chunk.NEWLINE);

        // ---- DATOS FINANCIEROS ----
        doc.add(new Paragraph("Situación familiar y económica", h2));
        doc.add(tabla2col(
                "Tutor/a", safe(s.getFinancieros().getNombreTutor()),
                "DNI tutor/a", safe(s.getFinancieros().getDniTutor()),
                "Renta total U.F.", safe(s.getFinancieros().getRentaTotalUF()) + " €",
                "Nº componentes U.F.", safe(s.getFinancieros().getNumComponentesUF())
        ));

        doc.close();
    }

    private static PdfPTable tabla2col(String... kv) throws Exception {
        PdfPTable t = new PdfPTable(2);
        t.setWidthPercentage(100);
        t.setWidths(new float[]{32f, 68f});

        Font kf = new Font(Font.HELVETICA, 11, Font.BOLD);
        Font vf = new Font(Font.HELVETICA, 11, Font.NORMAL);

        for (int i = 0; i < kv.length; i += 2) {
            String k = kv[i];
            String v = (i + 1 < kv.length) ? kv[i + 1] : "";

            PdfPCell c1 = new PdfPCell(new Phrase(k + ":", kf));
            PdfPCell c2 = new PdfPCell(new Phrase(v, vf));

            c1.setBorder(Rectangle.BOX);
            c2.setBorder(Rectangle.BOX);
            c1.setPadding(6);
            c2.setPadding(6);

            t.addCell(c1);
            t.addCell(c2);
        }
        return t;
    }

    private static String safe(String s) {
        return (s == null || s.isBlank()) ? "—" : s.trim();
    }
}
