package org.example.et_poo.Model;

import java.time.Year;

public abstract class Dispositivo {
    private String marca;
    private String modelo;
    private int lanzamiento;
    private String gravedad;

    public Dispositivo(String marca, String modelo, int lanzamiento, String gravedad) {
        setMarca(marca);
        setModelo(modelo);
        setLanzamiento(lanzamiento);
        setGravedad(gravedad);
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca del dispositivo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del dispositivo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getLanzamiento() {
        return lanzamiento;
    }

    public void setLanzamiento(int lanzamiento) {
        int actual = Year.now().getValue();
        if (lanzamiento < 2010 || lanzamiento > actual) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 2010 y " + actual + ".");
        }
        this.lanzamiento = lanzamiento;
    }

    public String getGravedad() {
        return gravedad;
    }

    public void setGravedad(String gravedad) {
        if (gravedad == null || gravedad.trim().isEmpty()) {
            throw new IllegalArgumentException("El nivel de daño es obligatorio.");
        }
        String gravedadNormalizada = gravedad.trim().toLowerCase();
        if (!gravedadNormalizada.equals("leve")
                && !gravedadNormalizada.equals("medio")
                && !gravedadNormalizada.equals("grave")) {
            throw new IllegalArgumentException("El nivel de daño debe ser: leve, medio o grave.");
        }
        this.gravedad = gravedadNormalizada;
    }

    public abstract String getTipo();

    public abstract int calcularCostoEstimado();

    @Override
    public String toString() {
        return marca + " " + modelo + " (" + lanzamiento + ") - Daño: " + gravedad;
    }
}