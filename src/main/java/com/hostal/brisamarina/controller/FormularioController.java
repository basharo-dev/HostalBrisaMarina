package com.hostal.brisamarina.controller;

import com.hostal.brisamarina.dao.PersistenciaException;
import com.hostal.brisamarina.model.*;
import com.hostal.brisamarina.repository.HuespedRepository;
import com.hostal.brisamarina.repository.ReservaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<Huesped> cbHuesped;
    @FXML private TextField txtDocHuesped;
    @FXML private TextField txtNombreHuesped;
    @FXML private TextField txtCorreoHuesped;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private TextField txtNoches;
    @FXML private TextField txtHuespedes;
    @FXML private ComboBox<String> cbEstado;

    @FXML private ComboBox<String> cbTipoCama;
    @FXML private CheckBox chkEscritorio;
    @FXML private ComboBox<String> cbConfigCamas;
    @FXML private ComboBox<String> cbVista;
    @FXML private CheckBox chkJacuzzi;
    @FXML private CheckBox chkDesayuno;

    @FXML private Button btnGuardar;
    @FXML private Label lblMensajeForm;

    private HuespedRepository huespedRepository;
    private ReservaRepository reservaRepository;
    private Reserva reservaEnEdicion;
    private boolean guardadoExitoso;
    private String mensajeResultado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                ReservaIndividual.TIPO, ReservaDoble.TIPO, ReservaSuite.TIPO));
        cbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());

        cbEstado.setItems(FXCollections.observableArrayList(
                "Confirmada", "Check-in", "Check-out", "Facturada"));
        cbTipoCama.setItems(FXCollections.observableArrayList("1 plaza", "1,5 plazas"));
        cbConfigCamas.setItems(FXCollections.observableArrayList("Matrimonial", "Dos individuales"));
        cbVista.setItems(FXCollections.observableArrayList("Mar", "Jardin"));

        cbHuesped.valueProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                txtDocHuesped.setText(sel.getDocumentoIdentidad());
                txtDocHuesped.setDisable(true);
                txtNombreHuesped.setText(sel.getNombreCompleto());
                txtCorreoHuesped.setText(sel.getCorreo());
            }
        });

        dpFechaIngreso.setValue(LocalDate.now());
        cbEstado.setValue("Confirmada");
        cbEstado.setDisable(true);
        actualizarCamposPorTipo();
    }

    public void configurar(HuespedRepository huespedRepo, ReservaRepository reservaRepo, Reserva reservaEditar) {
        this.huespedRepository = huespedRepo;
        this.reservaRepository = reservaRepo;
        this.reservaEnEdicion = reservaEditar;

        cbHuesped.setItems(FXCollections.observableArrayList(huespedRepository.obtenerTodos()));

        if (reservaEditar != null) {
            lblTituloFormulario.setText("Editar Reserva " + reservaEditar.getCodigo());
            btnGuardar.setText("Guardar cambios");

            Huesped h = reservaEditar.getHuesped();
            cbHuesped.setValue(null);
            txtDocHuesped.setText(h.getDocumentoIdentidad());
            txtDocHuesped.setDisable(true);
            txtNombreHuesped.setText(h.getNombreCompleto());
            txtCorreoHuesped.setText(h.getCorreo());

            txtCodigo.setText(reservaEditar.getCodigo());
            txtCodigo.setDisable(true);
            cbTipo.setValue(reservaEditar.getTipo());
            cbTipo.setDisable(true);
            dpFechaIngreso.setValue(reservaEditar.getFechaIngreso());
            txtNoches.setText(String.valueOf(reservaEditar.getNoches()));
            txtHuespedes.setText(String.valueOf(reservaEditar.getCantidadHuespedes()));
            cbEstado.setValue(reservaEditar.getEstado());
            cbEstado.setDisable(false);

            if (reservaEditar instanceof ReservaIndividual) {
                ReservaIndividual ind = (ReservaIndividual) reservaEditar;
                cbTipoCama.setValue(ind.getTipoCama());
                chkEscritorio.setSelected(ind.isEscritorio());
            } else if (reservaEditar instanceof ReservaDoble) {
                ReservaDoble dob = (ReservaDoble) reservaEditar;
                cbConfigCamas.setValue(dob.getConfiguracionCamas());
                cbVista.setValue(dob.getVista());
            } else if (reservaEditar instanceof ReservaSuite) {
                ReservaSuite sui = (ReservaSuite) reservaEditar;
                chkJacuzzi.setSelected(sui.isJacuzzi());
                chkDesayuno.setSelected(sui.isDesayunoHabitacion());
            }
            actualizarCamposPorTipo();
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    @FXML
    private void onLimpiarHuesped() {
        cbHuesped.setValue(null);
        txtDocHuesped.setDisable(false);
        txtDocHuesped.clear();
        txtNombreHuesped.clear();
        txtCorreoHuesped.clear();
        txtDocHuesped.requestFocus();
    }

    @FXML
    private void onGuardar() {
        try {
            Huesped huesped = new Huesped(
                    txtDocHuesped.getText(),
                    txtNombreHuesped.getText(),
                    txtCorreoHuesped.getText()
            );
            Reserva reserva = construirReserva(huesped);

            huespedRepository.guardar(huesped);
            if (reservaEnEdicion == null) {
                reservaRepository.insertar(reserva);
                mensajeResultado = "Reserva " + reserva.getCodigo() + " registrada correctamente.";
            } else {
                reservaRepository.actualizar(reserva);
                mensajeResultado = "Reserva " + reserva.getCodigo() + " actualizada correctamente.";
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (DatosInvalidosException | IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    private Reserva construirReserva(Huesped huesped) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de habitación.");
        }
        String codigo = txtCodigo.getText();
        LocalDate fechaIngreso = dpFechaIngreso.getValue();
        int noches = leerEntero(txtNoches.getText(), "La cantidad de noches debe ser un número entero.");
        int cantidadHuespedes = leerEntero(txtHuespedes.getText(), "La cantidad de huéspedes debe ser un número entero.");
        String estado = cbEstado.getValue();
        boolean desc = reservaEnEdicion != null && reservaEnEdicion.isAplicarDescuento();

        if (ReservaIndividual.TIPO.equals(tipo)) {
            if (reservaEnEdicion == null) {
                return new ReservaIndividual(codigo, fechaIngreso, noches, cantidadHuespedes,
                        huesped, cbTipoCama.getValue(), chkEscritorio.isSelected());
            }
            return new ReservaIndividual(codigo, fechaIngreso, noches, cantidadHuespedes, estado,
                    huesped, desc, cbTipoCama.getValue(), chkEscritorio.isSelected());
        } else if (ReservaDoble.TIPO.equals(tipo)) {
            if (reservaEnEdicion == null) {
                return new ReservaDoble(codigo, fechaIngreso, noches, cantidadHuespedes,
                        huesped, cbConfigCamas.getValue(), cbVista.getValue());
            }
            return new ReservaDoble(codigo, fechaIngreso, noches, cantidadHuespedes, estado,
                    huesped, desc, cbConfigCamas.getValue(), cbVista.getValue());
        } else {
            if (reservaEnEdicion == null) {
                return new ReservaSuite(codigo, fechaIngreso, noches, cantidadHuespedes,
                        huesped, chkJacuzzi.isSelected(), chkDesayuno.isSelected());
            }
            return new ReservaSuite(codigo, fechaIngreso, noches, cantidadHuespedes, estado,
                    huesped, desc, chkJacuzzi.isSelected(), chkDesayuno.isSelected());
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esInd = ReservaIndividual.TIPO.equals(tipo);
        boolean esDob = ReservaDoble.TIPO.equals(tipo);
        boolean esSui = ReservaSuite.TIPO.equals(tipo);

        cbTipoCama.setDisable(!esInd);
        chkEscritorio.setDisable(!esInd);

        cbConfigCamas.setDisable(!esDob);
        cbVista.setDisable(!esDob);

        chkJacuzzi.setDisable(!esSui);
        chkDesayuno.setDisable(!esSui);
    }

    private void mostrarError(String mensaje) {
        lblMensajeForm.getStyleClass().setAll("label", "mensaje-error");
        lblMensajeForm.setText(mensaje);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }
}
