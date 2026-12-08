package org.gastos.appgastos.controllers.formularios;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.Meta_AhorroDAO;
import org.gastos.appgastos.entity.Meta_Ahorro;
import org.gastos.appgastos.utils.Alertas;
import org.gastos.appgastos.utils.Sesion;

import java.sql.SQLException;

public class AportarFormController {

    @FXML private Label lblMeta;
    @FXML private Label lblFalta;
    @FXML private TextField txtCantidad;

    private final Meta_AhorroDAO metaDAO = new Meta_AhorroDAO();
    private Meta_Ahorro meta;

    /**
     * Método con el que podemos cancelar el formulario
     */
    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    /**
     * Método con el que aportamos dinero a la meta. El DAO hace los 4 pasos en una única transacción:
     * crea el movimiento de gasto, resta el dinero del saldo, anota la aportación y suma a la meta.
     */
    @FXML
    public void aportar() {
        if (this.txtCantidad.getText().isBlank()) {
            Alertas.advertencia("Aviso", "Escribe la cantidad que quieres aportar");
            return;
        }

        double cantidad;
        try {
            cantidad = Double.parseDouble(this.txtCantidad.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            Alertas.advertencia("Cantidad incorrecta", "Escribe un número válido, por ejemplo 25.50");
            return;
        }
        if (Double.isNaN(cantidad) || Double.isInfinite(cantidad) || cantidad <= 0) {
            Alertas.advertencia("Cantidad incorrecta", "La cantidad tiene que ser mayor que 0.");
            return;
        }

        double falta = this.meta.getCantidadObjetivo() - this.meta.getCantidadActual();
        if (cantidad > falta + 0.001) {
            Alertas.advertencia("Cantidad incorrecta", "Solo te faltan " + String.format("%.2f", falta) + " € para llegar al objetivo.");
            return;
        }

        try {
            if (this.metaDAO.aportar(Sesion.getCuenta().getIdCuenta(), this.meta.getIdMeta(), cantidad)) {
                Alertas.informacion("Éxito", "Aportación realizada correctamente");
                cerrarVentana();
            } else {
                Alertas.advertencia("No se ha podido aportar", "No tienes saldo suficiente en la cuenta para aportar esa cantidad.");
            }
        } catch (SQLException e) {
            Alertas.error("Error", "No se ha podido realizar la aportación: " + e.getMessage());
        }
    }

    /**
     * Método con el que cerramos la ventana
     */
    private void cerrarVentana() {
        ((Stage) this.txtCantidad.getScene().getWindow()).close();
    }

    /**
     * Método con el que cargamos en el formulario los datos de la meta a la que vamos a aportar
     * @param meta Meta que va a recibir el dinero
     */
    public void setMeta(Meta_Ahorro meta) {
        this.meta = meta;
        this.lblMeta.setText(meta.getNombre());
        double falta = meta.getCantidadObjetivo() - meta.getCantidadActual();
        this.lblFalta.setText("Llevas " + String.format("%.2f", meta.getCantidadActual()) + " € de " + String.format("%.2f", meta.getCantidadObjetivo())
                + " €. Te faltan " + String.format("%.2f", falta) + " €.");
    }
}