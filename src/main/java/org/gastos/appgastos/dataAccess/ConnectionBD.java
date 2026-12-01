package org.gastos.appgastos.dataAccess;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase que gestiona la conexión con la base de datos utilizando el patrón Singleton.
 * Se encarga de leer la configuración desde un archivo XML externo y mantener una
 * única instancia de la conexión activa para toda la aplicación.
 */
public class ConnectionBD {
    private static final String FILE = "src/connection.xml";
    private static Connection con;
    private static ConnectionBD _instance;

    /**
     * Constructor privado que inicializa la conexión a la base de datos.
     * Lee las propiedades de conexión desde el archivo XML de configuración
     * e intenta establecer el enlace mediante el DriverManager de JDBC.
     */
    private ConnectionBD (){
        // Leo del connection.xml los datos para la conexión
        ConnectionProperties properties = XMLManager.readXML(new ConnectionProperties(), FILE);
        try{
            con = DriverManager.getConnection(properties.getURL(), properties.getUser(), properties.getPassword());
        } catch (SQLException e) {
            System.err.println("ConnectionBD: " + e.getMessage());
            con = null;
        }
    }

    /**
     * Obtiene la instancia activa de la conexión a la base de datos.
     * Si la clase aún no ha sido instanciada, crea el objeto único llamando
     * al constructor privado (inicialización diferida o Lazy Initialization).
     * @return Objeto Connection activo para realizar consultas SQL, o null si la conexión falló
     */
    public static Connection getConnection () {
        if (_instance == null){
            _instance = new ConnectionBD();
        }
        return con;
    }
}