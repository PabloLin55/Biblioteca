package org.example.biblioteca;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ResourceBundle;

import Entities.Prestamo;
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
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class ControllerNormalVerPrestamos {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private ListView<HBox> listView;
    @FXML
    private Button botonVolver;
    EntityManager em;

    @FXML
    void initialize() {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca2");
        em = emf.createEntityManager();
        Query query = em.createQuery("SELECT p FROM Prestamo p WHERE usuario.id = :idUsuario");
        query.setParameter("idUsuario", ControllerLogin.usuarioActual.getId());
        List<Prestamo> prestamos = (List<Prestamo>) query.getResultList();
        for (Prestamo prestamo: prestamos) {
            HBox hbox = new HBox();
            Label tituloLibro = new Label(prestamo.getEjemplar().getIsbn().getTitulo());
            Label fechaInicio = new Label(String.valueOf(prestamo.getFechaInicio()));
            Label fechaDevolucion = new Label(String.valueOf(prestamo.getFechaDevolucion()));
            if (fechaDevolucion.getText().equals("null")) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), prestamo.getFechaInicio().plusDays(15));
                boolean caducado = LocalDate.now().isAfter(prestamo.getFechaInicio().plusDays(15));
                if (caducado) {
                    fechaDevolucion.setText("No devuelto con " + -dias + " de retraso.");
                    fechaDevolucion.setStyle("-fx-text-fill: red;");
                } else {
                    fechaDevolucion.setText("No devuelto con " + dias + " restantes.");
                    fechaDevolucion.setStyle("-fx-text-fill: lightgreen;");
                }
            }

            hbox.getChildren().addAll(tituloLibro, fechaInicio, fechaDevolucion);
            hbox.setSpacing(5);
            listView.getItems().add(hbox);
        }
    }
    @FXML
    void volver(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("bibliotecaPaginaLogin.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) botonVolver.getScene().getWindow();
        stage.setScene(scene);
    }

}
