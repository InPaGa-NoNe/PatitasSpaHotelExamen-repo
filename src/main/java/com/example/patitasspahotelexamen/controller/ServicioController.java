package com.example.patitasspahotelexamen.controller;

import com.example.patitasspahotelexamen.dao.ServicioDao;
import com.example.patitasspahotelexamen.dao.ServicioDaoMysql;
import com.example.patitasspahotelexamen.dao.ServicioDaoMysql;
import com.example.patitasspahotelexamen.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador principal de la interfaz JavaFX.
 * Coordina los eventos del formulario, valida reglas de capacidad
 * y sincroniza la TableView con la base de datos a través del DAO.
 */
public class ServicioController implements Initializable {

    // Controles comunes del formulario
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMascota;
    @FXML private ComboBox<String> cmbEspecie;
    @FXML private TextField txtPeso;
    @FXML private TextField txtEdad;

    // Controles de datos del dueño
    @FXML private TextField txtRutDueno;
    @FXML private TextField txtNombreDueno;
    @FXML private TextField txtTelefonoDueno;

    // Controles específicos por subtipo de servicio
    @FXML private ComboBox<String> cmbSubtipoPeluqueria;
    @FXML private ComboBox<String> cmbPelaje;
    @FXML private TextField txtDiasEstadia;
    @FXML private ComboBox<String> cmbAlimentacion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbTerapia;

    // Controles de la tabla y barra de mensajes
    @FXML private TableView<ServicioAtencion> tablaServicios;
    @FXML private TableColumn<ServicioAtencion, String> colCodigo;
    @FXML private TableColumn<ServicioAtencion, String> colTipo;
    @FXML private TableColumn<ServicioAtencion, String> colMascota;
    @FXML private TableColumn<ServicioAtencion, String> colEstado;
    @FXML private TableColumn<ServicioAtencion, Double> colCosto;
    @FXML private Label lblMensaje;

    private ServicioDao dao = new ServicioDaoMysql();
    private ObservableList<ServicioAtencion> listaServicios = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Carga las opciones fijas en los desplegables
        cmbTipoServicio.getItems().addAll("Peluquería", "Guardería", "Fisioterapia");
        cmbEspecie.getItems().addAll("Perro", "Gato");
        cmbSubtipoPeluqueria.getItems().addAll("Baño Simple", "Corte Estético", "Deslanado");
        cmbPelaje.getItems().addAll("Corto", "Medio", "Largo");
        cmbAlimentacion.getItems().addAll("Estándar", "Dieta Especial");
        cmbTerapia.getItems().addAll("Hidroterapia", "Masoterapia", "Láser");

