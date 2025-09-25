module se223.chapter5part2 {
    requires javafx.controls;
    requires javafx.fxml;


    opens se223.chapter5part2 to javafx.fxml;
    exports se223.chapter5part2;
}