package model;

public class DatosFinancieros {

    private String nombreTutor = "";
    private String dniTutor = "";
    private String rentaTotalUF = "";
    private String numComponentesUF = "";

    public String getNombreTutor() { return nombreTutor; }
    public void setNombreTutor(String nombreTutor) { this.nombreTutor = nombreTutor; }

    public String getDniTutor() { return dniTutor; }
    public void setDniTutor(String dniTutor) { this.dniTutor = dniTutor; }

    public String getRentaTotalUF() { return rentaTotalUF; }
    public void setRentaTotalUF(String rentaTotalUF) { this.rentaTotalUF = rentaTotalUF; }

    public String getNumComponentesUF() { return numComponentesUF; }
    public void setNumComponentesUF(String numComponentesUF) { this.numComponentesUF = numComponentesUF; }

    // Regla simple del ejercicio: umbral fijo 15.000€ para la renta total familiar.
    public boolean esAptaPorUmbral15000() {
        try {
            double renta = Double.parseDouble(rentaTotalUF.replace(",", ".").trim());
            return renta <= 15000.0;
        } catch (Exception e) {
            // Si la renta no es numérica todavía, por defecto lo consideramos “no apta”.
            return false;
        }
    }
}
