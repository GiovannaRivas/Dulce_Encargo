package cl.duoc.dulceencargo.model;

public class Galletas extends PedidoPasteleria {
    public static final String[] TIPOS_GALLETA = {"Clasica", "Decorada", "Glaseada"};
    public static final double PRECIO_DOCENA = 6000;
    public static final double RECARGO_DECORADA = 3000;

    private int docenas;
    private String tipoGalleta;

    public Galletas(String codigo, String entrega, String sabor, Cliente cliente,
                    int docenas, String tipoGalleta) {
        super(codigo, entrega, sabor, cliente);
        this.setDocenas(docenas);
        this.setTipoGalleta(tipoGalleta);
    }

    public Galletas(String codigo, String estado, String entrega, String sabor, Cliente cliente,
                    int docenas, String tipoGalleta) {
        super(codigo, estado, entrega, sabor, cliente);
        this.setDocenas(docenas);
        this.setTipoGalleta(tipoGalleta);
    }

    public int getDocenas() {
        return docenas;
    }

    public void setDocenas(int docenas) {
        if (docenas < 1 || docenas > 12) {
            throw new IllegalArgumentException("Las docenas de galletas deben estar entre 1 y 12.");
        }
        this.docenas = docenas;
    }

    public String getTipoGalleta() {
        return tipoGalleta;
    }

    public void setTipoGalleta(String tipoGalleta) {
        if (!estaEnLista(tipoGalleta, TIPOS_GALLETA)) {
            throw new IllegalArgumentException("Selecciona el tipo de galleta: Clasica, Decorada o Glaseada.");
        }
        this.tipoGalleta = tipoGalleta;
    }

    @Override
    public double calcularTotalPedido() {
        double total = PRECIO_DOCENA * docenas;
        if (tipoGalleta.equals("Decorada")) {
            total = total + RECARGO_DECORADA;
        }
        return total + calcularRecargoDespacho();
    }

    @Override
    public String getTipo() {
        return "Galletas";
    }

    @Override
    public String generarEtiquetaCocina() {
        return "GALLETAS " + getCodigo() + " | " + docenas + " docena(s) | Sabor: " + getSabor()
                + " | Tipo: " + tipoGalleta + " | " + getEntrega();
    }

    @Override
    public int calcularTiempoEstimado() {
        int horas = 3 + docenas;
        if (!tipoGalleta.equals("Clasica")) {
            horas = horas + 2;
        }
        return horas;
    }
}
