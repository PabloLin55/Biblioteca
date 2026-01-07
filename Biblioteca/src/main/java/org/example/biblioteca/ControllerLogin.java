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
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ControllerLogin {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button botonCrearCuenta;

    @FXML
    private Button botonEntrar;

    @FXML
    private Label mensajeDNI;

    @FXML
    private TextField textFieldDNI;
    EntityManager em;
    List<Usuario> usuarios;
    static Usuario usuarioActual;

    @FXML
    void crearCuenta(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("bibliotecaPaginaCrearCuenta.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) botonCrearCuenta.getScene().getWindow();
        stage.setScene(scene);
    }

    @FXML
    void entrar(ActionEvent event) throws IOException {

        String dniIntroducido = textFieldDNI.getText();
        boolean existeDNI = false;
        for (Usuario usuario: usuarios) {
            if (dniIntroducido.equals(usuario.getDni())) {existeDNI = true;}
        }
        if (!existeDNI) {
            mensajeDNI.setText("EL usuario no existe.");
        } else {
            Query query = em.createQuery("SELECT u FROM Usuario u WHERE u.dni = :dni");
            query.setParameter("dni", dniIntroducido);
            usuarioActual = (Usuario) query.getSingleResult();
            String resource;
            if (usuarioActual.getTipo().equals("administrador")) {
                resource = "bibliotecaPaginaAdministrador.fxml";
            } else {resource = "bibliotecaPaginaNormalVerPrestamos.fxml";}
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(resource));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) botonEntrar.getScene().getWindow();
            stage.setScene(scene);
        }
    }

    @FXML
    void initialize() {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca2");
        em = emf.createEntityManager();
        Query query = em.createQuery("SELECT u FROM Usuario u");
        usuarios = query.getResultList();

    }

}
