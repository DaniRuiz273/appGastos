package org.gastos.appgastos.DAO;

import org.gastos.appgastos.dataAccess.ConnectionBD;
import org.gastos.appgastos.entity.Categoria;
import org.gastos.appgastos.entity.TipoCategoria;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {
    public static final String NOMBRE_AHORRO_META = "Ahorro a Meta";

    private static final String SQL_FIND_ALL = "SELECT idCategoria, nombre, tipo FROM categoria ORDER BY nombre";
    private static final String SQL_FIND_BY_ID = "SELECT idCategoria, nombre, tipo FROM categoria WHERE idCategoria = ?";
    private static final String SQL_FIND_BY_TIPO = "SELECT idCategoria, nombre, tipo FROM categoria WHERE tipo = ? ORDER BY nombre";
    private static final String SQL_FIND_BY_NOMBRE = "SELECT idCategoria, nombre, tipo FROM categoria WHERE nombre = ? AND tipo = ?";
    private static final String SQL_ADD = "INSERT INTO categoria (nombre, tipo) VALUES (?, ?)";
    private static final String SQL_UPDATE = "UPDATE categoria SET nombre = ?, tipo = ? WHERE idCategoria = ? AND nombre <> ?";
    private static final String SQL_DELETE = "DELETE FROM categoria WHERE idCategoria = ? AND nombre <> ?";
    private static final String SQL_COUNT_MOVIMIENTOS_TOTAL = "SELECT COUNT(*) FROM movimiento WHERE idCategoria = ?";
    private static final String SQL_COUNT_MOVIMIENTOS = "SELECT COUNT(*) FROM movimiento WHERE idCategoria = ? AND idCuenta = ?";

    /**
     * Método con el que listamos todas las categorías del catálogo
     * @return Devuelve una lista con todas las categorías ordenadas por nombre (vacía si no hay ninguna)
     */
    public List<Categoria> findAll() {
        Categoria categoria;
        List<Categoria> categorias = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_ALL)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idCategoria = rs.getInt("idCategoria");
                String nombre = rs.getString("nombre");
                TipoCategoria tipo = TipoCategoria.valueOf(rs.getString("tipo"));
                categoria = new Categoria(idCategoria, nombre, tipo);
                categorias.add(categoria);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return categorias;
    }

    /**
     * Método con el que buscamos una categoría por su id
     * @param idCategoria Id de la categoría a buscar
     * @return Devuelve todos los datos de la categoría buscada o null si no la encuentra
     */
    public Categoria findById(int idCategoria) {
        Categoria categoria = null;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, idCategoria);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String nombre = rs.getString("nombre");
                TipoCategoria tipo = TipoCategoria.valueOf(rs.getString("tipo"));
                categoria = new Categoria(idCategoria, nombre, tipo);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return categoria;
    }

    /**
     * Método con el que listamos las categorías de un tipo concreto
     * @param tipo Tipo por el que filtramos (INGRESO o GASTO)
     * @return Devuelve una lista con las categorías de ese tipo ordenadas por nombre (vacía si no hay ninguna)
     */
    public List<Categoria> getByTipo(TipoCategoria tipo) {
        Categoria categoria;
        List<Categoria> categorias = new ArrayList<>();
        if (tipo != null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_TIPO)) {
                ps.setString(1, tipo.name());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    int idCategoria = rs.getInt("idCategoria");
                    String nombre = rs.getString("nombre");
                    categoria = new Categoria(idCategoria, nombre, tipo);
                    categorias.add(categoria);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return categorias;
    }

    /**
     * Método con el que buscamos una categoría por su nombre y su tipo.
     * Sirve, por ejemplo, para localizar "Ahorro a Meta" de tipo GASTO.
     * @param nombre Nombre de la categoría
     * @param tipo Tipo de la categoría
     * @return Devuelve todos los datos de la categoría buscada o null si no la encuentra
     */
    public Categoria findByNombre(String nombre, TipoCategoria tipo) {
        Categoria categoria = null;
        if ((nombre != null) && (!nombre.isBlank()) && (tipo != null)) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_NOMBRE)) {
                ps.setString(1, nombre.trim());
                ps.setString(2, tipo.name());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int idCategoria = rs.getInt("idCategoria");
                    String nombreBD = rs.getString("nombre");
                    categoria = new Categoria(idCategoria, nombreBD, tipo);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return categoria;
    }

    /**
     * Método con el que añadimos una nueva categoría.
     * nombre y tipo obligatorios y no se permiten duplicados (nombre + tipo).
     * @param categoria Categoría que vamos a añadir
     * @return Devuelve false si no se ha añadido o true si se ha añadido correctamente
     */
    public boolean add(Categoria categoria) {
        boolean added = false;
        if ((categoria != null) && (categoria.getNombre() != null) && (!categoria.getNombre().isBlank())
                && (categoria.getTipo() != null)
                && (findByNombre(categoria.getNombre(), categoria.getTipo()) == null)) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_ADD)) {
                ps.setString(1, categoria.getNombre().trim());
                ps.setString(2, categoria.getTipo().name());
                added = ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return added;
    }

    /**
     * Método con el que actualizamos el nombre y el tipo de una categoría.
     * no se puede modificar "Ahorro a Meta", no se puede duplicar nombre + tipo
     * y no se puede cambiar el tipo de una categoría que ya tiene movimientos (descuadraría los saldos).
     * @param categoria Categoría con los datos nuevos (con su id)
     * @return Devuelve false si no se ha actualizado o true si se ha actualizado correctamente
     */
    public boolean update(Categoria categoria) {
        boolean updated = false;
        if ((categoria != null) && (categoria.getIdCategoria() > 0) && (categoria.getNombre() != null)
                && (!categoria.getNombre().isBlank()) && (categoria.getTipo() != null)) {
            Categoria repetida = findByNombre(categoria.getNombre(), categoria.getTipo());
            Categoria anterior = findById(categoria.getIdCategoria());
            if ((anterior != null) && ((repetida == null) || (repetida.getIdCategoria() == categoria.getIdCategoria()))
                    && ((anterior.getTipo() == categoria.getTipo()) || (contarMovimientos(categoria.getIdCategoria()) == 0))) {
                try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_UPDATE)) {
                    ps.setString(1, categoria.getNombre().trim());
                    ps.setString(2, categoria.getTipo().name());
                    ps.setInt(3, categoria.getIdCategoria());
                    ps.setString(4, NOMBRE_AHORRO_META);
                    updated = ps.executeUpdate() > 0;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return updated;
    }

    /**
     * Método con el que eliminamos una categoría.
     * Control de integridad: no se puede borrar "Ahorro a Meta" ni una categoría que tenga movimientos asociados.
     * @param idCategoria Id de la categoría a eliminar
     * @return Devuelve false si no se ha eliminado o true si se ha eliminado correctamente
     */
    public boolean delete(int idCategoria) {
        boolean deleted = false;
        if ((idCategoria > 0) && (contarMovimientos(idCategoria) == 0)) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_DELETE)) {
                ps.setInt(1, idCategoria);
                ps.setString(2, NOMBRE_AHORRO_META);
                deleted = ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return deleted;
    }

    /**
     * Método con el que contamos los movimientos de una cuenta que pertenecen a una categoría
     * (para el contador de la pantalla de Categorías)
     * @param idCategoria Id de la categoría
     * @param idCuenta Id de la cuenta del usuario
     * @return Devuelve el número de movimientos (0 si no tiene ninguno)
     */
    public int contarMovimientos(int idCategoria, int idCuenta) {
        int total = 0;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_COUNT_MOVIMIENTOS)) {
            ps.setInt(1, idCategoria);
            ps.setInt(2, idCuenta);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return total;
    }

    /**
     * Método con el que contamos todos los movimientos que pertenecen a una categoría (de todas las cuentas).
     * Lo usan update y delete para el control de integridad.
     * @param idCategoria Id de la categoría
     * @return Devuelve el número de movimientos (0 si no tiene ninguno)
     */
    public int contarMovimientos(int idCategoria) {
        int total = 0;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_COUNT_MOVIMIENTOS_TOTAL)) {
            ps.setInt(1, idCategoria);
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