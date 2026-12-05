package org.gastos.appgastos.utils;

import org.gastos.appgastos.controllers.PrincipalController;
import org.gastos.appgastos.entity.Cuenta;
import org.gastos.appgastos.entity.Usuario;

/**
 * Guarda los datos de la sesión iniciada: el usuario, su cuenta y el controlador
 * de la ventana principal. El saldo NO se guarda aquí; se lee siempre de la base de datos.
 */
public class Sesion {
    private static Usuario usuario;
    private static Cuenta cuenta;
    private static PrincipalController principal;

    public static Usuario getUsuario() {
        return usuario;
    }

    public static void setUsuario(Usuario usuario) {
        Sesion.usuario = usuario;
    }

    public static Cuenta getCuenta() {
        return cuenta;
    }

    public static void setCuenta(Cuenta cuenta) {
        Sesion.cuenta = cuenta;
    }

    public static PrincipalController getPrincipal() {
        return principal;
    }

    public static void setPrincipal(PrincipalController principal) {
        Sesion.principal = principal;
    }

    /**
     * Vacía la sesión. Se llama al pulsar "Salir".
     */
    public static void cerrar() {
        usuario = null;
        cuenta = null;
        principal = null;
    }
}
