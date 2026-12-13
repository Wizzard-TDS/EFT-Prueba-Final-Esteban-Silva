package cl.habitar.controlador;

import cl.habitar.datos.PersistenciaException;
import cl.habitar.modelo.Casa;
import cl.habitar.modelo.DatoInvalidoException;
import cl.habitar.modelo.Departamento;
import cl.habitar.modelo.LocalComercial;
import cl.habitar.modelo.Propiedad;
import cl.habitar.modelo.Propietario;
import cl.habitar.repositorio.PropiedadRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtComuna;
    @FXML private TextField txtMetros;
    @FXML private TextField txtArriendo;

    @FXML private TextField txtDormitorios;
    @FXML private TextField txtPiso;
    @FXML private TextField txtTerreno;
    @FXML private CheckBox chkPatio;
    @FXML private TextField txtVitrina;
    @FXML private ComboBox<String> cbRubro;

    @FXML private ComboBox<Propietario> cbPropietario;
    @FXML private CheckBox chkNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private PropiedadRepository repositorio;
    private Propiedad original;

    @FXML
    public void initialize() {
        cbTipo.getItems().addAll("Departamento", "Casa", "Local comercial");
        cbRubro.getItems().addAll("alimentos", "comercio", "servicios");
        habilitarCampos();
        cambiarPropietario();
    }

    public void cargar(PropiedadRepository repositorio, Propiedad p) {
        this.repositorio = repositorio;
        try {
            cbPropietario.getItems().setAll(repositorio.listarPropietarios());
        } catch (PersistenciaException | DatoInvalidoException e) {
            mostrarAlerta("No se pudieron cargar los propietarios: " + e.getMessage());
        }

        original = p;
        if (p == null) {
            return;
        }
        btnGuardar.setText("Guardar cambios");
        txtCodigo.setText(p.getCodigo());
        txtCodigo.setDisable(true); // el identificador no se modifica
        cbTipo.setValue(p.getTipo());
        cbTipo.setDisable(true);    // el tipo es parte del código
        txtComuna.setText(p.getComuna());
        txtMetros.setText(String.valueOf(p.getMetros()));
        txtArriendo.setText(String.valueOf(p.getArriendo()));

        for (Propietario dueno : cbPropietario.getItems()) {
            if (dueno.getRut().equals(p.getPropietario().getRut())) {
                cbPropietario.setValue(dueno);
            }
        }

        if (p instanceof Departamento) {
            Departamento d = (Departamento) p;
            txtDormitorios.setText(String.valueOf(d.getDormitorios()));
            txtPiso.setText(String.valueOf(d.getPiso()));
        } else if (p instanceof Casa) {
            Casa c = (Casa) p;
            txtTerreno.setText(String.valueOf(c.getTerreno()));
            chkPatio.setSelected(c.tienePatio());
        } else {
            LocalComercial l = (LocalComercial) p;
            txtVitrina.setText(String.valueOf(l.getVitrina()));
            cbRubro.setValue(l.getRubro());
        }
        habilitarCampos();
    }

    @FXML
    public void habilitarCampos() {
        String tipo = cbTipo.getValue();
        boolean esDepto = "Departamento".equals(tipo);
        boolean esCasa = "Casa".equals(tipo);
        boolean esLocal = "Local comercial".equals(tipo);

        txtDormitorios.setDisable(!esDepto);
        txtPiso.setDisable(!esDepto);
        txtTerreno.setDisable(!esCasa);
        chkPatio.setDisable(!esCasa);
        txtVitrina.setDisable(!esLocal);
        cbRubro.setDisable(!esLocal);
    }

    @FXML
    public void cambiarPropietario() {
        boolean nuevo = chkNuevo.isSelected();
        cbPropietario.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtCorreo.setDisable(!nuevo);
    }

    @FXML
    public void guardar() {
        try {
            Propietario dueno = obtenerPropietario();
            Propiedad propiedad = crearPropiedad(dueno);

            if (original == null) {
                repositorio.registrar(propiedad, chkNuevo.isSelected());
            } else {
                repositorio.actualizar(propiedad, chkNuevo.isSelected());
            }
            cerrar();
        } catch (DatoInvalidoException e) {
            mostrarAlerta(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta("Error al guardar en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    public void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    private Propietario obtenerPropietario() throws DatoInvalidoException {
        if (chkNuevo.isSelected()) {
            return new Propietario(txtRut.getText().trim().toUpperCase(),
                    txtNombre.getText().trim(), txtCorreo.getText().trim());
        }
        if (cbPropietario.getValue() == null) {
            throw new DatoInvalidoException("Selecciona un propietario o marca \"Registrar nuevo\".");
        }
        return cbPropietario.getValue();
    }

    private Propiedad crearPropiedad(Propietario dueno) throws DatoInvalidoException {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new DatoInvalidoException("Selecciona el tipo de propiedad.");
        }
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String comuna = txtComuna.getText().trim();
        int metros = leerNumero(txtMetros, "metros construidos");
        int arriendo = leerNumero(txtArriendo, "arriendo");

        if (tipo.equals("Departamento")) {
            return new Departamento(codigo, comuna, metros, arriendo, dueno,
                    leerNumero(txtDormitorios, "dormitorios"), leerNumero(txtPiso, "piso"));
        } else if (tipo.equals("Casa")) {
            return new Casa(codigo, comuna, metros, arriendo, dueno,
                    leerNumero(txtTerreno, "metros de terreno"), chkPatio.isSelected());
        }
        return new LocalComercial(codigo, comuna, metros, arriendo, dueno,
                leerNumero(txtVitrina, "metros de vitrina"), cbRubro.getValue());
    }

    private int leerNumero(TextField campo, String nombre) throws DatoInvalidoException {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("Ingresa un número entero en " + nombre + " (sin puntos).");
        }
    }

    private void mostrarAlerta(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
