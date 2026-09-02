package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import vip.gruhasti.pen2paper.model.EmailTemplate;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.repository.EmailTemplateRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Notifies active customers by email whenever a new product is created. Deliberately a
 * separate bean from {@link ProductService} — Spring's {@code @Async} proxy only intercepts
 * calls that arrive from a different bean, so calling an {@code @Async} method on {@code this}
 * from within the same class would silently run synchronously and block the admin's
 * create-product request while emails send one by one.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductNotificationService {

    private final EmailTemplateRepository emailTemplateRepository;
    private final GraphMailService graphMailService;
    private final SsoCustomerClient ssoCustomerClient;

    @Value("${gruhasti.public-base-url}")
    private String publicBaseUrl;

    // Customer-facing links (productUrl) must point at the Angular UI, not this API — they're
    // served from separate Tomcat context paths, unlike the old subdomain-based routing where
    // one origin covered both.
    @Value("${gruhasti.public-ui-base-url}")
    private String publicUiBaseUrl;

    // Office 365 Message Encryption (OME) is triggered by a mail-flow rule in the Microsoft 365
    // tenant matching this keyword in the subject line — the Graph API itself has no generic
    // "encrypt this message" flag. If your tenant's OME rule uses a different keyword, change
    // MAIL_ENCRYPT_SUBJECT_PREFIX rather than this default.
    @Value("${gruhasti.mail.encrypt-subject-prefix:[Encrypt] }")
    private String encryptSubjectPrefix;

    /**
     * Best-effort: any failure (missing template, sso-api outage, Graph outage) is logged and
     * swallowed — this must never break product creation.
     */
    @Async
    public void notifyCustomersOfNewProduct(Product product) {
        try {
            emailTemplateRepository.findByType(EmailTemplate.Type.PRODUCT_ADDED).ifPresent(template -> {
                if (!template.isEnabled()) {
                    return;
                }

                List<String> emails = ssoCustomerClient.activeCustomerEmails();
                if (emails.isEmpty()) {
                    return;
                }

                Map<String, Object> vars = new HashMap<>();
                vars.put("heading", template.getHeading());
                vars.put("bodyText", template.getBodyText());
                vars.put("buttonLabel", template.getButtonLabel());
                vars.put("productName", product.getName());
                vars.put("productTagline", product.getTagline());
                vars.put("productImage", product.getImages().isEmpty() ? null : product.getImages().get(0));
                vars.put("productUrl", publicUiBaseUrl + "/products/" + product.getId());
                if (template.isHeaderImagePresent()) {
                    vars.put("headerImageUrl",
                            publicBaseUrl + "/api/email-templates/" + EmailTemplate.Type.PRODUCT_ADDED + "/header-image");
                }

                String subject = encryptSubjectPrefix + template.getSubject();
                for (String email : emails) {
                    graphMailService.sendTemplatedMail(email, "product-added", vars, subject);
                }

                log.info("Sent new-product notification for '{}' to {} active customer(s)",
                        product.getName(), emails.size());
            });
        } catch (Exception e) {
            log.warn("Failed to send new-product notification for '{}': {}", product.getName(), e.getMessage());
        }
    }
}
