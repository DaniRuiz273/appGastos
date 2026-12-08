package org.gastos.appgastos.DAO;

import org.gastos.appgastos.dataAccess.ConnectionBD;
import org.gastos.appgastos.entity.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

public class UsuarioDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM usuario";
    private static final String SQL_GET_BY_ID = "SELECT * FROM usuario WHERE idUsuario = ?";
    private static final String SQL_GET_BY_EMAIL = "SELECT * FROM usuario WHERE email = ?";
    private static final String SQL_LOGIN = "SELECT * FROM usuario WHERE email = ? AND password = ?";
    private static final String SQL_SAVE = "INSERT INTO usuario (nombre, email, password) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE usuario SET nombre = ?, email = ?, password = ? WHERE idUsuario = ?";
    private static final String SQL_DELETE = "DELETE FROM usuario WHERE idUsuario = ?";

    /**
     * método que sirve para obtener todos los usuarios de la base de datos.
     * @return
     * @throws SQLException
     */
    public List<Usuario> getAll() throws SQLException {
        List<Usuario> resultado = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getInt("idUsuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("password")
                );
                resultado.add(usuario);
            }
        }
        return resultado;
    }

    /**
     * método que sirvepara buscar a un usuario por su ID
     * @param idUsuario
     * @return
     * @throws SQLException
     */
    public Usuario getByID(int idUsuario) throws SQLException {
        Usuario resultado = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resultado = new Usuario(
                        rs.getInt("idUsuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("password")
                );
            }
        }
        return resultado;
    }

    /**
     * método que sirve para obtener a un usuario por su Email.
     * @param email
     * @return
     * @throws SQLException
     */
    public Usuario getByEmail(String email) throws SQLException {
        Usuario resultado = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_EMAIL)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resultado = new Usuario(
                        rs.getInt("idUsuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("password")
                );
            }
        }
        return resultado;
    }

    /**
     * método que nos comprueba si los datos que hemos puesto al intentar iniciar sesión son correctos, si no lo son, nos devuelve null.
     * @param email
     * @param password
     * @return
     * @throws SQLException
     */
    public Usuario login(String email, String password) throws SQLException {
        Usuario resultado = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_LOGIN)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resultado = new Usuario(
                        rs.getInt("idUsuario"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("password")
                );
            }
        }
        return resultado;
    }

    /**
     * método que sirve para guardar un usuario nuevo.
     * @param u
     * @return
     * @throws SQLException
     */
    public boolean save(Usuario u) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * método que sirve para actualizar/modificar un usuario que ya existe.
     * @param u
     * @return
     * @throws SQLException
     */
    public boolean update(Usuario u) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            ps.setInt(4, u.getIdUsuario());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * método que sirve para eliminar a un usuario.
     * @param u
     * @return
     * @throws SQLException
     */
    public boolean delete(Usuario u) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, u.getIdUsuario());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Crea un usuario y su cuenta a la vez. Si falla alguna de las dos inserciones,
     * no se guarda ninguna (rollback).
     * @param u
     * @param saldoInicial
     * @return
     */
    public boolean registrar(Usuario u, double saldoInicial) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }
        try {
            conn.setAutoCommit(false);
            int idUsuario = 0;
            try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u.getNombre());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getPassword());
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    idUsuario = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO cuenta (saldo_actual, idUsuario) VALUES (?, ?)")) {
                ps.setDouble(1, saldoInicial);
                ps.setInt(2, idUsuario);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}