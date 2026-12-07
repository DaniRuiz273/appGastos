package org.gastos.appgastos.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.CategoriaDAO;
import org.gastos.appgastos.controllers.formularios.CategoriasFormController;
import org.gastos.appgastos.entity.Categoria;
import org.gastos.appgastos.entity.TipoCategoria;
import org.gastos.appgastos.utils.Alertas;
import org.gastos.appgastos.utils.Sesion;

import java.io.IOException;
import java.util.List;

public class CategoriasController {
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private TableView<Categoria> tablaCategorias;
    @FXML private TableColumn<Categoria, String> colNombre;
    @FXML private TableColumn<Categoria, TipoCategoria> colTipo;
    @FXML private TableColumn<Categoria, Integer> colMovimientos;
    @FXML private TextField txtBuscar;

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final ObservableList<Categoria> listaCategorias = FXCollections.observableArrayList();

    /**
     * Método con el que inicializamos las columnas, el buscador y cargamos los datos de las categorías
     */
    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBuscador();

        this.btnUpdate.setDisable(true);
        this.btnDelete.setDisable(true);

        this.tablaCategorias.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean haySeleccion = (newVal != null);
            this.btnUpdate.setDisable(!haySeleccion);
            this.btnDelete.setDisable(!haySeleccion);
        });

        cargarDatos();
    }

    /**
     * Método con el que configuramos las columnas de la tabla de categorías
     */
    private void configurarColumnas() {
        this.colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        this.colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        this.colMovimientos.setCellValueFactory(new PropertyValueFactory<>("totalMovimientos"));
    }

    /**
     * Método con el que cargamos todas las categorías y, de cada una, cuántos movimientos tiene el usuario
     */
    @FXML
    private void cargarDatos() {
        int idCuenta = Sesion.getCuenta().getIdCuenta();
        List<Categoria> categorias = this.categoriaDAO.findAll();
        for (Categoria categoria : categorias) {
            categoria.setTotalMovimientos(this.categoriaDAO.contarMovimientos(categoria.getIdCategoria(), idCuenta));
        }
        this.listaCategorias.setAll(categorias);
    }

    /**
     * Método con el que abrimos el formulario para añadir una nueva categoría
     */
    @FXML
    public void addCategoria() {
        abrirFormulario("Añadir Categoría", null);
    }

    /**
     * Método con el que abrimos el formulario para editar una categoría ya existente
     */
    @FXML
    public void updateCategoria() {
        Categoria seleccionada = this.tablaCategorias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.advertencia("Aviso", "Selecciona una categoría para editar");
            return;
        }

        if (CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(seleccionada.getNombre())) {
            Alertas.advertencia("No se puede editar", "Esta categoría la usa el sistema para las aportaciones a metas y no se puede modificar.");
            return;
        }
        abrirFormulario("Editar Categoría", seleccionada);
    }

    /**
     * Método con el que abrimos el formulario que hay en categoriasForm.fxml
     * @param titulo Título de la ventana
     * @param categoria Categoría que queremos editar (null si vamos a añadir una nueva)
     */
    private void abrirFormulario(String titulo, Categoria categoria) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/gastos/appgastos/formularios/categoriasForm.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);

            if (categoria != null) {
                CategoriasFormController controller = loader.getController();
                controller.setCategoria(categoria);
            }

            stage.showAndWait();
            cargarDatos();
        } catch (IOException e) {
            Alertas.error("Error", "No se ha podido abrir el formulario de categorías");
        }
    }

    /**
     * Método con el que eliminamos una categoría
     */
    @FXML
    public void deleteCategoria() {
        Categoria seleccionada = this.tablaCategorias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            Alertas.advertencia("Aviso", "Selecciona una categoría para eliminar");
            return;
        }

        if (CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(seleccionada.getNombre())) {
            Alertas.advertencia("No se puede eliminar", "Esta categoría la usa el sistema para las aportaciones a metas y no se puede eliminar.");
            return;
        }

        int numMovimientos = this.categoriaDAO.contarMovimientos(seleccionada.getIdCategoria());
        if (numMovimientos > 0) {
            Alertas.advertencia("No se puede eliminar", "Esta categoría tiene " + numMovimientos + " movimiento(s) asociado(s).");
            return;
        }

        if (Alertas.confirmacion("Confirmar", "¿Seguro que quieres eliminar la categoría " + seleccionada.getNombre() + "?")) {
            if (this.categoriaDAO.delete(seleccionada.getIdCategoria())) {
                cargarDatos();
            } else {
                Alertas.error("Error", "No se ha podido eliminar la categoría");
            }
        }
    }

    /**
     * Método con el que configuramos el buscador dinámico de las categorías
     */
    private void configurarBuscador() {
        FilteredList<Categoria> filtro = new FilteredList<>(this.listaCategorias, p -> true);
        this.txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            filtro.setPredicate(categoria -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lowerCaseFilter = newVal.toLowerCase();
                return categoria.getNombre().toLowerCase().contains(lowerCaseFilter)
                        || categoria.getTipo().name().toLowerCase().contains(lowerCaseFilter);
            });
        });
        SortedList<Categoria> sortedData = new SortedList<>(filtro);
        sortedData.comparatorProperty().bind(this.tablaCategorias.comparatorProperty());
        this.tablaCategorias.setItems(sortedData);
    }
}