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
import java.util.ArrayList;
import java.util.List;

public class MovimientoDAO {
    private static final String SQL_FILTRAR_BASE =  "SELECT m.*, c.nombre AS nombreCategoria FROM movimiento m " +
                                                    "JOIN categoria c ON m.idCategoria = c.idCategoria WHERE m.idCuenta = ?";
    private static final String SQL_FIND_BY_ID = "SELECT * FROM movimiento WHERE idMovimiento = ?";
    private static final String SQL_TOTAL_POR_TIPO = "SELECT COALESCE(SUM(m.cantidad), 0) FROM movimiento m " +
                                                    "JOIN categoria c ON m.idCategoria = c.idCategoria WHERE m.idCuenta = ? AND c.tipo = ?";
    private static final String SQL_ADD = "INSERT INTO movimiento (concepto, cantidad, fecha, es_fijo, metodo_pago, idCuenta, idCategoria) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE movimiento SET concepto = ?, cantidad = ?, fecha = ?, es_fijo = ?, metodo_pago = ?, idCategoria = ? WHERE idMovimiento = ?";
    private static final String SQL_DELETE = "DELETE FROM movimiento WHERE idMovimiento = ?";
    private static final String SQL_UPDATE_SALDO = "UPDATE cuenta SET saldo_actual = saldo_actual + ? WHERE idCuenta = ?";

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    /**
     * Lista los movimientos de una cuenta con filtros opcionales (JOIN con categoria).
     * Un filtro a null significa "sin filtrar por eso". Con todos a null devuelve todos los movimientos.
     * @param idCuenta Cuenta del usuario
     * @param concepto Texto que debe contener el concepto
     * @param tipo INGRESO o GASTO
     * @param idCategoria Categoría concreta
     * @param esFijo true = solo fijos, false = solo puntuales
     * @return Movimientos ordenados del más reciente al más antiguo
     */
    public List<Movimiento> filtrar(int idCuenta, String concepto, TipoCategoria tipo, Integer idCategoria, Boolean esFijo) {
        List<Movimiento> movimientos = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SQL_FILTRAR_BASE);
        List<Object> parametros = new ArrayList<>();
        parametros.add(idCuenta);
        if (concepto != null && !concepto.isBlank()) {
            sql.append(" AND m.concepto LIKE ?");
            parametros.add("%" + concepto.trim() + "%");
        }
        if (tipo != null) {
            sql.append(" AND c.tipo = ?");
            parametros.add(tipo.name());
        }
        if (idCategoria != null) {
            sql.append(" AND m.idCategoria = ?");
            parametros.add(idCategoria);
        }
        if (esFijo != null) {
            sql.append(" AND m.es_fijo = ?");
            parametros.add(esFijo);
        }
        sql.append(" ORDER BY m.fecha DESC, m.idMovimiento DESC");
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Movimiento movimiento = new Movimiento(rs.getInt("idMovimiento"), rs.getString("concepto"),
                        rs.getDouble("cantidad"), rs.getDate("fecha").toLocalDate(), rs.getBoolean("es_fijo"),
                        rs.getString("metodo_pago"), idCuenta, rs.getInt("idCategoria"));
                movimiento.setNombreCategoria(rs.getString("nombreCategoria"));
                movimientos.add(movimiento);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return movimientos;
    }

    /**
     * Últimos movimientos de una cuenta (tabla rápida del Resumen).
     * @param idCuenta Cuenta del usuario
     * @param limite Cuántos devolver (5 en el Resumen)
     */
    public List<Movimiento> getUltimos(int idCuenta, int limite) {
        return filtrar(idCuenta, null, null, null, null).stream().limit(limite).toList();
    }

    /**
     * Suma de las cantidades de una cuenta por tipo de categoría (tarjetas Total Ingresos / Total Gastos).
     * @return Suma total, 0 si no hay movimientos
     */
    public double getTotalPorTipo(int idCuenta, TipoCategoria tipo) {
        double total = 0;
        if (idCuenta > 0 && tipo != null) {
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
     * Busca un movimiento por su id.
     * @return El movimiento o null si no existe
     */
    public Movimiento findById(int idMovimiento) {
        Movimiento movimiento = null;
        if (idMovimiento > 0) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_ID)) {
                ps.setInt(1, idMovimiento);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    movimiento = new Movimiento(idMovimiento, rs.getString("concepto"), rs.getDouble("cantidad"),
                            rs.getDate("fecha").toLocalDate(), rs.getBoolean("es_fijo"), rs.getString("metodo_pago"),
                            rs.getInt("idCuenta"), rs.getInt("idCategoria"));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return movimiento;
    }

    /**
     * Inserta un movimiento y actualiza el saldo de la cuenta en la misma TRANSACCIÓN:
     * si falla cualquiera de los dos pasos se hace rollback y no cambia nada.
     * Integridad: datos obligatorios, cantidad > 0, categoría existente y distinta de "Ahorro a Meta"
     * (esa solo la crea el flujo de aportaciones a metas).
     * @return true si se insertó, false si los datos no son válidos
     */
    public boolean add(Movimiento movimiento) {
        boolean added = false;

        if (esValido(movimiento) && movimiento.getIdCuenta() > 0) {
            Categoria categoria = this.categoriaDAO.findById(movimiento.getIdCategoria());

            if (categoria != null && !esAhorroMeta(categoria)) {
                Connection con = ConnectionBD.getConnection();

                try (PreparedStatement psMov = con.prepareStatement(SQL_ADD);
                     PreparedStatement psSaldo = con.prepareStatement(SQL_UPDATE_SALDO)) {

                    con.setAutoCommit(false);
                    psMov.setString(1, movimiento.getConcepto().trim());
                    psMov.setDouble(2, movimiento.getCantidad());
                    psMov.setDate(3, Date.valueOf(movimiento.getFecha()));
                    psMov.setBoolean(4, movimiento.isEsFijo());
                    psMov.setString(5, movimiento.getMetodoPago().trim());
                    psMov.setInt(6, movimiento.getIdCuenta());
                    psMov.setInt(7, movimiento.getIdCategoria());
                    psMov.executeUpdate();

                    psSaldo.setDouble(1, efecto(categoria.getTipo(), movimiento.getCantidad()));
                    psSaldo.setInt(2, movimiento.getIdCuenta());
                    psSaldo.executeUpdate();

                    con.commit();
                    added = true;
                } catch (SQLException e) {
                    deshacer(con);
                    throw new RuntimeException(e);
                } finally {
                    restaurarAutoCommit(con);
                }
            }
        }
        return added;
    }

    /**
     * Actualiza un movimiento y corrige el saldo con la diferencia (nuevo efecto - antiguo efecto),
     * todo en una TRANSACCIÓN. No se puede cambiar la cuenta ni tocar movimientos de "Ahorro a Meta".
     * @return true si se actualizó, false si no existe o no cumple las reglas
     */
    public boolean update(Movimiento movimiento) {
        boolean updated = false;
        if (esValido(movimiento) && movimiento.getIdMovimiento() > 0) {
            Movimiento anterior = findById(movimiento.getIdMovimiento());

            Categoria catAnterior = (anterior != null) ? this.categoriaDAO.findById(anterior.getIdCategoria()) : null;
            Categoria catNueva = this.categoriaDAO.findById(movimiento.getIdCategoria());

            if (catAnterior != null && catNueva != null && !esAhorroMeta(catAnterior) && !esAhorroMeta(catNueva)) {
                double diferencia = efecto(catNueva.getTipo(), movimiento.getCantidad()) - efecto(catAnterior.getTipo(), anterior.getCantidad());
                Connection con = ConnectionBD.getConnection();

                try (PreparedStatement psMov = con.prepareStatement(SQL_UPDATE);
                     PreparedStatement psSaldo = con.prepareStatement(SQL_UPDATE_SALDO)) {

                    con.setAutoCommit(false);
                    psMov.setString(1, movimiento.getConcepto().trim());
                    psMov.setDouble(2, movimiento.getCantidad());
                    psMov.setDate(3, Date.valueOf(movimiento.getFecha()));
                    psMov.setBoolean(4, movimiento.isEsFijo());
                    psMov.setString(5, movimiento.getMetodoPago().trim());
                    psMov.setInt(6, movimiento.getIdCategoria());
                    psMov.setInt(7, movimiento.getIdMovimiento());
                    psMov.executeUpdate();

                    psSaldo.setDouble(1, diferencia);
                    psSaldo.setInt(2, anterior.getIdCuenta());
                    psSaldo.executeUpdate();

                    con.commit();
                    updated = true;
                } catch (SQLException e) {
                    deshacer(con);
                    throw new RuntimeException(e);
                } finally {
                    restaurarAutoCommit(con);
                }
            }
        }
        return updated;
    }

    /**
     * Elimina un movimiento y devuelve su efecto al saldo, todo en una TRANSACCIÓN.
     * No se pueden borrar movimientos de "Ahorro a Meta" (descuadrarían la meta).
     * @return true si se eliminó, false si no existe o no se puede borrar
     */
    public boolean delete(int idMovimiento) {
        boolean deleted = false;
        Movimiento anterior = findById(idMovimiento);

        Categoria categoria = (anterior != null) ? this.categoriaDAO.findById(anterior.getIdCategoria()) : null;

        if (categoria != null && !esAhorroMeta(categoria)) {
            Connection con = ConnectionBD.getConnection();

            try (PreparedStatement psMov = con.prepareStatement(SQL_DELETE);
                 PreparedStatement psSaldo = con.prepareStatement(SQL_UPDATE_SALDO)) {

                con.setAutoCommit(false);
                psMov.setInt(1, idMovimiento);
                psMov.executeUpdate();

                psSaldo.setDouble(1, -efecto(categoria.getTipo(), anterior.getCantidad()));
                psSaldo.setInt(2, anterior.getIdCuenta());
                psSaldo.executeUpdate();

                con.commit();
                deleted = true;
            } catch (SQLException e) {
                deshacer(con);
                throw new RuntimeException(e);
            } finally {
                restaurarAutoCommit(con);
            }
        }
        return deleted;
    }

    // ---------------------- Métodos privados ----------------------

    /** Datos obligatorios comunes a insertar y actualizar. */
    private boolean esValido(Movimiento m) {
        return m != null && m.getConcepto() != null && !m.getConcepto().isBlank()
                && m.getCantidad() > 0 && m.getFecha() != null
                && m.getMetodoPago() != null && !m.getMetodoPago().isBlank()
                && m.getIdCategoria() > 0;
    }

    /** Efecto de un movimiento en el saldo: los gastos restan y los ingresos suman. */
    private double efecto(TipoCategoria tipo, double cantidad) {
        return (tipo == TipoCategoria.GASTO) ? -cantidad : cantidad;
    }

    private boolean esAhorroMeta(Categoria categoria) {
        return CategoriaDAO.NOMBRE_AHORRO_META.equalsIgnoreCase(categoria.getNombre());
    }

    /** Deshace la transacción en curso. */
    private void deshacer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Devuelve la conexión compartida a su modo normal (la conexión es un Singleton, no se cierra). */
    private void restaurarAutoCommit(Connection con) {
        try {
            con.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}