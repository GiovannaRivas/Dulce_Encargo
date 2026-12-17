package cl.duoc.dulceencargo.dao;

import cl.duoc.dulceencargo.database.DatabaseConnection;
import cl.duoc.dulceencargo.model.Cliente;
import cl.duoc.dulceencargo.model.Cupcakes;
import cl.duoc.dulceencargo.model.Galletas;
import cl.duoc.dulceencargo.model.PedidoPasteleria;
import cl.duoc.dulceencargo.model.Torta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PedidoDaoMySQL implements PedidoDao {
    private static final int TIPO_TORTA = 1;
    private static final int TIPO_CUPCAKES = 2;
    private static final int TIPO_GALLETAS = 3;

    @Override
    public List<PedidoPasteleria> listarTodos() throws PersistenciaException {
        List<PedidoPasteleria> pedidos = new ArrayList<>();
        String sql = "SELECT p.codigo, p.id_tipo, p.estado, p.entrega, p.sabor, "
                + "p.porciones, p.decoracion_tematica, p.cajas, p.relleno, p.docenas, p.tipo_galleta, "
                + "c.rut, c.nombre_completo, c.telefono, c.direccion "
                + "FROM pedido p INNER JOIN cliente c ON p.rut_cliente = c.rut "
                + "ORDER BY p.codigo";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion"));

                String codigo = rs.getString("codigo");
                String estado = rs.getString("estado");
                String entrega = rs.getString("entrega");
                String sabor = rs.getString("sabor");
                int tipo = rs.getInt("id_tipo");

                if (tipo == TIPO_TORTA) {
                    pedidos.add(new Torta(codigo, estado, entrega, sabor, cliente,
                            rs.getInt("porciones"), rs.getBoolean("decoracion_tematica")));
                } else if (tipo == TIPO_CUPCAKES) {
                    pedidos.add(new Cupcakes(codigo, estado, entrega, sabor, cliente,
                            rs.getInt("cajas"), rs.getString("relleno")));
                } else if (tipo == TIPO_GALLETAS) {
                    pedidos.add(new Galletas(codigo, estado, entrega, sabor, cliente,
                            rs.getInt("docenas"), rs.getString("tipo_galleta")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pedidos. Revisa que MySQL esté iniciado en XAMPP.", e);
        }
        return pedidos;
    }

    @Override
    public boolean insertar(PedidoPasteleria pedido) throws PersistenciaException {
        try (Connection con = DatabaseConnection.getConnection()) {

            if (pedido instanceof Torta) {
                Torta torta = (Torta) pedido;
                String sql = "INSERT INTO pedido (codigo, id_tipo, rut_cliente, estado, entrega, sabor, "
                        + "porciones, decoracion_tematica) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    llenarDatosComunes(ps, torta, TIPO_TORTA);
                    ps.setInt(7, torta.getPorciones());
                    ps.setBoolean(8, torta.isDecoracionTematica());
                    return ps.executeUpdate() > 0;
                }
            } else if (pedido instanceof Cupcakes) {
                Cupcakes cupcakes = (Cupcakes) pedido;
                String sql = "INSERT INTO pedido (codigo, id_tipo, rut_cliente, estado, entrega, sabor, "
                        + "cajas, relleno) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    llenarDatosComunes(ps, cupcakes, TIPO_CUPCAKES);
                    ps.setInt(7, cupcakes.getCajas());
                    ps.setString(8, cupcakes.getRelleno());
                    return ps.executeUpdate() > 0;
                }
            } else if (pedido instanceof Galletas) {
                Galletas galletas = (Galletas) pedido;
                String sql = "INSERT INTO pedido (codigo, id_tipo, rut_cliente, estado, entrega, sabor, "
                        + "docenas, tipo_galleta) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    llenarDatosComunes(ps, galletas, TIPO_GALLETAS);
                    ps.setInt(7, galletas.getDocenas());
                    ps.setString(8, galletas.getTipoGalleta());
                    return ps.executeUpdate() > 0;
                }
            }
            return false;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el pedido " + pedido.getCodigo() + ".", e);
        }
    }

    @Override
    public boolean actualizar(PedidoPasteleria pedido) throws PersistenciaException {
        try (Connection con = DatabaseConnection.getConnection()) {

            if (pedido instanceof Torta) {
                Torta torta = (Torta) pedido;
                String sql = "UPDATE pedido SET id_tipo = ?, rut_cliente = ?, estado = ?, entrega = ?, sabor = ?, "
                        + "porciones = ?, decoracion_tematica = ?, "
                        + "cajas = NULL, relleno = NULL, docenas = NULL, tipo_galleta = NULL "
                        + "WHERE codigo = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    llenarDatosActualizar(ps, torta, TIPO_TORTA);
                    ps.setInt(6, torta.getPorciones());
                    ps.setBoolean(7, torta.isDecoracionTematica());
                    ps.setString(8, torta.getCodigo());
                    return ps.executeUpdate() > 0;
                }
            } else if (pedido instanceof Cupcakes) {
                Cupcakes cupcakes = (Cupcakes) pedido;
                String sql = "UPDATE pedido SET id_tipo = ?, rut_cliente = ?, estado = ?, entrega = ?, sabor = ?, "
                        + "cajas = ?, relleno = ?, "
                        + "porciones = NULL, decoracion_tematica = NULL, docenas = NULL, tipo_galleta = NULL "
                        + "WHERE codigo = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    llenarDatosActualizar(ps, cupcakes, TIPO_CUPCAKES);
                    ps.setInt(6, cupcakes.getCajas());
                    ps.setString(7, cupcakes.getRelleno());
                    ps.setString(8, cupcakes.getCodigo());
                    return ps.executeUpdate() > 0;
                }
            } else if (pedido instanceof Galletas) {
                Galletas galletas = (Galletas) pedido;
                String sql = "UPDATE pedido SET id_tipo = ?, rut_cliente = ?, estado = ?, entrega = ?, sabor = ?, "
                        + "docenas = ?, tipo_galleta = ?, "
                        + "porciones = NULL, decoracion_tematica = NULL, cajas = NULL, relleno = NULL "
                        + "WHERE codigo = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    llenarDatosActualizar(ps, galletas, TIPO_GALLETAS);
                    ps.setInt(6, galletas.getDocenas());
                    ps.setString(7, galletas.getTipoGalleta());
                    ps.setString(8, galletas.getCodigo());
                    return ps.executeUpdate() > 0;
                }
            }
            return false;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el pedido " + pedido.getCodigo() + ".", e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM pedido WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el pedido " + codigo + ".", e);
        }
    }

    private void llenarDatosComunes(PreparedStatement ps, PedidoPasteleria pedido, int tipo) throws SQLException {
        ps.setString(1, pedido.getCodigo());
        ps.setInt(2, tipo);
        ps.setString(3, pedido.getCliente().getRut());
        ps.setString(4, pedido.getEstado());
        ps.setString(5, pedido.getEntrega());
        ps.setString(6, pedido.getSabor());
    }

    private void llenarDatosActualizar(PreparedStatement ps, PedidoPasteleria pedido, int tipo) throws SQLException {
        ps.setInt(1, tipo);
        ps.setString(2, pedido.getCliente().getRut());
        ps.setString(3, pedido.getEstado());
        ps.setString(4, pedido.getEntrega());
        ps.setString(5, pedido.getSabor());
    }
}
