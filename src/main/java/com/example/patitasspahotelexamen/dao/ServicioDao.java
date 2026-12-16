package com.example.patitasspahotelexamen.dao;

import com.example.patitasspahotelexamen.model.ServicioAtencion;
import java.util.List;

/**
 * Interfaz DAO que desacopla la lógica de persistencia de datos del controlador.
 */
public interface ServicioDao {
    List<ServicioAtencion> listarTodos();
    void insertar(ServicioAtencion servicio);
    void actualizarEstado(String codigoAtencion, String nuevoEstado);
    void eliminar(String codigoAtencion);
}