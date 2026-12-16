package com.example.patitasspahotelexamen.model;

/**
 * Subclase que representa un tratamiento de Fisioterapia.
 */
public class ServicioFisioterapia extends ServicioAtencion {
    private int cantidadSesiones;
    private String tipoTerapia;

    public ServicioFisioterapia() {
        super();
    }

    public ServicioFisioterapia(String codigoAtencion, String nombreMascota, String especie,
                                double peso, int edad, Dueno dueno,
                                int cantidadSesiones, String tipoTerapia) {
        super(codigoAtencion, nombreMascota, especie, peso, edad, dueno);
        validarCodigo(getCodigoAtencion());
        setCantidadSesiones(cantidadSesiones);
        setTipoTerapia(tipoTerapia);
    }

    /**
     * Valida el formato del código para Fisioterapia: 2 letras y 4 dígitos (ej: FI1023).
     */
    private void validarCodigo(String codigo) {
        if (codigo.length() != 6) {
            throw new IllegalArgumentException("El código debe tener 2 letras y 4 números (ej: FI1023).");
        }
        for (int i = 0; i < 2; i++) {
            if (!Character.isLetter(codigo.charAt(i))) {
                throw new IllegalArgumentException("Los 2 primeros caracteres deben ser letras (ej: FI1023).");
            }
        }
        for (int i = 2; i < 6; i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                throw new IllegalArgumentException("Los 4 últimos caracteres deben ser números (ej: FI1023).");
            }
        }
    }

    public int getCantidadSesiones() {
        return cantidadSesiones;
    }

    public void setCantidadSesiones(int cantidadSesiones) {
        if (cantidadSesiones < 1 || cantidadSesiones > 10) {
            throw new IllegalArgumentException("Las sesiones deben estar entre 1 y 10.");
        }
        this.cantidadSesiones = cantidadSesiones;
    }

    public String getTipoTerapia() {
        return tipoTerapia;
    }

    public void setTipoTerapia(String tipoTerapia) {
        if (tipoTerapia == null || (!tipoTerapia.equals("Hidroterapia")
                && !tipoTerapia.equals("Masoterapia")
                && !tipoTerapia.equals("Láser"))) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de terapia.");
        }
        this.tipoTerapia = tipoTerapia;
    }

    /**
     * Calcula el costo total según reglas de negocio de Fisioterapia:
     * $20.000 por sesión + $8.000 fijos si es Hidroterapia - $10.000 si contrata 5 o más sesiones.
     */
    @Override
    public double calcularCostoTotal() {
        double total = 20000 * cantidadSesiones;
        if (tipoTerapia.equals("Hidroterapia")) {
            total = total + 8000;
        }
        if (cantidadSesiones >= 5) {
            total = total - 10000;
        }
        return total;
    }

    @Override
    public String emitirReporteCierre() {
        return "Fisioterapia [" + getCodigoAtencion() + "] - " + getNombreMascota()
                + " | Sesiones: " + cantidadSesiones + " (" + tipoTerapia + ")"
                + " | Estado: " + getEstado() + " | Total: $" + calcularCostoTotal();
    }

    @Override
    public String getTipoServicio() {
        return "Fisioterapia";
    }
}
