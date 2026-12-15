package org.example.et_poo.Model;

public class Notebook extends Dispositivo {
    private int ramGb;
    private String tipoAlmacenamiento;
    private boolean incluyeCargador;

    private final String tipo = "Notebook";

    public Notebook(String marca, String modelo, int lanzamiento, String gravedad,
                    int ramGb, String tipoAlmacenamiento, boolean incluyeCargador) {
        super(marca, modelo, lanzamiento, gravedad);
        setRamGb(ramGb);
        setTipoAlmacenamiento(tipoAlmacenamiento);
        setIncluyeCargador(incluyeCargador);
    }

    public int getRamGb() {
        return ramGb;
    }

    public void setRamGb(int ramGb) {
        if (ramGb < 4 || ramGb > 128) {
            throw new IllegalArgumentException("La memoria RAM debe estar entre 4 y 128 GB.");
        }
        this.ramGb = ramGb;
    }

    public String getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(String tipoAlmacenamiento) {
        if (tipoAlmacenamiento == null || tipoAlmacenamiento.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de almacenamiento es obligatorio.");
        }
        String almacenamientoLimpio = tipoAlmacenamiento.trim().toUpperCase();
        if (!almacenamientoLimpio.equals("SSD") && !almacenamientoLimpio.equals("HDD")) {
            throw new IllegalArgumentException("El tipo de almacenamiento debe ser SSD o HDD.");
        }
        this.tipoAlmacenamiento = almacenamientoLimpio;
    }

    public boolean isIncluyeCargador() {
        return incluyeCargador;
    }

    public void setIncluyeCargador(boolean incluyeCargador) {
        this.incluyeCargador = incluyeCargador;
    }


    @Override
    public String getTipo() {
        return tipo;
    }

    @Override
    public int calcularCostoEstimado() {
        int costo = 35000;
        if (this.tipoAlmacenamiento.equals("HDD")) {
            costo += 12000;
        }
        if (getGravedad().equals("grave")) {
            costo += 18000;
        }
        return costo;
    }

    @Override
    public String toString() {
        String textoCargador = incluyeCargador ? "Sí" : "No";
        return "[Notebook] " + super.toString()
                + " | RAM: " + ramGb + "GB"
                + " | Almacenamiento: " + tipoAlmacenamiento
                + " | Cargador: " + textoCargador
                + " | Costo estimado: $" + calcularCostoEstimado();
    }
}