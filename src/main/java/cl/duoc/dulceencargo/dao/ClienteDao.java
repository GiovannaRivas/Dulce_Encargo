package cl.duoc.dulceencargo.dao;

import cl.duoc.dulceencargo.model.Cliente;

import java.util.List;

public interface ClienteDao {

    List<Cliente> listarTodos() throws PersistenciaException;

    boolean insertar(Cliente cliente) throws PersistenciaException;
}
