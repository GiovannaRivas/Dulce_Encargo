package cl.duoc.dulceencargo.model;

public abstract class PedidoPasteleria implements Etiquetable {
    public static final String[] ESTADOS = {"RECIBIDO", "HORNEANDO", "LISTO", "ENTREGADO"};
    public static final String[] ENTREGAS = {"Retiro", "Despacho"};
    public static final double RECARGO_DESPACHO = 4000;

    private final String codigo;
    private String estado;
    private String entrega;
    private String sabor;
    private Cliente cliente;

    public PedidoPasteleria(String codigo, String entrega, String sabor, Cliente cliente) {
        validarCodigo(codigo);
        this.codigo = codigo;
        this.setEstado(ESTADOS[0]);
        this.setEntrega(entrega);
        this.setSabor(sabor);
        this.setCliente(cliente);
    }

    public PedidoPasteleria(String codigo, String estado, String entrega, String sabor, Cliente cliente) {
        validarCodigo(codigo);
        this.codigo = codigo;
        this.setEstado(estado);
        this.setEntrega(entrega);
        this.setSabor(sabor);
        this.setCliente(cliente);
    }

    private static void validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del pedido es obligatorio.");
        }
        boolean formatoCorrecto = codigo.length() == 9 && codigo.startsWith("PAS-") && codigo.endsWith("-D");
        if (formatoCorrecto) {
            for (int i = 4; i < 7; i++) {
                if (!Character.isDigit(codigo.charAt(i))) {
                    formatoCorrecto = false;
                }
            }
        }
        if (!formatoCorrecto) {
            throw new IllegalArgumentException("El código debe tener el formato PAS-000-D, ej: PAS-112-D.");
        }
    }

    protected static boolean estaEnLista(String valor, String[] lista) {
        for (String opcion : lista) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    public static int posicionEstado(String estado) {
        for (int i = 0; i < ESTADOS.length; i++) {
            if (ESTADOS[i].equals(estado)) {
                return i;
            }
        }
        return -1;
    }

    public boolean puedeCambiarA(String nuevoEstado) {
        return posicionEstado(nuevoEstado) >= posicionEstado(this.estado);
    }

    public boolean estaActivo() {
        return !estado.equals("ENTREGADO");
    }

    protected double calcularRecargoDespacho() {
        if (entrega.equals("Despacho")) {
            return RECARGO_DESPACHO;
        }
        return 0;
    }

    public abstract double calcularTotalPedido();

    public abstract String getTipo();

    public double getTotalPedido() {
        return calcularTotalPedido();
    }

    public String getNombreCliente() {
        return cliente.getNombreCompleto();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!estaEnLista(estado, ESTADOS)) {
            throw new IllegalArgumentException("El estado debe ser RECIBIDO, HORNEANDO, LISTO o ENTREGADO.");
        }
        this.estado = estado;
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        if (!estaEnLista(entrega, ENTREGAS)) {
            throw new IllegalArgumentException("Selecciona el tipo de entrega: Retiro o Despacho.");
        }
        this.entrega = entrega;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        if (sabor == null || sabor.trim().isEmpty()) {
            throw new IllegalArgumentException("El sabor del pedido es obligatorio.");
        }
        this.sabor = sabor.trim();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El pedido debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " - " + cliente.getNombreCompleto();
    }
}
