package cl.duoc.torneofutbolito.model;

public interface ILiquidable {
    double calcularMontoFinal();
    double calcularCuotaPorJugador();
    String generarResumenLiquidacion();
}