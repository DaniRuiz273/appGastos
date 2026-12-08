package org.gastos.appgastos.controllers.formularios;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.CategoriaDAO;
import org.gastos.appgastos.entity.Categoria;
import org.gastos.appgastos.entity.TipoCategoria;
import org.gastos.appgastos.utils.Alertas;

public class CategoriasFormController {

    @FXML private TextField txtNombre;
    @FXML private ComboBox<TipoCategoria> cmbTipo;

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private Categoria categoria;

    /**
     * Método con el que rellenamos el desplegable con los tipos de categoría (INGRESO y GASTO)
     */
    @FXML
    public void initialize() {
        this.cmbTipo.getItems().setAll(TipoCategoria.values());
    }

    /**
     * Método con el que podemos cancelar el formulario
     */
    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    /**
     * Método con el que guardamos una categoría nueva o los cambios de una categoría que ya existe
     */
    @FXML
    public void guardarCategoria() {
        if (!camposRellenos()) {
            Alertas.advertencia("Aviso", "Rellena todos los campos obligatorios");
            return;
        }

        if (this.txtNombre.getText().trim().length() > 100) {
            Alertas.advertencia("Nombre incorrecto", "El nombre no puede tener más de 100 caracteres.");
            return;
        }

        if (this.txtNombre.getText().trim().equalsIgnoreCase(CategoriaDAO.NOMBRE_AHORRO_META)) {
            Alertas.advertencia("Nombre reservado", "Ese nombre lo usa el sistema y no se puede utilizar.");
            return;
        }

        boolean guardada;
        if (this.categoria == null) {
            Categoria categoriaNueva = new Categoria(0, this.txtNombre.getText().trim(), this.cmbTipo.getValue());
            guardada = this.categoriaDAO.add(categoriaNueva);
        } else {
            this.categoria.setNombre(this.txtNombre.getText().trim());
            this.categoria.setTipo(this.cmbTipo.getValue());
            guardada = this.categoriaDAO.update(this.categoria);
        }

        if (guardada) {
            if (this.categoria == null) {
                Alertas.informacion("Éxito", "Categoría añadida correctamente");
            } else {
                Alertas.informacion("Éxito", "Categoría actualizada correctamente");
            }
            cerrarVentana();
        } else {
            Alertas.advertencia("No se ha guardado", "Ya existe una categoría con ese nombre y ese tipo.");
        }
    }

    /**
     * Método que comprueba si hay algún campo vacío
     */
    private boolean camposRellenos() {
        return !this.txtNombre.getText().isBlank() && this.cmbTipo.getValue() != null;
    }

    /**
     * Método con el que cerramos la ventana
     */
    private void cerrarVentana() {
        ((Stage) this.txtNombre.getScene().getWindow()).close();
    }

    /**
     * Método con el que, al darle a editar, cargamos los datos de la categoría seleccionada.
     * Si la categoría ya tiene movimientos no se deja cambiar su tipo, porque descuadraría los saldos.
     * @param categoria Categoría que queremos editar
     */
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
        this.txtNombre.setText(categoria.getNombre());
        this.cmbTipo.setValue(categoria.getTipo());

        if (this.categoriaDAO.contarMovimientos(categoria.getIdCategoria()) > 0) {
            this.cmbTipo.setDisable(true);
        }
    }
}