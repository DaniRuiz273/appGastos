package org.gastos.appgastos.controllers.formularios;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.gastos.appgastos.DAO.Meta_AhorroDAO;
import org.gastos.appgastos.entity.Meta_Ahorro;
import org.gastos.appgastos.utils.Alertas;
import org.gastos.appgastos.utils.Sesion;

import java.time.LocalDate;

public class MetasFormController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtObjetivo;
    @FXML private DatePicker dpFechaLimite;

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
     * Método con el que guardamos una meta nueva o los cambios de una meta que ya existe.
     * La fecha límite es opcional.
     */
    @FXML
    public void guardarMeta() {
        if (this.txtNombre.getText().isBlank() || this.txtObjetivo.getText().isBlank()) {
            Alertas.advertencia("Aviso", "Rellena el nombre y el objetivo");
            return;
        }

        if (this.txtNombre.getText().trim().length() > 100) {
            Alertas.advertencia("Nombre incorrecto", "El nombre no puede tener más de 100 caracteres.");
            return;
        }

        double objetivo;
        try {
            objetivo = Double.parseDouble(this.txtObjetivo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            Alertas.advertencia("Objetivo incorrecto", "Escribe un número válido, por ejemplo 500");
            return;
        }
        if (Double.isNaN(objetivo) || Double.isInfinite(objetivo) || objetivo <= 0) {
            Alertas.advertencia("Objetivo incorrecto", "El objetivo tiene que ser mayor que 0.");
            return;
        }
        if (objetivo > 99999999.99) {
            Alertas.advertencia("Objetivo incorrecto", "El objetivo es demasiado grande.");
            return;
        }

        LocalDate fechaLimite = this.dpFechaLimite.getValue();
        boolean fechaCambiada = (this.meta == null) || (fechaLimite != null && !fechaLimite.equals(this.meta.getFechaLimite()));
        if (fechaLimite != null && fechaCambiada && fechaLimite.isBefore(LocalDate.now())) {
            Alertas.advertencia("Fecha incorrecta", "La fecha límite no puede ser anterior a hoy.");
            return;
        }

        boolean guardada;
        if (this.meta == null) {
            Meta_Ahorro metaNueva = new Meta_Ahorro(this.txtNombre.getText().trim(), objetivo, 0, fechaLimite, Sesion.getCuenta().getIdCuenta());
            guardada = this.metaDAO.add(metaNueva);
        } else {
            this.meta.setNombre(this.txtNombre.getText().trim());
            this.meta.setCantidadObjetivo(objetivo);
            this.meta.setFechaLimite(fechaLimite);
            guardada = this.metaDAO.update(this.meta);
        }

        if (guardada) {
            if (this.meta == null) {
                Alertas.informacion("Éxito", "Meta creada correctamente");
            } else {
                Alertas.informacion("Éxito", "Meta actualizada correctamente");
            }
            cerrarVentana();
        } else {
            if (this.meta == null) {
                Alertas.advertencia("No se ha guardado", "No se ha podido crear la meta. Revisa los datos.");
            } else {
                Alertas.advertencia("No se ha guardado", "El objetivo no puede ser menor que lo que ya has ahorrado (" + String.format("%.2f", this.meta.getCantidadActual()) + " €).");
            }
        }
    }

    /**
     * Método con el que cerramos la ventana
     */
    private void cerrarVentana() {
        ((Stage) this.txtNombre.getScene().getWindow()).close();
    }

    /**
     * Método con el que, al darle a editar, cargamos los datos de la meta seleccionada
     * @param meta Meta que queremos editar
     */
    public void setMeta(Meta_Ahorro meta) {
        this.meta = meta;
        this.txtNombre.setText(meta.getNombre());
        this.txtObjetivo.setText(String.valueOf(meta.getCantidadObjetivo()));
        this.dpFechaLimite.setValue(meta.getFechaLimite());
    }
}