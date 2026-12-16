package cl.duoc.dulceencargo.dao;

import cl.duoc.dulceencargo.database.DatabaseConnection;
import cl.duoc.dulceencargo.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDaoMySQL implements ClienteDao {

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, direccion FROM cliente ORDER BY nombre_completo";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion"));
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes. Revisa que MySQL esté iniciado en XAMPP.", e);
        }
        return clientes;
    }

    @Override
    public boolean insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono, direccion) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el cliente.", e);
        }
    }
}
