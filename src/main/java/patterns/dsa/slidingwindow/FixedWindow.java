package patterns.dsa.slidingwindow;

/**
 * Fixed-Size Sliding Window ("Bucket") pattern implementations for contiguous subarray
 * aggregation in O(n) time and O(1) auxiliary space.
 *
 * <p><b>Core Mechanism:</b> Instead of recomputing the sum of {@code k} elements from scratch
 * at every position (O(n &times; k)), we build the initial window over indices {@code [0 .. k - 1]}
 * and slide it one slot at a time by adding the incoming right element ({@code nums[right]}) and
 * subtracting the outgoing left element ({@code nums[left]}).
 */
public final class FixedWindow {

    private FixedWindow() {}

    /**
     * Finds the maximum sum of any contiguous subarray of exact size {@code k}.
     *
     * <p><b>Complexity:</b> O(n) time (two sequential passes, each element visited once),
     * O(1) auxiliary space.
     *
     * <p><b>Examples:</b>
     * <pre>{@code
     * int peak1 = FixedWindow.maxWindowSum(new int[]{2, 1, 5, 1, 3, 2}, 3); // returns 9 ([5, 1, 3])
     * int peak2 = FixedWindow.maxWindowSum(new int[]{-8, -3, -2, -7}, 2);   // returns -5 ([-3, -2])
     * int peak3 = FixedWindow.maxWindowSum(new int[]{4, 9, 2}, 1);          // returns 9 ([9])
     * }</pre>
     *
     * @param nums input array of integer values (must not be {@code null})
     * @param k    exact window size ({@code 1 <= k <= nums.length})
     * @return maximum sum across all contiguous windows of length {@code k}
     * @throws IllegalArgumentException if {@code nums == null}, {@code k <= 0}, or {@code k > nums.length}
     */
    public static int maxWindowSum(int[] nums, int k) {
        validate(nums, k);

        int windowSum = 0;
        for (int i = 0; i < k; i++) {
            windowSum += nums[i];
        }

        int maxSum = windowSum;
        int left = 0;

        for (int right = k; right < nums.length; right++) {
            windowSum = windowSum + nums[right] - nums[left];
            left++;

            if (windowSum > maxSum) {
                maxSum = windowSum;
            }
        }
        return maxSum;
    }

    /**
     * Computes the rolling arithmetic mean for every contiguous window of exact size {@code k}.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space (excluding the {@code n - k + 1} output array).
     *
     * <p><b>Algorithm Steps:</b>
     * <ol>
     *   <li>Allocate {@code double[] averages = new double[nums.length - k + 1]}.</li>
     *   <li>Sum the first {@code k} elements and store {@code averages[0] = sum / (double) k}.</li>
     *   <li>Slide from {@code right = k} to {@code nums.length - 1}, updating
     *       {@code sum = sum + nums[right] - nums[left]}, incrementing {@code left++}, and recording
     *       {@code averages[left] = sum / (double) k}.</li>
     * </ol>
     *
     * <p><b>Examples:</b>
     * <pre>{@code
     * // Example 1: Whole-number rolling averages
     * double[] avg1 = FixedWindow.movingAverages(new int[]{10, 20, 30, 40, 50}, 3);
     * // returns [20.0, 30.0, 40.0]
     *
     * // Example 2: Decimal averages (LeetCode #643 input)
     * double[] avg2 = FixedWindow.movingAverages(new int[]{1, 12, -5, -6, 50, 3}, 4);
     * // returns [0.5, 12.75, 10.5]
     * }</pre>
     *
     * @param nums input array of integer values (must not be {@code null})
     * @param k    exact window size ({@code 1 <= k <= nums.length})
     * @return array of length {@code nums.length - k + 1} containing each window's average
     * @throws IllegalArgumentException if {@code nums == null}, {@code k <= 0}, or {@code k > nums.length}
     */
    public static double[] movingAverages(int[] nums, int k) {
        validate(nums, k);

        double[] averages = new double[nums.length - k + 1];

        int sum = 0;
        for (int i = 0; i < k; i++) {
            sum += nums[i];
        }
        averages[0] = sum / (double) k;

        int left = 0;
        for (int right = k; right < nums.length; right++) {
            sum = sum + nums[right] - nums[left];
            left++;
            averages[left] = sum / (double) k;
        }
        return averages;
    }

    /**
     * Counts how many contiguous windows of exact size {@code k} have a sum
     * strictly greater than {@code threshold}.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space.
     *
     * <p><b>Examples:</b>
     * <pre>{@code
     * // Example 1: 3 windows exceed threshold 10 ([4,8]=12, [8,3]=11, [7,6]=13)
     * int breaches1 = FixedWindow.countWindowsAboveThreshold(new int[]{4, 8, 3, 2, 7, 6}, 2, 10); // returns 3
     *
     * // Example 2: Exact match does not count (must be strictly greater than threshold)
     * int breaches2 = FixedWindow.countWindowsAboveThreshold(new int[]{5, 5, 5}, 2, 10);          // returns 0
     * }</pre>
     *
     * @param nums      input array of integer values (must not be {@code null})
     * @param k         exact window size ({@code 1 <= k <= nums.length})
     * @param threshold exclusive lower bound that a window sum must exceed
     * @return number of contiguous {@code k}-element windows with {@code sum > threshold}
     * @throws IllegalArgumentException if {@code nums == null}, {@code k <= 0}, or {@code k > nums.length}
     */
    public static int countWindowsAboveThreshold(int[] nums, int k, int threshold) {
        validate(nums, k);

        int sum = 0;
        for (int i = 0; i < k; i++) {
            sum += nums[i];
        }

        int count = 0;
        if (sum > threshold) {
            count++;
        }

        int left = 0;
        for (int right = k; right < nums.length; right++) {
            sum = sum + nums[right] - nums[left];
            left++;
            if (sum > threshold) {
                count++;
            }
        }
        return count;
    }


    private static void validate(int[] nums, int k) {
        if (nums == null || k <= 0 || nums.length < k) {
            throw new IllegalArgumentException("Array must be non-null and 1 <= k <= nums.length");
        }
    }
}
