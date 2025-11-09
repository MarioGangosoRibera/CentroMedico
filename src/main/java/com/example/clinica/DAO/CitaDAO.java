package com.example.clinica.DAO;

import com.example.clinica.Model.Cita;
import com.example.clinica.Util.HibernateUtil;
import com.example.clinica.Util.MongoUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import org.bson.Document;
import org.hibernate.Session;

import java.util.List;

public class CitaDAO {

    private Session session;

    public CitaDAO() {
        session = HibernateUtil.getSession();
    }

    public boolean insertarCita(Cita cita) {
        try {
            session.beginTransaction();
            session.save(cita);
            session.getTransaction().commit();

            Document doc = new Document("idCita", cita.getIdCita())
                    .append("fechaCita", cita.getFechaCita().toString())
                    .append("especialidad", cita.getEspecialidad().getNombreEspecialidad())
                    .append("paciente", new Document()
                            .append("idPaciente", cita.getPaciente().getIdPaciente())
                            .append("nombre", cita.getPaciente().getNombre())
                            .append("dni", cita.getPaciente().getDni()));

            MongoUtil.getCitasCollection().insertOne(doc);
            return true;
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            mostrarError("Error al insertar cita", e.getMessage());
            return false;
        }
    }

    public ObservableList<Cita> buscarPorPaciente(int idPaciente) {
        ObservableList<Cita> listaCitas = FXCollections.observableArrayList();
        try (Session localSession = HibernateUtil.getSession()) {
            List<Cita> citas = localSession.createQuery(
                            "FROM Cita c WHERE c.paciente.idPaciente = :id", Cita.class)
                    .setParameter("id", idPaciente)
                    .list();

            listaCitas.addAll(citas);
        } catch (Exception e) {
            mostrarError("Error al buscar citas", "No se pudieron obtener las citas del paciente: " + e.getMessage());
        }
        return listaCitas;
    }

    public boolean modificarCita(Cita cita) {
        try (Session localSession = HibernateUtil.getSession()) {
            localSession.beginTransaction();

            Cita existente = localSession.get(Cita.class, cita.getIdCita());
            if (existente != null) {
                existente.setFechaCita(cita.getFechaCita());
                existente.setEspecialidad(cita.getEspecialidad());
                existente.setPaciente(cita.getPaciente());
                localSession.update(existente);
            }

            localSession.getTransaction().commit();

            Document filtro = new Document("idCita", cita.getIdCita());
            Document actualizado = new Document("idCita", cita.getIdCita())
                    .append("fechaCita", cita.getFechaCita().toString())
                    .append("especialidad", cita.getEspecialidad().getNombreEspecialidad())
                    .append("paciente", new Document()
                            .append("idPaciente", cita.getPaciente().getIdPaciente())
                            .append("nombre", cita.getPaciente().getNombre())
                            .append("dni", cita.getPaciente().getDni()));

            MongoUtil.getCitasCollection().replaceOne(filtro, actualizado);

            return true;
        } catch (Exception e) {
            mostrarError("Error al modificar cita", e.getMessage());
            return false;
        }
    }

    public boolean eliminarCita(Cita cita) {
        try (Session localSession = HibernateUtil.getSession()) {
            localSession.beginTransaction();
            Cita existente = localSession.get(Cita.class, cita.getIdCita());
            if (existente != null) {
                localSession.delete(existente);
            }
            localSession.getTransaction().commit();

            MongoUtil.getCitasCollection().deleteOne(new Document("idCita", cita.getIdCita()));
            return true;
        } catch (Exception e) {
            mostrarError("Error al eliminar cita", e.getMessage());
            return false;
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
