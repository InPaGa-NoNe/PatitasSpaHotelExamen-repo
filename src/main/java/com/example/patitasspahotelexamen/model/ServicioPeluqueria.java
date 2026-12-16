package com.example.patitasspahotelexamen.model;

/**
 * Subclase que representa una atención de Peluquería.
 */
public class ServicioPeluqueria extends ServicioAtencion {
    private String tipoServicioPeluqueria;
    private String nivelPelaje;

    public ServicioPeluqueria() {
        super();
    }

    public ServicioPeluqueria(String codigoAtencion, String nombreMascota, String especie,
                              double peso, int edad, Dueno dueno,
                              String tipoServicioPeluqueria, String nivelPelaje) {
        super(codigoAtencion, nombreMascota, especie, peso, edad, dueno);
        validarCodigo(getCodigoAtencion());
        setTipoServicioPeluqueria(tipoServicioPeluqueria);
        setNivelPelaje(nivelPelaje);
    }

    /**
     * Valida el formato del código para Peluquería: 3 letras y 3 dígitos (ej: PEL104).
     */
    private void validarCodigo(String codigo) {
        if (codigo.length() != 6) {
            throw new IllegalArgumentException("El código debe tener 3 letras y 3 números (ej: PEL104).");
        }
        for (int i = 0; i < 3; i++) {
            if (!Character.isLetter(codigo.charAt(i))) {
                throw new IllegalArgumentException("Los 3 primeros caracteres deben ser letras (ej: PEL104).");
            }
        }
        for (int i = 3; i < 6; i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                throw new IllegalArgumentException("Los 3 últimos caracteres deben ser números (ej: PEL104).");
            }
        }
    }

    public String getTipoServicioPeluqueria() {
        return tipoServicioPeluqueria;
    }

    public void setTipoServicioPeluqueria(String tipoServicioPeluqueria) {
        if (tipoServicioPeluqueria == null || (!tipoServicioPeluqueria.equals("Baño Simple")
                && !tipoServicioPeluqueria.equals("Corte Estético")
                && !tipoServicioPeluqueria.equals("Deslanado"))) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de servicio de peluquería.");
        }
        this.tipoServicioPeluqueria = tipoServicioPeluqueria;
    }

    public String getNivelPelaje() {
        return nivelPelaje;
    }

    public void setNivelPelaje(String nivelPelaje) {
        if (nivelPelaje == null || (!nivelPelaje.equals("Corto")
                && !nivelPelaje.equals("Medio")
                && !nivelPelaje.equals("Largo"))) {
            throw new IllegalArgumentException("Debe seleccionar un nivel de pelaje.");
        }
        this.nivelPelaje = nivelPelaje;
    }

    /**
     * Calcula el costo total según reglas de negocio de Peluquería:
     * Base $15.000 + $5.000 si es Corte Estético + $3.000 si es pelaje Largo - $3.000 si pesa menos de 5 kg.
     */
    @Override
    public double calcularCostoTotal() {
        double total = 15000;
        if (tipoServicioPeluqueria.equals("Corte Estético")) {
            total = total + 5000;
        }
        if (nivelPelaje.equals("Largo")) {
            total = total + 3000;
        }
        if (getPeso() < 5.0) {
            total = total - 3000;
        }
        return total;
    }

    @Override
    public String emitirReporteCierre() {
        return "Peluquería [" + getCodigoAtencion() + "] - " + getNombreMascota()
                + " | Servicio: " + tipoServicioPeluqueria + " (" + nivelPelaje + ")"
                + " | Estado: " + getEstado() + " | Total: $" + calcularCostoTotal();
    }

    @Override
    public String getTipoServicio() {
        return "Peluquería";
    }
}
