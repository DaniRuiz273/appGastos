package org.gastos.appgastos.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.UsuarioDAO;
import org.gastos.appgastos.entity.Usuario;
import org.gastos.appgastos.utils.Utils;

import java.io.IOException;
import java.sql.SQLException;

public class RegistroController {
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private TextField txtSaldo;
    /**
     * Se ejecuta al pulsar "Registrarse": valida los datos, crea el usuario y su cuenta
     * a la vez y, si todo va bien, vuelve al login.
     */
    @FXML
    private void onRegistrar() {
        String nombre = txtNombre.getText().trim();
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText();
        String saldoTexto = txtSaldo.getText().trim().replace(",", ".");

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || saldoTexto.isEmpty()) {
            mostrarError("Rellena todos los campos");
            return;
        }
        if (!Utils.emailValido(email)) {
            mostrarError("El email no tiene un formato válido");
            return;
        }
        if (password.length() < 4) {
            mostrarError("La contraseña debe tener al menos 4 caracteres");
            return;
        }
        double saldoInicial;
        try {
            saldoInicial = Double.parseDouble(saldoTexto);
        } catch (NumberFormatException e) {
            mostrarError("El saldo inicial debe ser un número");
            return;
        }
        if (saldoInicial < 0) {
            mostrarError("El saldo inicial no puede ser negativo");
            return;
        }
        if (Double.isNaN(saldoInicial) || Double.isInfinite(saldoInicial)) {
            mostrarError("El saldo inicial debe ser un número");
            return;
        }
        if (saldoInicial > 99999999.99) {
            mostrarError("El saldo inicial es demasiado grande");
            return;
        }
        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            if (usuarioDAO.getByEmail(email) != null) {
                mostrarError("Ya existe un usuario con ese email");
                return;
            }
            Usuario usuario = new Usuario(nombre, email, Utils.hashear(password));
            if (usuarioDAO.registrar(usuario, saldoInicial)) {
                mostrarInfo("Usuario registrado correctamente");
                cambiarALogin();
            } else {
                mostrarError("No se pudo registrar el usuario");
            }
        } catch (SQLException e) {
            mostrarError("Error con la base de datos: " + e.getMessage());
        } catch (IOException e) {
            mostrarError("No se pudo volver al login: " + e.getMessage());
        }
    }
    /**
     * Se ejecuta al pulsar "Volver": regresa a la pantalla de login sin registrar nada.
     */
    @FXML
    private void onVolver() {
        try {
            cambiarALogin();
        } catch (IOException e) {
            mostrarError("No se pudo volver al login: " + e.getMessage());
        }
    }
    /**
     * Sustituye la escena de la ventana por la del login.
     * @throws IOException si no se puede cargar login.fxml
     */
    private void cambiarALogin() throws IOException {
        Stage stage = (Stage) txtEmail.getScene().getWindow();
        Parent login = FXMLLoader.load(getClass().getResource("/org/gastos/appgastos/login.fxml"));
        stage.setScene(new Scene(login));
        stage.centerOnScreen();
    }
    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
    private void mostrarInfo(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}