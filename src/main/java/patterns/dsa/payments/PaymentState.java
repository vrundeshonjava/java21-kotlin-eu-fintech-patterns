package patterns.dsa.payments;

import java.time.Instant;
/**
 * Closed algebraic data type (ADT) modeling the immutable lifecycle states of a payment.
 *
 * <p><b>Pattern:</b> Java 21 {@code sealed interface} paired with immutable {@code record} variants
 * to make illegal state combinations unrepresentable at compile time (for example, a {@link Pending}
 * payment cannot carry a settlement batch ID, and a {@link Failed} payment always requires an error code).
 *
 * <p><b>Compile-Time Safety:</b> Because the permitted subtypes are closed, pattern-matching
 * {@code switch} expressions over {@code PaymentState} are verified exhaustively by the compiler
 * without needing a {@code default} catch-all branch.
 *
 * <p><b>Example:</b>
 * <pre>{@code
 * PaymentState state = new PaymentState.Authorized("PAY-101", "AUTH-99", Instant.now());
 * boolean done = PaymentState.isTerminal(state);       // false
 * String log = PaymentState.auditSummary(state);       // "Payment PAY-101 authorized [AUTH-99] at ..."
 * }</pre>
 */
public sealed interface PaymentState {

      String paymentId();

      record Pending(String paymentId, Instant createdAt)  implements PaymentState{

         public Pending{
             requireNonBlank(paymentId);
             requireNonNull(createdAt,"createdAt");
         }

     }
     record Authorized(String paymentId,String authCode,Instant authAt)  implements PaymentState {
         public Authorized{
             requireNonBlank(paymentId);
             requireNonNull(authCode,"authCode");
             requireNonNull(authAt,"authAt");
         }
     }
     record Settled(String paymentId,String batchId, Instant settledAt)   implements PaymentState{

         public Settled{
             requireNonBlank(paymentId);
             requireNonNull(batchId,"batchId");
             requireNonNull(settledAt,"settledAt");
         }
     }
     record Failed(String paymentId, String errorCode, String reason, Instant failedAt) implements PaymentState{

         public Failed{
             requireNonBlank(paymentId);
             requireNonNull(errorCode,"errorCode");
             requireNonNull(reason,"reason");
             requireNonNull(failedAt,"failedAt");
         }
     }

      private static void requireNonBlank(String value) {
          if (value == null || value.isBlank()) {
              throw new IllegalArgumentException("paymentId" + " must not be null or blank");
          }
      }

      private static void requireNonNull(Object value, String fieldName) {
          if (value == null) {
              throw new IllegalArgumentException(fieldName + " must not be null");
          }
      }
    /**
     * Checks whether the given payment state is terminal ({@link Settled} or {@link Failed}).
     *
     * @param state non-null payment state
     * @return {@code true} if no further state transitions are valid; {@code false} for active states
     * @throws IllegalArgumentException if {@code state} is {@code null}
     */
      static boolean isTerminal(PaymentState state) {
          requireNonNull(state, "state");
          return switch (state) {
              case Pending ignored -> false;
              case Authorized ignored -> false;
              case Settled ignored -> true;
              case Failed ignored -> true;
          };
      }

    /**
     * Builds a human-readable audit log entry by deconstructing the concrete payment state record.
     *
     * @param state non-null payment state
     * @return formatted audit summary containing state-specific metadata
     * @throws IllegalArgumentException if {@code state} is {@code null}
     */
      static String auditSummary(PaymentState state) {
          requireNonNull(state, "state");
          return switch (state) {
              case Pending(var id, var at) ->
                      "Payment " + id + " pending since " + at;
              case Authorized(var id, var code, var at) ->
                      "Payment " + id + " authorized [" + code + "] at " + at;
              case Settled(var id, var batch, var at) ->
                      "Payment " + id + " settled in batch " + batch + " at " + at;
              case Failed(var id, var err, var why, var at) ->
                      "Payment " + id + " failed (" + err + ": " + why + ") at " + at;
          };
      }

}