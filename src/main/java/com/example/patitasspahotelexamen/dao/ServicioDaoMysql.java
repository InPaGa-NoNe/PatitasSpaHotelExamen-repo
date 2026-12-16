package com.example.patitasspahotelexamen.dao;

import com.example.patitasspahotelexamen.database.DatabaseConnection;
import com.example.patitasspahotelexamen.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación MySQL del patrón DAO utilizando JDBC y PreparedStatement
 * para prevenir inyección SQL y mapear la jerarquía de servicios.
 */
public class ServicioDaoMysql implements ServicioDao {

    @Override
    public List<ServicioAtencion> listarTodos() {
        List<ServicioAtencion> lista = new ArrayList<>();
        // Consulta con INNER JOIN para reconstruir tanto el servicio como su dueño asociado
        String sql = "SELECT s.*, d.nombre_completo, d.telefono " +
                "FROM servicio_atencion s " +
                "INNER JOIN dueno d ON s.rut_dueno = d.rut";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Reconstruye el objeto Dueno desde las columnas de la tabla dueno
                Dueno dueno = new Dueno(
                        rs.getString("rut_dueno"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                String tipo = rs.getString("tipo_servicio");
                String codigo = rs.getString("codigo_atencion");
                String mascota = rs.getString("nombre_mascota");
                String especie = rs.getString("especie");
                double peso = rs.getDouble("peso");
                int edad = rs.getInt("edad");
                String estado = rs.getString("estado");

                // Instancia la subclase correspondiente según el discriminador tipo_servicio
                ServicioAtencion servicio = null;
                if (tipo.equals("Peluquería")) {
                    servicio = new ServicioPeluqueria(
                            codigo, mascota, especie, peso, edad, dueno,
                            rs.getString("subtipo_peluqueria"),
                            rs.getString("nivel_pelaje")
                    );
                } else if (tipo.equals("Guardería")) {
                    servicio = new ServicioGuarderia(
                            codigo, mascota, especie, peso, edad, dueno,
                            rs.getInt("dias_estadia"),
                            rs.getString("tipo_alimentacion")
                    );
                } else if (tipo.equals("Fisioterapia")) {
                    servicio = new ServicioFisioterapia(
                            codigo, mascota, especie, peso, edad, dueno,
                            rs.getInt("cantidad_sesiones"),
                            rs.getString("tipo_terapia")
                    );
                }

                if (servicio != null) {
                    servicio.setEstado(estado);
                    lista.add(servicio);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public void insertar(ServicioAtencion servicio) {
        String sqlBuscarDueno = "SELECT rut FROM dueno WHERE rut = ?";
        String sqlInsertarDueno = "INSERT INTO dueno (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        String sqlServicio = "INSERT INTO servicio_atencion (" +
                "codigo_atencion, tipo_servicio, nombre_mascota, especie, peso, edad, estado, rut_dueno, " +
                "subtipo_peluqueria, nivel_pelaje, dias_estadia, tipo_alimentacion, cantidad_sesiones, tipo_terapia) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            // 1. Verifica si el dueño ya existe en la BD antes de insertarlo (evita duplicar PK)
            boolean existeDueno = false;
            try (PreparedStatement psBuscar = con.prepareStatement(sqlBuscarDueno)) {
                psBuscar.setString(1, servicio.getDueno().getRut());
                try (ResultSet rs = psBuscar.executeQuery()) {
                    if (rs.next()) {
                        existeDueno = true;
                    }
                }
            }

            // Si el dueño no existe, lo registra primero para cumplir la clave foránea
            if (!existeDueno) {
                try (PreparedStatement psDueno = con.prepareStatement(sqlInsertarDueno)) {
                    psDueno.setString(1, servicio.getDueno().getRut());
                    psDueno.setString(2, servicio.getDueno().getNombreCompleto());
                    psDueno.setString(3, servicio.getDueno().getTelefono());
                    psDueno.executeUpdate();
                }
            }

            // 2. Inserta el servicio rellenando las columnas específicas de su subclase y NULL en las demás
            try (PreparedStatement ps = con.prepareStatement(sqlServicio)) {
                ps.setString(1, servicio.getCodigoAtencion());
                ps.setString(2, servicio.getTipoServicio());
                ps.setString(3, servicio.getNombreMascota());
                ps.setString(4, servicio.getEspecie());
                ps.setDouble(5, servicio.getPeso());
                ps.setInt(6, servicio.getEdad());
                ps.setString(7, servicio.getEstado());
                ps.setString(8, servicio.getDueno().getRut());

                if (servicio.getTipoServicio().equals("Peluquería")) {
                    ServicioPeluqueria sp = (ServicioPeluqueria) servicio;
                    ps.setString(9, sp.getTipoServicioPeluqueria());
                    ps.setString(10, sp.getNivelPelaje());
                    ps.setNull(11, Types.INTEGER);
                    ps.setNull(12, Types.VARCHAR);
                    ps.setNull(13, Types.INTEGER);
                    ps.setNull(14, Types.VARCHAR);
                } else if (servicio.getTipoServicio().equals("Guardería")) {
                    ServicioGuarderia sg = (ServicioGuarderia) servicio;
                    ps.setNull(9, Types.VARCHAR);
                    ps.setNull(10, Types.VARCHAR);
                    ps.setInt(11, sg.getDiasEstadia());
                    ps.setString(12, sg.getTipoAlimentacion());
                    ps.setNull(13, Types.INTEGER);
                    ps.setNull(14, Types.VARCHAR);
                } else {
                    ServicioFisioterapia sf = (ServicioFisioterapia) servicio;
                    ps.setNull(9, Types.VARCHAR);
                    ps.setNull(10, Types.VARCHAR);
                    ps.setNull(11, Types.INTEGER);
                    ps.setNull(12, Types.VARCHAR);
                    ps.setInt(13, sf.getCantidadSesiones());
                    ps.setString(14, sf.getTipoTerapia());
                }

                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actualizarEstado(String codigoAtencion, String nuevoEstado) {
        String sql = "UPDATE servicio_atencion SET estado = ? WHERE codigo_atencion = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoAtencion);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(String codigoAtencion) {
        String sql = "DELETE FROM servicio_atencion WHERE codigo_atencion = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigoAtencion);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
