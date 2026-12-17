package cl.duoc.dulceencargo.repository;

import cl.duoc.dulceencargo.dao.ClienteDao;
import cl.duoc.dulceencargo.dao.PersistenciaException;
import cl.duoc.dulceencargo.model.Cliente;

import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {
    private final ClienteDao clienteDao;
    private final List<Cliente> clientes = new ArrayList<>();

    public ClienteRepository(ClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public void cargar() throws PersistenciaException {
        clientes.clear();
        clientes.addAll(clienteDao.listarTodos());
    }

    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes);
    }

    public Cliente buscarPorRut(String rut) {
        for (Cliente cliente : clientes) {
            if (cliente.getRut().equals(rut)) {
                return cliente;
            }
        }
        return null;
    }

    public void registrar(Cliente cliente) throws PersistenciaException {
        if (buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        if (!clienteDao.insertar(cliente)) {
            throw new PersistenciaException("No se pudo registrar el cliente " + cliente.getRut() + ".");
        }
        clientes.add(cliente);
    }
}
