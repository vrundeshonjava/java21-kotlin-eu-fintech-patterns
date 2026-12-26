package patterns.dsa.twopointers;

/**
 * Fast & Slow Pointers (Floyd's Tortoise and Hare) implementations for cycle detection,
 * midpoint lookup, and duplicate identification in O(n) time and O(1) auxiliary space.
 */
public final class FastAndSlow {

    private FastAndSlow() {}

    /**
     * Singly linked node representing a step in a payment routing chain.
     */
    public static final class Node {
        public final String stepId;
        public Node next;

        public Node(String stepId) {
            this.stepId = stepId;
        }

        public Node(String stepId, Node next) {
            this.stepId = stepId;
            this.next = next;
        }
    }

    /**
     * Detects whether a singly linked routing chain contains a cycle.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space.
     * <p><b>Invariant:</b> {@code slow} advances 1 step and {@code fast} advances 2 steps per iteration;
     * inside a cycle, the relative gap shrinks by 1 each step, guaranteeing a meeting point.
     *
     * @param head starting node of the routing chain (may be {@code null})
     * @return {@code true} if a cycle exists; {@code false} if the chain terminates at {@code null}
     *
      hasCycle(Node head) — Payment Routing Loop Detection

        • Scenario: A payment router passes a transaction through a chain of processing rules (INIT -> FRAUD_CHECK -> 3DS_VERIFY -> SEPA_INSTANT -> null). If a misconfigured fallback rule points back to an earlier step, the payment loops infinitely without ever settling or failing.
        • What to return: true if the chain loops back onto any previously visited node; false if it reaches null.
           • Examples:
           • INIT -> FRAUD -> SEPA -> null \(\rightarrow \) false (terminates cleanly).
           • INIT -> FRAUD -> 3DS -> FRAUD (loops back to FRAUD) \(\rightarrow \) true.
           • RETRY -> RETRY (1-node self-loop) \(\rightarrow \) true.
           • null or INIT -> null \(\rightarrow \) false.
           • Why Tortoise & Hare works: Both start at head.
            Each turn, slow moves 1 hop (slow.next) and fast moves 2 hops (fast.next.next).
            If there is no loop, fast reaches null first.
           If there is a loop, fast enters the circle and closes the gap by 1 node per turn until
           slow == fast.
     */

    public static boolean hasCycle(Node head) {
        Node slow = head;
        Node fast = head;

        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds the middle node of a non-cyclic singly linked chain in a single pass.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space.
     * <p><b>Tie-breaking:</b> For even-length chains (e.g., {@code A -> B -> C -> D}),
     * returns the second middle node ({@code C}).
     *
     * @param head starting node of an acyclic routing chain (may be {@code null})
     * @return the middle {@link Node}, or {@code null} if {@code head} is {@code null}
     *

    findMiddle(Node head) — Midpoint Audit Checkpoint

    • Scenario: You are inspecting an acyclic (non-looping) settlement pipeline and need to locate the exact midpoint step in a single pass—without knowing the total number of steps up front and without storing nodes in a list.
    • What to return: The middle Node. When the chain has an even number of nodes, return the second middle node.
    • Examples:
    • A -> B -> C -> D -> E -> null (5 nodes) \(\rightarrow \) returns node C.
    • A -> B -> C -> D -> null (4 nodes) \(\rightarrow \) returns node C (2nd of the two middle nodes B and C).
    • A -> null (1 node) \(\rightarrow \) returns node A.
    • null \(\rightarrow \) returns null.

    • Why Tortoise & Hare works: Because fast travels at 2x the speed of slow,
     the exact moment fast reaches the end of the chain (fast == null on even lengths,
    or fast.next == null on odd lengths), slow has covered half the distance and sits directly
    on the target middle node.

     */
    public static Node findMiddle(Node head) {
        Node slow = head;
        Node fast = head;

        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    /**
     * Finds the single repeated value in an array of length {@code n + 1} containing integers
     * in {@code [1, n]} without modifying the array or allocating extra memory.
     *
     * <p><b>Complexity:</b> O(n) time, O(1) auxiliary space.
     * <p><b>Mechanism:</b> Treats {@code index -> nums[index]} as a functional graph pointer;
     * Phase 1 locates an intersection inside the cycle, and Phase 2 locates the cycle entrance.
     *
     * @param nums array of length {@code n + 1} with values strictly in {@code 1..n}
     * @return the duplicated integer value
     * @throws IllegalArgumentException if {@code nums} is {@code null} or has length &lt; 2
     *
     *
    findDuplicate(int[] nums) — Duplicate Batch Sequence ID

    • Scenario: A batch of \(n\) payments (numbered 1 through n) was logged into an array of size \(n + 1\),
    meaning one sequence ID was accidentally recorded twice (or more than twice).
    You must identify that repeated ID without sorting the array, mutating its contents, or allocating a HashSet / lookup table.
    • What to return: The single duplicated integer value. (Throw IllegalArgumentException if nums == null || nums.length < 2.)
    • Examples:
    • nums = [1, 3, 4, 2, 2] (\(n = 4\), length \(5\)) \(\rightarrow \) returns 2.
    • nums = [3, 1, 3, 4, 2] (\(n = 4\), length \(5\)) \(\rightarrow \) returns 3.
    • nums = [2, 2, 2, 2, 2] (same ID repeated multiple times) \(\rightarrow \) returns 2.
    • nums = [1, 1] (\(n = 1\), length \(2\)) \(\rightarrow \) returns 1.
    • Why Tortoise & Hare works: Treat each array value as a pointer to the next index (index -> nums[index]), starting at index 0. Because every value is in 1..n, index 0 is never pointed to (acting as the tail entrance), while the duplicated value has two indices pointing into it—creating a cycle whose entrance is the exact duplicate number:
    • Phase 1 (Find intersection): Move slow = nums[slow] and fast = nums[nums[fast]] until slow == fast.
    • Phase 2 (Find cycle entrance): Reset slow = 0, keep fast where they met, and advance both by 1 step (slow = nums[slow], fast = nums[fast]) until slow == fast. That meeting value is your duplicate.

     */
    public static int findDuplicate(int[] nums) {
        if (nums == null || nums.length < 2) {
            throw new IllegalArgumentException("Expected array of length n + 1 with n >= 1");
        }

        int slow = 0;
        int fast = 0;

        do {
            slow = nums[slow];
            fast = nums[nums[fast]];
        } while (slow != fast);

        slow = 0;
        while (slow != fast) {
            slow = nums[slow];
            fast = nums[fast];
        }
        return slow;
    }
}
