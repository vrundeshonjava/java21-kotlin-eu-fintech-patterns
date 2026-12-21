package patterns.dsa.twopointers;

import org.junit.jupiter.api.Test;


import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class OppositeEndsTest {

    @Test
    @DisplayName("Returns empty array for null, empty, or single-element inputs")
    void handlesInsufficientInputs() {
        assertArrayEquals(new int[]{}, OppositeEnds.findSortedPairSum(null, 500L));
        assertArrayEquals(new int[]{}, OppositeEnds.findSortedPairSum(new long[]{}, 500L));
        assertArrayEquals(new int[]{}, OppositeEnds.findSortedPairSum(new long[]{500L}, 1000L));
    }

    @Test
    @DisplayName("Finds pair combining negative refund and positive settlement")
    void findsPairWithNegativeAndPositiveValues() {
        long[] amounts = {-500L, 100L, 1200L};
        assertArrayEquals(new int[]{0, 2}, OppositeEnds.findSortedPairSum(amounts, 700L));
    }

    @Test
    @DisplayName("Finds pair when duplicate amounts sit at distinct indices")
    void findsPairWithDuplicateValues() {
        long[] amounts = {250L, 250L};
        assertArrayEquals(new int[]{0, 1}, OppositeEnds.findSortedPairSum(amounts, 500L));
    }

    @Test
    @DisplayName("Returns empty array when no pair sums to target")
    void returnsEmptyWhenNoMatchExists() {
        long[] amounts = {100L, 200L, 400L};
        assertArrayEquals(new int[]{}, OppositeEnds.findSortedPairSum(amounts, 999L));
    }

    @Test
    @DisplayName("Prevents 64-bit overflow and underflow wraparound")
    void guardsAgainstLongOverflowAndUnderflow() {
        long[] overflowCandidates = {Long.MAX_VALUE - 5, Long.MAX_VALUE};
        assertArrayEquals(new int[]{}, OppositeEnds.findSortedPairSum(overflowCandidates, -10L));

        long[] underflowCandidates = {Long.MIN_VALUE, Long.MIN_VALUE + 5};
        assertArrayEquals(new int[]{}, OppositeEnds.findSortedPairSum(underflowCandidates, 10L));
    }
}
