package ec.udla.taller.payment;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@PactConsumerTest
@PactTestFor(providerName = "PaymentProvider", pactVersion = PactSpecVersion.V3)
class PaymentAuthorizationPactTest {
    @Pact(consumer = "Checkout", provider = "PaymentProvider")
    public RequestResponsePact authorization(PactDslWithProvider builder) {
        return builder
                .uponReceiving("una solicitud de autorización en USD por 25.50")
                .path("/payments/authorize")
                .method("POST")
                .headers("Content-Type", "application/json")
                .body("{\"amount\":25.50,\"currency\":\"USD\"}")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringMatcher("authorizationId", "^auth-[A-Za-z0-9]+$", "auth-123")
                        .stringValue("status", "APPROVED"))
                .toPact();
    }

    @Test
    void authorizesPaymentThroughTheContract(MockServer server) {
        var client = new PaymentClient(server.getUrl());

        var authorization = client.authorize(
                new PaymentClient.AuthorizationRequest(new BigDecimal("25.50"), "USD"));

        assertThat(authorization)
                .isEqualTo(new PaymentClient.Authorization("auth-123", "APPROVED"));
    }
}
