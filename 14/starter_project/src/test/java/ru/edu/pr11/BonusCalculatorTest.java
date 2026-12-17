package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BonusCalculatorTest {
    @Test
    void basicBonusTest() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);
        BonusCalculator calculator = new BonusCalculator();
        double actual = calculator.calculate(p);
        assertEquals(5000, actual, 0.01);
    }

    @Test
    void rateCompositionTest() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 5, 6);
        BonusCalculator calculator = new BonusCalculator();
        double actual = calculator.calculate(p);
        assertEquals(12000, actual, 0.01);
    }

    @Test
    void ratingBonusTest() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance four = new EmployeePerformance(100000, 80, 4, 2);
        EmployeePerformance five = new EmployeePerformance(100000, 80, 5, 2);
        double first = calculator.calculate(four);
        double second = calculator.calculate(five);
        assertEquals(5000, first, 0.01);
        assertEquals(10000, second, 0.01);
        assertEquals(5000, second - first, 0.01);
    }

    @Test
    void yearsBonusTest() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance five = new EmployeePerformance(100000, 80, 4, 5);
        EmployeePerformance six = new EmployeePerformance(100000, 80, 4, 6);
        double first = calculator.calculate(five);
        double second = calculator.calculate(six);
        assertEquals(5000, first, 0.01);
        assertEquals(7000, second, 0.01);
        assertEquals(2000, second - first, 0.01);
    }

    @ParameterizedTest
    @CsvSource({
        "100000, 89.99, 4, 2, 5000",
        "100000, 90.00, 4, 2, 15000"
    })
    void kpiBoundaryCases(double salary, double kpi, int rating, int years, double expected) {
        EmployeePerformance p = new EmployeePerformance(salary, kpi, rating, years);
        BonusCalculator calculator = new BonusCalculator();
        double actual = calculator.calculate(p);
        assertEquals(expected, actual, 0.01);
    }

    @Test
    void negativeSalaryMustBeRejected() {
        EmployeePerformance p = new EmployeePerformance(-1, 80, 4, 2);
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @ParameterizedTest
    @CsvSource({"-1", "101"})
    void invalidKpiTest(double kpi) {
        EmployeePerformance p = new EmployeePerformance(100000, kpi, 4, 2);
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @ParameterizedTest
    @CsvSource({"0", "6"})
    void invalidRatingTest(int rating) {
        EmployeePerformance p = new EmployeePerformance(100000, 80, rating, 2);
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @Test
    void negativeYearsMustBeRejected() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, -1);
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @Test
    void zeroYearsTest() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 0);
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(5000, calculator.calculate(p), 0.01);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 80, 4, 2, 0",
        "100000, 0, 4, 2, 5000",
        "100000, 100, 4, 2, 15000",
        "100000, 80, 1, 2, 5000",
        "100000, 80, 5, 2, 10000",
        "100000, 80.01, 4, 2, 5000"
    })
    void validLimitsTest(double salary, double kpi, int rating, int years, double expected) {
        EmployeePerformance p = new EmployeePerformance(salary, kpi, rating, years);
        assertEquals(expected, new BonusCalculator().calculate(p), 0.01);
    }

    @Test
    void negativeKpiMustBeRejected() {
        EmployeePerformance p = new EmployeePerformance(100000, -1, 4, 2);
        BonusCalculator calculator = new BonusCalculator();
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(p));
        assertNotNull(error);
    }

    @Test
    void testOrderIndependenceTest() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);
        BonusCalculator calculator = new BonusCalculator();
        double result = assertDoesNotThrow(() -> calculator.calculate(p));
        assertEquals(5000, result, 0.01);
    }

    @ParameterizedTest
    @CsvSource({"90.00"})
    void addKpiBoundaryTest(double boundary) {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance below = new EmployeePerformance(100000, boundary - 0.01, 4, 2);
        EmployeePerformance exact = new EmployeePerformance(100000, boundary, 4, 2);
        EmployeePerformance above = new EmployeePerformance(100000, boundary + 0.01, 4, 2);

        assertEquals(5000, calculator.calculate(below), 0.01);
        assertEquals(15000, calculator.calculate(exact), 0.01);
        assertEquals(15000, calculator.calculate(above), 0.01);
    }

    @Test
    void boundaryAtEightyPercent() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance below = new EmployeePerformance(100000, 79.99, 4, 2);
        EmployeePerformance exact = new EmployeePerformance(100000, 80.00, 4, 2);
        assertEquals(5000, calculator.calculate(below), 0.01);
        assertEquals(5000, calculator.calculate(exact), 0.01);
    }
}
