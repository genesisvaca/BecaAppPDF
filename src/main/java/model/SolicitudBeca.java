package model;

public class SolicitudBeca {

    // Guardamos los datos por bloques, igual que las pantallas del formulario.
    private final DatosPersonales personales = new DatosPersonales();
    private final DatosAcademicos academicos = new DatosAcademicos();
    private final DatosFinancieros financieros = new DatosFinancieros();

    public DatosPersonales getPersonales() { return personales; }
    public DatosAcademicos getAcademicos() { return academicos; }
    public DatosFinancieros getFinancieros() { return financieros; }

    // Resultado final que se mostrará en el resumen.
    public boolean isApta() {
        return financieros.esAptaPorUmbral15000();
    }
}
