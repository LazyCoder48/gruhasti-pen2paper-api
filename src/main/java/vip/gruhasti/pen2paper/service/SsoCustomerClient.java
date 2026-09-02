package vip.gruhasti.pen2paper.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Talks to sso-api's internal customer directory endpoint to fetch the active customer list
 * for cross-app notifications (e.g. new-product emails). Authenticated with a shared internal
 * API key rather than end-user auth, since this is a service-to-service call.
 */
@Slf4j
@Service
public class SsoCustomerClient {

    private final RestClient restClient;

    public SsoCustomerClient(
            @Value("${gruhasti.sso.base-url}") String ssoBaseUrl,
            @Value("${gruhasti.internal.api-key}") String internalApiKey
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(ssoBaseUrl)
                .defaultHeader("X-Internal-Api-Key", internalApiKey)
                .build();
    }

    /**
     * Best-effort: failures are logged and swallowed so an sso-api outage never breaks the
     * caller's flow (e.g. admin product creation).
     */
    public List<String> activeCustomerEmails() {
        try {
            String[] emails = restClient.get()
                    .uri("/api/internal/customers/active-emails")
                    .retrieve()
                    .body(String[].class);
            return emails == null ? List.of() : List.of(emails);
        } catch (Exception e) {
            log.warn("Failed to fetch active customer emails from sso-api: {}", e.getMessage());
            return List.of();
        }
    }
}
