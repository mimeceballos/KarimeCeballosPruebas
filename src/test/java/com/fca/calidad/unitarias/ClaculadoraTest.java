package com.fca.calidad.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

public class ClaculadoraTest {

    private Calculadora miCalculadora;

    @BeforeEach
    public void setUp() {
        miCalculadora = new Calculadora();
    }

    @ParameterizedTest(name = "Caso [{index}]: {0} + {1} = {2}")
    @CsvSource({
        "4.0, 3.0, 7.0",
        "-2.0, -3.0, -5.0",
        "10.0, 0.0, 10.0",
        "-5.0, 8.0, 3.0",
        "2.5, 3.5, 6.0",
        "0.0, 0.0, 0.0"
    })
    public void testSumaParametrizada(double operador1, double operador2, double resultadoEsperado) {
        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.suma(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testSuma() {
        // Arrange (Preparación)
        double operador1 = 4.0;
        double operador2 = 3.0;
        double resultadoEsperado = 7.0;

        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.suma(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testSumaNegativos() {
        // Arrange (Preparación)
        double operador1 = -2.0;
        double operador2 = -3.0;
        double resultadoEsperado = -5.0;

        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.suma(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testSumaConCero() {
        // Arrange (Preparación)
        double operador1 = 10.0;
        double operador2 = 0.0;
        double resultadoEsperado = 10.0;

        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.suma(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testMultiplica() {
        // Arrange (Preparación)
        double operador1 = 4.0;
        double operador2 = 3.0;
        double resultadoEsperado = 12.0;

        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.multiplica(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testMultiplicaPorCero() {
        // Arrange (Preparación)
        double operador1 = 5.0;
        double operador2 = 0.0;
        double resultadoEsperado = 0.0;

        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.multiplica(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testDivide() {
        // Arrange (Preparación)
        double operador1 = 10.0;
        double operador2 = 2.0;
        double resultadoEsperado = 5.0;

        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.divide(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testDividePorCero() {
        // Arrange (Preparación)
        double operador1 = 10.0;
        double operador2 = 0.0;
        double resultadoEsperado = Double.POSITIVE_INFINITY;

        // Act (Ejecución)
        double resultadoEjecucion = miCalculadora.divide(operador1, operador2);

        // Assert (Verificación con AssertJ)
        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }
}
