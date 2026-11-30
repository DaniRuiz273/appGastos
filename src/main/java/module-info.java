module org.gastos.appgastos {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.gastos.appgastos to javafx.fxml;
    exports org.gastos.appgastos;
}