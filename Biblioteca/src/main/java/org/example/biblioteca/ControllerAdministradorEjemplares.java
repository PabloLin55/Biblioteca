package org.example.biblioteca;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import Entities.Ejemplar;
import Entities.Libro;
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
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class ControllerAdministradorEjemplares {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button botonVolver;

    @FXML
    private ComboBox<String> comboBoxLibros;
    @FXML
    private ListView<HBox> listView;

    @FXML
    private Label mensajeStock;
    @FXML
    private Label mensajeAnadir;
    EntityManager em;
    List<Libro> libros;

    @FXML
    void anadirEjemplar(ActionEvent event) {
        mensajeAnadir.setText("");
        if (comboBoxLibros.getValue() != null) {
            int indice = comboBoxLibros.getSelectionModel().getSelectedIndex();
            Query query = em.createQuery("SELECT l FROM Libro l WHERE l.isbn = :isbn");
            query.setParameter("isbn", libros.get(indice).getIsbn());
            Libro libro = (Libro) query.getSingleResult();
            Ejemplar ejemplar = new Ejemplar(libro, "Disponible");
            em.getTransaction().begin();
            em.persist(ejemplar);
            em.getTransaction().commit();
            mensajeAnadir.setText("Ejemplar añadido correctamente.");
            anadirListView(ejemplar);
            mensajeStock.setText("Stock disponible: " + listView.getItems().size());

        }
    }

    public void anadirListView(Ejemplar ejemplar) {
        if (listView != null) {
                Label titulo = new Label(ejemplar.getIsbn().getTitulo());
                Label estado = new Label(ejemplar.getEstado());
                Button boton = new Button();
                if (estado.getText().equals("Disponible")) {
                    titulo.setTextFill(Color.LIGHTGREEN);
                    boton.setText("Marcar como dañado");
                } else {
                    titulo.setTextFill(Color.RED);
                    boton.setText("Marcar como disponible");
                }
                HBox hbox = new HBox();
                hbox.getChildren().addAll(titulo, estado, boton);
                hbox.setSpacing(5);
                listView.getItems().add(hbox);

                boton.setOnAction((ActionEvent event) -> {
                    if (estado.getText().equals("Disponible")) {
                        titulo.setTextFill(Color.RED);
                        hbox.getChildren().set(0, titulo);
                        estado.setText("Dañado");
                        hbox.getChildren().set(1, estado);
                        boton.setText("Marcar como disponible");
                        hbox.getChildren().set(2, boton);

                    } else {
                        titulo.setTextFill(Color.LIGHTGREEN);
                        hbox.getChildren().set(0, titulo);
                        estado.setText("Disponible");
                        hbox.getChildren().set(1, estado);
                        boton.setText("Marcar como dañado");
                        hbox.getChildren().set(2, boton);

                    }
                    em.getTransaction().begin();
                    String estadoNuevo = ejemplar.getEstado().equals("Disponible")? "Dañado" : "Disponible";
                    ejemplar.setEstado(estadoNuevo);
                    em.getTransaction().commit();
                });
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
        if (comboBoxLibros != null) {
            for (Libro libro : libros) {
                comboBoxLibros.getItems().add(libro.getTitulo());
            }
        }
        Query queryEjemplares = em.createQuery("SELECT e FROM Ejemplar e WHERE e.estado != :estado");
        queryEjemplares.setParameter("estado", "Prestado");
        List<Ejemplar> ejemplares = (List<Ejemplar>) queryEjemplares.getResultList();
        if (listView != null) {
            for (Ejemplar ejemplar: ejemplares) {
                Label titulo = new Label(ejemplar.getIsbn().getTitulo());
                Label estado = new Label(ejemplar.getEstado());
                Button boton = new Button();
                if (estado.getText().equals("Disponible")) {
                    titulo.setTextFill(Color.LIGHTGREEN);
                    boton.setText("Marcar como dañado");
                } else {
                    titulo.setTextFill(Color.RED);
                    boton.setText("Marcar como disponible");
                }
                HBox hbox = new HBox();
                hbox.getChildren().addAll(titulo, estado, boton);
                hbox.setSpacing(5);
                listView.getItems().add(hbox);

                boton.setOnAction((ActionEvent event) -> {
                    if (estado.getText().equals("Disponible")) {
                        titulo.setTextFill(Color.RED);
                        hbox.getChildren().set(0, titulo);
                        estado.setText("Dañado");
                        hbox.getChildren().set(1, estado);
                        boton.setText("Marcar como disponible");
                        hbox.getChildren().set(2, boton);

                    } else {
                        titulo.setTextFill(Color.LIGHTGREEN);
                        hbox.getChildren().set(0, titulo);
                        estado.setText("Disponible");
                        hbox.getChildren().set(1, estado);
                        boton.setText("Marcar como dañado");
                        hbox.getChildren().set(2, boton);

                    }
                    em.getTransaction().begin();
                    String estadoNuevo = ejemplar.getEstado().equals("Disponible")? "Dañado" : "Disponible";
                    ejemplar.setEstado(estadoNuevo);
                    em.getTransaction().commit();
                });
            }
            mensajeStock.setText("Stock disponible: " + listView.getItems().size());
        }
    }

}
