package org.gastos.appgastos.entity;

public class Usuario {
    private int idUsuario;
    private String nombre;
    private String email;
    private String password;

    /**
     * Constructor vacío. Útil para crear el objeto y rellenarlo después con los setters.
     */
    public Usuario() {}

    /**
     * Constructor sin id para registrar un usuario
     * (el id lo genera la base de datos al insertarlo).
     * @param nombre
     * @param email
     * @param password
     */
    public Usuario(String nombre, String email, String password) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }

    /**
     * Constructor completo, pensado para construir un usuario leído de la base de datos.
     * @param idUsuario
     * @param nombre
     * @param email
     * @param password
     */
    public Usuario(int idUsuario, String nombre, String email, String password) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }


    public int getIdUsuario() {
        return idUsuario;
    }


    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }


    public String getNombre() {
        return nombre;
    }


    public void setNombre(String nombre) {
        this.nombre = nombre;
    }


    public String getEmail() {
        return email;
    }


    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "idUsuario=" + idUsuario +
                ", nombre='" + nombre + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}