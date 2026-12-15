package org.example.et_poo.Model;

public class Smartphone extends Dispositivo {
    private String sistemaOperativo;
    private double pantallaPulgadas;

    private final String tipo = "Smartphone";

    public Smartphone(String marca, String modelo, int lanzamiento, String gravedad,
                      String sistemaOperativo, double pantallaPulgadas) {
        super(marca, modelo, lanzamiento, gravedad);
        setSistemaOperativo(sistemaOperativo);
        setPantallaPulgadas(pantallaPulgadas);
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        if (sistemaOperativo == null || sistemaOperativo.trim().isEmpty()) {
            throw new IllegalArgumentException("El sistema operativo es obligatorio.");
        }
        String soLimpio = sistemaOperativo.trim();
        if (soLimpio.equalsIgnoreCase("Android")) {
            this.sistemaOperativo = "Android";
        } else if (soLimpio.equalsIgnoreCase("iOS")) {
            this.sistemaOperativo = "iOS";
        } else {
            throw new IllegalArgumentException("El sistema operativo debe ser Android o iOS.");
        }
    }

    public double getPantallaPulgadas() {
        return pantallaPulgadas;
    }

    public void setPantallaPulgadas(double pantallaPulgadas) {
        if (pantallaPulgadas < 4.0 || pantallaPulgadas > 7.5) {
            throw new IllegalArgumentException("El tamaño de pantalla debe estar entre 4.0 y 7.5 pulgadas.");
        }
        this.pantallaPulgadas = pantallaPulgadas;
    }


    @Override
    public String getTipo() {
        return tipo;
    }

    @Override
    public int calcularCostoEstimado() {
        int costo = 25000;
        if (this.sistemaOperativo.equals("iOS")) {
            costo += 15000;
        }
        if (getGravedad().equals("grave")) {
            costo += 10000;
        }
        return costo;
    }

    @Override
    public String toString() {
        return "[Smartphone] " + super.toString()
                + " | SO: " + sistemaOperativo
                + " | Pantalla: " + pantallaPulgadas + "\""
                + " | Costo estimado: $" + calcularCostoEstimado();
    }
}