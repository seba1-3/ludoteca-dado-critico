package cl.duoc.ludoteca.controlador;

import cl.duoc.ludoteca.excepcion.PersistenciaException;
import cl.duoc.ludoteca.excepcion.ValidacionException;
import cl.duoc.ludoteca.modelo.Arriendo;
import cl.duoc.ludoteca.modelo.Estado;
import cl.duoc.ludoteca.modelo.JuegoDeMesa;
import cl.duoc.ludoteca.modelo.JuegoDeRol;
import cl.duoc.ludoteca.modelo.Socio;
import cl.duoc.ludoteca.modelo.Videojuego;
import cl.duoc.ludoteca.repositorio.ArriendoRepository;
import cl.duoc.ludoteca.util.Validador;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioController {
    @FXML private ComboBox<Socio> cmbSocios;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtDias;
    @FXML private ComboBox<Estado> cmbEstado;
    @FXML private GridPane panelMesa;
    @FXML private TextField txtJugadores;
    @FXML private TextField txtDuracion;
    @FXML private GridPane panelVideojuego;
    @FXML private ComboBox<String> cmbConsola;
    @FXML private ComboBox<String> cmbClasificacion;
    @FXML private GridPane panelRol;
    @FXML private ComboBox<String> cmbSistema;
    @FXML private TextField txtLibros;

    private ArriendoRepository repositorio;
    private Arriendo arriendoEditado;
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Juego de mesa", "Videojuego", "Juego de rol"));
        cmbConsola.setItems(FXCollections.observableArrayList("PS5", "Xbox", "Switch"));
        cmbClasificacion.setItems(FXCollections.observableArrayList("Todo público", "+12", "+18"));
        cmbSistema.setItems(FXCollections.observableArrayList("D&D 5e", "Pathfinder 2e", "Call of Cthulhu"));
        cmbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        cmbEstado.setValue(Estado.RESERVADO); // un arriendo nuevo siempre parte en Reservado
        cmbEstado.setDisable(true);
        dpFecha.setValue(LocalDate.now());

        // RF6: solo quedan habilitados los datos propios del tipo elegido
        panelMesa.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo("Juego de mesa"));
        panelVideojuego.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo("Videojuego"));
        panelRol.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo("Juego de rol"));

        // Elegir un socio ya registrado rellena sus datos
        cmbSocios.valueProperty().addListener((obs, antes, socio) -> {
            if (socio != null) {
                txtRut.setText(socio.getRut());
                txtNombre.setText(socio.getNombreCompleto());
                txtTelefono.setText(socio.getTelefono());
                txtCorreo.setText(socio.getCorreo());
            }
        });
    }

    /** Recibe el repositorio y, si se edita, el arriendo seleccionado. */
    public void inicializarDatos(ArriendoRepository repositorio, Arriendo aEditar) {
        this.repositorio = repositorio;
        this.arriendoEditado = aEditar;
        try {
            cmbSocios.setItems(FXCollections.observableArrayList(repositorio.listarSocios()));
        } catch (PersistenciaException e) {
            alerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
        if (aEditar != null) {
            cargarArriendo(aEditar);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void cargarArriendo(Arriendo a) {
        Socio s = a.getSocio();
        txtRut.setText(s.getRut());
        txtNombre.setText(s.getNombreCompleto());
        txtTelefono.setText(s.getTelefono());
        txtCorreo.setText(s.getCorreo());
        cmbSocios.setDisable(true);
        txtRut.setDisable(true);
        txtNombre.setDisable(true);
        txtTelefono.setDisable(true);
        txtCorreo.setDisable(true);

        txtCodigo.setText(a.getCodigo());
        txtCodigo.setDisable(true); // RF4: el identificador no es editable
        cmbTipo.setValue(a.getTipo());
        cmbTipo.setDisable(true);
        txtTitulo.setText(a.getTituloJuego());
        dpFecha.setValue(a.getFechaArriendo());
        txtDias.setText(String.valueOf(a.getDiasArriendo()));
        cmbEstado.setValue(a.getEstado());
        cmbEstado.setDisable(false);

        if (a instanceof JuegoDeMesa m) {
            txtJugadores.setText(String.valueOf(m.getCantidadJugadores()));
            txtDuracion.setText(String.valueOf(m.getDuracionMinutos()));
        } else if (a instanceof Videojuego v) {
            cmbConsola.setValue(v.getConsola());
            cmbClasificacion.setValue(v.getClasificacion());
        } else if (a instanceof JuegoDeRol r) {
            cmbSistema.setValue(r.getSistema());
            txtLibros.setText(String.valueOf(r.getCantidadLibros()));
        }
    }

    @FXML
    private void guardar() {
        try {
            Arriendo arriendo = construirArriendo();
            if (arriendoEditado == null) {
                repositorio.registrar(arriendo);
            } else {
                repositorio.actualizar(arriendo);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            alerta(Alert.AlertType.WARNING, "Revise los datos", e.getMessage());
        } catch (PersistenciaException e) {
            alerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private Arriendo construirArriendo() throws ValidacionException {
        String tipo = Validador.opcion(cmbTipo.getValue(), "Tipo");
        Socio socio = new Socio(
                Validador.rut(txtRut.getText()),
                Validador.texto(txtNombre.getText(), "Nombre completo"),
                Validador.telefono(txtTelefono.getText()),
                Validador.correo(txtCorreo.getText()));
        String codigo = Validador.codigo(txtCodigo.getText(), tipo);
        String titulo = Validador.texto(txtTitulo.getText(), "Título del juego");
        LocalDate fecha = Validador.opcion(dpFecha.getValue(), "Fecha de arriendo");
        int dias = Validador.entero(txtDias.getText(), "Días de arriendo", 1, 14);
        Estado estado = cmbEstado.getValue();

        return switch (tipo) {
            case "Juego de mesa" -> new JuegoDeMesa(codigo, titulo, fecha, dias, estado, socio,
                    Validador.entero(txtJugadores.getText(), "Cantidad de jugadores", 1, 12),
                    Validador.entero(txtDuracion.getText(), "Duración promedio (min)", 10, 480));
            case "Videojuego" -> new Videojuego(codigo, titulo, fecha, dias, estado, socio,
                    Validador.opcion(cmbConsola.getValue(), "Consola"),
                    Validador.opcion(cmbClasificacion.getValue(), "Clasificación"));
            default -> new JuegoDeRol(codigo, titulo, fecha, dias, estado, socio,
                    Validador.opcion(cmbSistema.getValue(), "Sistema"),
                    Validador.entero(txtLibros.getText(), "Cantidad de libros", 1, 10));
        };
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void alerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
