package cl.duoc.dulceencargo.repository;

import cl.duoc.dulceencargo.dao.PedidoDao;
import cl.duoc.dulceencargo.dao.PersistenciaException;
import cl.duoc.dulceencargo.model.PedidoPasteleria;

import java.util.ArrayList;
import java.util.List;

public class PedidoRepository {
    public static final int MAX_ACTIVOS_POR_CLIENTE = 3;
    public static final int CAPACIDAD_TORTAS = 10;
    public static final int CAPACIDAD_CUPCAKES = 25;
    public static final int CAPACIDAD_GALLETAS = 20;

    private final PedidoDao pedidoDao;
    private final List<PedidoPasteleria> pedidos = new ArrayList<>();

    public PedidoRepository(PedidoDao pedidoDao) {
        this.pedidoDao = pedidoDao;
    }

    public void cargar() throws PersistenciaException {
        pedidos.clear();
        pedidos.addAll(pedidoDao.listarTodos());
    }

    public List<PedidoPasteleria> listarTodos() {
        return new ArrayList<>(pedidos);
    }

    public PedidoPasteleria buscarPorCodigo(String codigo) {
        for (PedidoPasteleria pedido : pedidos) {
            if (pedido.getCodigo().equals(codigo)) {
                return pedido;
            }
        }
        return null;
    }

    public List<PedidoPasteleria> buscar(String texto) {
        return buscar(texto, "Todos");
    }

    public List<PedidoPasteleria> buscar(String texto, String tipo) {
        List<PedidoPasteleria> resultado = new ArrayList<>();
        String textoBuscado = "";
        if (texto != null) {
            textoBuscado = texto.trim().toLowerCase();
        }

        for (PedidoPasteleria pedido : pedidos) {
            boolean coincideTipo = tipo == null || tipo.equals("Todos") || pedido.getTipo().equals(tipo);
            boolean coincideTexto = textoBuscado.isEmpty()
                    || pedido.getCodigo().toLowerCase().contains(textoBuscado)
                    || pedido.getCliente().getNombreCompleto().toLowerCase().contains(textoBuscado)
                    || pedido.getCliente().getRut().toLowerCase().contains(textoBuscado);

            if (coincideTipo && coincideTexto) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    public void registrar(PedidoPasteleria pedido) throws PersistenciaException {
        if (buscarPorCodigo(pedido.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un pedido con el código " + pedido.getCodigo() + ".");
        }
        validarLimites(pedido, null);

        if (!pedidoDao.insertar(pedido)) {
            throw new PersistenciaException("No se pudo registrar el pedido " + pedido.getCodigo() + ".");
        }
        pedidos.add(pedido);
    }

    public void actualizar(PedidoPasteleria pedido) throws PersistenciaException {
        PedidoPasteleria original = buscarPorCodigo(pedido.getCodigo());
        if (original == null) {
            throw new IllegalArgumentException("No existe el pedido " + pedido.getCodigo() + ".");
        }
        if (!original.puedeCambiarA(pedido.getEstado())) {
            throw new IllegalArgumentException("El estado no puede retroceder: el pedido está en "
                    + original.getEstado() + " y solo puede avanzar.");
        }
        validarLimites(pedido, original.getCodigo());

        if (!pedidoDao.actualizar(pedido)) {
            throw new PersistenciaException("No se pudo actualizar el pedido " + pedido.getCodigo() + ".");
        }
        pedidos.set(pedidos.indexOf(original), pedido);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        PedidoPasteleria pedido = buscarPorCodigo(codigo);
        if (pedido == null) {
            throw new IllegalArgumentException("No existe el pedido " + codigo + ".");
        }
        if (!pedidoDao.eliminar(codigo)) {
            throw new PersistenciaException("No se pudo eliminar el pedido " + codigo + ".");
        }
        pedidos.remove(pedido);
    }

    private void validarLimites(PedidoPasteleria pedido, String codigoExcluido) {
        if (!pedido.estaActivo()) {
            return;
        }

        int activosCliente = contarActivosPorCliente(pedido.getCliente().getRut(), codigoExcluido);
        if (activosCliente >= MAX_ACTIVOS_POR_CLIENTE) {
            throw new IllegalArgumentException("El cliente " + pedido.getCliente().getNombreCompleto()
                    + " ya tiene " + MAX_ACTIVOS_POR_CLIENTE + " pedidos activos (sin entregar).");
        }

        int activosTipo = contarActivosPorTipo(pedido.getTipo(), codigoExcluido);
        int capacidad = obtenerCapacidad(pedido.getTipo());
        if (activosTipo >= capacidad) {
            throw new IllegalArgumentException("La cocina está al máximo: ya hay " + capacidad + " pedidos de "
                    + pedido.getTipo() + " sin entregar.");
        }
    }

    public int contarActivosPorCliente(String rut, String codigoExcluido) {
        int contador = 0;
        for (PedidoPasteleria pedido : pedidos) {
            if (pedido.estaActivo()
                    && pedido.getCliente().getRut().equals(rut)
                    && !pedido.getCodigo().equals(codigoExcluido)) {
                contador++;
            }
        }
        return contador;
    }

    public int contarActivosPorTipo(String tipo, String codigoExcluido) {
        int contador = 0;
        for (PedidoPasteleria pedido : pedidos) {
            if (pedido.estaActivo()
                    && pedido.getTipo().equals(tipo)
                    && !pedido.getCodigo().equals(codigoExcluido)) {
                contador++;
            }
        }
        return contador;
    }

    private int obtenerCapacidad(String tipo) {
        if (tipo.equals("Torta")) {
            return CAPACIDAD_TORTAS;
        } else if (tipo.equals("Cupcakes")) {
            return CAPACIDAD_CUPCAKES;
        }
        return CAPACIDAD_GALLETAS;
    }
}
