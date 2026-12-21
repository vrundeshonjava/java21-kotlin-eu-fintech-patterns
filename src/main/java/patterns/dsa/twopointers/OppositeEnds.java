package patterns.dsa.twopointers;

import java.math.BigDecimal;


public class OppositeEnds {

    /**
     * Finds two distinct indices in a sorted array of monetary amounts (in minor units/cents)
     * whose sum equals the specified target amount using opposite-end two pointers.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space.
     * <p><b>Safety:</b> Uses {@link BigDecimal} for addition to prevent 64-bit {@code long} overflow.
     *
     * @param amounts     ascending sorted array of settlement amounts in minor units (may include negative refunds)
     * @param targetCents target batch total in minor units
     * @return a 2-element array {@code [leftIndex, rightIndex]} with {@code leftIndex < rightIndex},
     *         or an empty array if no matching pair exists or input has fewer than 2 elements
     *  ex. amounts = [100, 200, 400, 600, 900], targetCents = 800   -> return int[]{1,3}  = 200+600
     */
    public static int[] findSortedPairSum(long[] amounts,long targetCents){

        if(amounts ==null || amounts.length <2){
            return new int[]{};
        }
        BigDecimal target=BigDecimal.valueOf(targetCents);
        int left=0;
        int right=amounts.length -1;

        while (left<right){
            BigDecimal sum=BigDecimal.valueOf(amounts[left])
                    .add(BigDecimal.valueOf(amounts[right]));
            int cmp=sum.compareTo(target);

            if(cmp==0){
                return new int[]{left,right};
            }
            else if(cmp<0){
                left++;
            }else{
                right--;
            }

        }
        return new int[]{};
    }

    /**
     * Checks whether the alphanumeric characters in a payment or invoice reference form a palindrome
     * using case-insensitive, in-place opposite-end two pointers.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space (no normalized string copy is allocated).
     * <p><b>Normalization:</b> Skips all non-alphanumeric characters (spaces, hyphens, slashes) and
     * compares remaining letters and digits case-insensitively.
     *
     * @param reference raw payment or invoice reference string
     * @return {@code true} if the normalized reference reads the same forward and backward
     *         (including empty or punctuation-only strings); {@code false} if {@code null} or mismatched
     *
     *  example INV-2026-6202-vni => true
     */


    public static boolean isNormalizedPalindrome(String reference) {
        if (reference == null ) {
            return false;
        }
        int left = 0;
        int right = reference.length() - 1;

        while (left < right) {
            while (left < right && !Character.isLetterOrDigit(reference.charAt(left))) {
                left++;
            }
            while (left < right && !Character.isLetterOrDigit(reference.charAt(right))) {
                right--;
            }
            char a = Character.toLowerCase(reference.charAt(left));
            char b = Character.toLowerCase(reference.charAt(right));
            if (a != b) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    /**
     * Computes the maximum bounded area (capacity) formed between two vertical bars
     * using opposite-end two pointers.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space.
     * <p><b>Invariant:</b> Always advances the pointer at the shorter bar because moving the
     * taller bar can only decrease width without increasing the limiting height {@code min(h[L], h[R])}.
     * Uses {@code long} multiplication to prevent 32-bit integer overflow on tall bars.
     *
     * @param heights array of non-negative bar heights
     * @return the maximum area {@code (right - left) * min(heights[left], heights[right])},
     *         or {@code 0L} if {@code heights} is {@code null} or has fewer than 2 elements
     */

    public static long maxWaterArea(int[] heights) {
        if (heights == null || heights.length < 2) {
            return 0L;
        }
        int left = 0;
        int right = heights.length - 1;
        long best = 0L;

        while (left < right) {
            long width = right - left;
            long boundedHeight = Math.min(heights[left], heights[right]);
            best = Math.max(best, width * boundedHeight);
            if (heights[left] <= heights[right]) {
                left++;
            } else {
                right--;
            }
        }
        return best;
    }
}
