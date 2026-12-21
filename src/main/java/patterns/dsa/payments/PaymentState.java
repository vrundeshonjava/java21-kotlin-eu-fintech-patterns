package patterns.dsa.payments;

import java.time.Instant;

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

      static boolean isTerminal(PaymentState state) {
          requireNonNull(state, "state");
          return switch (state) {
              case Pending ignored -> false;
              case Authorized ignored -> false;
              case Settled ignored -> true;
              case Failed ignored -> true;
          };
      }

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