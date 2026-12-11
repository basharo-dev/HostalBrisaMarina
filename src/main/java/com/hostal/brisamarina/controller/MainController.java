package com.hostal.brisamarina.controller;

import com.hostal.brisamarina.HelloApplication;
import com.hostal.brisamarina.dao.HuespedDAOImpl;
import com.hostal.brisamarina.dao.PersistenciaException;
import com.hostal.brisamarina.dao.ReservaDAOImpl;
import com.hostal.brisamarina.model.ConServicioPremium;
import com.hostal.brisamarina.model.Reserva;
import com.hostal.brisamarina.model.ReservaDoble;
import com.hostal.brisamarina.model.ReservaIndividual;
import com.hostal.brisamarina.model.ReservaSuite;
import com.hostal.brisamarina.repository.HuespedRepository;
import com.hostal.brisamarina.repository.ReservaRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private final HuespedRepository huespedRepository = new HuespedRepository(new HuespedDAOImpl());
    private final ReservaRepository reservaRepository = new ReservaRepository(new ReservaDAOImpl());

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Reserva> tabla;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colHuesped;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, Integer> colNoches;
    @FXML private TableColumn<Reserva, Integer> colHuespedes;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, String> colDetalle;
    @FXML private TableColumn<Reserva, String> colDescuento;
    @FXML private TableColumn<Reserva, String> colTotal;

    @FXML private Label lblMensaje;

    private final ObservableList<Reserva> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Reserva> listaFiltrada;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colHuesped.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHuesped().toString()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaIngreso().toString()));
        colNoches.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNoches()));
        colHuespedes.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidadHuespedes()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(obtenerDetalleServicios(c.getValue())));
        colDescuento.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isAplicarDescuento() ? "10% (R4)" : "No"));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(
                formatearCosto(c.getValue().calcularCostoEstadia())));

        listaFiltrada = new FilteredList<>(listaMaestra, r -> true);
        tabla.setItems(listaFiltrada);
        tabla.setPlaceholder(new Label("No hay reservas que coincidan con los criterios de búsqueda."));

        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos", ReservaIndividual.TIPO, ReservaDoble.TIPO, ReservaSuite.TIPO));
        cbFiltroTipo.setValue("Todos");
        cbFiltroTipo.valueProperty().addListener((obs, ant, act) -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltros());

        cargarDatosIniciales();
    }

    @FXML
    private void onNuevaReserva() {
        abrirFormularioModal(null);
    }

    @FXML
    private void onEditar() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla para editar.");
            return;
        }
        abrirFormularioModal(seleccionada);
    }

    @FXML
    private void onEliminar() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la reserva " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Huésped: " + seleccionada.getHuesped().getNombreCompleto()
                + "\nEsta acción no se puede deshacer y recalculará los descuentos R4.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                reservaRepository.eliminar(seleccionada.getCodigo());
                refrescarTablaDesdeRepositorio();
                mostrarExito("Reserva " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void abrirFormularioModal(Reserva reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("formulario-view.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.configurar(huespedRepository, reservaRepository, reservaAEditar);

            Stage modal = new Stage();
            modal.setTitle(reservaAEditar == null ? "Nueva Reserva" : "Editar Reserva " + reservaAEditar.getCodigo());
            modal.initModality(Modality.WINDOW_MODAL);
            modal.initOwner(tabla.getScene().getWindow());
            modal.setResizable(false);
            modal.setScene(scene);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                refrescarTablaDesdeRepositorio();
                mostrarExito(controller.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarDatosIniciales() {
        try {
            huespedRepository.cargarTodos();
            reservaRepository.cargarTodas();
            refrescarTablaDesdeRepositorio();
            mostrarInfo("Datos cargados desde MySQL (" + listaMaestra.size() + " reservas).");
        } catch (PersistenciaException e) {
            mostrarError("Error al conectar con la base de datos: " + e.getMessage());
        }
    }

    private void refrescarTablaDesdeRepositorio() {
        listaMaestra.setAll(reservaRepository.obtenerTodas());
        tabla.refresh();
    }

    private void aplicarFiltros() {
        String tipoSeleccionado = cbFiltroTipo.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();

        listaFiltrada.setPredicate(reserva -> {
            boolean coincideTipo = tipoSeleccionado == null
                    || "Todos".equals(tipoSeleccionado)
                    || reserva.getTipo().equals(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || reserva.getCodigo().toLowerCase().contains(texto)
                    || reserva.getHuesped().getNombreCompleto().toLowerCase().contains(texto)
                    || reserva.getHuesped().getDocumentoIdentidad().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
    }

    private String obtenerDetalleServicios(Reserva reserva) {
        if (reserva instanceof ConServicioPremium) {
            ConServicioPremium premium = (ConServicioPremium) reserva;
            return String.join(" | ", premium.servicioIncluido());
        }
        if (reserva instanceof ReservaIndividual) {
            ReservaIndividual ind = (ReservaIndividual) reserva;
            return "Cama " + ind.getTipoCama() + (ind.isEscritorio() ? " + Escritorio" : "");
        }
        return "";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje-exito");
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje-info");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje-error");
        lblMensaje.setText(mensaje);
    }
}