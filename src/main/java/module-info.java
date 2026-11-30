
module com.md {

    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.md to javafx.fxml;

    exports com.md;
}
