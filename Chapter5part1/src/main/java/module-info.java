module se223.chapter5part1 {
    requires javafx.controls;
    requires javafx.fxml;


    opens se223.chapter5part1 to javafx.fxml;
    exports se223.chapter5part1;
}