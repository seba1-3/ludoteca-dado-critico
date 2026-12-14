package cl.duoc.ludoteca.controlador;

import cl.duoc.ludoteca.excepcion.PersistenciaException;
import cl.duoc.ludoteca.excepcion.ValidacionException;
import cl.duoc.ludoteca.modelo.Arriendo;
import cl.duoc.ludoteca.repositorio.ArriendoRepository;
import cl.duoc.ludoteca.util.Validador;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrincipalController {
    private static final NumberFormat PESOS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML private TableView<Arriendo> tablaArriendos;
    @FXML private TableColumn<Arriendo, String> colCodigo;
    @FXML private TableColumn<Arriendo, String> colTipo;
    @FXML private TableColumn<Arriendo, String> colTitulo;
    @FXML private TableColumn<Arriendo, String> colSocio;
    @FXML private TableColumn<Arriendo, String> colEstado;
    @FXML private TableColumn<Arriendo, Number> colCosto;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    private final ArriendoRepository repositorio;
    private final ObservableList<Arriendo> arriendos = FXCollections.observableArrayList();
    private FilteredList<Arriendo> filtrados;

    public PrincipalController(ArriendoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTituloJuego()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularCosto()));
        colCosto.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : PESOS.format(valor.doubleValue()));
            }
        });

        // I2: cada fila se distingue por el estado del arriendo
        tablaArriendos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Arriendo a, boolean vacio) {
                super.updateItem(a, vacio);
                getStyleClass().removeAll("fila-reservado", "fila-prestamo", "fila-devuelto");
                if (!vacio && a != null) {
                    switch (a.getEstado()) {
                        case RESERVADO -> getStyleClass().add("fila-reservado");
                        case EN_PRESTAMO -> getStyleClass().add("fila-prestamo");
                        case DEVUELTO -> getStyleClass().add("fila-devuelto");
                    }
                }
            }
        });

        // RF3 + I3: búsqueda en tiempo real combinada con el filtro por tipo
        filtrados = new FilteredList<>(arriendos, a -> true);
        SortedList<Arriendo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaArriendos.comparatorProperty());
        tablaArriendos.setItems(ordenados);

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Juego de mesa", "Videojuego", "Juego de rol"));
        cmbFiltroTipo.setValue("Todos");
        txtBuscar.textProperty().addListener((obs, antes, ahora) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, antes, ahora) -> aplicarFiltro());

        cargarDatos();
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        filtrados.setPredicate(a -> {
            boolean coincideTipo = tipo == null || tipo.equals("Todos") || a.getTipo().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || a.getCodigo().toLowerCase().contains(texto)
                    || a.getSocio().getRut().toLowerCase().contains(texto)
                    || a.getSocio().getNombreCompleto().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private void cargarDatos() {
        try {
            arriendos.setAll(repositorio.listarArriendos());
            actualizarIndicadores();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudieron cargar los datos", e.getMessage());
        }
    }

    // I4: indicadores permanentes
    private void actualizarIndicadores() {
        double total = arriendos.stream().mapToDouble(Arriendo::calcularCosto).sum();
        lblCantidad.setText("Arriendos registrados: " + arriendos.size());
        lblTotal.setText("Suma de costos: " + PESOS.format(total));
    }

    @FXML
    private void agregar() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        Arriendo seleccionado = tablaArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Seleccione un arriendo", "Elija una fila de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void eliminar() {
        Arriendo seleccionado = tablaArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Seleccione un arriendo", "Elija una fila de la tabla para eliminarla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que desea eliminar el arriendo " + seleccionado.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.YES) {
                try {
                    repositorio.eliminar(seleccionado.getCodigo());
                    cargarDatos();
                } catch (PersistenciaException e) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
                }
            }
        });
    }

    @FXML
    private void renovar() {
        Arriendo seleccionado = tablaArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Seleccione un arriendo", "Elija una fila de la tabla para renovarla.");
            return;
        }
        TextInputDialog dialogo = new TextInputDialog("1");
        dialogo.setTitle("Renovar arriendo");
        dialogo.setHeaderText(null);
        dialogo.setContentText("Días a agregar:");
        dialogo.showAndWait().ifPresent(texto -> {
            try {
                int dias = Validador.entero(texto, "Días a agregar", 1, 13);
                repositorio.renovar(seleccionado, dias);
                cargarDatos();
            } catch (ValidacionException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "No se pudo renovar", e.getMessage());
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
            }
        });
    }

    private void abrirFormulario(Arriendo aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/formulario.fxml"));
            Parent raiz = loader.load();
            FormularioController controlador = loader.getController();
            controlador.inicializarDatos(repositorio, aEditar); // datos hacia el formulario

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource("/estilos/estilos.css").toExternalForm());
            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaArriendos.getScene().getWindow());
            ventana.setTitle(aEditar == null ? "Nuevo arriendo" : "Editar arriendo " + aEditar.getCodigo());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) { // resultado desde el formulario
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
