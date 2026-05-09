module com.memory {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.memory.GUI to javafx.fxml;
    exports com.memory.GUI;
}
