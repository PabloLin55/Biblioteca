package org.example.biblioteca;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import Entities.Libro;
import Entities.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.Query;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ControllerAdministradorLibros {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button botonRegistrar;

    @FXML
    private Button botonVolver;

    @FXML
    private Label mensajeFaltaAutor;

    @FXML
    private Label mensajeFaltaISBN;

    @FXML
    private Label mensajeFaltaNombre;

    @FXML
    private Label mensajeISBNFormato;
    @FXML
    private Label mensajeRegistro;

    @FXML
    private TextField textFieldAutor;

    @FXML
    private TextField textFieldISBN;

    @FXML
    private TextField textFieldTitulo;
    EntityManager em;
    List<Libro> libros;

    @FXML
    void registrarLibro(ActionEvent event) {
        mensajeISBNFormato.setText("");
        mensajeFaltaISBN.setText("");
        mensajeFaltaNombre.setText("");
        mensajeFaltaAutor.setText("");
        mensajeRegistro.setText("");

        if (textFieldISBN.getText().isBlank()) {
            mensajeFaltaISBN.setText("El ISBN no puede estar vacio");
        } else if (!textFieldISBN.getText().matches("^978\\d{10}$")) {
            mensajeISBNFormato.setText("El ISBN debe tener 13 dígitos y empezar por 978");
        } else {
            boolean existeISBN = false;
            for (Libro libro : libros) {
                if (libro.getIsbn().equals(textFieldISBN.getText())) {existeISBN = true;}
            }
            if (existeISBN) {
                mensajeISBNFormato.setText("El ISBN ya existe. Introduce otro.");
            }
        }
        if (textFieldTitulo.getText().isBlank()) {
            mensajeFaltaNombre.setText("El título no puede estar vacio");
        }
        if (textFieldAutor.getText().isBlank()) {
            mensajeFaltaAutor.setText("El autor no puede estar vacio");
        }
        if (mensajeISBNFormato.getText().isBlank() && mensajeFaltaISBN.getText().isBlank() && mensajeFaltaNombre.getText().isBlank() && mensajeFaltaAutor.getText().isBlank()) {
            Libro libro = new Libro(textFieldISBN.getText(), textFieldTitulo.getText(), textFieldAutor.getText());
            em.getTransaction().begin();
            em.persist(libro);
            em.getTransaction().commit();
            mensajeRegistro.setText("Libro registrado exitósamente");
            libros.add(libro);
        }
    }

    @FXML
    void volver(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("bibliotecaPaginaAdministrador.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) botonVolver.getScene().getWindow();
        stage.setScene(scene);
    }

    @FXML
    void initialize() {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca2");
        em = emf.createEntityManager();
        Query query = em.createQuery("SELECT l FROM Libro l");
        libros = (List<Libro>) query.getResultList();

    }

}
