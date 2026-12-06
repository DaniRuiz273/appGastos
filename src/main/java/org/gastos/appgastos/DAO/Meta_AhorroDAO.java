package org.gastos.appgastos.DAO;

import org.gastos.appgastos.dataAccess.ConnectionBD;
import org.gastos.appgastos.entity.Aportacion_meta;
import org.gastos.appgastos.entity.Categoria;
import org.gastos.appgastos.entity.Meta_Ahorro;
import org.gastos.appgastos.entity.TipoCategoria;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Meta_AhorroDAO {
    private static final String METODO_PAGO_APORTACION = "Ahorro";

    private static final String SQL_FIND_BY_CUENTA = "SELECT idMeta, nombre, cantidad_objetivo, cantidad_actual, fecha_limite, idCuenta FROM meta_ahorro WHERE idCuenta = ? ORDER BY nombre";
    private static final String SQL_FIND_BY_ID = "SELECT idMeta, nombre, cantidad_objetivo, cantidad_actual, fecha_limite, idCuenta FROM meta_ahorro WHERE idMeta = ?";
    private static final String SQL_ADD = "INSERT INTO meta_ahorro (nombre, cantidad_objetivo, cantidad_actual, fecha_limite, idCuenta) VALUES (?, ?, 0, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE meta_ahorro SET nombre = ?, cantidad_objetivo = ?, fecha_limite = ? WHERE idMeta = ? AND idCuenta = ? AND cantidad_actual <= ?";
    private static final String SQL_DELETE = "DELETE FROM meta_ahorro WHERE idMeta = ? AND idCuenta = ?";
    private static final String SQL_COUNT_APORTACIONES = "SELECT COUNT(*) FROM aportacion_meta WHERE idMeta = ?";

    // Pasos de la aportación
    private static final String SQL_ADD_MOVIMIENTO = "INSERT INTO movimiento (concepto, cantidad, fecha, es_fijo, metodo_pago, idCuenta, idCategoria) VALUES (?, ?, ?, FALSE, ?, ?, ?)";
    private static final String SQL_RESTAR_SALDO = "UPDATE cuenta SET saldo_actual = saldo_actual - ? WHERE idCuenta = ? AND saldo_actual >= ?";
    private static final String SQL_ADD_APORTACION = "INSERT INTO aportacion_meta (idMovimiento, idMeta, cantidad_asignada) VALUES (?, ?, ?)";
    private static final String SQL_SUMAR_META = "UPDATE meta_ahorro SET cantidad_actual = cantidad_actual + ? WHERE idMeta = ? AND cantidad_actual + ? <= cantidad_objetivo";

    // Historial de aportaciones de una meta (JOIN entre aportacion_meta y movimiento)
    private static final String SQL_APORTACIONES =  "SELECT a.idMovimiento, a.idMeta, a.cantidad_asignada, m.fecha, m.concepto " +
                                                    "FROM aportacion_meta a JOIN movimiento m ON a.idMovimiento = m.idMovimiento " +
                                                    "WHERE a.idMeta = ? ORDER BY m.fecha DESC, m.idMovimiento DESC";

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    /**
     * Método con el que listamos las metas de ahorro de una cuenta
     * @param idCuenta Id de la cuenta del usuario
     * @return Devuelve una lista con las metas de la cuenta ordenadas por nombre (vacía si no tiene ninguna)
     */
    public List<Meta_Ahorro> findByCuenta(int idCuenta) {
        Meta_Ahorro meta;
        List<Meta_Ahorro> metas = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_CUENTA)) {
            ps.setInt(1, idCuenta);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idMeta = rs.getInt("idMeta");
                String nombre = rs.getString("nombre");
                double cantidadObjetivo = rs.getDouble("cantidad_objetivo");
                double cantidadActual = rs.getDouble("cantidad_actual");
                LocalDate fechaLimite = null;
                if (rs.getDate("fecha_limite") != null) {
                    fechaLimite = rs.getDate("fecha_limite").toLocalDate();
                }
                meta = new Meta_Ahorro(idMeta, nombre, cantidadObjetivo, cantidadActual, fechaLimite, idCuenta);
                metas.add(meta);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return metas;
    }

    /**
     * Método con el que buscamos una meta de ahorro por su id
     * @param idMeta Id de la meta a buscar
     * @return Devuelve todos los datos de la meta buscada o null si no la encuentra
     */
    public Meta_Ahorro findById(int idMeta) {
        Meta_Ahorro meta = null;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, idMeta);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String nombre = rs.getString("nombre");
                double cantidadObjetivo = rs.getDouble("cantidad_objetivo");
                double cantidadActual = rs.getDouble("cantidad_actual");
                LocalDate fechaLimite = null;
                if (rs.getDate("fecha_limite") != null) {
                    fechaLimite = rs.getDate("fecha_limite").toLocalDate();
                }
                int idCuenta = rs.getInt("idCuenta");
                meta = new Meta_Ahorro(idMeta, nombre, cantidadObjetivo, cantidadActual, fechaLimite, idCuenta);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return meta;
    }

    /**
     * Método con el que añadimos una nueva meta de ahorro a la cuenta indicada en la propia meta.
     * Siempre empieza con cantidad_actual = 0, porque el dinero solo entra con aportaciones.
     * cuenta y nombre obligatorios, objetivo mayor que 0 y fecha límite no pasada.
     * @param meta Meta que vamos a añadir
     * @return Devuelve false si no se ha añadido o true si se ha añadido correctamente
     */
    public boolean add(Meta_Ahorro meta) {
        boolean added = false;
        if ((meta != null) && (meta.getIdCuenta() > 0) && (meta.getNombre() != null) && (!meta.getNombre().isBlank())
                && (meta.getCantidadObjetivo() > 0)
                && ((meta.getFechaLimite() == null) || (!meta.getFechaLimite().isBefore(LocalDate.now())))) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_ADD)) {
                ps.setString(1, meta.getNombre().trim());
                ps.setDouble(2, meta.getCantidadObjetivo());
                if (meta.getFechaLimite() != null) {
                    ps.setDate(3, Date.valueOf(meta.getFechaLimite()));
                } else {
                    ps.setNull(3, Types.DATE);
                }
                ps.setInt(4, meta.getIdCuenta());
                added = ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return added;
    }

    /**
     * Método con el que actualizamos el nombre, el objetivo y la fecha límite de una meta (no toca la cantidad actual).
     * la meta debe ser de la cuenta indicada y el objetivo no puede quedar por debajo de lo ya ahorrado.
     * @param meta Meta con los datos nuevos (con su id y su cuenta)
     * @return Devuelve false si no se ha actualizado o true si se ha actualizado correctamente
     */
    public boolean update(Meta_Ahorro meta) {
        boolean updated = false;
        if ((meta != null) && (meta.getIdMeta() > 0) && (meta.getIdCuenta() > 0) && (meta.getNombre() != null)
                && (!meta.getNombre().isBlank()) && (meta.getCantidadObjetivo() > 0)) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_UPDATE)) {
                ps.setString(1, meta.getNombre().trim());
                ps.setDouble(2, meta.getCantidadObjetivo());
                if (meta.getFechaLimite() != null) {
                    ps.setDate(3, Date.valueOf(meta.getFechaLimite()));
                } else {
                    ps.setNull(3, Types.DATE);
                }
                ps.setInt(4, meta.getIdMeta());
                ps.setInt(5, meta.getIdCuenta());
                ps.setDouble(6, meta.getCantidadObjetivo());
                updated = ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return updated;
    }

    /**
     * Método con el que eliminamos una meta de ahorro de una cuenta.
     * no se puede borrar una meta con aportaciones, porque ese dinero ya se restó
     * del saldo de la cuenta y se perdería su rastro.
     * @param idMeta Id de la meta a eliminar
     * @param idCuenta Id de la cuenta a la que pertenece la meta
     * @return Devuelve false si no se ha eliminado o true si se ha eliminado correctamente
     */
    public boolean delete(int idMeta, int idCuenta) {
        boolean deleted = false;
        if ((idMeta > 0) && (idCuenta > 0) && (contarAportaciones(idMeta) == 0)) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_DELETE)) {
                ps.setInt(1, idMeta);
                ps.setInt(2, idCuenta);
                deleted = ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return deleted;
    }

    /**
     * Método con el que aportamos dinero a una meta de ahorro (flujo "Forma A"). Se hace en una única
     * TRANSACCIÓN con los 4 pasos, cada uno en su propio método:
     * 1. addMovimientoAportacion: inserta un MOVIMIENTO de tipo GASTO con la categoría "Ahorro a Meta".
     * 2. restarSaldo: resta la cantidad al saldo de la cuenta (solo si hay saldo suficiente).
     * 3. addAportacion: inserta la fila en APORTACION_META.
     * 4. sumarCantidad: suma la cantidad a la meta (sin superar el objetivo).
     * Si falla algún paso o no se cumple una condición, se hace rollback y no cambia nada.
     * @param idCuenta Id de la cuenta de la que sale el dinero
     * @param idMeta Id de la meta que recibe el dinero (debe ser de esa cuenta)
     * @param cantidad Cantidad a aportar (mayor que 0)
     * @return Devuelve false si no se ha podido aportar (saldo insuficiente, supera el objetivo, meta de otra cuenta...)
     *         o true si se ha aportado correctamente
     * @throws SQLException Si falla la transacción, después de haber hecho el rollback
     */
    public boolean aportar(int idCuenta, int idMeta, double cantidad) throws SQLException {
        boolean aportada = false;
        Meta_Ahorro meta = findById(idMeta);
        Categoria categoria = this.categoriaDAO.findByNombre(CategoriaDAO.NOMBRE_AHORRO_META, TipoCategoria.GASTO);

        if ((cantidad > 0) && (meta != null) && (meta.getIdCuenta() == idCuenta) && (categoria != null)) {
            Connection con = ConnectionBD.getConnection();
            try {
                con.setAutoCommit(false);

                // Paso 1: movimiento de tipo GASTO (devuelve su id, o 0 si no se ha insertado)
                int idMovimiento = addMovimientoAportacion(idCuenta, categoria.getIdCategoria(), meta.getNombre(), cantidad);

                // Pasos 2, 3 y 4: saldo de la cuenta, tabla intermedia y cantidad de la meta
                if ((idMovimiento > 0) && restarSaldo(idCuenta, cantidad)
                        && addAportacion(idMovimiento, idMeta, cantidad) && sumarCantidad(idMeta, cantidad)) {
                    con.commit();
                    aportada = true;
                } else {
                    con.rollback();
                }
                con.setAutoCommit(true);
            } catch (RuntimeException e) {
                con.rollback();
                con.setAutoCommit(true);
                throw e;
            }
        }
        return aportada;
    }

    /**
     * Paso 1 de aportar: inserta el movimiento de tipo GASTO de la aportación.
     * Solo debe usarse dentro de la transacción de aportar().
     * @param idCuenta Id de la cuenta de la que sale el dinero
     * @param idCategoria Id de la categoría "Ahorro a Meta"
     * @param nombreMeta Nombre de la meta, para el concepto del movimiento
     * @param cantidad Cantidad aportada
     * @return Devuelve el id del movimiento insertado o 0 si no se ha insertado
     */
    public int addMovimientoAportacion(int idCuenta, int idCategoria, String nombreMeta, double cantidad) {
        int idMovimiento = 0;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_ADD_MOVIMIENTO, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, "Aportación a meta: " + nombreMeta);
            ps.setDouble(2, cantidad);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.setString(4, METODO_PAGO_APORTACION);
            ps.setInt(5, idCuenta);
            ps.setInt(6, idCategoria);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                idMovimiento = keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return idMovimiento;
    }

    /**
     * Paso 2 de aportar: resta la cantidad al saldo de la cuenta, solo si hay saldo suficiente.
     * Solo debe usarse dentro de la transacción de aportar().
     * @param idCuenta Id de la cuenta
     * @param cantidad Cantidad a restar
     * @return Devuelve false si no hay saldo suficiente o true si se ha restado correctamente
     */
    public boolean restarSaldo(int idCuenta, double cantidad) {
        boolean restado = false;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_RESTAR_SALDO)) {
            ps.setDouble(1, cantidad);
            ps.setInt(2, idCuenta);
            ps.setDouble(3, cantidad);
            restado = ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return restado;
    }

    /**
     * Paso 3 de aportar: inserta la fila en la tabla intermedia APORTACION_META.
     * Solo debe usarse dentro de la transacción de aportar().
     * @param idMovimiento Id del movimiento de la aportación
     * @param idMeta Id de la meta que recibe el dinero
     * @param cantidad Cantidad asignada a la meta
     * @return Devuelve false si no se ha insertado o true si se ha insertado correctamente
     */
    public boolean addAportacion(int idMovimiento, int idMeta, double cantidad) {
        boolean added = false;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_ADD_APORTACION)) {
            ps.setInt(1, idMovimiento);
            ps.setInt(2, idMeta);
            ps.setDouble(3, cantidad);
            added = ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return added;
    }

    /**
     * Paso 4 de aportar: suma la cantidad a cantidad_actual de la meta, sin superar su objetivo.
     * Solo debe usarse dentro de la transacción de aportar().
     * @param idMeta Id de la meta
     * @param cantidad Cantidad a sumar
     * @return Devuelve false si se supera el objetivo o true si se ha sumado correctamente
     */
    public boolean sumarCantidad(int idMeta, double cantidad) {
        boolean sumado = false;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_SUMAR_META)) {
            ps.setDouble(1, cantidad);
            ps.setInt(2, idMeta);
            ps.setDouble(3, cantidad);
            sumado = ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return sumado;
    }

    /**
     * Método con el que obtenemos el historial de aportaciones de una meta (JOIN entre APORTACION_META y MOVIMIENTO,
     * para mostrar la fecha y el concepto de cada aportación)
     * @param idMeta Id de la meta
     * @return Devuelve una lista con las aportaciones de la más reciente a la más antigua (vacía si no tiene ninguna)
     */
    public List<Aportacion_meta> getAportaciones(int idMeta) {
        Aportacion_meta aportacion;
        List<Aportacion_meta> aportaciones = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_APORTACIONES)) {
            ps.setInt(1, idMeta);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idMovimiento = rs.getInt("idMovimiento");
                double cantidadAsignada = rs.getDouble("cantidad_asignada");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                String concepto = rs.getString("concepto");
                aportacion = new Aportacion_meta(idMovimiento, idMeta, cantidadAsignada);
                aportacion.setFecha(fecha);
                aportacion.setConcepto(concepto);
                aportaciones.add(aportacion);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return aportaciones;
    }

    /**
     * Método con el que contamos las aportaciones que ha recibido una meta (para el control de integridad de delete)
     * @param idMeta Id de la meta
     * @return Devuelve el número de aportaciones (0 si no tiene ninguna)
     */
    public int contarAportaciones(int idMeta) {
        int total = 0;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_COUNT_APORTACIONES)) {
            ps.setInt(1, idMeta);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return total;
    }
}