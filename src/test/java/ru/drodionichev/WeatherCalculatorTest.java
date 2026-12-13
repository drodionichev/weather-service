package ru.drodionichev;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeatherCalculatorTest {

    private static final String FORECAST_JSON = """
            {
                "forecasts": [
                    {"parts": {"day": {"temp_avg": 10}}},
                    {"parts": {"day": {"temp_avg": 20}}},
                    {"parts": {"day": {"temp_avg": 30}}}
                ]
            }
            """;

    @Test
    void shouldReturnCurrentTemperature() throws Exception {
        // Arrange
        String json = """
                {
                    "fact": {
                        "temp": 15
                    }
                }
                """;

        WeatherCalculator calculator = new WeatherCalculator(json);

        // Act
        int actual = calculator.getCurrentTemperature();

        // Assert
        assertEquals(15, actual);
    }

    @Test
    void shouldCalculateAverageTemperature() throws Exception {
        // Arrange

        WeatherCalculator calculator = new WeatherCalculator(FORECAST_JSON);

        // Act
        double actual = calculator.calculateAverageTemperature(3);

        // Assert
        assertEquals(20.0, actual, 0.0001);
    }

    @Test
    void shouldRespectForecastLimit() throws Exception{
        // Arrange
        WeatherCalculator calculator = new WeatherCalculator(FORECAST_JSON);

        // Act
        double actual = calculator.calculateAverageTemperature(2);

        // Assert
        assertEquals(15.0, actual, 0.0001);
    }

    @Test
    void shouldHandleLimitGreaterThanForecastCount() throws Exception{
        // Arrange
        WeatherCalculator calculator = new WeatherCalculator(FORECAST_JSON);

        // Act
        double actual = calculator.calculateAverageTemperature(5);

        // Assert
        assertEquals(20, actual, 0.0001);
    }

    @Test
    void shouldReturnNegativeTemperature() throws Exception{
        // Arrange
        String json = """
                {
                    "fact": {
                        "temp": -10
                    }
                }
                """;

        WeatherCalculator calculator = new WeatherCalculator(json);

        // Act
        int actual = calculator.getCurrentTemperature();

        // Assert
        assertEquals(-10, actual);
    }

    @Test
    void shouldThrowExceptionWhenForecastsAreEmpty() throws Exception {
        // Arrange
        String json = """
            {
                "forecasts": []
            }
            """;

        WeatherCalculator calculator = new WeatherCalculator(json);

        // Act & Assert

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateAverageTemperature(5));
    }

    @Test
    void shouldThrowExceptionWhenLimitIsZero() throws Exception {
        // Arrange
        WeatherCalculator calculator = new WeatherCalculator(FORECAST_JSON);

        // Act & Assert

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateAverageTemperature(0));
    }

    @Test
    void shouldThrowExceptionWhenLimitIsNegative() throws Exception {
        // Arrange
        WeatherCalculator calculator = new WeatherCalculator(FORECAST_JSON);

        // Act & Assert

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateAverageTemperature(-10));
    }

    @Test
    void shouldCalculateFractionalAverageTemperature() throws Exception {
        // Arrange
        String json = """
                {
                    "forecasts": [
                    {"parts": {"day": {"temp_avg": 10}}},
                    {"parts": {"day": {"temp_avg": 11}}}
                    ]
                }
                """;

        WeatherCalculator calculator = new WeatherCalculator(json);

        // Act
        double actual = calculator.calculateAverageTemperature(2);

        // Assert
        assertEquals(10.5, actual, 0.0001);
    }
}