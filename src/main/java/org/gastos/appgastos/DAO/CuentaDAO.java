package org.gastos.appgastos.DAO;

import org.gastos.appgastos.dataAccess.ConnectionBD;
import org.gastos.appgastos.entity.Cuenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM cuenta";
    private static final String SQL_GET_BY_ID = "SELECT * FROM cuenta WHERE idCuenta = ?";
    private static final String SQL_GET_BY_USUARIO = "SELECT * FROM cuenta WHERE idUsuario = ?";
    private static final String SQL_SAVE = "INSERT INTO cuenta (saldo_actual, idUsuario) VALUES (?, ?)";
    private static final String SQL_UPDATE = "UPDATE cuenta SET saldo_actual = ?, idUsuario = ? WHERE idCuenta = ?";
    private static final String SQL_DELETE = "DELETE FROM cuenta WHERE idCuenta = ?";

    /**
     * método igual que el de UsuarioDAO, pero este lo hace con las cuentas en vez de con los usuarios.
     * @return
     * @throws SQLException
     */
    public List<Cuenta> getAll() throws SQLException {
        List<Cuenta> resultado = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cuenta cuenta = new Cuenta(
                        rs.getInt("idCuenta"),
                        rs.getDouble("saldo_actual"),
                        rs.getInt("idUsuario")
                );
                resultado.add(cuenta);
            }
        }
        return resultado;
    }

    /**
     * método que nos busca una cuenta por su ID
     * @param idCuenta
     * @return
     * @throws SQLException
     */
    public Cuenta getByID(int idCuenta) throws SQLException {
        Cuenta resultado = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idCuenta);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resultado = new Cuenta(
                        rs.getInt("idCuenta"),
                        rs.getDouble("saldo_actual"),
                        rs.getInt("idUsuario")
                );
            }
        }
        return resultado;
    }

    /**
     * método que sirve para encontrar la cuenta que pertenece a un Usuario determinado.
     * @param idUsuario
     * @return
     * @throws SQLException
     */
    public Cuenta getByUsuario(int idUsuario) throws SQLException {
        Cuenta resultado = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_USUARIO)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resultado = new Cuenta(
                        rs.getInt("idCuenta"),
                        rs.getDouble("saldo_actual"),
                        rs.getInt("idUsuario")
                );
            }
        }
        return resultado;
    }

    /**
     * método que sirve para crear una cuenta nueva.
     * @param c
     * @return
     * @throws SQLException
     */
    public boolean save(Cuenta c) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setDouble(1, c.getSaldoActual());
            ps.setInt(2, c.getIdUsuario());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * método para modificar una cuenta ya existente.
     * @param c
     * @return
     * @throws SQLException
     */
    public boolean update(Cuenta c) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setDouble(1, c.getSaldoActual());
            ps.setInt(2, c.getIdUsuario());
            ps.setInt(3, c.getIdCuenta());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * método que sirve para eliminar una cuenta ya existente.
     * @param c
     * @return
     * @throws SQLException
     */
    public boolean delete(Cuenta c) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, c.getIdCuenta());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }
}
