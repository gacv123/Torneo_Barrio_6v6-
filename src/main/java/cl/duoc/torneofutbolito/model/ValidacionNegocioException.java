package cl.duoc.torneofutbolito.model;

public class ValidacionNegocioException extends Exception {
    public ValidacionNegocioException(String mensaje) {
        super(mensaje);
    }
}