module com.duoc.tallermecanico {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens com.duoc.tallermecanico to javafx.fxml;
    opens com.duoc.tallermecanico.controller to javafx.fxml;
    opens com.duoc.tallermecanico.model to javafx.base; //

    exports com.duoc.tallermecanico;
    exports com.duoc.tallermecanico.controller;
}