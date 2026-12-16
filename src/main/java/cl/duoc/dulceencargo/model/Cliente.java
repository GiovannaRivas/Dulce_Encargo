package cl.duoc.dulceencargo.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String direccion;

    public Cliente(String rut, String nombreCompleto, String telefono, String direccion) {
        this.setRut(rut);
        this.setNombreCompleto(nombreCompleto);
        this.setTelefono(telefono);
        this.setDireccion(direccion);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        if (rut.contains(".") || !rut.contains("-") || rut.length() < 9 || rut.length() > 10) {
            throw new IllegalArgumentException("El RUT debe escribirse sin puntos y con guion, ej: 12345678-9.");
        }
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.length() != 9) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos, ej: 912345678.");
        }
        for (int i = 0; i < telefono.length(); i++) {
            if (!Character.isDigit(telefono.charAt(i))) {
                throw new IllegalArgumentException("El teléfono debe tener 9 dígitos, ej: 912345678.");
            }
        }
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La dirección del cliente es obligatoria.");
        }
        this.direccion = direccion.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
