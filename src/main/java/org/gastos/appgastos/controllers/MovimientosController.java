package org.gastos.appgastos.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.CategoriaDAO;
import org.gastos.appgastos.DAO.MovimientoDAO;
import org.gastos.appgastos.controllers.formularios.MovimientosFormController;
import org.gastos.appgastos.entity.Categoria;
import org.gastos.appgastos.entity.Movimiento;
import org.gastos.appgastos.entity.TipoCategoria;
import org.gastos.appgastos.utils.Alertas;
import org.gastos.appgastos.utils.Sesion;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovimientosController {
    private static final String FILTRO_TODOS = "Todos";
    private static final String FILTRO_INGRESOS = "Ingresos";
    private static final String FILTRO_GASTOS = "Gastos";
    private static final String FILTRO_FIJOS = "Fijos";
    private static final String FILTRO_PUNTUALES = "Puntuales";
    private static final String FILTRO_CATEGORIA = "Por categoría";

    @FXML private ComboBox<String> cmbFiltro;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private TextField txtBuscar;
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Label lblTotal;
    @FXML private TableView<Movimiento> tablaMovimientos;
    @FXML private TableColumn<Movimiento, LocalDate> colFecha;
    @FXML private TableColumn<Movimiento, String> colConcepto;
    @FXML private TableColumn<Movimiento, String> colCategoria;
    @FXML private TableColumn<Movimiento, String> colMetodo;
    @FXML private TableColumn<Movimiento, String> colFijo;
    @FXML private TableColumn<Movimiento, Double> colCantidad;

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final ObservableList<Movimiento> listaMovimientos = FXCollections.observableArrayList();
    private FilteredList<Movimiento> listaFiltrada;

    /**
     * Método con el que inicializamos las columnas, los filtros y el buscador, y cargamos los movimientos
     */
    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        configurarBuscador();

        this.btnUpdate.setDisable(true);
        this.btnDelete.setDisable(true);

        // Los movimientos de "Ahorro a Meta" se gestionan desde Metas, así que no se pueden editar ni eliminar aquí
        this.tablaMovimientos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean editable = (newVal != null)
                    && (!CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(newVal.getNombreCategoria()));
            this.btnUpdate.setDisable(!editable);
            this.btnDelete.setDisable(!editable);
        });

        cargarDatos();
    }

    /**
     * Método con el que configuramos las columnas de la tabla de movimientos
     */
    private void configurarColumnas() {
        this.colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        this.colConcepto.setCellValueFactory(new PropertyValueFactory<>("concepto"));
        this.colCategoria.setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));
        this.colMetodo.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));
        this.colFijo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isEsFijo() ? "Sí" : "No"));
        this.colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));

        // La cantidad se muestra con dos decimales y el símbolo del euro, alineada a la derecha
        this.colCantidad.setCellFactory(col -> new TableCell<Movimiento, Double>() {
            @Override
            protected void updateItem(Double cantidad, boolean empty) {
                super.updateItem(cantidad, empty);
                if (empty || cantidad == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f €", cantidad));
                    setStyle("-fx-alignment: CENTER-RIGHT;");
                }
            }
        });
    }

    /**
     * Método con el que configuramos los desplegables de filtros. Cada filtro lanza una consulta distinta al DAO.
     */
    private void configurarFiltros() {
        this.cmbFiltro.getItems().setAll(FILTRO_TODOS, FILTRO_INGRESOS, FILTRO_GASTOS, FILTRO_FIJOS, FILTRO_PUNTUALES, FILTRO_CATEGORIA);
        this.cmbFiltro.setValue(FILTRO_TODOS);

        this.cmbCategoria.getItems().setAll(this.categoriaDAO.findAll());
        this.cmbCategoria.setDisable(true);

        this.cmbFiltro.setOnAction(e -> {
            boolean porCategoria = FILTRO_CATEGORIA.equals(this.cmbFiltro.getValue());
            this.cmbCategoria.setDisable(!porCategoria);
            if (!porCategoria) {
                this.cmbCategoria.setValue(null);
            }
            cargarDatos();
        });
        this.cmbCategoria.setOnAction(e -> cargarDatos());
    }

    /**
     * Método con el que cargamos los movimientos de la cuenta según el filtro elegido
     */
    private void cargarDatos() {
        int idCuenta = Sesion.getCuenta().getIdCuenta();
        String filtro = this.cmbFiltro.getValue();
        List<Movimiento> movimientos;

        if (FILTRO_INGRESOS.equals(filtro)) {
            movimientos = this.movimientoDAO.findByTipo(idCuenta, TipoCategoria.INGRESO);
        } else if (FILTRO_GASTOS.equals(filtro)) {
            movimientos = this.movimientoDAO.findByTipo(idCuenta, TipoCategoria.GASTO);
        } else if (FILTRO_FIJOS.equals(filtro)) {
            movimientos = this.movimientoDAO.findByFijo(idCuenta, true);
        } else if (FILTRO_PUNTUALES.equals(filtro)) {
            movimientos = this.movimientoDAO.findByFijo(idCuenta, false);
        } else if (FILTRO_CATEGORIA.equals(filtro)) {
            if (this.cmbCategoria.getValue() == null) {
                movimientos = new ArrayList<>();
            } else {
                movimientos = this.movimientoDAO.findByCategoria(idCuenta, this.cmbCategoria.getValue().getIdCategoria());
            }
        } else {
            movimientos = this.movimientoDAO.findByCuenta(idCuenta);
        }

        this.listaMovimientos.setAll(movimientos);
        actualizarTotal();
    }

    /**
     * Método con el que escribimos cuántos movimientos se están mostrando
     */
    private void actualizarTotal() {
        this.lblTotal.setText(this.listaFiltrada.size() + " movimiento(s)");
    }

    /**
     * Método con el que abrimos el formulario para añadir un nuevo movimiento
     */
    @FXML
    public void addMovimiento() {
        abrirFormulario("Añadir Movimiento", null);
    }

    /**
     * Método con el que abrimos el formulario para editar el movimiento seleccionado
     */
    @FXML
    public void updateMovimiento() {
        Movimiento seleccionado = this.tablaMovimientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Aviso", "Selecciona un movimiento para editar");
            return;
        }
        abrirFormulario("Editar Movimiento", seleccionado);
    }

    /**
     * Método con el que abrimos el formulario que hay en movimientosForm.fxml. Al cerrarlo recargamos la tabla
     * y refrescamos el saldo de la cabecera, porque añadir o editar un movimiento cambia el saldo.
     * @param titulo Título de la ventana
     * @param movimiento Movimiento que queremos editar (null si vamos a añadir uno nuevo)
     */
    private void abrirFormulario(String titulo, Movimiento movimiento) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gastos/appgastos/formularios/movimientosForm.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);

            if (movimiento != null) {
                MovimientosFormController controller = loader.getController();
                controller.setMovimiento(movimiento);
            }

            stage.showAndWait();
            cargarDatos();
            Sesion.getPrincipal().refrescarSaldo();
        } catch (IOException e) {
            Alertas.error("Error", "No se ha podido abrir el formulario de movimientos");
        }
    }

    /**
     * Método con el que eliminamos el movimiento seleccionado y devolvemos su efecto al saldo
     */
    @FXML
    public void deleteMovimiento() {
        Movimiento seleccionado = this.tablaMovimientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Aviso", "Selecciona un movimiento para eliminar");
            return;
        }

        if (Alertas.confirmacion("Confirmar", "¿Seguro que quieres eliminar el movimiento " + seleccionado.getConcepto() + "?")) {
            try {
                if (this.movimientoDAO.delete(seleccionado.getIdMovimiento())) {
                    cargarDatos();
                    Sesion.getPrincipal().refrescarSaldo();
                } else {
                    Alertas.advertencia("No se puede eliminar", "Al eliminar este movimiento el saldo de la cuenta quedaría negativo.");
                }
            } catch (SQLException e) {
                Alertas.error("Error", "No se ha podido eliminar el movimiento: " + e.getMessage());
            }
        }
    }

    /**
     * Método con el que configuramos el buscador dinámico, que filtra en pantalla por concepto, categoría o método de pago
     */
    private void configurarBuscador() {
        this.listaFiltrada = new FilteredList<>(this.listaMovimientos, p -> true);
        this.txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            this.listaFiltrada.setPredicate(movimiento -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lowerCaseFilter = newVal.toLowerCase();
                return movimiento.getConcepto().toLowerCase().contains(lowerCaseFilter)
                        || movimiento.getNombreCategoria().toLowerCase().contains(lowerCaseFilter)
                        || movimiento.getMetodoPago().toLowerCase().contains(lowerCaseFilter);
            });
            actualizarTotal();
        });
        SortedList<Movimiento> sortedData = new SortedList<>(this.listaFiltrada);
        sortedData.comparatorProperty().bind(this.tablaMovimientos.comparatorProperty());
        this.tablaMovimientos.setItems(sortedData);
    }
}