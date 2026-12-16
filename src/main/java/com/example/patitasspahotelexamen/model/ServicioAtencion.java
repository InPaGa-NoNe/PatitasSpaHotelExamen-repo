package com.example.patitasspahotelexamen.model;

/**
 * Clase padre abstracta que agrupa los atributos y comportamientos comunes
 * de cualquier servicio de atención del centro.
 */
public abstract class ServicioAtencion implements Notificable {
    private String codigoAtencion;
    private String nombreMascota;
    private String especie;
    private double peso;
    private int edad;
    private String estado;
    private Dueno dueno;

    protected ServicioAtencion() {
    }

    public ServicioAtencion(String codigoAtencion, String nombreMascota, String especie,
                            double peso, int edad, Dueno dueno) {
        setCodigoAtencion(codigoAtencion);
        setNombreMascota(nombreMascota);
        setEspecie(especie);
        setPeso(peso);
        setEdad(edad);
        setDueno(dueno);
        // Todo servicio inicia en estado AGENDADA
        this.estado = "AGENDADA";
    }

    public String getCodigoAtencion() {
        return codigoAtencion;
    }

    public void setCodigoAtencion(String codigoAtencion) {
        if (codigoAtencion == null || codigoAtencion.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de atención no puede estar vacío.");
        }
        this.codigoAtencion = codigoAtencion.trim().toUpperCase();
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        if (nombreMascota == null || nombreMascota.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la mascota no puede estar vacío.");
        }
        this.nombreMascota = nombreMascota.trim();
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        if (especie == null || (!especie.equals("Perro") && !especie.equals("Gato"))) {
            throw new IllegalArgumentException("La especie debe ser Perro o Gato.");
        }
        this.especie = especie;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso < 0.5 || peso > 80.0) {
            throw new IllegalArgumentException("El peso debe estar entre 0.5 y 80.0 kg.");
        }
        this.peso = peso;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa.");
        }
        this.edad = edad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Avanza secuencialmente el estado del servicio:
     * AGENDADA -> EN_ATENCION -> FINALIZADA -> ENTREGADA
     */
    public void avanzarEstado() {
        if (estado.equals("AGENDADA")) {
            estado = "EN_ATENCION";
        } else if (estado.equals("EN_ATENCION")) {
            estado = "FINALIZADA";
        } else if (estado.equals("FINALIZADA")) {
            estado = "ENTREGADA";
        } else {
            throw new IllegalArgumentException("El servicio ya fue ENTREGADO.");
        }
    }

    public Dueno getDueno() {
        return dueno;
    }

    public void setDueno(Dueno dueno) {
        if (dueno == null) {
            throw new IllegalArgumentException("Debe ingresar un dueño.");
        }
        this.dueno = dueno;
    }

    // Getter auxiliar para que TableView muestre el costo calculado en la columna
    public double getCostoTotal() {
        return calcularCostoTotal();
    }

    // Métodos abstractos que cada subclase implementa según sus propias reglas
    public abstract double calcularCostoTotal();
    public abstract String getTipoServicio();
}
