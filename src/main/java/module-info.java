module com.example.patitasspahotelexamen {
    // Módulos necesarios para interfaz gráfica JavaFX y conexión JDBC con MySQL
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // Permite que FXML acceda por reflexión a la clase App y al controlador
    opens com.example.patitasspahotelexamen to javafx.fxml;
    opens com.example.patitasspahotelexamen.controller to javafx.fxml;
    // Permite que TableView lea los getters del modelo mediante PropertyValueFactory
    opens com.example.patitasspahotelexamen.model to javafx.base;

    // Exporta los paquetes del proyecto
    exports com.example.patitasspahotelexamen;
    exports com.example.patitasspahotelexamen.controller;
    exports com.example.patitasspahotelexamen.dao;
    exports com.example.patitasspahotelexamen.database;
    exports com.example.patitasspahotelexamen.model;
}