package cl.duoc.torneofutbolito.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EquipoTest {

    private Delegado delegadoValido;

    @BeforeEach
    void setUp() throws ValidacionNegocioException {
        delegadoValido = new Delegado(
                "12345678-9",
                "Carlos Muñoz",
                "912345678"
        );
    }

    @Test
    @DisplayName("EquipoNuevo Amateur aplica 10% de descuento sobre tarifa base ($85.000)")
    void testEquipoNuevoAmateurConDescuento() throws ValidacionNegocioException {
        EquipoNuevo equipo = new EquipoNuevo(
                "FC-101",
                "Los Rayos FC",
                10,
                0,
                0,
                EstadoTorneo.INSCRITO,
                delegadoValido,
                "Cerrillos",
                "Amateur"
        );

        // Tarifa base = 85.000 -> 10% descuento -> Total = 76.500 -> Cuota (10 jug.) = 7.650
        assertEquals(76500.0, equipo.calcularMontoFinal(), 0.01);
        assertEquals(7650.0, equipo.calcularCuotaPorJugador(), 0.01);
    }

    @Test
    @DisplayName("EquipoHistorico con 3 o más torneos aplica 15% de descuento sobre tarifa base ($80.000)")
    void testEquipoHistoricoConDescuento() throws ValidacionNegocioException {
        EquipoHistorico equipo = new EquipoHistorico(
                "FC-202",
                "Atlético Maipú",
                10,
                2,
                3,
                EstadoTorneo.EN_COMPETENCIA,
                delegadoValido,
                3,
                "Campeón"
        );

        // Tarifa base = 80.000 -> 15% descuento -> Total = 68.000 -> Cuota (10 jug.) = 6.800
        assertEquals(68000.0, equipo.calcularMontoFinal(), 0.01);
        assertEquals(6800.0, equipo.calcularCuotaPorJugador(), 0.01);
    }

    @Test
    @DisplayName("Sobrecarga calcularCuotaPorJugador aplica bono de descuento extra correctamente")
    void testSobrecargaCalcularCuotaPorJugador() throws ValidacionNegocioException {
        EquipoNuevo equipo = new EquipoNuevo(
                "FC-105",
                "Estrella del Sur",
                10,
                1,
                0,
                EstadoTorneo.INSCRITO,
                delegadoValido,
                "Santiago",
                "Competitivo" // Sin descuento base (0%) -> Total = 85.000
        );

        // Total 85.000 - 5.000 bono extra = 80.000 / 10 jugadores = 8.000
        assertEquals(8000.0, equipo.calcularCuotaPorJugador(5000.0), 0.01);
    }

    @Test
    @DisplayName("Validación de código de equipo lanza ValidacionNegocioException si no cumple FC-000")
    void testCodigoEquipoInvalido() {
        assertThrows(ValidacionNegocioException.class, () -> new EquipoNuevo(
                "INVALIDO",
                "Equipo Prueba",
                10,
                0,
                0,
                EstadoTorneo.INSCRITO,
                delegadoValido,
                "Cerrillos",
                "Amateur"
        ));
    }

    @Test
    @DisplayName("Validación de RUT de delegado lanza ValidacionNegocioException ante formato incorrecto")
    void testRutDelegadoInvalido() {
        assertThrows(ValidacionNegocioException.class, () -> new Delegado(
                "1234",
                "Juan Pérez",
                "987654321"
        ));
    }
}