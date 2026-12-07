module org.gastos.appgastos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.xml.bind;

    opens org.gastos.appgastos to javafx.fxml;
    opens org.gastos.appgastos.controllers to javafx.fxml;
    opens org.gastos.appgastos.entity to javafx.base;
    opens org.gastos.appgastos.dataAccess to java.xml.bind;
    opens org.gastos.appgastos.controllers.formularios to javafx.fxml;

    exports org.gastos.appgastos;
    exports org.gastos.appgastos.dataAccess;
}