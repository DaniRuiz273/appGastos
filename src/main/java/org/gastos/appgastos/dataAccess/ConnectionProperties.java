package org.gastos.appgastos.dataAccess;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;

/**
 * Clase que representa las propiedades de configuración para la conexión a la base de datos.
 * Permite almacenar las credenciales y parámetros de red, facilitando su serialización
 * y deserialización en archivos XML mediante JAXB.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="connection")
public class ConnectionProperties implements Serializable {
    private String server;
    private String port;
    private String dataBase;
    private String user;
    private String password;

    /**
     * Constructor parametrizado para inicializar todas las propiedades de la conexión.
     * @param server Dirección IP o dominio del servidor de la base de datos
     * @param password Contraseña de acceso del usuario
     * @param user Nombre del usuario de la base de datos
     * @param dataBase Nombre de la base de datos a la que conectarse
     * @param port Puerto de escucha del servicio de base de datos
     */
    public ConnectionProperties(String server, String password, String user, String dataBase, String port) {
        this.server = server;
        this.password = password;
        this.user = user;
        this.dataBase = dataBase;
        this.port = port;
    }

    /**
     * Constructor vacío requerido por el framework JAXB para permitir
     * la reconstrucción del objeto desde el archivo XML.
     */
    public ConnectionProperties () {}

    /**
     * Obtiene el nombre de usuario configurado para la base de datos.
     * @return Cadena de texto con el nombre de usuario
     */
    public String getUser() {
        return user;
    }

    /**
     * Obtiene la contraseña configurada para la base de datos.
     * @return Cadena de texto con la contraseña
     */
    public String getPassword() {
        return password;
    }

    /**
     * Construye y devuelve la cadena de conexión (URL) necesaria para el driver JDBC de MySQL.
     * Junta el servidor, el puerto y el nombre de la base de datos en el formato estándar.
     * @return Cadena de texto con la URL de conexión completa
     */
    public String getURL (){
        return "jdbc:mysql://" + this.server + ":" + this.port + "/" + this.dataBase;
    }
}