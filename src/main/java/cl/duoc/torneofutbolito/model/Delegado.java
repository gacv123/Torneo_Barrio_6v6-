package cl.duoc.torneofutbolito.model;

public class Delegado {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Delegado(String rut, String nombreCompleto, String telefono) throws ValidacionNegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws ValidacionNegocioException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[0-9Kk]$")) {
            throw new ValidacionNegocioException("El RUT del delegado debe tener formato 12345678-9.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionNegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new ValidacionNegocioException("El nombre del delegado debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws ValidacionNegocioException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new ValidacionNegocioException("El teléfono del delegado debe tener 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}