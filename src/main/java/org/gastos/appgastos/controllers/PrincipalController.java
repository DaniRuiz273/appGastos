package org.gastos.appgastos.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.CuentaDAO;
import org.gastos.appgastos.entity.Cuenta;
import org.gastos.appgastos.utils.Sesion;

import java.io.IOException;
import java.sql.SQLException;

public class PrincipalController {
    @FXML
    private Label lblUsuario;
    @FXML
    private Label lblCuenta;
    @FXML
    private Label lblSaldo;
    @FXML
    private StackPane contenido;

    /**
     * Se ejecuta al cargar principal.fxml: guarda este controlador en la sesión,
     * rellena la cabecera y muestra el Dashboard por defecto.
     */
    @FXML
    public void initialize() {
        Sesion.setPrincipal(this);
        lblUsuario.setText("Usuario: " + Sesion.getUsuario().getNombre());
        lblCuenta.setText("Cuenta nº " + Sesion.getCuenta().getIdCuenta());
        refrescarSaldo();
        cargarPantalla("dashboard.fxml");
    }

    /**
     * Vuelve a leer el saldo de la base de datos y actualiza la etiqueta de la cabecera.
     * Los demás controladores la llaman con Sesion.getPrincipal().refrescarSaldo()
     */
    public void refrescarSaldo() {
        try {
            Cuenta cuenta = new CuentaDAO().getByID(Sesion.getCuenta().getIdCuenta());
            if (cuenta != null) {
                this.lblSaldo.setText("Saldo: " + String.format("%.2f", cuenta.getSaldoActual()) + " €");
            }
        } catch (SQLException e) {
            mostrarError("No se pudo leer el saldo: " + e.getMessage());
        }
    }

    @FXML
    private void onResumen() {
        cargarPantalla("dashboard.fxml");
    }

    @FXML
    private void onMovimientos() {
        cargarPantalla("movimientos.fxml");
    }

    @FXML
    private void onMetas() {
        cargarPantalla("metas.fxml");
    }

    @FXML
    private void onCategorias() {
        cargarPantalla("categorias.fxml");
    }

    @FXML
    private void onSalir() {
        try {
            Stage stage = (Stage) contenido.getScene().getWindow();
            Sesion.cerrar();
            Parent login = FXMLLoader.load(getClass().getResource("/org/gastos/appgastos/login.fxml"));
            stage.setScene(new Scene(login));
        } catch (IOException e) {
            mostrarError("No se pudo volver al login: " + e.getMessage());
        }
    }

    /**
     * Carga un .fxml en la zona central, sustituyendo lo que hubiera.
     * @param fxml Nombre del archivo, por ejemplo "dashboard.fxml"
     */
    private void cargarPantalla(String fxml) {
        try {
            Parent pantalla = FXMLLoader.load(getClass().getResource("/org/gastos/appgastos/" + fxml));
            contenido.getChildren().setAll(pantalla);
        } catch (IOException e) {
            mostrarError("No se pudo cargar " + fxml + ": " + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}