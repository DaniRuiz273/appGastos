package org.gastos.appgastos.DAO;

import org.gastos.appgastos.dataAccess.ConnectionBD;
import org.gastos.appgastos.entity.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    /**
     * Inserta un nuevo usuario en la base de datos.
     * Si la inserción es correcta, el identificador generado por la base de datos
     * se asigna al objeto recibido.
     * @param usuario Usuario a insertar (sin identificador)
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean insertar(Usuario usuario) {
        String sql = "INSERT INTO usuario (nombre, email, password) VALUES (?, ?, ?)";
        Connection con = ConnectionBD.getConnection();
        if (con == null) {
            return false;
        }
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPassword());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        usuario.setIdUsuario(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("UsuarioDAO.insertar: " + e.getMessage());
        }
        return false;
    }

    /**
     * Busca un usuario por su identificador.
     * @param idUsuario Identificador del usuario a buscar
     * @return El usuario encontrado, o null si no existe o si ocurre un error
     */
    public Usuario buscarPorId(int idUsuario) {
        String sql = "SELECT id_usuario, nombre, email, password FROM usuario WHERE id_usuario = ?";
        Connection con = ConnectionBD.getConnection();
        if (con == null) {
            return null;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("UsuarioDAO.buscarPorId: " + e.getMessage());
        }
        return null;
    }

    /**
     * Busca un usuario por su correo electrónico.
     * @param email Correo electrónico del usuario a buscar
     * @return El usuario encontrado, o null si no existe o si ocurre un error
     */
    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT id_usuario, nombre, email, password FROM usuario WHERE email = ?";
        Connection con = ConnectionBD.getConnection();
        if (con == null) {
            return null;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("UsuarioDAO.buscarPorEmail: " + e.getMessage());
        }
        return null;
    }

    /**
     * Comprueba las credenciales de un usuario para el inicio de sesión.
     * @param email Correo electrónico introducido
     * @param password Contraseña introducida
     * @return El usuario si las credenciales son correctas, o null en caso contrario
     */
    public Usuario validarLogin(String email, String password) {
        String sql = "SELECT id_usuario, nombre, email, password FROM usuario WHERE email = ? AND password = ?";
        Connection con = ConnectionBD.getConnection();
        if (con == null) {
            return null;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("UsuarioDAO.validarLogin: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene todos los usuarios registrados.
     * @return Lista con todos los usuarios (vacía si no hay ninguno o si ocurre un error)
     */
    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id_usuario, nombre, email, password FROM usuario";
        Connection con = ConnectionBD.getConnection();
        if (con == null) {
            return usuarios;
        }
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("UsuarioDAO.listarTodos: " + e.getMessage());
        }
        return usuarios;
    }

    /**
     * Actualiza los datos de un usuario existente (nombre, email y contraseña).
     * @param usuario Usuario con los datos nuevos y su identificador
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizar(Usuario usuario) {
        String sql = "UPDATE usuario SET nombre = ?, email = ?, password = ? WHERE id_usuario = ?";
        Connection con = ConnectionBD.getConnection();
        if (con == null) {
            return false;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPassword());
            ps.setInt(4, usuario.getIdUsuario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("UsuarioDAO.actualizar: " + e.getMessage());
        }
        return false;
    }

    /**
     * Elimina un usuario de la base de datos.
     * @param idUsuario Identificador del usuario a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminar(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE id_usuario = ?";
        Connection con = ConnectionBD.getConnection();
        if (con == null) {
            return false;
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("UsuarioDAO.eliminar: " + e.getMessage());
        }
        return false;
    }

    /**
     * Convierte la fila actual de un ResultSet en un objeto Usuario.
     * @param rs ResultSet posicionado en la fila a convertir
     * @return Objeto Usuario con los datos de la fila
     * @throws SQLException si ocurre un error al leer las columnas
     */
    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getString("password")
        );
    }
}