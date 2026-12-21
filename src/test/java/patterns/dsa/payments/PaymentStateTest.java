package patterns.dsa.payments;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentStateTest {

    private static final Instant NOW = Instant.parse("2026-12-21T13:14:00Z");

    @Test
    @DisplayName("isTerminal returns false for active states and true for terminal states")
    void identifiesTerminalStatesAccurately() {
        PaymentState pending = new PaymentState.Pending("PAY-101", NOW);
        PaymentState authorized = new PaymentState.Authorized("PAY-101", "AUTH-99", NOW);
        PaymentState settled = new PaymentState.Settled("PAY-101", "BATCH-2026-12", NOW);
        PaymentState failed = new PaymentState.Failed("PAY-101", "AM04", "Insufficient funds", NOW);

        assertFalse(PaymentState.isTerminal(pending));
        assertFalse(PaymentState.isTerminal(authorized));
        assertTrue(PaymentState.isTerminal(settled));
        assertTrue(PaymentState.isTerminal(failed));
    }

    @Test
    @DisplayName("Shared paymentId accessor works across all sealed record variants")
    void exposesSharedPaymentIdAcrossAllVariants() {
        PaymentState state = new PaymentState.Settled("PAY-202", "BATCH-77", NOW);
        assertEquals("PAY-202", state.paymentId());
    }

    @Test
    @DisplayName("auditSummary deconstructs each record variant without a default branch")
    void buildsAccurateAuditSummaries() {
        assertEquals("Payment PAY-1 pending since 2026-12-21T13:14:00Z",
                PaymentState.auditSummary(new PaymentState.Pending("PAY-1", NOW)));

        assertEquals("Payment PAY-2 authorized [AUTH-7] at 2026-12-21T13:14:00Z",
                PaymentState.auditSummary(new PaymentState.Authorized("PAY-2", "AUTH-7", NOW)));

        assertEquals("Payment PAY-3 settled in batch SEPA-09 at 2026-12-21T13:14:00Z",
                PaymentState.auditSummary(new PaymentState.Settled("PAY-3", "SEPA-09", NOW)));

        assertEquals("Payment PAY-4 failed (AC04: Closed account) at 2026-12-21T13:14:00Z",
                PaymentState.auditSummary(new PaymentState.Failed("PAY-4", "AC04", "Closed account", NOW)));
    }

    @Test
    @DisplayName("Compact constructors reject null or blank fields")
    void rejectsNullOrBlankFields() {
        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Pending(null, NOW));
        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Pending("   ", NOW));
        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Pending("PAY-1", null));

        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Authorized("PAY-1", null, NOW));
        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Authorized("PAY-1", "AUTH-1", null));

        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Settled("PAY-1", null, NOW));
        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Settled("PAY-1", "BATCH-1", null));

        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Failed("PAY-1", null, "Reason", NOW));
        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Failed("PAY-1", "ERR", null, NOW));
        assertThrows(IllegalArgumentException.class, () -> new PaymentState.Failed("PAY-1", "ERR", "Reason", null));
    }

    @Test
    @DisplayName("Static helper methods reject null PaymentState arguments")
    void rejectsNullStateArguments() {
        assertThrows(IllegalArgumentException.class, () -> PaymentState.isTerminal(null));
        assertThrows(IllegalArgumentException.class, () -> PaymentState.auditSummary(null));
    }
}
