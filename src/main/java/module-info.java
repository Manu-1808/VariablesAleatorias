module variables.variablesaleatorias {
    requires javafx.controls;
    requires javafx.fxml;


    opens variables.variablesaleatorias to javafx.fxml;
    exports variables.variablesaleatorias;
    exports variables.logica;
    opens variables.logica to javafx.fxml;
}