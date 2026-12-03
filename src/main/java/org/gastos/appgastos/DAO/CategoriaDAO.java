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
    private static final String SQL_ADD = "INSERT INTO categoria (nombre, tipo) VALUES (?, ?)";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM categoria WHERE nombre = ? AND tipo = ? AND idCategoria <> ?";
    private static final String SQL_UPDATE = "UPDATE categoria SET nombre = ?, tipo = ? WHERE idCategoria = ?";
    private static final String SQL_COUNT_MOVIMIENTOS = "SELECT COUNT(*) FROM movimiento WHERE idCategoria = ?";
    private static final String SQL_DELETE = "DELETE FROM categoria WHERE idCategoria = ?";
    private static final String SQL_FIND_BY_TIPO = "SELECT idCategoria, nombre, tipo FROM categoria WHERE tipo = ? ORDER BY nombre";
    private static final String SQL_FIND_BY_NOMBRE = "SELECT idCategoria, nombre, tipo FROM categoria WHERE nombre = ? AND tipo = ?";


    /**
     * Lista todas las categorías del catálogo ordenadas por nombre.
     * @return Lista con todas las categorías (vacía si no hay ninguna)
     */
    public List<Categoria> findAll() {
        List<Categoria> categorias = new ArrayList<>();
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idCategoria = rs.getInt("idCategoria");
                String nombre = rs.getString("nombre");
                TipoCategoria tipo = TipoCategoria.valueOf(rs.getString("tipo"));
                Categoria categoria = new Categoria(idCategoria, nombre, tipo);
                categorias.add(categoria);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return categorias;
    }

    /**
     * Busca una categoría por su id.
     * @param idCategoria Id de la categoría que buscamos
     * @return La categoría encontrada o null si no existe
     */
    public Categoria findById(int idCategoria) {
        Categoria categoria = null;
        if (idCategoria > 0) {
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
        }
        return categoria;
    }

    /**
     * Inserta una categoría nueva. Nombre y tipo obligatorios
     * y no se permiten duplicados (nombre + tipo).
     * @param categoria Categoría que queremos añadir
     * @return true si se insertó, false si los datos no son válidos o ya existe
     */
    public boolean add(Categoria categoria) {
        boolean added = false;
        if (categoria != null && categoria.getNombre() != null && !categoria.getNombre().isBlank()
                && categoria.getTipo() != null
                && !existe(categoria.getNombre().trim(), categoria.getTipo(), 0)) {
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
     * Comprueba si ya hay otra categoría con el mismo nombre y tipo.
     * @param idExcluido Id que se ignora en la búsqueda (0 al insertar; el propio id al actualizar)
     */
    private boolean existe(String nombre, TipoCategoria tipo, int idExcluido) {
        boolean existe = false;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_EXISTE)) {
            ps.setString(1, nombre);
            ps.setString(2, tipo.name());
            ps.setInt(3, idExcluido);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                existe = rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return existe;
    }

    /**
     * Actualiza una categoría existente. No se puede tocar "Ahorro a Meta",
     * no se puede duplicar nombre + tipo y no se puede cambiar el tipo de una categoría con movimientos.
     * @param categoria Categoría con los datos nuevos (con su id)
     * @return true si se actualizó, false si no se cumplen las condiciones
     */
    public boolean update(Categoria categoria) {
        boolean updated = false;
        if (categoria != null && categoria.getIdCategoria() > 0
                && categoria.getNombre() != null && !categoria.getNombre().isBlank()
                && categoria.getTipo() != null) {
            Categoria actual = findById(categoria.getIdCategoria());
            if (actual != null
                    && !NOMBRE_AHORRO_META.equalsIgnoreCase(actual.getNombre())
                    && !existe(categoria.getNombre().trim(), categoria.getTipo(), categoria.getIdCategoria())
                    && !(actual.getTipo() != categoria.getTipo() && contarMovimientos(categoria.getIdCategoria()) > 0)) {
                try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_UPDATE)) {
                    ps.setString(1, categoria.getNombre().trim());
                    ps.setString(2, categoria.getTipo().name());
                    ps.setInt(3, categoria.getIdCategoria());
                    updated = ps.executeUpdate() > 0;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return updated;
    }

    /**
     * Cuenta los movimientos que pertenecen a una categoría.
     * @param idCategoria Id de la categoría
     * @return Número de movimientos
     */
    private int contarMovimientos(int idCategoria) {
        int total = 0;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_COUNT_MOVIMIENTOS)) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total = rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return total;
    }

    /**
     * Elimina una categoría. No se puede borrar "Ahorro a Meta"
     * ni una categoría que tenga movimientos asociados.
     * @param idCategoria Id de la categoría a eliminar
     * @return true si se eliminó, false si no existe o no se puede borrar
     */
    public boolean delete(int idCategoria) {
        boolean deleted = false;
        Categoria categoria = findById(idCategoria);
        if (categoria != null
                && !NOMBRE_AHORRO_META.equalsIgnoreCase(categoria.getNombre())
                && contarMovimientos(idCategoria) == 0) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_DELETE)) {
                ps.setInt(1, idCategoria);
                deleted = ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return deleted;
    }

    /**
     * Lista las categorías de un tipo concreto (INGRESO o GASTO).
     * @param tipo Tipo por el que filtramos
     * @return Lista de categorías de ese tipo (vacía si no hay o si el tipo es null)
     */
    public List<Categoria> getByTipo(TipoCategoria tipo) {
        List<Categoria> categorias = new ArrayList<>();
        if (tipo != null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_TIPO)) {
                ps.setString(1, tipo.name());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    int idCategoria = rs.getInt("idCategoria");
                    String nombre = rs.getString("nombre");
                    Categoria categoria = new Categoria(idCategoria, nombre, tipo);
                    categorias.add(categoria);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return categorias;
    }

    /**
     * Busca una categoría por nombre y tipo (esa pareja es única).
     * Sirve, por ejemplo, para localizar "Ahorro a Meta" de tipo GASTO.
     * @param nombre Nombre de la categoría
     * @param tipo Tipo de la categoría
     * @return La categoría encontrada o null si no existe
     */
    public Categoria findByNombre(String nombre, TipoCategoria tipo) {
        Categoria categoria = null;
        if (nombre != null && !nombre.isBlank() && tipo != null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_FIND_BY_NOMBRE)) {
                ps.setString(1, nombre.trim());
                ps.setString(2, tipo.name());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int idCategoria = rs.getInt("idCategoria");
                    categoria = new Categoria(idCategoria, nombre.trim(), tipo);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return categoria;
    }
}