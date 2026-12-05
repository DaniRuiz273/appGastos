package org.gastos.appgastos.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.CuentaDAO;
import org.gastos.appgastos.DAO.UsuarioDAO;
import org.gastos.appgastos.entity.Cuenta;
import org.gastos.appgastos.entity.Usuario;
import org.gastos.appgastos.utils.Sesion;
import org.gastos.appgastos.utils.Utils;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;

    /**
     * Se ejecuta al pulsar "Entrar": valida los campos, comprueba el usuario en la base de datos,
     * rellena la sesión y abre la ventana principal.
     */
    @FXML
    private void onEntrar() {
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            mostrarError("Rellena el email y la contraseña");
            return;
        }

        try {
            Usuario usuario = new UsuarioDAO().login(email, Utils.hashear(password));
            if (usuario == null) {
                mostrarError("Email o contraseña incorrectos");
                return;
            }

            Cuenta cuenta = new CuentaDAO().getByUsuario(usuario.getIdUsuario());
            if (cuenta == null) {
                mostrarError("El usuario no tiene ninguna cuenta asociada");
                return;
            }

            Sesion.setUsuario(usuario);
            Sesion.setCuenta(cuenta);
            cambiarPantalla("principal.fxml");
        } catch (SQLException e) {
            mostrarError("Error con la base de datos: " + e.getMessage());
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana principal: " + e.getMessage());
        }
    }

    /**
     * Se ejecuta al pulsar "Registrarse": cambia a la pantalla de registro.
     */
    @FXML
    private void onRegistro() {
        try {
            cambiarPantalla("registro.fxml");
        } catch (IOException e) {
            mostrarError("No se pudo abrir el registro: " + e.getMessage());
        }
    }

    /**
     * Sustituye la escena de la ventana por la del .fxml indicado.
     * @param fxml
     * @throws IOException
     */
    private void cambiarPantalla(String fxml) throws IOException {
        Stage stage = (Stage) txtEmail.getScene().getWindow();
        Parent pantalla = FXMLLoader.load(getClass().getResource("/org/gastos/appgastos/" + fxml));
        stage.setScene(new Scene(pantalla));
        stage.centerOnScreen();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
