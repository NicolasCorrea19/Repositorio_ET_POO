package org.example.et_poo.Model;

import java.time.LocalDate;

public class OrdenTrabajo {
    private static int contadorSmartphone = 0;
    private static int contadorNotebook = 0;
    private static int contadorConsola = 0;

    public static final String[] ESTADOS_VALIDOS = {
            "Ingresado",
            "En diagnóstico",
            "En reparación",
            "Listo para entrega",
            "Entregado"
    };

    private String codigo;
    private Cliente cliente;
    private Dispositivo dispositivo;
    private LocalDate fechaIngreso;
    private int indiceEstado;
    public OrdenTrabajo(String codigo, Cliente cliente, Dispositivo dispositivo, LocalDate fechaIngreso, int indiceEstado) {
        this.codigo = codigo;
        setCliente(cliente);
        setDispositivo(dispositivo);
        this.fechaIngreso = fechaIngreso;
        this.indiceEstado = indiceEstado;
    }

    public int getIndiceEstado() {
        return indiceEstado;
    }

    public OrdenTrabajo(Cliente cliente, Dispositivo dispositivo) {
        setCliente(cliente);
        setDispositivo(dispositivo);
        this.codigo = generarCodigo(dispositivo);
        this.fechaIngreso = LocalDate.now();
        this.indiceEstado = 0;
    }

    private String generarCodigo(Dispositivo dispositivo) {
        if (dispositivo instanceof Smartphone) {
            contadorSmartphone++;
            return String.format("SM-%04d", contadorSmartphone);
        } else if (dispositivo instanceof Notebook) {
            contadorNotebook++;
            return String.format("NB-%04d", contadorNotebook);
        } else if (dispositivo instanceof Consola) {
            contadorConsola++;
            return String.format("CON-%03d", contadorConsola);
        }
        throw new IllegalArgumentException("Tipo de dispositivo no soportado para generar código.");
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente asociado a la orden es obligatorio.");
        }
        this.cliente = cliente;
    }

    public Dispositivo getDispositivo() {
        return dispositivo;
    }

    public void setDispositivo(Dispositivo dispositivo) {
        if (dispositivo == null) {
            throw new IllegalArgumentException("El dispositivo asociado a la orden es obligatorio.");
        }
        this.dispositivo = dispositivo;
    }

    public String getTipoDispositivo() {
        return dispositivo.getTipo();
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public String getEstado() {
        return ESTADOS_VALIDOS[indiceEstado];
    }

    public void avanzarEstado() {
        if (indiceEstado >= ESTADOS_VALIDOS.length - 1) {
            throw new IllegalStateException("La orden " + codigo + " ya se encuentra en su estado final (" + getEstado() + ").");
        }
        indiceEstado++;
    }

    public boolean estaFinalizada() {
        return indiceEstado == ESTADOS_VALIDOS.length - 1;
    }

    public int calcularCostoEstimado() {
        return dispositivo.calcularCostoEstimado();
    }

    @Override
    public String toString() {
        return codigo + " | " + fechaIngreso
                + " | Estado: " + getEstado()
                + " | Cliente: " + cliente.getNombreCompleto()
                + " | Equipo: " + dispositivo.getMarca() + " " + dispositivo.getModelo()
                + " | Costo: $" + calcularCostoEstimado();
    }
    public static void inicializarContadores(int maxSm, int maxNb, int maxCon) {
        contadorSmartphone = maxSm;
        contadorNotebook = maxNb;
        contadorConsola = maxCon;
    }
}