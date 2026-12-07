package org.gastos.appgastos.controllers.formularios;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.CategoriaDAO;
import org.gastos.appgastos.DAO.MovimientoDAO;
import org.gastos.appgastos.entity.Categoria;
import org.gastos.appgastos.entity.Movimiento;
import org.gastos.appgastos.entity.TipoCategoria;
import org.gastos.appgastos.utils.Alertas;
import org.gastos.appgastos.utils.Sesion;

import java.sql.SQLException;
import java.time.LocalDate;

public class MovimientosFormController {

    @FXML private TextField txtConcepto;
    @FXML private TextField txtCantidad;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<TipoCategoria> cmbTipo;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private ComboBox<String> cmbMetodoPago;
    @FXML private CheckBox chkFijo;

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private Movimiento movimiento;

    /**
     * Método con el que rellenamos los desplegables y ponemos la fecha de hoy por defecto
     */
    @FXML
    public void initialize() {
        this.cmbTipo.getItems().setAll(TipoCategoria.values());
        this.cmbMetodoPago.getItems().setAll("Efectivo", "Tarjeta", "Transferencia", "Bizum", "Domiciliación");
        this.dpFecha.setValue(LocalDate.now());
        this.cmbTipo.setOnAction(e -> cargarCategorias());
    }

    /**
     * Método con el que rellenamos las categorías según el tipo elegido.
     * "Ahorro a Meta" no aparece, porque esos movimientos solo se crean desde la pantalla de Metas.
     */
    private void cargarCategorias() {
        this.cmbCategoria.getItems().clear();
        TipoCategoria tipo = this.cmbTipo.getValue();
        if (tipo != null) {
            for (Categoria categoria : this.categoriaDAO.getByTipo(tipo)) {
                if (!CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(categoria.getNombre())) {
                    this.cmbCategoria.getItems().add(categoria);
                }
            }
        }
    }

    /**
     * Método con el que podemos cancelar el formulario
     */
    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    /**
     * Método con el que guardamos un movimiento nuevo o los cambios de un movimiento que ya existe.
     * El DAO actualiza el saldo de la cuenta en la misma transacción.
     */
    @FXML
    public void guardarMovimiento() {
        if (!camposRellenos()) {
            Alertas.advertencia("Aviso", "Rellena todos los campos obligatorios");
            return;
        }

        if (this.txtConcepto.getText().trim().length() > 150) {
            Alertas.advertencia("Concepto incorrecto", "El concepto no puede tener más de 150 caracteres.");
            return;
        }

        double cantidad;
        try {
            cantidad = Double.parseDouble(this.txtCantidad.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            Alertas.advertencia("Cantidad incorrecta", "Escribe un número válido, por ejemplo 12.50");
            return;
        }
        if (Double.isNaN(cantidad) || Double.isInfinite(cantidad) || cantidad <= 0) {
            Alertas.advertencia("Cantidad incorrecta", "La cantidad tiene que ser mayor que 0.");
            return;
        }
        if (cantidad > 99999999.99) {
            Alertas.advertencia("Cantidad incorrecta", "La cantidad es demasiado grande.");
            return;
        }

        boolean guardado;
        try {
            if (this.movimiento == null) {
                Movimiento movimientoNuevo = new Movimiento(this.txtConcepto.getText().trim(), cantidad, this.dpFecha.getValue(),
                        this.chkFijo.isSelected(), this.cmbMetodoPago.getValue(), Sesion.getCuenta().getIdCuenta(),
                        this.cmbCategoria.getValue().getIdCategoria());
                guardado = this.movimientoDAO.add(movimientoNuevo);
            } else {
                this.movimiento.setConcepto(this.txtConcepto.getText().trim());
                this.movimiento.setCantidad(cantidad);
                this.movimiento.setFecha(this.dpFecha.getValue());
                this.movimiento.setEsFijo(this.chkFijo.isSelected());
                this.movimiento.setMetodoPago(this.cmbMetodoPago.getValue());
                this.movimiento.setIdCategoria(this.cmbCategoria.getValue().getIdCategoria());
                guardado = this.movimientoDAO.update(this.movimiento);
            }
        } catch (SQLException e) {
            Alertas.error("Error", "No se ha podido guardar el movimiento: " + e.getMessage());
            return;
        }

        if (guardado) {
            if (this.movimiento == null) {
                Alertas.informacion("Éxito", "Movimiento añadido correctamente");
            } else {
                Alertas.informacion("Éxito", "Movimiento actualizado correctamente");
            }
            cerrarVentana();
        } else {
            Alertas.advertencia("No se ha guardado", "No hay saldo suficiente para realizar esta operación: el saldo no puede quedar negativo.");
        }
    }

    /**
     * Método que comprueba si hay algún campo vacío
     */
    private boolean camposRellenos() {
        return !this.txtConcepto.getText().isBlank() && !this.txtCantidad.getText().isBlank()
                && this.dpFecha.getValue() != null && this.cmbTipo.getValue() != null
                && this.cmbCategoria.getValue() != null && this.cmbMetodoPago.getValue() != null;
    }

    /**
     * Método con el que cerramos la ventana
     */
    private void cerrarVentana() {
        ((Stage) this.txtConcepto.getScene().getWindow()).close();
    }

    /**
     * Método con el que, al darle a editar, cargamos los datos del movimiento seleccionado
     * @param movimiento Movimiento que queremos editar
     */
    public void setMovimiento(Movimiento movimiento) {
        this.movimiento = movimiento;
        this.txtConcepto.setText(movimiento.getConcepto());
        this.txtCantidad.setText(String.valueOf(movimiento.getCantidad()));
        this.dpFecha.setValue(movimiento.getFecha());
        this.cmbMetodoPago.setValue(movimiento.getMetodoPago());
        this.chkFijo.setSelected(movimiento.isEsFijo());

        Categoria categoriaActual = this.categoriaDAO.findById(movimiento.getIdCategoria());
        this.cmbTipo.setValue(categoriaActual.getTipo());
        cargarCategorias();
        for (Categoria categoria : this.cmbCategoria.getItems()) {
            if (categoria.getIdCategoria() == categoriaActual.getIdCategoria()) {
                this.cmbCategoria.setValue(categoria);
            }
        }
    }
}