package cl.duoc.dulceencargo.model;

public class Torta extends PedidoPasteleria {
    public static final double PRECIO_PORCION = 1500;
    public static final double RECARGO_TEMATICA = 8000;

    private int porciones;
    private boolean decoracionTematica;

    public Torta(String codigo, String entrega, String sabor, Cliente cliente,
                 int porciones, boolean decoracionTematica) {
        super(codigo, entrega, sabor, cliente);
        this.setPorciones(porciones);
        this.setDecoracionTematica(decoracionTematica);
    }

    public Torta(String codigo, String estado, String entrega, String sabor, Cliente cliente,
                 int porciones, boolean decoracionTematica) {
        super(codigo, estado, entrega, sabor, cliente);
        this.setPorciones(porciones);
        this.setDecoracionTematica(decoracionTematica);
    }

    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) {
        if (porciones < 8 || porciones > 40) {
            throw new IllegalArgumentException("Las porciones de la torta deben estar entre 8 y 40.");
        }
        this.porciones = porciones;
    }

    public boolean isDecoracionTematica() {
        return decoracionTematica;
    }

    public void setDecoracionTematica(boolean decoracionTematica) {
        this.decoracionTematica = decoracionTematica;
    }

    @Override
    public double calcularTotalPedido() {
        double total = PRECIO_PORCION * porciones;
        if (decoracionTematica) {
            total = total + RECARGO_TEMATICA;
        }
        return total + calcularRecargoDespacho();
    }

    @Override
    public String getTipo() {
        return "Torta";
    }

    @Override
    public String generarEtiquetaCocina() {
        String tematica = "No";
        if (decoracionTematica) {
            tematica = "Sí";
        }
        return "TORTA " + getCodigo() + " | " + porciones + " porciones | Sabor: " + getSabor()
                + " | Temática: " + tematica + " | " + getEntrega();
    }

    @Override
    public int calcularTiempoEstimado() {
        int horas = 24;
        if (decoracionTematica) {
            horas = horas + 12;
        }
        return horas;
    }
}
