package org.gastos.appgastos.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Utils {

    /**
     * Método que valida que el email tenga un formato correcto.
     * Usa una expresión regular (regex) para comprobar que el email
     * tiene los caracteres permitidos.
     * @param email
     * @return
     */
    public static boolean emailValido(String email) {
        String regex = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}";
        return email.matches(regex);
    }

    /**
     * Método que convierte una contraseña en su hash SHA-256.
     * Siempre devuelve el mismo resultado para el mismo texto, y no se puede
     * volver atrás para obtener la contraseña original.
     * @param password
     * @return
     */
    public static String hashear(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder resultado = new StringBuilder();
            for (byte b : bytes) {
                resultado.append(String.format("%02x", b));
            }
            return resultado.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}