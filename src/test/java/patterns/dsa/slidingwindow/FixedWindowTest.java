package patterns.dsa.slidingwindow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FixedWindowTest {

    private static final double EPSILON = 1e-6;

    @Test
    @DisplayName("maxWindowSum: finds maximum sum in mixed positive/negative array")
    void maxWindowSumFindsPeakSubarray() {
        assertEquals(9, FixedWindow.maxWindowSum(new int[]{2, 1, 5, 1, 3, 2}, 3));
        assertEquals(120, FixedWindow.maxWindowSum(new int[]{10, 20, 30, 40, 50}, 3));
    }

    @Test
    @DisplayName("maxWindowSum: handles all-negative arrays without defaulting to zero")
    void maxWindowSumHandlesAllNegativeValues() {
        assertEquals(-5, FixedWindow.maxWindowSum(new int[]{-8, -3, -2, -7}, 2));
        assertEquals(-1, FixedWindow.maxWindowSum(new int[]{-5, -1, -9}, 1));
    }

    @Test
    @DisplayName("maxWindowSum: handles boundary window sizes k = 1 and k = nums.length")
    void maxWindowSumHandlesBoundaryWindowSizes() {
        assertEquals(9, FixedWindow.maxWindowSum(new int[]{4, 9, 2}, 1));
        assertEquals(15, FixedWindow.maxWindowSum(new int[]{4, 9, 2}, 3));
    }

    @Test
    @DisplayName("movingAverages: computes whole and fractional window averages accurately")
    void movingAveragesComputesAllWindows() {
        assertArrayEquals(
                new double[]{20.0, 30.0, 40.0},
                FixedWindow.movingAverages(new int[]{10, 20, 30, 40, 50}, 3),
                EPSILON
        );

        assertArrayEquals(
                new double[]{0.5, 12.75, 10.5},
                FixedWindow.movingAverages(new int[]{1, 12, -5, -6, 50, 3}, 4),
                EPSILON
        );
    }

    @Test
    @DisplayName("movingAverages: handles boundary window sizes k = 1 and k = nums.length")
    void movingAveragesHandlesBoundarySizes() {
        assertArrayEquals(
                new double[]{4.0, 9.0, 2.0},
                FixedWindow.movingAverages(new int[]{4, 9, 2}, 1),
                EPSILON
        );

        assertArrayEquals(
                new double[]{5.0},
                FixedWindow.movingAverages(new int[]{4, 9, 2}, 3),
                EPSILON
        );
    }

    @Test
    @DisplayName("FixedWindow methods throw IllegalArgumentException for invalid array or k")
    void methodsRejectInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.maxWindowSum(null, 2));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.maxWindowSum(new int[]{}, 1));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.maxWindowSum(new int[]{1, 2, 3}, 0));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.maxWindowSum(new int[]{1, 2, 3}, 4));

        assertThrows(IllegalArgumentException.class, () -> FixedWindow.movingAverages(null, 2));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.movingAverages(new int[]{1, 2}, 0));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.movingAverages(new int[]{1, 2}, 3));
    }
    @Test
    @DisplayName("countWindowsAboveThreshold: counts windows strictly exceeding threshold")
    void countWindowsAboveThresholdCountsBreaches() {
        assertEquals(3, FixedWindow.countWindowsAboveThreshold(new int[]{4, 8, 3, 2, 7, 6}, 2, 10));
        assertEquals(2, FixedWindow.countWindowsAboveThreshold(new int[]{10, 20, 30}, 2, 15));
        assertEquals(0, FixedWindow.countWindowsAboveThreshold(new int[]{10, 20, 30}, 3, 100));
    }

    @Test
    @DisplayName("countWindowsAboveThreshold: ignores windows equal to threshold and validates inputs")
    void countWindowsAboveThresholdEnforcesStrictInequalityAndValidation() {
        assertEquals(0, FixedWindow.countWindowsAboveThreshold(new int[]{5, 5, 5}, 2, 10));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.countWindowsAboveThreshold(null, 2, 10));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.countWindowsAboveThreshold(new int[]{1, 2}, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> FixedWindow.countWindowsAboveThreshold(new int[]{1, 2}, 3, 10));
    }

}
