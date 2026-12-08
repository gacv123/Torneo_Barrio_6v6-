package cl.duoc.torneofutbolito.model;

public abstract class Equipo implements ILiquidable {

    protected String codigo;
    protected String nombreEquipo;
    protected int cantidadJugadores;
    protected int partidosJugados;
    protected int diferenciaGol;
    protected EstadoTorneo estado;
    protected Delegado delegado;

    public Equipo(String codigo, String nombreEquipo, int cantidadJugadores,
                  int partidosJugados, int diferenciaGol, EstadoTorneo estado,
                  Delegado delegado) throws ValidacionNegocioException {
        setCodigo(codigo);
        setNombreEquipo(nombreEquipo);
        setCantidadJugadores(cantidadJugadores);
        setPartidosJugados(partidosJugados);
        setDiferenciaGol(diferenciaGol);
        setEstado(estado);
        setDelegado(delegado);
    }

    public abstract String getTipoEquipo();

    @Override
    public double calcularCuotaPorJugador() {
        return calcularMontoFinal() / cantidadJugadores;
    }

    public double calcularCuotaPorJugador(double descuentoExtra) {
        if (descuentoExtra < 0) {
            throw new IllegalArgumentException("El descuento extra no puede ser negativo.");
        }
        double montoConDescuento = Math.max(0, calcularMontoFinal() - descuentoExtra);
        return montoConDescuento / cantidadJugadores;
    }

    @Override
    public String generarResumenLiquidacion() {
        return String.format("%s (%s) | Total: $%,.0f | Cuota (%d jug.): $%,.0f | Con bono (-$3.000): $%,.0f",
                nombreEquipo, getTipoEquipo(), calcularMontoFinal(),
                cantidadJugadores, calcularCuotaPorJugador(), calcularCuotaPorJugador(3000.0));
    }

    // Getters y Setters con validaciones de negocio
    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || !codigo.trim().matches("^FC-\\d{3}$")) {
            throw new ValidacionNegocioException("El código debe tener el formato FC-000 (ej: FC-001).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombreEquipo() { return nombreEquipo; }

    public void setNombreEquipo(String nombreEquipo) throws ValidacionNegocioException {
        if (nombreEquipo == null || nombreEquipo.trim().length() < 3) {
            throw new ValidacionNegocioException("El nombre del equipo debe tener al menos 3 caracteres.");
        }
        this.nombreEquipo = nombreEquipo.trim();
    }

    public int getCantidadJugadores() { return cantidadJugadores; }

    public void setCantidadJugadores(int cantidadJugadores) throws ValidacionNegocioException {
        if (cantidadJugadores < 9 || cantidadJugadores > 11) {
            throw new ValidacionNegocioException("La cantidad de jugadores debe estar entre 9 y 11.");
        }
        this.cantidadJugadores = cantidadJugadores;
    }

    public int getPartidosJugados() { return partidosJugados; }

    public void setPartidosJugados(int partidosJugados) throws ValidacionNegocioException {
        if (partidosJugados < 0 || partidosJugados > 10) {
            throw new ValidacionNegocioException("Los partidos jugados deben estar entre 0 y 10.");
        }
        this.partidosJugados = partidosJugados;
    }

    public int getDiferenciaGol() { return diferenciaGol; }

    public void setDiferenciaGol(int diferenciaGol) throws ValidacionNegocioException {
        if (diferenciaGol < -50 || diferenciaGol > 100) {
            throw new ValidacionNegocioException("La diferencia de gol debe estar entre -50 y 100.");
        }
        this.diferenciaGol = diferenciaGol;
    }

    public EstadoTorneo getEstado() { return estado; }

    public void setEstado(EstadoTorneo estado) throws ValidacionNegocioException {
        if (estado == null) {
            throw new ValidacionNegocioException("Debe seleccionar un estado válido para el torneo.");
        }
        this.estado = estado;
    }

    public Delegado getDelegado() { return delegado; }

    public void setDelegado(Delegado delegado) throws ValidacionNegocioException {
        if (delegado == null) {
            throw new ValidacionNegocioException("El equipo debe tener un delegado asignado.");
        }
        this.delegado = delegado;
    }
}