module cl.playsagame.playsagame {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.playsagame.playsagame to javafx.fxml;
    opens cl.playsagame.playsagame.controller to javafx.fxml;
    exports cl.playsagame.playsagame;
}