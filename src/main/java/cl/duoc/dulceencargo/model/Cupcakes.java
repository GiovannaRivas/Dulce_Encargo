package cl.duoc.dulceencargo.model;

public class Cupcakes extends PedidoPasteleria {
    public static final String[] RELLENOS = {"Sin", "Manjar", "Nutella"};
    public static final double PRECIO_CAJA = 9000;
    public static final double RECARGO_NUTELLA = 2000;

    private int cajas;
    private String relleno;

    public Cupcakes(String codigo, String entrega, String sabor, Cliente cliente,
                    int cajas, String relleno) {
        super(codigo, entrega, sabor, cliente);
        this.setCajas(cajas);
        this.setRelleno(relleno);
    }

    public Cupcakes(String codigo, String estado, String entrega, String sabor, Cliente cliente,
                    int cajas, String relleno) {
        super(codigo, estado, entrega, sabor, cliente);
        this.setCajas(cajas);
        this.setRelleno(relleno);
    }

    public int getCajas() {
        return cajas;
    }

    public void setCajas(int cajas) {
        if (cajas < 1 || cajas > 10) {
            throw new IllegalArgumentException("Las cajas de cupcakes deben estar entre 1 y 10.");
        }
        this.cajas = cajas;
    }

    public String getRelleno() {
        return relleno;
    }

    public void setRelleno(String relleno) {
        if (!estaEnLista(relleno, RELLENOS)) {
            throw new IllegalArgumentException("Selecciona el relleno: Sin, Manjar o Nutella.");
        }
        this.relleno = relleno;
    }

    @Override
    public double calcularTotalPedido() {
        double total = PRECIO_CAJA * cajas;
        if (relleno.equals("Nutella")) {
            total = total + RECARGO_NUTELLA;
        }
        return total + calcularRecargoDespacho();
    }

    @Override
    public String getTipo() {
        return "Cupcakes";
    }

    @Override
    public String generarEtiquetaCocina() {
        return "CUPCAKES " + getCodigo() + " | " + cajas + " caja(s) | Sabor: " + getSabor()
                + " | Relleno: " + relleno + " | " + getEntrega();
    }

    @Override
    public int calcularTiempoEstimado() {
        return 4 + cajas;
    }
}