        // Vincula cada columna de la TableView con los getters del modelo
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoAtencion"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoServicio"));
        colMascota.setCellValueFactory(new PropertyValueFactory<>("nombreMascota"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoTotal"));

        tablaServicios.setItems(listaServicios);
        cargarDatos();
    }

    /**
     * Refresca la lista observable consultando los registros actuales en MySQL.
     */
    private void cargarDatos() {
        listaServicios.setAll(dao.listarTodos());
    }

    /**
     * Habilita únicamente los campos específicos del servicio seleccionado en el ComboBox.
     */
    @FXML
    public void onSeleccionarTipo() {
        String tipo = cmbTipoServicio.getValue();
        if (tipo == null) {
            return;
        }

        cmbSubtipoPeluqueria.setDisable(!tipo.equals("Peluquería"));
        cmbPelaje.setDisable(!tipo.equals("Peluquería"));

        txtDiasEstadia.setDisable(!tipo.equals("Guardería"));
        cmbAlimentacion.setDisable(!tipo.equals("Guardería"));

        txtSesiones.setDisable(!tipo.equals("Fisioterapia"));
        cmbTerapia.setDisable(!tipo.equals("Fisioterapia"));
    }

    /**
     * Valida todas las reglas de negocio e inserta el nuevo servicio en MySQL.
     */
    @FXML
    public void onIngresarClick() {
        try {
            String tipo = cmbTipoServicio.getValue();
            if (tipo == null) {
                mostrarAlerta("Validación", "Seleccione un tipo de servicio.");
                return;
            }

            String codigo = txtCodigo.getText().trim().toUpperCase();

            // 1. Verifica que el código de atención no esté repetido
            for (ServicioAtencion s : listaServicios) {
                if (s.getCodigoAtencion().equals(codigo)) {
                    mostrarAlerta("Código duplicado", "El código " + codigo + " ya existe.");
                    txtCodigo.requestFocus();
                    return;
                }
            }

            // Crea y valida los datos del dueño
            Dueno dueno = new Dueno(
                    txtRutDueno.getText(),
                    txtNombreDueno.getText(),
                    txtTelefonoDueno.getText()
            );

            // 2. Valida máximo 3 servicios activos (no entregados) por dueño
            int activosDueno = 0;
            for (ServicioAtencion s : listaServicios) {
                if (s.getDueno().getRut().equals(dueno.getRut()) && !s.getEstado().equals("ENTREGADA")) {
                    activosDueno++;
                }
            }
            if (activosDueno >= 3) {
                mostrarAlerta("Límite por dueño", "El dueño ya tiene 3 servicios activos (máximo permitido).");
                return;
            }

            // 3. Valida capacidad máxima simultánea por tipo de servicio
            int activosTipo = 0;
            for (ServicioAtencion s : listaServicios) {
                if (s.getTipoServicio().equals(tipo) && !s.getEstado().equals("ENTREGADA")) {
                    activosTipo++;
                }
            }
            if (tipo.equals("Peluquería") && activosTipo >= 6) {
                mostrarAlerta("Sin cupos", "Capacidad máxima de Peluquería alcanzada (6 cupos).");
                return;
            }
            if (tipo.equals("Guardería") && activosTipo >= 10) {
                mostrarAlerta("Sin cupos", "Capacidad máxima de Guardería alcanzada (10 cupos).");
                return;
            }
            if (tipo.equals("Fisioterapia") && activosTipo >= 4) {
                mostrarAlerta("Sin cupos", "Capacidad máxima de Fisioterapia alcanzada (4 cupos).");
                return;
            }

            // 4. Instancia la subclase correspondiente validando sus datos propios
            double peso = Double.parseDouble(txtPeso.getText());
            int edad = Integer.parseInt(txtEdad.getText());
            ServicioAtencion nuevo = null;

            if (tipo.equals("Peluquería")) {
                nuevo = new ServicioPeluqueria(
                        codigo, txtMascota.getText(), cmbEspecie.getValue(),
                        peso, edad, dueno,
                        cmbSubtipoPeluqueria.getValue(), cmbPelaje.getValue()
                );
            } else if (tipo.equals("Guardería")) {
                int dias = Integer.parseInt(txtDiasEstadia.getText());
                nuevo = new ServicioGuarderia(
                        codigo, txtMascota.getText(), cmbEspecie.getValue(),
                        peso, edad, dueno,
                        dias, cmbAlimentacion.getValue()
                );
            } else if (tipo.equals("Fisioterapia")) {
                int sesiones = Integer.parseInt(txtSesiones.getText());
                nuevo = new ServicioFisioterapia(
                        codigo, txtMascota.getText(), cmbEspecie.getValue(),
                        peso, edad, dueno,
                        sesiones, cmbTerapia.getValue()
                );
            }

            // 5. Persiste en MySQL, actualiza tabla y muestra reporte polimórfico
            dao.insertar(nuevo);
            cargarDatos();
            lblMensaje.setText(nuevo.emitirReporteCierre());
            limpiarCampos();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Ingrese números válidos en peso, edad, días o sesiones.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Error de validación", e.getMessage());
        }
    }

    /**
     * Avanza al siguiente estado del servicio seleccionado y actualiza en MySQL.
     */
    @FXML
    public void onAvanzarEstadoClick() {
        ServicioAtencion seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Seleccione un servicio de la tabla.");
            return;
        }
        try {
            seleccionado.avanzarEstado();
            dao.actualizarEstado(seleccionado.getCodigoAtencion(), seleccionado.getEstado());
            cargarDatos();
            lblMensaje.setText("Estado actualizado: " + seleccionado.emitirReporteCierre());
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Aviso", e.getMessage());
        }
    }

    /**
     * Elimina el registro seleccionado de la base de datos y de la tabla.
     */
    @FXML
    public void onEliminarClick() {
        ServicioAtencion seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Seleccione un servicio para eliminar.");
            return;
        }
        dao.eliminar(seleccionado.getCodigoAtencion());
        cargarDatos();
        lblMensaje.setText("Servicio eliminado.");
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void limpiarCampos() {
        txtCodigo.clear();
        txtMascota.clear();
        txtPeso.clear();
        txtEdad.clear();
        txtDiasEstadia.clear();
        txtSesiones.clear();
    }
}
