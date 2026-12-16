package cl.duoc.dulceencargo.dao;

import cl.duoc.dulceencargo.model.PedidoPasteleria;

import java.util.List;

public interface PedidoDao {

    List<PedidoPasteleria> listarTodos() throws PersistenciaException;

    boolean insertar(PedidoPasteleria pedido) throws PersistenciaException;

    boolean actualizar(PedidoPasteleria pedido) throws PersistenciaException;

    boolean eliminar(String codigo) throws PersistenciaException;
}
