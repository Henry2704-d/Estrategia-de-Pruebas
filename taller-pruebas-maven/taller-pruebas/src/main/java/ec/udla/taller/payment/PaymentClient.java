package ec.udla.taller.payment;

import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.http.HttpClient;

public class PaymentClient {
    private final RestClient http;

    public PaymentClient(String baseUrl) {
        var httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        this.http = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .build();
    }

    public Authorization authorize(AuthorizationRequest request) {
        return http.post()
                .uri("/payments/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(Authorization.class);
    }

    public record AuthorizationRequest(BigDecimal amount, String currency) {
    }

    public record Authorization(String authorizationId, String status) {
    }
}
