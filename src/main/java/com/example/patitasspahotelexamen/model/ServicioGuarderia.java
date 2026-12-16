package com.example.patitasspahotelexamen.model;

/**
 * Subclase que representa una estadía en Guardería.
 */
public class ServicioGuarderia extends ServicioAtencion {
    private int diasEstadia;
    private String tipoAlimentacion;

    public ServicioGuarderia() {
        super();
    }

    public ServicioGuarderia(String codigoAtencion, String nombreMascota, String especie,
                             double peso, int edad, Dueno dueno,
                             int diasEstadia, String tipoAlimentacion) {
        super(codigoAtencion, nombreMascota, especie, peso, edad, dueno);
        validarCodigo(getCodigoAtencion());
        setDiasEstadia(diasEstadia);
        setTipoAlimentacion(tipoAlimentacion);
    }

    /**
     * Valida el formato del código para Guardería: 3 letras y 3 dígitos (ej: GUA205).
     */
    private void validarCodigo(String codigo) {
        if (codigo.length() != 6) {
            throw new IllegalArgumentException("El código debe tener 3 letras y 3 números (ej: GUA205).");
        }
        for (int i = 0; i < 3; i++) {
            if (!Character.isLetter(codigo.charAt(i))) {
                throw new IllegalArgumentException("Los 3 primeros caracteres deben ser letras (ej: GUA205).");
            }
        }
        for (int i = 3; i < 6; i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                throw new IllegalArgumentException("Los 3 últimos caracteres deben ser números (ej: GUA205).");
            }
        }
    }

    public int getDiasEstadia() {
        return diasEstadia;
    }

    public void setDiasEstadia(int diasEstadia) {
        if (diasEstadia < 1 || diasEstadia > 15) {
            throw new IllegalArgumentException("Los días de estadía deben estar entre 1 y 15.");
        }
        this.diasEstadia = diasEstadia;
    }

    public String getTipoAlimentacion() {
        return tipoAlimentacion;
    }

    public void setTipoAlimentacion(String tipoAlimentacion) {
        if (tipoAlimentacion == null || (!tipoAlimentacion.equals("Estándar")
                && !tipoAlimentacion.equals("Dieta Especial"))) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de alimentación.");
        }
        this.tipoAlimentacion = tipoAlimentacion;
    }

    /**
     * Calcula el costo total según reglas de negocio de Guardería:
     * $12.000 por día + $4.000 fijos por Dieta Especial - $6.000 si la estadía es de 7 días o más.
     */
    @Override
    public double calcularCostoTotal() {
        double total = 12000 * diasEstadia;
        if (tipoAlimentacion.equals("Dieta Especial")) {
            total = total + 4000;
        }
        if (diasEstadia >= 7) {
            total = total - 6000;
        }
        return total;
    }

    @Override
    public String emitirReporteCierre() {
        return "Guardería [" + getCodigoAtencion() + "] - " + getNombreMascota()
                + " | Días: " + diasEstadia + " (" + tipoAlimentacion + ")"
                + " | Estado: " + getEstado() + " | Total: $" + calcularCostoTotal();
    }

    @Override
    public String getTipoServicio() {
        return "Guardería";
    }
}
