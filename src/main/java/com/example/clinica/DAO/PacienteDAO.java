package com.example.clinica.DAO;

import com.example.clinica.Model.Paciente;

import java.sql.*;

public class PacienteDAO {
    private Connection connection;

    public PacienteDAO(){
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost/centromedico",
                    "root",
                    "toor");
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public Paciente buscarPorDni(String dni){
        String sql = "SELECT * FROM Pacientes WHERE dni = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setString(1, dni);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                Paciente p = new Paciente();
                p.setIdPaciente(rs.getInt("idPaciente"));
                p.setDni(rs.getString("dni"));
                p.setNombre(rs.getString("Nombre"));
                p.setDireccion(rs.getString("Direccion"));
                p.setTelefono(rs.getString("Telefono"));

                return p;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
