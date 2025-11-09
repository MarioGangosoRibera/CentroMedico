package com.example.clinica.Controller;

import com.example.clinica.DAO.CitaDAO;
import com.example.clinica.DAO.PacienteDAO;
import com.example.clinica.Model.Cita;
import com.example.clinica.Model.Especialidad;
import com.example.clinica.Model.Paciente;
import com.example.clinica.Util.JsonUtil;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class ClinicaController implements Initializable {

    @FXML
    private ComboBox<Especialidad> cbEspecialidad;

    @FXML
    private DatePicker datePicker;

    @FXML
    private TableView<Cita> tableView;

    @FXML
    private TableColumn<Cita, String> tcEspecialidad;

    @FXML
    private TableColumn<Cita, LocalDate> tcFecha;

    @FXML
    private TableColumn<Cita, Integer> tcNCita;

    @FXML
    private TextField txtDireccion;

    @FXML
    private TextField txtDni;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtNumeroCita;

    @FXML
    private TextField txtTelefono;

    private Paciente pacienteActual;
    private PacienteDAO pacienteDAO = new PacienteDAO();
    private CitaDAO citaDAO = new CitaDAO();

    @FXML
    void onClickBorrar(ActionEvent event) {
        Cita citaSeleccionada = tableView.getSelectionModel().getSelectedItem();

        if (citaSeleccionada == null) {
            mostrarAlerta("Sin selección", "Debes seleccionar una cita para borrar.");
            return;
        }

        boolean ok = citaDAO.eliminarCita(citaSeleccionada);
        if (ok) {
            mostrarAlerta("Cita eliminada", "La cita ha sido borrada correctamente.");
            onClickVerCitasPaciente(null);
            onClickLimpiarCampos(null);
        }
    }

    @FXML
    void onClickLimpiarCampos(ActionEvent event) {
        txtDni.clear();
        txtNombre.clear();
        txtDireccion.clear();
        txtTelefono.clear();
        txtNumeroCita.clear();
        datePicker.setValue(null);
        cbEspecialidad.setValue(null);
        tableView.getSelectionModel().clearSelection();

        txtNombre.setDisable(false);
        txtDireccion.setDisable(false);
        txtTelefono.setDisable(false);

        pacienteActual = null;
    }

    @FXML
    void onClickModificar(ActionEvent event) {
        Cita citaSeleccionada = tableView.getSelectionModel().getSelectedItem();

        if (citaSeleccionada == null) {
            mostrarAlerta("Sin selección", "Debes seleccionar una cita para modificar.");
            return;
        }

        if (cbEspecialidad.getValue() == null || datePicker.getValue() == null) {
            mostrarAlerta("Datos incompletos", "Selecciona una especialidad y una fecha.");
            return;
        }

        citaSeleccionada.setFechaCita(datePicker.getValue());
        citaSeleccionada.setEspecialidad(cbEspecialidad.getValue());
        citaSeleccionada.setPaciente(pacienteActual);

        boolean ok = citaDAO.modificarCita(citaSeleccionada);
        if (ok) {
            mostrarAlerta("Cita modificada", "La cita ha sido actualizada correctamente.");
            onClickVerCitasPaciente(null);
            onClickLimpiarCampos(null);
        }
    }

    @FXML
    void onClickNuevo(ActionEvent event) {
        if (pacienteActual == null || cbEspecialidad.getValue() == null || datePicker.getValue() == null) {
            mostrarAlerta("Datos incompletos", "Debes seleccionar un paciente, una especialidad y una fecha.");
            return;
        }

        Cita nuevaCita = new Cita();
        nuevaCita.setFechaCita(datePicker.getValue());
        nuevaCita.setEspecialidad(cbEspecialidad.getValue());
        nuevaCita.setPaciente(pacienteActual);

        boolean ok = citaDAO.insertarCita(nuevaCita);
        if (ok) {
            mostrarAlerta("Cita creada", "La cita ha sido registrada correctamente.");
            onClickVerCitasPaciente(null); // refrescar tabla
            onClickLimpiarCampos(null);    // limpiar formulario
        }
    }

    @FXML
    void onClickVerCitasPaciente(ActionEvent event) {
        if (pacienteActual == null) {
            mostrarAlerta("Paciente no seleccionado", "Busca primero un paciente por DNI.");
            return;
        }

        // Obtener citas del paciente
        java.util.List<Cita> listaCitas = citaDAO.buscarPorPaciente(pacienteActual.getIdPaciente());

        // Mostrar en la tabla
        tableView.setItems(FXCollections.observableArrayList(listaCitas));

        // Verificar si hay citas
        if (listaCitas.size() == 0) {
            mostrarAlerta("Sin citas", "Este paciente no tiene citas registradas.");
        } else {
            // Verificar si alguna es para hoy
            for (Cita cita : listaCitas) {
                if (cita.getFechaCita() != null && cita.getFechaCita().equals(LocalDate.now())) {
                    Alert alerta = new Alert(Alert.AlertType.INFORMATION);
                    alerta.setTitle("Cita para hoy");
                    alerta.setHeaderText(null);
                    alerta.setContentText("Este paciente tiene al menos una cita para hoy.");
                    alerta.showAndWait();
                    break;
                }
            }
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        txtDni.setOnKeyPressed(this::buscarPacientePorDni);
        cbEspecialidad.setItems(FXCollections.observableArrayList(JsonUtil.cargarEspecialidades()));

        tcNCita.setCellValueFactory(new PropertyValueFactory<>("idCita"));
        tcFecha.setCellValueFactory(new PropertyValueFactory<>("fechaCita"));
        tcEspecialidad.setCellValueFactory(cellData ->
                        new javafx.beans.property.SimpleStringProperty(
                                cellData.getValue().getEspecialidad().getNombreEspecialidad()
                        )
        );

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtNumeroCita.setText(String.valueOf(newSel.getIdCita()));
                datePicker.setValue(newSel.getFechaCita());
                cbEspecialidad.setValue(newSel.getEspecialidad());
            }
        });
    }

    private void buscarPacientePorDni(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER){
            String dni = txtDni.getText();
            Paciente paciente = pacienteDAO.buscarPorDni(dni);
            if (paciente != null){
                pacienteActual = paciente;
                txtNombre.setText(paciente.getNombre());
                txtDireccion.setText(paciente.getDireccion());
                txtTelefono.setText(paciente.getTelefono());

                txtNombre.setDisable(true);
                txtDireccion.setDisable(true);
                txtTelefono.setDisable(true);
            } else {
                mostrarAlerta("Paciente no encontrado", "No existe paciente con ese dni");
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
