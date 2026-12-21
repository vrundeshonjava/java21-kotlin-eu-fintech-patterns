package patterns.dsa.twopointers;

import org.junit.jupiter.api.Test;


import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class OppositeEndsTest {

    /**
     * findSortedPairSum test cases
     */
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


    /**
     *  isNormalizedPalindrome Test Cases
     */

    @Test
    @DisplayName("Returns false for null & empty input")
    void isNormalizedPalindromeEmptyAndNull() {
        assertFalse(OppositeEnds.isNormalizedPalindrome(null));
    }

    @Test
    @DisplayName("Symbols Only")
    void isNormalizedPalindromeSymbolsOnly() {
        assertTrue(OppositeEnds.isNormalizedPalindrome(""));
        assertTrue(OppositeEnds.isNormalizedPalindrome( "--- / ---"));
    }

    @Test
    @DisplayName("mixed case + hyphens")
    void isNormalizedPalindromeMixedCase(){
        assertTrue(OppositeEnds.isNormalizedPalindrome("INV-2026-6202-vni"));
    }

    @Test
    @DisplayName("Mismatch")
    void isNormalizedPalindromeMisMatched(){
        assertFalse(OppositeEnds.isNormalizedPalindrome("NL91-ABAN-0417"));
    }



    @Test
    @DisplayName("maxWaterArea: returns 0 for null or single-bar inputs")
    void maxWaterAreaHandlesInsufficientInputs() {
        assertEquals(0L, OppositeEnds.maxWaterArea(null));
        assertEquals(0L, OppositeEnds.maxWaterArea(new int[]{5}));
    }

    @Test
    @DisplayName("maxWaterArea: calculates maximum trapped water area for standard heights")
    void maxWaterAreaCalculatesStandardSample() {
        int[] heights = {1, 8, 6, 2, 5, 4, 8, 3, 7};
        assertEquals(49L, OppositeEnds.maxWaterArea(heights));
    }

    @Test
    @DisplayName("maxWaterArea: returns 0 when all bar heights are zero")
    void maxWaterAreaHandlesZeroHeights() {
        assertEquals(0L, OppositeEnds.maxWaterArea(new int[]{0, 0, 0}));
    }

    @Test
    @DisplayName("maxWaterArea: avoids integer overflow when heights are Integer.MAX_VALUE")
    void maxWaterAreaPreventsOverflowOnTallHeights() {
        int[] tallHeights = {Integer.MAX_VALUE, Integer.MAX_VALUE};
        assertEquals(Integer.MAX_VALUE, OppositeEnds.maxWaterArea(tallHeights));
    }

}
