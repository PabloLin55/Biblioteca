package org.example.biblioteca;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ControllerCrearCuenta {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button botonCrearCuenta;

    @FXML
    private ComboBox<String> comboBoxTipo;

    @FXML
    private Label mensajeDNIFormato;

    @FXML
    private Label mensajeFaltaContrasena;

    @FXML
    private Label mensajeFaltaDNI;

    @FXML
    private Label mensajeFaltaEmail;

    @FXML
    private Label mensajeFaltaNombre;

    @FXML
    private Label mensajeFaltaTipo;

    @FXML
    private TextField textFieldContrasena;

    @FXML
    private TextField textFieldDNI;

    @FXML
    private TextField textFieldEmail;

    @FXML
    private TextField textFieldNombreUsuario;
    @FXML
    private Button botonVolver;
    List<Usuario> usuarios;
    EntityManager em;

    @FXML
    void crearCuenta(ActionEvent event) throws IOException {
        mensajeDNIFormato.setText("");
        mensajeFaltaDNI.setText("");
        mensajeFaltaNombre.setText("");
        mensajeFaltaEmail.setText("");
        mensajeFaltaContrasena.setText("");
        mensajeFaltaTipo.setText("");

        if (textFieldDNI.getText().isBlank()) {
            mensajeFaltaDNI.setText("El DNI no puede estar vacio");
        } else if (!textFieldDNI.getText().matches("^\\d{8}[A-Z]$")) {
            mensajeDNIFormato.setText("DNI introducido no es válido. Formato (12345678A)");
        } else {
            boolean existeDNI = false;
            for (Usuario usuario : usuarios) {
                if (usuario.getDni().equals(textFieldDNI.getText())) {existeDNI = true;}
            }
            if (existeDNI) {
                mensajeDNIFormato.setText("El DNI ya existe. Introduce otro.");
            }
        }
        if (textFieldNombreUsuario.getText().isBlank()) {
            mensajeFaltaNombre.setText("El nombre no puede estar vacio");
        }
        if (textFieldEmail.getText().isBlank()) {
            mensajeFaltaEmail.setText("El email no puede estar vacio");
        }
        if (textFieldContrasena.getText().isBlank()) {
            mensajeFaltaContrasena.setText("La contraseña no puede estar vacia");
        }
        if (comboBoxTipo.getValue() == null) {
            mensajeFaltaTipo.setText("El tipo no puede estar vacio");
        }
        if (mensajeDNIFormato.getText().isBlank() && mensajeFaltaDNI.getText().isBlank() && mensajeFaltaNombre.getText().isBlank() && mensajeFaltaEmail.getText().isBlank() && mensajeFaltaContrasena.getText().isBlank() && mensajeFaltaTipo.getText().isBlank()) {
            Usuario usuario = new Usuario(textFieldDNI.getText(), textFieldNombreUsuario.getText(), textFieldEmail.getText(), textFieldContrasena.getText(), comboBoxTipo.getValue());
            em.getTransaction().begin();
            em.persist(usuario);
            em.getTransaction().commit();
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("bibliotecaPaginaLogin.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) botonCrearCuenta.getScene().getWindow();
            stage.setScene(scene);
        }
    }

    @FXML
    void volver(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("bibliotecaPaginaLogin.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) botonVolver.getScene().getWindow();
        stage.setScene(scene);
    }

    @FXML
    void initialize() {
        if (comboBoxTipo != null) {
            comboBoxTipo.getItems().addAll("administrador", "normal");
        }
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca2");
        em = emf.createEntityManager();
        Query query = em.createQuery("SELECT u FROM Usuario u");
        usuarios = (List<Usuario>) query.getResultList();

    }

}
