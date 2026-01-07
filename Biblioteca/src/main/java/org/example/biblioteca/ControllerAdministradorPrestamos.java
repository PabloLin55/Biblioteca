package org.example.biblioteca;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ResourceBundle;

import Entities.Ejemplar;
import Entities.Prestamo;
import Entities.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.Query;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class ControllerAdministradorPrestamos {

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
    private TextField textFieldDNI;
    @FXML
    private Label mensajeError;
    EntityManager em;
    private long numeroPrestamos;
    List<Ejemplar> ejemplares;
    List<Usuario> usuarios;


    @FXML
    void pedirLibro(ActionEvent event) {
        mensajeError.setText("");
        String dniIntroducido = textFieldDNI.getText();
        if (dniIntroducido.isEmpty()) {
            mensajeError.setText("Ingrese un DNI.");
        } else {
            boolean existeDNI = false;
            for (Usuario usuario: usuarios) {
                if (dniIntroducido.equals(usuario.getDni())) {existeDNI = true;}
            }
            if (!existeDNI) {
                mensajeError.setText("EL usuario no existe.");
            } else {
                Query query = em.createQuery("SELECT u FROM Usuario u WHERE u.dni = :dni");
                query.setParameter("dni", dniIntroducido);
                Usuario usuario = (Usuario) query.getSingleResult();

                Query queryNumeroPrestamos = em.createQuery("SELECT COUNT(p) FROM Prestamo p WHERE p.usuario.dni = :usuario_dni AND p.fechaDevolucion is null");
                queryNumeroPrestamos.setParameter("usuario_dni", usuario.getDni());
                numeroPrestamos = (long) queryNumeroPrestamos.getSingleResult();

                LocalDate penalizaciones = usuario.getPenalizacionHasta();

                if (comboBoxLibros.getValue() != null) {

                    if (numeroPrestamos >= 3) {
                        String mensaje = """
                            El número máximo
                            de prestamos activos
                            que puede tener 
                            un usuario son 3.""";
                        mensajeError.setText(mensaje);
                    }
                    if (penalizaciones != null) {
                        boolean penalizacionCaducada = LocalDate.now().isAfter(penalizaciones);
                        if (!penalizacionCaducada) {
                            String mensaje = String.format("""
                            El prestatario está penalizado hasta el %s""", penalizaciones);
                            mensajeError.setText(mensaje);
                        }
                    }
                    if (mensajeError.getText().isEmpty()) {
                        int indiceOpcionComboBox = comboBoxLibros.getSelectionModel().getSelectedIndex();
                        Prestamo prestamo = new Prestamo(usuario, ejemplares.get(indiceOpcionComboBox), LocalDate.now());
                        ejemplares.get(indiceOpcionComboBox).setEstado("Prestado");
                        em.getTransaction().begin();
                        em.persist(prestamo);
                        em.getTransaction().commit();
                        anadirAListView(prestamo);
                        actualizarComboBox();
                    }
                }
            }
        }
    }

    public void actualizarComboBox() {
        comboBoxLibros.getItems().clear();
        Query query = em.createQuery("SELECT e FROM Ejemplar e WHERE e.estado = :estado");
        query.setParameter("estado", "Disponible");
        ejemplares = (List<Ejemplar>) query.getResultList();
        if (comboBoxLibros != null) {
            for (Ejemplar ejemplar: ejemplares) {
                comboBoxLibros.getItems().add(ejemplar.getIsbn().getTitulo());
            }
        }
    }

    public void anadirAListView(Prestamo prestamo) {
        HBox hbox = new HBox();
        Label tituloLibro = new Label(prestamo.getEjemplar().getIsbn().getTitulo());
        Label fechaInicio = new Label(String.valueOf(prestamo.getFechaInicio()));
        Label fechaDevolucion = new Label(String.valueOf(prestamo.getFechaDevolucion()));
        Label nombreUsuario = new Label(prestamo.getUsuario().getNombre());
        Label dniUsuario = new Label(prestamo.getUsuario().getDni());
        Button botonDevolver = new Button("Devolver");
        if (fechaDevolucion.getText().equals("null")) {
            long dias = ChronoUnit.DAYS.between(LocalDate.now(), prestamo.getFechaInicio().plusDays(15));
            fechaDevolucion.setText("No devuelto con " + dias + " restantes.");
            fechaDevolucion.setStyle("-fx-text-fill: lightgreen;");
            hbox.getChildren().addAll(tituloLibro, fechaInicio, fechaDevolucion, nombreUsuario, dniUsuario, botonDevolver);
        } else {hbox.getChildren().addAll(tituloLibro, fechaInicio, fechaDevolucion, nombreUsuario, dniUsuario);}
        hbox.setSpacing(5);
        listView.getItems().add(hbox);
        botonDevolver.setOnAction((ActionEvent event) -> {
            Label labelDNI= (Label) hbox.getChildren().get(4);
            String dni = labelDNI.getText();
            Query queryUsuario = em.createQuery("SELECT u FROM Usuario u WHERE u.dni = :dni");
            queryUsuario.setParameter("dni", dni);
            Usuario usuario = (Usuario) queryUsuario.getSingleResult();

            boolean fechaCaducada = LocalDate.now().isAfter(prestamo.getFechaInicio().plusDays(15));

            em.getTransaction().begin();
            Ejemplar ejemplar = em.find(Ejemplar.class, prestamo.getEjemplar().getId());
            ejemplar.setEstado("Disponible");

            if (fechaCaducada) {
                usuario.setPenalizacionHasta(LocalDate.now().plusDays(15));
                Label labelFechaDevolucion = (Label) hbox.getChildren().get(2);
                labelFechaDevolucion.setText(String.valueOf(LocalDate.now()));
                labelFechaDevolucion.setStyle("-fx-text-fill: red;");
                hbox.getChildren().set(2, labelFechaDevolucion);
            } else {
                Label labelFechaDevolucion = (Label) hbox.getChildren().get(2);
                labelFechaDevolucion.setText(String.valueOf(LocalDate.now()));
                labelFechaDevolucion.setStyle("-fx-text-fill: lightgreen;");
                hbox.getChildren().set(2, labelFechaDevolucion);
            }
            hbox.getChildren().remove(5);
            prestamo.setFechaDevolucion(LocalDate.now());
            em.getTransaction().commit();
            actualizarComboBox();

        });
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
        iniciarListView();
        iniciarComboBox();
        obtenerListaUsuarios();
    }
    public void iniciarListView() {
        Query query = em.createQuery("SELECT p FROM Prestamo p");
        List<Prestamo> prestamos = (List<Prestamo>) query.getResultList();
        for (Prestamo prestamo: prestamos) {
            HBox hbox = new HBox();
            Label tituloLibro = new Label(prestamo.getEjemplar().getIsbn().getTitulo());
            Label fechaInicio = new Label(String.valueOf(prestamo.getFechaInicio()));
            Label fechaDevolucion = new Label(String.valueOf(prestamo.getFechaDevolucion()));
            Label nombreUsuario = new Label(prestamo.getUsuario().getNombre());
            Label dniUsuario = new Label(prestamo.getUsuario().getDni());
            Button botonDevolver = new Button("Devolver");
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
                hbox.getChildren().addAll(tituloLibro, fechaInicio, fechaDevolucion, nombreUsuario, dniUsuario, botonDevolver);

            } else {
                boolean caducado = prestamo.getFechaDevolucion().isAfter(prestamo.getFechaInicio().plusDays(15));
                if (caducado) {
                    fechaDevolucion.setStyle("-fx-text-fill: red;");
                } else {fechaDevolucion.setStyle("-fx-text-fill: lightgreen;");}
                hbox.getChildren().addAll(tituloLibro, fechaInicio, fechaDevolucion, nombreUsuario, dniUsuario);}
            hbox.setSpacing(5);
            listView.getItems().add(hbox);


            botonDevolver.setOnAction((ActionEvent event) -> {
                Label labelDNI = (Label) hbox.getChildren().get(4);
                String dni = labelDNI.getText();
                Query queryUsuario = em.createQuery("SELECT u FROM Usuario u WHERE u.dni = :dni");
                queryUsuario.setParameter("dni", dni);
                Usuario usuario = (Usuario) queryUsuario.getSingleResult();

                boolean fechaCaducada = LocalDate.now().isAfter(prestamo.getFechaInicio().plusDays(15));

                em.getTransaction().begin();
                Ejemplar ejemplar = em.find(Ejemplar.class, prestamo.getEjemplar().getId());
                ejemplar.setEstado("Disponible");

                if (fechaCaducada) {
                    usuario.setPenalizacionHasta(LocalDate.now().plusDays(15));
                    Label labelFechaDevolucion = (Label) hbox.getChildren().get(2);
                    labelFechaDevolucion.setText(String.valueOf(LocalDate.now()));
                    labelFechaDevolucion.setStyle("-fx-text-fill: red;");
                    hbox.getChildren().set(2, labelFechaDevolucion);
                } else {
                    Label labelFechaDevolucion = (Label) hbox.getChildren().get(2);
                    labelFechaDevolucion.setText(String.valueOf(LocalDate.now()));
                    labelFechaDevolucion.setStyle("-fx-text-fill: lightgreen;");
                    hbox.getChildren().set(2, labelFechaDevolucion);
                }
                hbox.getChildren().remove(5);
                prestamo.setFechaDevolucion(LocalDate.now());
                em.getTransaction().commit();
                actualizarComboBox();

            });
        }
    }
    public void iniciarComboBox() {
        Query query = em.createQuery("SELECT e FROM Ejemplar e WHERE e.estado = :estado");
        query.setParameter("estado", "Disponible");
        ejemplares = (List<Ejemplar>) query.getResultList();
        if (comboBoxLibros != null) {
            for (Ejemplar ejemplar: ejemplares) {
                comboBoxLibros.getItems().add(ejemplar.getIsbn().getTitulo());
            }
        }
    }
    public void obtenerListaUsuarios() {
        Query query = em.createQuery("SELECT u FROM Usuario u");
        usuarios = query.getResultList();
    }

}
