package cl.duoc.torneofutbolito.model;

public class EquipoHistorico extends Equipo {
    private static final double TARIFA_BASE = 80000.0;
    private int torneosPrevios;
    private String mejorPuesto;

    public EquipoHistorico(String codigo, String nombreEquipo, int cantidadJugadores,
                           int partidosJugados, int diferenciaGol, EstadoTorneo estado,
                           Delegado delegado, int torneosPrevios, String mejorPuesto)
            throws ValidacionNegocioException {
        super(codigo, nombreEquipo, cantidadJugadores, partidosJugados, diferenciaGol, estado, delegado);
        setTorneosPrevios(torneosPrevios);
        setMejorPuesto(mejorPuesto);
    }

    @Override
    public String getTipoEquipo() {
        return "HISTORICO";
    }

    @Override
    public double calcularMontoFinal() {
        if (torneosPrevios >= 3) {
            return TARIFA_BASE * 0.85;
        }
        return TARIFA_BASE;
    }

    public int getTorneosPrevios() { return torneosPrevios; }

    public void setTorneosPrevios(int torneosPrevios) throws ValidacionNegocioException {
        if (torneosPrevios < 1 || torneosPrevios > 20) {
            throw new ValidacionNegocioException("Los torneos previos deben estar entre 1 y 20.");
        }
        this.torneosPrevios = torneosPrevios;
    }

    public String getMejorPuesto() { return mejorPuesto; }

    public void setMejorPuesto(String mejorPuesto) throws ValidacionNegocioException {
        if (mejorPuesto == null || mejorPuesto.trim().isEmpty()) {
            throw new ValidacionNegocioException("Debe seleccionar el mejor puesto obtenido.");
        }
        this.mejorPuesto = mejorPuesto.trim();
    }
}