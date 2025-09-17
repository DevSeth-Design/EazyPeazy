module com.eazypeazy {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.eazypeazy to javafx.fxml;
    exports com.eazypeazy;
}
