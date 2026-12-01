package org.gastos.appgastos.dataAccess;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import java.io.File;

public class XMLManager {
    /**
     * Método que exporta un objeto de cualquier clase a un archivo en formato XML (Marshalling).
     * Configura la salida en codificación UTF-8 y aplica formato legible al documento.
     * @param c Objeto que se desea serializar y guardar en el archivo XML
     * @param filename Ruta y nombre del archivo XML que se va a crear o sobreescribir
     * @return Devuelve true si el archivo se generó correctamente, o false si ocurrió un error en el proceso
     */
    public static <T> boolean writeXML(T c,String filename){
        boolean result=false;
        JAXBContext context;
        try{
            context = JAXBContext.newInstance(c.getClass());
            Marshaller m = context.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT,true);
            m.setProperty(Marshaller.JAXB_ENCODING,"UTF-8");
            m.marshal(c,new File(filename));
            result=true;
        } catch (JAXBException e) {
            System.err.println("XMLManager.witeXML: " + e.getMessage());
        }
        return result;
    }

    /**
     * Importa y reconstruye un objeto Java a partir de un archivo XML (Unmarshalling).
     * @param c Objeto del tipo esperado que sirve de plantilla para instanciar la clase correspondiente
     * @param filename Ruta y nombre del archivo XML que se desea leer
     * @return Devuelve el objeto reconstruido con los datos del XML, o el objeto original si el proceso falla
     */
    public static<T> T readXML(T c,String filename){
        T result = c;
        JAXBContext context;
        try{
            context = JAXBContext.newInstance(c.getClass());
            Unmarshaller um = context.createUnmarshaller();
            result = (T) um.unmarshal(new File(filename));
        } catch (JAXBException e) {
            System.err.println("XMLManager.readXML: " + e.getMessage());
        }
        return result;
    }
}