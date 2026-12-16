module cl.duoc.eftgimnasiovitale {

    //Controles
    requires javafx.controls;

    //Permite cargar FXL
    requires javafx.fxml;

    //Permite usar SQL
    requires java.sql;

    //Permite vincular controladores con FXML
    opens cl.duoc.eftgimnasiovitale to javafx.fxml;
    opens cl.duoc.eftgimnasiovitale.controller to javafx.fxml;

    //Permite a JavaFX y a Gson leer/escribir objetos por reflexión
    //Da permiso a javafx.base para leer métodos get del paquete model al rellenar las columnas de la TableView usando  PropertyValueFactory
    opens cl.duoc.eftgimnasiovitale.model to javafx.base;

    exports cl.duoc.eftgimnasiovitale;
}