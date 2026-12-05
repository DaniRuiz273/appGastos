package org.gastos.appgastos.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.gastos.appgastos.DAO.Meta_AhorroDAO;
import org.gastos.appgastos.DAO.MovimientoDAO;
import org.gastos.appgastos.entity.Meta_Ahorro;
import org.gastos.appgastos.entity.Movimiento;
import org.gastos.appgastos.entity.TipoCategoria;
import org.gastos.appgastos.utils.Sesion;

import java.time.LocalDate;
import java.util.List;

public class DashboardController {
    @FXML
    private Label lblIngresos;
    @FXML
    private Label lblGastos;
    @FXML
    private TableView<Movimiento> tablaMovimientos;
    @FXML
    private TableColumn<Movimiento, String> colConcepto;
    @FXML
    private TableColumn<Movimiento, String> colCategoria;
    @FXML
    private TableColumn<Movimiento, LocalDate> colFecha;
    @FXML
    private TableColumn<Movimiento, Double> colCantidad;
    @FXML
    private VBox contenedorMetas;

    /**
     * Se ejecuta al cargar dashboard.fxml: enlaza las columnas de la tabla
     * con los atributos de Movimiento y rellena toda la pantalla.
     */
    @FXML
    public void initialize() {
        colConcepto.setCellValueFactory(new PropertyValueFactory<>("concepto"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        cargarDatos();
    }

    /**
     * Lee de los DAOs los totales, los últimos 5 movimientos y las metas de la cuenta
     * de la sesión, y rellena las tarjetas, la tabla y las barras de progreso.
     */
    private void cargarDatos() {
        int idCuenta = Sesion.getCuenta().getIdCuenta();
        try {
            MovimientoDAO movimientoDAO = new MovimientoDAO();

            double ingresos = movimientoDAO.getTotalPorTipo(idCuenta, TipoCategoria.INGRESO);
            double gastos = movimientoDAO.getTotalPorTipo(idCuenta, TipoCategoria.GASTO);
            lblIngresos.setText(String.format("%.2f €", ingresos));
            lblGastos.setText(String.format("%.2f €", gastos));

            List<Movimiento> ultimos = movimientoDAO.getUltimos(idCuenta, 5);
            tablaMovimientos.getItems().setAll(ultimos);

            List<Meta_Ahorro> metas = new Meta_AhorroDAO().findByCuenta(idCuenta);
            contenedorMetas.getChildren().clear();
            if (metas.isEmpty()) {
                contenedorMetas.getChildren().add(new Label("Todavía no tienes metas de ahorro"));
            }
            for (Meta_Ahorro meta : metas) {
                double progreso = meta.getCantidadActual() / meta.getCantidadObjetivo();
                if (progreso > 1) {
                    progreso = 1;
                }
                Label etiqueta = new Label(meta.getNombre() + ": " + String.format("%.2f", meta.getCantidadActual())
                        + " / " + String.format("%.2f", meta.getCantidadObjetivo()) + " €");
                ProgressBar barra = new ProgressBar(progreso);
                barra.setMaxWidth(Double.MAX_VALUE);
                contenedorMetas.getChildren().addAll(etiqueta, barra);
            }
        } catch (RuntimeException e) {
            mostrarError("No se pudieron cargar los datos del resumen: " + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
