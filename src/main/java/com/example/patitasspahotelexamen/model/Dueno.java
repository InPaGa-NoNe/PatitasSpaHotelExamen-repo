package com.example.patitasspahotelexamen.model;

/**
 * Entidad relacionada que representa al dueño de la mascota.
 */
public class Dueno {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Dueno() {
    }

    public Dueno(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        // Valida que el teléfono tenga exactamente 9 dígitos numéricos
        if (telefono == null || telefono.trim().length() != 9) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        for (int i = 0; i < telefono.trim().length(); i++) {
            if (!Character.isDigit(telefono.trim().charAt(i))) {
                throw new IllegalArgumentException("El teléfono solo debe contener dígitos.");
            }
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
