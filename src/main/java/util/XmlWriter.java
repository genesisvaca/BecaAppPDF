package util;

import model.SolicitudBeca;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class XmlWriter {

    public static File save(SolicitudBeca s) throws Exception {
        String filename = "solicitud_beca_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) +
                ".xml";
        File out = new File(filename);

        saveSolicitud(s, out); // reutiliza el método que guarda donde tú le digas
        return out;
    }

    public static void saveSolicitud(SolicitudBeca s, File file) throws Exception {
        Document doc = buildDocument(s);

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

        transformer.transform(new DOMSource(doc), new StreamResult(file));
    }

    // ---- Construcción del XML ----
    private static Document buildDocument(SolicitudBeca s) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .newDocument();

        Element root = doc.createElement("solicitudBeca");
        root.setAttribute("fechaHora",
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        doc.appendChild(root);

        // PERSONALES
        var p = s.getPersonales();
        Element personal = doc.createElement("datosPersonales");
        append(doc, personal, "nombre", p.getNombre());
        append(doc, personal, "apellidos", p.getApellidos());
        append(doc, personal, "dni", p.getDni());
        append(doc, personal, "direccion", p.getDireccion());
        append(doc, personal, "correo", p.getCorreo());
        append(doc, personal, "telefono", p.getTelefono());
        append(doc, personal, "fechaNacimiento",
                p.getFechaNacimiento() == null ? "" : p.getFechaNacimiento().toString());
        root.appendChild(personal);

        // ACADÉMICOS
        var a = s.getAcademicos();
        Element acad = doc.createElement("datosAcademicos");
        append(doc, acad, "centro", a.getCentro());
        append(doc, acad, "titulacion", a.getTitulacion());
        append(doc, acad, "anio", a.getAnio());
        root.appendChild(acad);

        // FINANCIEROS
        var f = s.getFinancieros();
        Element fin = doc.createElement("datosFinancieros");
        append(doc, fin, "nombrePadreMadre", f.getNombreTutor());
        append(doc, fin, "dniPadreMadre", f.getDniTutor());
        append(doc, fin, "rentaTotalUnidadFamiliar", f.getRentaTotalUF());
        append(doc, fin, "numeroComponentesUnidadFamiliar", f.getNumComponentesUF());
        root.appendChild(fin);

        // RESULTADO
        Element res = doc.createElement("resultado");
        append(doc, res, "umbral", "15000");
        append(doc, res, "apta", String.valueOf(s.isApta()));
        root.appendChild(res);

        return doc;
    }

    private static void append(Document doc, Element parent, String tag, String value) {
        Element e = doc.createElement(tag);
        e.setTextContent(value == null ? "" : value);
        parent.appendChild(e);
    }
}
