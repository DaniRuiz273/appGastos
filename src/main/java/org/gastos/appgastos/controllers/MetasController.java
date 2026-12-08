package org.gastos.appgastos.controllers;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.ProgressBarTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.Meta_AhorroDAO;
import org.gastos.appgastos.controllers.formularios.AportarFormController;
import org.gastos.appgastos.controllers.formularios.MetasFormController;
import org.gastos.appgastos.entity.Aportacion_meta;
import org.gastos.appgastos.entity.Meta_Ahorro;
import org.gastos.appgastos.utils.Alertas;
import org.gastos.appgastos.utils.Sesion;

import java.io.IOException;
import java.time.LocalDate;

public class MetasController {
    private static final String TEXTO_HISTORIAL = "Historial de aportaciones";

    @FXML private Button btnAdd;
    @FXML private Button btnAportar;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private TableView<Meta_Ahorro> tablaMetas;
    @FXML private TableColumn<Meta_Ahorro, String> colNombre;
    @FXML private TableColumn<Meta_Ahorro, String> colActual;
    @FXML private TableColumn<Meta_Ahorro, String> colObjetivo;
    @FXML private TableColumn<Meta_Ahorro, Double> colProgreso;
    @FXML private TableColumn<Meta_Ahorro, LocalDate> colLimite;
    @FXML private Label lblHistorial;
    @FXML private TableView<Aportacion_meta> tablaAportaciones;
    @FXML private TableColumn<Aportacion_meta, LocalDate> colAFecha;
    @FXML private TableColumn<Aportacion_meta, String> colAConcepto;
    @FXML private TableColumn<Aportacion_meta, String> colACantidad;

    private final Meta_AhorroDAO metaDAO = new Meta_AhorroDAO();

    private final ObservableList<Meta_Ahorro> listaMetas = FXCollections.observableArrayList();
    private final ObservableList<Aportacion_meta> listaAportaciones = FXCollections.observableArrayList();

