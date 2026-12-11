package ec.udla.taller.payment;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.HttpServerErrorException;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@WireMockTest
class PaymentClientWireMockTest {
    @Test
    void exposesAProviderUnavailableResponse(WireMockRuntimeInfo server) {
        var wireMock = server.getWireMock();
        wireMock.register(post(urlEqualTo("/payments/authorize"))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(equalToJson("{\"amount\":25.50,\"currency\":\"USD\"}"))
                .willReturn(aResponse().withStatus(503)));

        var client = new PaymentClient(server.getHttpBaseUrl());
        var request = new PaymentClient.AuthorizationRequest(new BigDecimal("25.50"), "USD");

        assertThatThrownBy(() -> client.authorize(request))
                .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);

        wireMock.verifyThat(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }
}
