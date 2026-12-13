package cl.habitar.controlador;

import cl.habitar.datos.PersistenciaException;
import cl.habitar.modelo.DatoInvalidoException;
import cl.habitar.modelo.Propiedad;
import cl.habitar.modelo.Propietario;
import cl.habitar.repositorio.PropiedadRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Propiedad> tabla;
    @FXML private TableColumn<Propiedad, String> colCodigo;
    @FXML private TableColumn<Propiedad, String> colTipo;
    @FXML private TableColumn<Propiedad, Propietario> colPropietario;
    @FXML private TableColumn<Propiedad, String> colComuna;
    @FXML private TableColumn<Propiedad, Integer> colArriendo;
    @FXML private TableColumn<Propiedad, String> colEstado;
    @FXML private TableColumn<Propiedad, Integer> colComision;
    @FXML private TableColumn<Propiedad, String> colGasto;

    @FXML private Button btnAgregar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Label lblAviso;

    private PropiedadRepository repositorio;
    private ObservableList<Propiedad> visibles = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colPropietario.setCellValueFactory(new PropertyValueFactory<>("propietario"));
        colComuna.setCellValueFactory(new PropertyValueFactory<>("comuna"));
        colArriendo.setCellValueFactory(new PropertyValueFactory<>("arriendo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colComision.setCellValueFactory(new PropertyValueFactory<>("comision"));
        colGasto.setCellValueFactory(new PropertyValueFactory<>("gastoComun"));
        tabla.setItems(visibles);

        cbFiltroTipo.getItems().addAll("Todos", "Departamento", "Casa", "Local comercial");
        cbFiltroTipo.setValue("Todos");

        txtBuscar.textProperty().addListener((obs, antes, ahora) -> filtrar());

        tabla.getSelectionModel().selectedItemProperty()
                .addListener((obs, antes, ahora) -> actualizarBotones());
        actualizarBotones();
    }

    public void setRepositorio(PropiedadRepository repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }
    private void actualizarBotones() {
        Propiedad p = tabla.getSelectionModel().getSelectedItem();
        boolean bloqueada = p != null && p.estaArrendada();
        btnEditar.setDisable(p == null || bloqueada);
        btnEliminar.setDisable(p == null || bloqueada);
        btnAvanzar.setDisable(p == null || bloqueada);
        lblAviso.setText(bloqueada ? "Arrendada: no se puede editar ni eliminar." : "");
    }
    private void cargarDatos() {
        try {
            repositorio.cargar();
        } catch (PersistenciaException e) {
            mostrarAlerta("No se pudo leer la base de datos. Revisa que MySQL esté iniciado.\n" + e.getMessage());
        } catch (DatoInvalidoException e) {
            mostrarAlerta("Hay un dato inválido en la base de datos: " + e.getMessage());
        }
        filtrar();
    }

    @FXML
    public void filtrar() {
        if (repositorio == null) {
            return;
        }
        visibles.setAll(repositorio.buscar(txtBuscar.getText(), cbFiltroTipo.getValue()));
        tabla.refresh();
        actualizarBotones();
    }

    @FXML
    public void agregar() {
        abrirFormulario(null);
    }

    @FXML
    public void editar() {
        Propiedad p = obtenerModificable();
        if (p != null) {
            abrirFormulario(p);
        }
    }
    @FXML
    public void eliminar() {
        Propiedad p = obtenerModificable();
        if (p == null || !confirmar("¿Eliminar la propiedad " + p.getCodigo() + "?")) {
            return;
        }
        try {
            repositorio.eliminar(p.getCodigo());
        } catch (DatoInvalidoException | PersistenciaException e) {
            mostrarAlerta("No se pudo eliminar: " + e.getMessage());
        }
        filtrar();
    }

    @FXML
    public void avanzarEstado() {
        Propiedad p = obtenerModificable();
        if (p == null) {
            return;
        }
        if (p.getEstado().equals("Reservada")
                && !confirmar("Al pasar a Arrendada ya no se podrá editar ni eliminar. ¿Continuar?")) {
            return;
        }
        try {
            repositorio.avanzarEstado(p);
        } catch (DatoInvalidoException | PersistenciaException e) {
            mostrarAlerta(e.getMessage());
        }
        filtrar();
    }

    private Propiedad obtenerModificable() {
        Propiedad p = tabla.getSelectionModel().getSelectedItem();
        if (p == null) {
            mostrarAlerta("Primero selecciona una propiedad de la tabla.");
            return null;
        }
        if (p.estaArrendada()) {
            mostrarAlerta("Una propiedad Arrendada no se puede modificar ni eliminar.");
            return null;
        }
        return p;
    }

    private void abrirFormulario(Propiedad propiedad) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/habitar/formulario.fxml"));
            Parent vista = loader.load();
            FormularioController formulario = loader.getController();
            formulario.cargar(repositorio, propiedad);

            Stage ventana = new Stage();
            ventana.setTitle(propiedad == null ? "Registrar propiedad" : "Editar propiedad");
            ventana.setScene(new Scene(vista));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();
            cargarDatos();
        } catch (IOException e) {
            mostrarAlerta("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }
}
