package org.gastos.appgastos.DAO;

import org.gastos.appgastos.dataAccess.ConnectionBD;
import org.gastos.appgastos.entity.Categoria;
import org.gastos.appgastos.entity.Movimiento;
import org.gastos.appgastos.entity.TipoCategoria;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovimientoDAO {
    // Base de las consultas de lectura: movimientos de una cuenta con el nombre de su categoría (JOIN)
    private static final String SQL_SELECT = "SELECT m.idMovimiento, m.concepto, m.cantidad, m.fecha, m.es_fijo, m.metodo_pago, m.idCategoria, c.nombre AS nombreCategoria " +
            "FROM movimiento m JOIN categoria c ON m.idCategoria = c.idCategoria WHERE m.idCuenta = ?";
    private static final String SQL_ORDEN = " ORDER BY m.fecha DESC, m.idMovimiento DESC";

    private static final String SQL_FIND_BY_CUENTA = SQL_SELECT + SQL_ORDEN;
    private static final String SQL_FIND_BY_CONCEPTO = SQL_SELECT + " AND m.concepto LIKE ?" + SQL_ORDEN;
    private static final String SQL_FIND_BY_TIPO = SQL_SELECT + " AND c.tipo = ?" + SQL_ORDEN;
    private static final String SQL_FIND_BY_CATEGORIA = SQL_SELECT + " AND m.idCategoria = ?" + SQL_ORDEN;
    private static final String SQL_FIND_BY_FIJO = SQL_SELECT + " AND m.es_fijo = ?" + SQL_ORDEN;
    private static final String SQL_ULTIMOS = SQL_SELECT + SQL_ORDEN + " LIMIT ?";
    private static final String SQL_FIND_BY_ID = "SELECT idMovimiento, concepto, cantidad, fecha, es_fijo, metodo_pago, idCuenta, idCategoria FROM movimiento WHERE idMovimiento = ?";
    private static final String SQL_TOTAL_POR_TIPO = "SELECT SUM(m.cantidad) FROM movimiento m JOIN categoria c ON m.idCategoria = c.idCategoria WHERE m.idCuenta = ? AND c.tipo = ?";
    private static final String SQL_ADD = "INSERT INTO movimiento (concepto, cantidad, fecha, es_fijo, metodo_pago, idCuenta, idCategoria) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE movimiento SET concepto = ?, cantidad = ?, fecha = ?, es_fijo = ?, metodo_pago = ?, idCategoria = ? WHERE idMovimiento = ?";
    private static final String SQL_DELETE = "DELETE FROM movimiento WHERE idMovimiento = ?";
    // Suma (o resta, si la cantidad es negativa) al saldo de la cuenta, pero solo si el saldo resultante no queda negativo
    private static final String SQL_UPDATE_SALDO = "UPDATE cuenta SET saldo_actual = saldo_actual + ? WHERE idCuenta = ? AND saldo_actual + ? >= 0";

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    /**
     * Método con el que listamos todos los movimientos de una cuenta (JOIN con categoria para traer su nombre)
     * @param idCuenta Id de la cuenta del usuario
     * @return Devuelve una lista con los movimientos del más reciente al más antiguo (vacía si no hay ninguno)
     */
    public List<Movimiento> findByCuenta(int idCuenta) {
        Movimiento movimiento;
        List<Movimiento> movimientos = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_CUENTA)) {
            ps.setInt(1, idCuenta);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idMovimiento = rs.getInt("idMovimiento");
                String conceptoBD = rs.getString("concepto");
                double cantidad = rs.getDouble("cantidad");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                boolean fijoBD = rs.getBoolean("es_fijo");
                String metodoPago = rs.getString("metodo_pago");
                int idCategoriaBD = rs.getInt("idCategoria");
                movimiento = new Movimiento(idMovimiento, conceptoBD, cantidad, fecha, fijoBD, metodoPago, idCuenta, idCategoriaBD);
                movimiento.setNombreCategoria(rs.getString("nombreCategoria"));
                movimientos.add(movimiento);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return movimientos;
    }

    /**
     * Método con el que buscamos los movimientos de una cuenta cuyo concepto contenga un texto
     * @param idCuenta Id de la cuenta del usuario
     * @param concepto Texto que debe contener el concepto (si es null o vacío, devuelve todos)
     * @return Devuelve una lista con los movimientos encontrados (vacía si no hay ninguno)
     */
    public List<Movimiento> findByConcepto(int idCuenta, String concepto) {
        Movimiento movimiento;
        List<Movimiento> movimientos = new ArrayList<>();
        String filtro = "";
        if (concepto != null) {
            filtro = concepto.trim();
        }
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_CONCEPTO)) {
            ps.setInt(1, idCuenta);
            ps.setString(2, "%" + filtro + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idMovimiento = rs.getInt("idMovimiento");
                String conceptoBD = rs.getString("concepto");
                double cantidad = rs.getDouble("cantidad");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                boolean fijoBD = rs.getBoolean("es_fijo");
                String metodoPago = rs.getString("metodo_pago");
                int idCategoriaBD = rs.getInt("idCategoria");
                movimiento = new Movimiento(idMovimiento, conceptoBD, cantidad, fecha, fijoBD, metodoPago, idCuenta, idCategoriaBD);
                movimiento.setNombreCategoria(rs.getString("nombreCategoria"));
                movimientos.add(movimiento);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return movimientos;
    }

    /**
     * Método con el que filtramos los movimientos de una cuenta por tipo de categoría (JOIN con categoria)
     * @param idCuenta Id de la cuenta del usuario
     * @param tipo INGRESO o GASTO
     * @return Devuelve una lista con los movimientos de ese tipo (vacía si no hay ninguno)
     */
    public List<Movimiento> findByTipo(int idCuenta, TipoCategoria tipo) {
        Movimiento movimiento;
        List<Movimiento> movimientos = new ArrayList<>();
        if (tipo != null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_TIPO)) {
                ps.setInt(1, idCuenta);
                ps.setString(2, tipo.name());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    int idMovimiento = rs.getInt("idMovimiento");
                    String conceptoBD = rs.getString("concepto");
                    double cantidad = rs.getDouble("cantidad");
                    LocalDate fecha = rs.getDate("fecha").toLocalDate();
                    boolean fijoBD = rs.getBoolean("es_fijo");
                    String metodoPago = rs.getString("metodo_pago");
                    int idCategoriaBD = rs.getInt("idCategoria");
                    movimiento = new Movimiento(idMovimiento, conceptoBD, cantidad, fecha, fijoBD, metodoPago, idCuenta, idCategoriaBD);
                    movimiento.setNombreCategoria(rs.getString("nombreCategoria"));
                    movimientos.add(movimiento);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return movimientos;
    }

    /**
     * Método con el que filtramos los movimientos de una cuenta por una categoría concreta
     * @param idCuenta Id de la cuenta del usuario
     * @param idCategoria Id de la categoría
     * @return Devuelve una lista con los movimientos de esa categoría (vacía si no hay ninguno)
     */
    public List<Movimiento> findByCategoria(int idCuenta, int idCategoria) {
        Movimiento movimiento;
        List<Movimiento> movimientos = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_CATEGORIA)) {
            ps.setInt(1, idCuenta);
            ps.setInt(2, idCategoria);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idMovimiento = rs.getInt("idMovimiento");
                String conceptoBD = rs.getString("concepto");
                double cantidad = rs.getDouble("cantidad");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                boolean fijoBD = rs.getBoolean("es_fijo");
                String metodoPago = rs.getString("metodo_pago");
                int idCategoriaBD = rs.getInt("idCategoria");
                movimiento = new Movimiento(idMovimiento, conceptoBD, cantidad, fecha, fijoBD, metodoPago, idCuenta, idCategoriaBD);
                movimiento.setNombreCategoria(rs.getString("nombreCategoria"));
                movimientos.add(movimiento);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return movimientos;
    }

    /**
     * Método con el que filtramos los movimientos de una cuenta por si son fijos o puntuales
     * @param idCuenta Id de la cuenta del usuario
     * @param esFijo true para los fijos, false para los puntuales
     * @return Devuelve una lista con los movimientos que cumplen el filtro (vacía si no hay ninguno)
     */
    public List<Movimiento> findByFijo(int idCuenta, boolean esFijo) {
        Movimiento movimiento;
        List<Movimiento> movimientos = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_FIJO)) {
            ps.setInt(1, idCuenta);
            ps.setBoolean(2, esFijo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idMovimiento = rs.getInt("idMovimiento");
                String conceptoBD = rs.getString("concepto");
                double cantidad = rs.getDouble("cantidad");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                boolean fijoBD = rs.getBoolean("es_fijo");
                String metodoPago = rs.getString("metodo_pago");
                int idCategoriaBD = rs.getInt("idCategoria");
                movimiento = new Movimiento(idMovimiento, conceptoBD, cantidad, fecha, fijoBD, metodoPago, idCuenta, idCategoriaBD);
                movimiento.setNombreCategoria(rs.getString("nombreCategoria"));
                movimientos.add(movimiento);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return movimientos;
    }

    /**
     * Método con el que obtenemos los últimos movimientos de una cuenta (tabla rápida del Resumen)
     * @param idCuenta Id de la cuenta del usuario
     * @param limite Cuántos movimientos devolver (5 en el Resumen)
     * @return Devuelve una lista con los últimos movimientos, del más reciente al más antiguo
     */
    public List<Movimiento> getUltimos(int idCuenta, int limite) {
        Movimiento movimiento;
        List<Movimiento> movimientos = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_ULTIMOS)) {
            ps.setInt(1, idCuenta);
            ps.setInt(2, limite);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idMovimiento = rs.getInt("idMovimiento");
                String conceptoBD = rs.getString("concepto");
                double cantidad = rs.getDouble("cantidad");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                boolean fijoBD = rs.getBoolean("es_fijo");
                String metodoPago = rs.getString("metodo_pago");
                int idCategoriaBD = rs.getInt("idCategoria");
                movimiento = new Movimiento(idMovimiento, conceptoBD, cantidad, fecha, fijoBD, metodoPago, idCuenta, idCategoriaBD);
                movimiento.setNombreCategoria(rs.getString("nombreCategoria"));
                movimientos.add(movimiento);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return movimientos;
    }

    /**
     * Método con el que sumamos las cantidades de una cuenta por tipo de categoría
     * (tarjetas de Total Ingresos y Total Gastos)
     * @param idCuenta Id de la cuenta del usuario
     * @param tipo INGRESO o GASTO
     * @return Devuelve la suma total (0 si no hay movimientos, porque getDouble devuelve 0 cuando el valor es NULL)
     */
    public double getTotalPorTipo(int idCuenta, TipoCategoria tipo) {
        double total = 0;
        if (tipo != null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_TOTAL_POR_TIPO)) {
                ps.setInt(1, idCuenta);
                ps.setString(2, tipo.name());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    total = rs.getDouble(1);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return total;
    }

    /**
     * Método con el que buscamos un movimiento por su id
     * @param idMovimiento Id del movimiento a buscar
     * @return Devuelve todos los datos del movimiento buscado o null si no lo encuentra
     */
    public Movimiento findById(int idMovimiento) {
        Movimiento movimiento = null;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, idMovimiento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String concepto = rs.getString("concepto");
                double cantidad = rs.getDouble("cantidad");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                boolean esFijo = rs.getBoolean("es_fijo");
                String metodoPago = rs.getString("metodo_pago");
                int idCuenta = rs.getInt("idCuenta");
                int idCategoria = rs.getInt("idCategoria");
                movimiento = new Movimiento(idMovimiento, concepto, cantidad, fecha, esFijo, metodoPago, idCuenta, idCategoria);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return movimiento;
    }

    /**
     * Método con el que añadimos un movimiento y actualizamos el saldo de la cuenta en una única TRANSACCIÓN:
     * o se hacen las dos cosas o no se hace ninguna (si algo falla, rollback).
     * Control de integridad: datos obligatorios, cantidad mayor que 0, categoría existente y distinta de "Ahorro a Meta"
     * (esa solo la crea el flujo de aportaciones a metas) y el saldo de la cuenta nunca puede quedar negativo.
     * Si se añade, se rellena el id generado en el movimiento.
     * @param movimiento Movimiento que vamos a añadir
     * @return Devuelve false si no se ha añadido (datos no válidos o saldo insuficiente) o true si se ha añadido correctamente
     * @throws SQLException Si falla la transacción, después de haber hecho el rollback
     */
    public boolean add(Movimiento movimiento) throws SQLException {
        boolean added = false;
        if ((movimiento != null) && (movimiento.getConcepto() != null) && (!movimiento.getConcepto().isBlank())
                && (movimiento.getCantidad() > 0) && (movimiento.getFecha() != null)
                && (movimiento.getMetodoPago() != null) && (!movimiento.getMetodoPago().isBlank())
                && (movimiento.getIdCuenta() > 0) && (movimiento.getIdCategoria() > 0)) {
            Categoria categoria = this.categoriaDAO.findById(movimiento.getIdCategoria());

            if ((categoria != null) && (!CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(categoria.getNombre()))) {
                // Un gasto resta al saldo y un ingreso suma
                double efecto = movimiento.getCantidad();
                if (categoria.getTipo() == TipoCategoria.GASTO) {
                    efecto = -efecto;
                }
                Connection con = ConnectionBD.getConnection();
                try (PreparedStatement psSaldo = con.prepareStatement(SQL_UPDATE_SALDO);
                     PreparedStatement psMov = con.prepareStatement(SQL_ADD, Statement.RETURN_GENERATED_KEYS)) { // Cojo el ID del movimiento que acabo de generar al ejecutar el INSERT

                    con.setAutoCommit(false);

                    // Paso 1: actualizar el saldo (si quedara negativo, no cambia ninguna fila)
                    psSaldo.setDouble(1, efecto);
                    psSaldo.setInt(2, movimiento.getIdCuenta());
                    psSaldo.setDouble(3, efecto);

                    if (psSaldo.executeUpdate() == 1) {
                        // Paso 2: insertar el movimiento
                        psMov.setString(1, movimiento.getConcepto().trim());
                        psMov.setDouble(2, movimiento.getCantidad());
                        psMov.setDate(3, Date.valueOf(movimiento.getFecha()));
                        psMov.setBoolean(4, movimiento.isEsFijo());
                        psMov.setString(5, movimiento.getMetodoPago().trim());
                        psMov.setInt(6, movimiento.getIdCuenta());
                        psMov.setInt(7, movimiento.getIdCategoria());
                        psMov.executeUpdate();
                        ResultSet keys = psMov.getGeneratedKeys(); // Recogemos el ID generado
                        if (keys.next()) movimiento.setIdMovimiento(keys.getInt(1)); // Si MySQL ha generado un ID para el nuevo movimiento, lo leemos de la primera columna y se lo asignamos al objeto

                        con.commit();
                        added = true;
                    }
                    con.setAutoCommit(true);
                } catch (SQLException e) {
                    con.rollback();
                    con.setAutoCommit(true);
                    throw e;
                }
            }
        }
        return added;
    }

    /**
     * Método con el que actualizamos un movimiento y corregimos el saldo con la diferencia
     * (efecto nuevo - efecto antiguo), todo en una única TRANSACCIÓN.
     * Control de integridad: no se puede cambiar la cuenta, no se pueden tocar los movimientos de "Ahorro a Meta"
     * ni pasar un movimiento a esa categoría, y el saldo de la cuenta nunca puede quedar negativo.
     * @param movimiento Movimiento con los datos nuevos (con su id)
     * @return Devuelve false si no se ha actualizado (no existe, datos no válidos o saldo insuficiente) o true si se ha actualizado correctamente
     * @throws SQLException Si falla la transacción, después de haber hecho el rollback
     */
    public boolean update(Movimiento movimiento) throws SQLException {
        boolean updated = false;
        if ((movimiento != null) && (movimiento.getIdMovimiento() > 0) && (movimiento.getConcepto() != null)
                && (!movimiento.getConcepto().isBlank()) && (movimiento.getCantidad() > 0) && (movimiento.getFecha() != null)
                && (movimiento.getMetodoPago() != null) && (!movimiento.getMetodoPago().isBlank())
                && (movimiento.getIdCategoria() > 0)) {
            Movimiento anterior = findById(movimiento.getIdMovimiento());
            Categoria catNueva = this.categoriaDAO.findById(movimiento.getIdCategoria());

            if ((anterior != null) && (catNueva != null)) {
                Categoria catAnterior = this.categoriaDAO.findById(anterior.getIdCategoria());

                if ((catAnterior != null) && (!CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(catAnterior.getNombre()))
                        && (!CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(catNueva.getNombre()))) {
                    // Efecto del movimiento nuevo y del antiguo sobre el saldo
                    double efectoNuevo = movimiento.getCantidad();
                    if (catNueva.getTipo() == TipoCategoria.GASTO) {
                        efectoNuevo = -efectoNuevo;
                    }
                    double efectoAnterior = anterior.getCantidad();
                    if (catAnterior.getTipo() == TipoCategoria.GASTO) {
                        efectoAnterior = -efectoAnterior;
                    }
                    double diferencia = efectoNuevo - efectoAnterior;

                    Connection con = ConnectionBD.getConnection();
                    try (PreparedStatement psSaldo = con.prepareStatement(SQL_UPDATE_SALDO);
                         PreparedStatement psMov = con.prepareStatement(SQL_UPDATE)) {

                        con.setAutoCommit(false);

                        // Paso 1: corregir el saldo con la diferencia (si quedara negativo, no cambia ninguna fila)
                        psSaldo.setDouble(1, diferencia); // Es la cantidad que sumamos o restamos del saldo de la cuenta
                        psSaldo.setInt(2, anterior.getIdCuenta()); // Es el ID de la cuenta que vamos a modificar
                        psSaldo.setDouble(3, diferencia); // Es para que antes de aplicar los cambios el saldo no sea negativo

                        if (psSaldo.executeUpdate() == 1) {
                            // Paso 2: actualizar el movimiento
                            psMov.setString(1, movimiento.getConcepto().trim());
                            psMov.setDouble(2, movimiento.getCantidad());
                            psMov.setDate(3, Date.valueOf(movimiento.getFecha()));
                            psMov.setBoolean(4, movimiento.isEsFijo());
                            psMov.setString(5, movimiento.getMetodoPago().trim());
                            psMov.setInt(6, movimiento.getIdCategoria());
                            psMov.setInt(7, movimiento.getIdMovimiento());
                            psMov.executeUpdate();

                            con.commit();
                            updated = true;
                        }
                        con.setAutoCommit(true);
                    } catch (SQLException e) {
                        con.rollback();
                        con.setAutoCommit(true);
                        throw e;
                    }
                }
            }
        }
        return updated;
    }

    /**
     * Método con el que eliminamos un movimiento y devolvemos su efecto al saldo, todo en una única TRANSACCIÓN.
     * Control de integridad: no se pueden borrar los movimientos de "Ahorro a Meta" (descuadrarían la meta)
     * y el saldo de la cuenta nunca puede quedar negativo (por ejemplo, al borrar un ingreso que ya se ha gastado).
     * @param idMovimiento Id del movimiento a eliminar
     * @return Devuelve false si no se ha eliminado (no existe, no se puede borrar o saldo insuficiente) o true si se ha eliminado correctamente
     * @throws SQLException Si falla la transacción, después de haber hecho el rollback
     */
    public boolean delete(int idMovimiento) throws SQLException {
        boolean deleted = false;
        Movimiento anterior = findById(idMovimiento);

        if (anterior != null) {
            Categoria categoria = this.categoriaDAO.findById(anterior.getIdCategoria());

            if ((categoria != null) && (!CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(categoria.getNombre()))) {
                // Al borrar un gasto se devuelve el dinero y al borrar un ingreso se quita
                double devolucion = anterior.getCantidad();
                if (categoria.getTipo() == TipoCategoria.INGRESO) {
                    devolucion = -devolucion;
                }
                Connection con = ConnectionBD.getConnection();
                try (PreparedStatement psSaldo = con.prepareStatement(SQL_UPDATE_SALDO);
                     PreparedStatement psMov = con.prepareStatement(SQL_DELETE)) {

                    con.setAutoCommit(false);

                    // Paso 1: devolver el efecto al saldo (si quedara negativo, no cambia ninguna fila)
                    psSaldo.setDouble(1, devolucion);
                    psSaldo.setInt(2, anterior.getIdCuenta());
                    psSaldo.setDouble(3, devolucion);

                    if (psSaldo.executeUpdate() == 1) {
                        // Paso 2: borrar el movimiento
                        psMov.setInt(1, idMovimiento);
                        psMov.executeUpdate();

                        con.commit();
                        deleted = true;
                    }
                    con.setAutoCommit(true);
                } catch (SQLException e) {
                    con.rollback();
                    con.setAutoCommit(true);
                    throw e;
                }
            }
        }
        return deleted;
    }
}