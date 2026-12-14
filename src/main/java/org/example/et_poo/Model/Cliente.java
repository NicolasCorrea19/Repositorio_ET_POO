package org.example.et_poo.Model;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El rut es obligatorio.");
        }

        String rutLimpio = rut.trim().toUpperCase();
        if (!rutLimpio.matches("^\\d{1,2}\\.?\\d{3}\\.?\\d{3}-[0-9K]$")) {
            throw new IllegalArgumentException("Formato inválido... Ej: 13449607-K o 13.449.607-k");
        }
        this.rut = rutLimpio;
    }

    public String getNombreCompleto(){
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto){
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (nombreCompleto.trim().length() < 3 ){
            throw new IllegalArgumentException("El nombre debe tener al menos 3 caracteres");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {

        if (correo == null || correo.trim().isEmpty()){
            throw new IllegalArgumentException("El Correo es obligatorio.");
        }
        String correoLimpio = correo.trim();
        if (!correoLimpio.matches("^[\\w.-]+@[a-zA-Z0-9-]+(\\.[a-zA-Z]{2,})+$")){
            throw new IllegalArgumentException("El correo electrónico no tiene un formato valido");
        }
        this.correo = correoLimpio;
    }

    @Override

    public String toString(){
        return nombreCompleto + " (" + rut + ")";
    }

}
