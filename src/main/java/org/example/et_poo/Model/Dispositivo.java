package org.example.et_poo.Model;

import java.time.Year;

public abstract class Dispositivo {
    private String marca;
    private String modelo;
    private int añoLanzamiento;
    private String nivelDaño;

    public Dispositivo(String marca, String modelo, int añoLanzamiento, String nivelDaño) {
        setMarca(marca);
        setModelo(modelo);
        setAñoLanzamiento(añoLanzamiento);
        setNivelDaño(nivelDaño);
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

    public int getAñoLanzamiento() {
        return añoLanzamiento;
    }

    public void setAñoLanzamiento(int añoLanzamiento) {
        int añoActual = Year.now().getValue();
        if (añoLanzamiento < 2010 || añoLanzamiento > añoActual) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 2010 y " + añoActual + ".");
        }
        this.añoLanzamiento = añoLanzamiento;
    }

    public String getNivelDaño() {
        return nivelDaño;
    }

    public void setNivelDaño(String nivelDaño) {
        if (nivelDaño == null || nivelDaño.trim().isEmpty()) {
            throw new IllegalArgumentException("El nivel de daño es obligatorio.");
        }
        String dañoNormalizado = nivelDaño.trim().toLowerCase();
        if (!dañoNormalizado.equals("leve") && !dañoNormalizado.equals("medio") && !dañoNormalizado.equals("grave")) {
            throw new IllegalArgumentException("El nivel de daño debe ser: leve, medio o grave.");
        }
        this.nivelDaño = dañoNormalizado;
    }

    public abstract int calcularCostoEstimado();

    @Override
    public String toString() {
        return marca + " " + modelo + " (" + añoLanzamiento + ") - Daño: " + nivelDaño;
    }
}