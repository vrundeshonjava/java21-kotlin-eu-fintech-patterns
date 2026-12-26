package patterns.dsa.twopointers;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import patterns.dsa.twopointers.FastAndSlow.Node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FastAndSlowTest {

    @Test
    @DisplayName("hasCycle: returns false for null or acyclic chains")
    void hasCycleReturnsFalseForAcyclicChains() {
        assertFalse(FastAndSlow.hasCycle(null));
        assertFalse(FastAndSlow.hasCycle(new Node("INIT")));

        Node acyclic = new Node("A", new Node("B", new Node("C")));
        assertFalse(FastAndSlow.hasCycle(acyclic));
    }

    @Test
    @DisplayName("hasCycle: detects self-loops and lasso cycles")
    void hasCycleDetectsCycles() {
        Node selfLoop = new Node("RETRY");
        selfLoop.next = selfLoop;
        assertTrue(FastAndSlow.hasCycle(selfLoop));

        Node a = new Node("A");
        Node b = new Node("B");
        Node c = new Node("C");
        Node d = new Node("D");
        a.next = b;
        b.next = c;
        c.next = d;
        d.next = b;
        assertTrue(FastAndSlow.hasCycle(a));
    }

    @Test
    @DisplayName("findMiddle: handles null, single node, odd length, and even length (2nd middle)")
    void findMiddleReturnsExpectedNode() {
        assertNull(FastAndSlow.findMiddle(null));

        Node single = new Node("INIT");
        assertSame(single, FastAndSlow.findMiddle(single));

        Node odd = new Node("A", new Node("B", new Node("C", new Node("D", new Node("E")))));
        assertEquals("C", FastAndSlow.findMiddle(odd).stepId);

        Node even = new Node("A", new Node("B", new Node("C", new Node("D"))));
        assertEquals("C", FastAndSlow.findMiddle(even).stepId);
    }

    @Test
    @DisplayName("findDuplicate: locates repeated number across minimal and multi-duplicate arrays")
    void findDuplicateLocatesRepeatedValue() {
        assertEquals(1, FastAndSlow.findDuplicate(new int[]{1, 1}));
        assertEquals(2, FastAndSlow.findDuplicate(new int[]{1, 3, 4, 2, 2}));
        assertEquals(2, FastAndSlow.findDuplicate(new int[]{2, 2, 2, 2, 2}));
    }

    @Test
    @DisplayName("findDuplicate: throws IllegalArgumentException for null or length < 2")
    void findDuplicateRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> FastAndSlow.findDuplicate(null));
        assertThrows(IllegalArgumentException.class, () -> FastAndSlow.findDuplicate(new int[]{1}));
    }
}

