module org.example.biblioteca {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;


    opens org.example.biblioteca to javafx.fxml;
    opens Entities to org.hibernate.orm.core;

    exports org.example.biblioteca;
}