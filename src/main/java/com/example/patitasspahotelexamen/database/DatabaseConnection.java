package com.example.patitasspahotelexamen.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase encargada de gestionar la conexión JDBC hacia la base de datos MySQL en XAMPP.
 */
public class DatabaseConnection {
    // Parámetros de conexión al servidor MySQL local y base de datos patitas_spa_db
    private static final String URL = "jdbc:mysql://localhost:3306/patitas_spa_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Contraseña vacía por defecto en XAMPP

    /**
     * Abre y retorna una nueva conexión activa a MySQL.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
