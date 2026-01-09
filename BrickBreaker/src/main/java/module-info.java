module com.miproyecto.brickbreaker {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.miproyecto.brickbreaker to javafx.fxml;
    exports com.miproyecto.brickbreaker;
}
