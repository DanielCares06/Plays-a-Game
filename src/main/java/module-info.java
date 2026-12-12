module cl.playsagame.playsagame {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.playsagame.playsagame to javafx.fxml;
    exports cl.playsagame.playsagame;
}