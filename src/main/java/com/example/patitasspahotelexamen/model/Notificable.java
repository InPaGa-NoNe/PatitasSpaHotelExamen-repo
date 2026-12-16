package com.example.patitasspahotelexamen.model;

/**
 * Interfaz que define el comportamiento común de emitir un reporte de cierre.
 * Permite aplicar polimorfismo entre Peluquería, Guardería y Fisioterapia.
 */
public interface Notificable {
    String emitirReporteCierre();
}
