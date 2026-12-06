package cl.duoc.torneofutbolito.model;

public enum EstadoTorneo {
    INSCRITO("Inscrito"),
    EN_COMPETENCIA("En Competencia"),
    CLASIFICADO("Clasificado"),
    ELIMINADO("Eliminado");

    private final String etiqueta;

    EstadoTorneo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}