    /**
     * Método con el que inicializamos las tablas y cargamos las metas de la cuenta
     */
    @FXML
    public void initialize() {
        configurarColumnas();

        this.tablaMetas.setItems(this.listaMetas);
        this.tablaAportaciones.setItems(this.listaAportaciones);

        this.btnAportar.setDisable(true);
        this.btnUpdate.setDisable(true);
        this.btnDelete.setDisable(true);

        // Al seleccionar una meta se activan los botones y se carga su historial de aportaciones
        this.tablaMetas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean haySeleccion = (newVal != null);
            this.btnAportar.setDisable(!haySeleccion);
            this.btnUpdate.setDisable(!haySeleccion);
            this.btnDelete.setDisable(!haySeleccion);

            if (haySeleccion) {
                this.lblHistorial.setText(TEXTO_HISTORIAL + ": " + newVal.getNombre());
                this.listaAportaciones.setAll(this.metaDAO.getAportaciones(newVal.getIdMeta()));
            } else {
                this.lblHistorial.setText(TEXTO_HISTORIAL);
                this.listaAportaciones.clear();
            }
        });

        cargarDatos();
    }

    /**
     * Método con el que configuramos las columnas de la tabla de metas y de la de aportaciones
     */
    private void configurarColumnas() {
        this.colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        this.colActual.setCellValueFactory(cell -> new SimpleStringProperty(String.format("%.2f €", cell.getValue().getCantidadActual())));
        this.colObjetivo.setCellValueFactory(cell -> new SimpleStringProperty(String.format("%.2f €", cell.getValue().getCantidadObjetivo())));
        this.colLimite.setCellValueFactory(new PropertyValueFactory<>("fechaLimite"));

        // El progreso es lo ahorrado dividido entre el objetivo (de 0 a 1) y se dibuja como una barra
        this.colProgreso.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().getCantidadActual() / cell.getValue().getCantidadObjetivo()).asObject());
        this.colProgreso.setCellFactory(ProgressBarTableCell.forTableColumn());

        this.colAFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        this.colAConcepto.setCellValueFactory(new PropertyValueFactory<>("concepto"));
        this.colACantidad.setCellValueFactory(cell -> new SimpleStringProperty(String.format("%.2f €", cell.getValue().getCantidadAsignada())));
    }

    /**
     * Método con el que cargamos las metas de la cuenta. Si había una meta seleccionada, se vuelve a seleccionar
     * para que su historial no desaparezca después de aportar o editar.
     */
    private void cargarDatos() {
        Meta_Ahorro seleccionada = this.tablaMetas.getSelectionModel().getSelectedItem();
        int idSeleccionada = (seleccionada != null) ? seleccionada.getIdMeta() : 0;

        this.listaMetas.setAll(this.metaDAO.findByCuenta(Sesion.getCuenta().getIdCuenta()));

        for (Meta_Ahorro meta : this.listaMetas) {
            if (meta.getIdMeta() == idSeleccionada) {
                this.tablaMetas.getSelectionModel().select(meta);
            }
        }
    }

    /**
     * Método con el que abrimos el formulario para crear una nueva meta
     */
    @FXML
    public void addMeta() {
        abrirFormularioMeta("Nueva Meta", null);
    }

    /**
     * Método con el que abrimos el formulario para editar la meta seleccionada
     */
    @FXML
    public void updateMeta() {
        Meta_Ahorro seleccionada = this.tablaMetas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.advertencia("Aviso", "Selecciona una meta para editar");
            return;
        }
        abrirFormularioMeta("Editar Meta", seleccionada);
    }

    /**
     * Método con el que abrimos el formulario que hay en metasForm.fxml
     * @param titulo Título de la ventana
     * @param meta Meta que queremos editar (null si vamos a crear una nueva)
     */
    private void abrirFormularioMeta(String titulo, Meta_Ahorro meta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gastos/appgastos/formularios/metasForm.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);

            if (meta != null) {
                MetasFormController controller = loader.getController();
                controller.setMeta(meta);
            }

            stage.showAndWait();
            cargarDatos();
        } catch (IOException e) {
            Alertas.error("Error", "No se ha podido abrir el formulario de metas");
        }
    }

    /**
     * Método con el que abrimos el formulario para aportar dinero a la meta seleccionada.
     * Al cerrarlo recargamos las metas y refrescamos el saldo de la cabecera, porque aportar resta dinero de la cuenta.
     */
    @FXML
    public void aportarDinero() {
        Meta_Ahorro seleccionada = this.tablaMetas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.advertencia("Aviso", "Selecciona una meta para aportar dinero");
            return;
        }

        if (seleccionada.getCantidadActual() >= seleccionada.getCantidadObjetivo()) {
            Alertas.informacion("Meta completada", "Ya has alcanzado el objetivo de esta meta.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gastos/appgastos/formularios/aportarForm.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Aportar dinero");
            stage.initModality(Modality.APPLICATION_MODAL);

            AportarFormController controller = loader.getController();
            controller.setMeta(seleccionada);

            stage.showAndWait();
            cargarDatos();
            Sesion.getPrincipal().refrescarSaldo();
        } catch (IOException e) {
            Alertas.error("Error", "No se ha podido abrir el formulario de aportaciones");
        }
    }

    /**
     * Método con el que eliminamos la meta seleccionada (solo si todavía no tiene aportaciones)
     */
    @FXML
    public void deleteMeta() {
        Meta_Ahorro seleccionada = this.tablaMetas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.advertencia("Aviso", "Selecciona una meta para eliminar");
            return;
        }

        if (this.metaDAO.contarAportaciones(seleccionada.getIdMeta()) > 0) {
            Alertas.advertencia("No se puede eliminar", "Esta meta ya tiene aportaciones: ese dinero salió de tu saldo y no se puede perder su rastro.");
            return;
        }

        if (Alertas.confirmacion("Confirmar", "¿Seguro que quieres eliminar la meta " + seleccionada.getNombre() + "?")) {
            if (this.metaDAO.delete(seleccionada.getIdMeta(), Sesion.getCuenta().getIdCuenta())) {
                cargarDatos();
            } else {
                Alertas.error("Error", "No se ha podido eliminar la meta");
            }
        }
    }
}