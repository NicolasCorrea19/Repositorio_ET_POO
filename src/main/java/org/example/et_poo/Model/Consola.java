package org.example.et_poo.Model;

public class Consola extends Dispositivo {
    private String generacion;
    private int cantidadControles;

    private final String tipo = "Consola";

    public Consola(String marca, String modelo, int lanzamiento, String gravedad,
                   String generacion, int cantidadControles) {
        super(marca, modelo, lanzamiento, gravedad);
        setGeneracion(generacion);
        setCantidadControles(cantidadControles);
    }

    public String getGeneracion() {
        return generacion;
    }

    public void setGeneracion(String generacion) {
        if (generacion == null || generacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La generación de la consola es obligatoria.");
        }
        String genNormalizada = generacion.trim().toLowerCase();
        if (!genNormalizada.equals("8va")
                && !genNormalizada.equals("9na")
                && !genNormalizada.equals("retro")) {
            throw new IllegalArgumentException("La generación debe ser: 8va, 9na o retro.");
        }
        this.generacion = genNormalizada;
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) {
        if (cantidadControles < 0 || cantidadControles > 4) {
            throw new IllegalArgumentException("La cantidad de controles incluidos debe estar entre 0 y 4.");
        }
        this.cantidadControles = cantidadControles;
    }

    @Override
    public String getTipo() {
        return tipo;
    }


    @Override
    public int calcularCostoEstimado() {
        return 30000 + (cantidadControles * 5000);
    }

    @Override
    public String toString() {
        return "[Consola] " + super.toString()
                + " | Generación: " + generacion
                + " | Controles: " + cantidadControles
                + " | Costo estimado: $" + calcularCostoEstimado();
    }
}