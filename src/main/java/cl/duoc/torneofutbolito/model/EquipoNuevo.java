package cl.duoc.torneofutbolito.model;

public class EquipoNuevo extends Equipo {
    private static final double TARIFA_BASE = 85000.0;
    private String barrioOrigen;
    private String nivelInicial;

    public EquipoNuevo(String codigo, String nombreEquipo, int cantidadJugadores,
                       int partidosJugados, int diferenciaGol, EstadoTorneo estado,
                       Delegado delegado, String barrioOrigen, String nivelInicial)
            throws ValidacionNegocioException {
        super(codigo, nombreEquipo, cantidadJugadores, partidosJugados, diferenciaGol, estado, delegado);
        setBarrioOrigen(barrioOrigen);
        setNivelInicial(nivelInicial);
    }

    @Override
    public String getTipoEquipo() {
        return "NUEVO";
    }

    @Override
    public double calcularMontoFinal() {
        if ("Amateur".equalsIgnoreCase(nivelInicial)) {
            return TARIFA_BASE * 0.90;
        }
        return TARIFA_BASE;
    }

    public String getBarrioOrigen() { return barrioOrigen; }

    public void setBarrioOrigen(String barrioOrigen) throws ValidacionNegocioException {
        if (barrioOrigen == null || barrioOrigen.trim().length() < 3) {
            throw new ValidacionNegocioException("El barrio de origen debe tener al menos 3 caracteres.");
        }
        this.barrioOrigen = barrioOrigen.trim();
    }

    public String getNivelInicial() { return nivelInicial; }

    public void setNivelInicial(String nivelInicial) throws ValidacionNegocioException {
        if (nivelInicial == null || nivelInicial.trim().isEmpty()) {
            throw new ValidacionNegocioException("Debe seleccionar un nivel inicial.");
        }
        this.nivelInicial = nivelInicial.trim();
    }
}