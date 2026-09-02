package vip.gruhasti.pen2paper.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import vip.gruhasti.pen2paper.model.EmailTemplate;
import vip.gruhasti.pen2paper.repository.EmailTemplateRepository;

import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailTemplateSeeder implements CommandLineRunner {

    private final EmailTemplateRepository emailTemplateRepository;

    @Override
    public void run(String... args) {
        seedIfMissing(EmailTemplate.Type.ORDER_PLACED, () -> {
            var t = new EmailTemplate();
            t.setType(EmailTemplate.Type.ORDER_PLACED);
            t.setSubject("Your Pen2Paper order is confirmed");
            t.setHeading("Thank you for your order!");
            t.setBodyText(
                    "We've received your order and we're getting it packed with care. You'll hear from us "
                            + "again the moment it ships — here's what you ordered:");
            t.setButtonLabel("View my order");
            t.setButtonUrl("https://pen2ppr.gruhasti.vip/orders");
            t.setEnabled(true);
            return t;
        });

        seedIfMissing(EmailTemplate.Type.ORDER_STATUS_UPDATE, () -> {
            var t = new EmailTemplate();
            t.setType(EmailTemplate.Type.ORDER_STATUS_UPDATE);
            t.setSubject("Your Pen2Paper order status has changed");
            t.setHeading("Your order is on the move");
            t.setBodyText(
                    "There's an update on your Pen2Paper order — here's the latest status and a quick "
                            + "summary of what's in it.");
            t.setButtonLabel("Track my order");
            t.setButtonUrl("https://pen2ppr.gruhasti.vip/orders");
            t.setEnabled(true);
            return t;
        });

        seedIfMissing(EmailTemplate.Type.PRODUCT_ADDED, () -> {
            var t = new EmailTemplate();
            t.setType(EmailTemplate.Type.PRODUCT_ADDED);
            t.setSubject("New at Pen2Paper: fresh arrivals");
            t.setHeading("Something new just landed");
            t.setBodyText(
                    "We've just added a new product to Pen2Paper — take a look and see what's fresh.");
            t.setButtonLabel("View product");
            t.setButtonUrl("https://pen2ppr.gruhasti.vip/products");
            t.setEnabled(true);
            return t;
        });
    }

    private void seedIfMissing(EmailTemplate.Type type, Supplier<EmailTemplate> factory) {
        if (emailTemplateRepository.findByType(type).isPresent()) {
            return;
        }
        try {
            emailTemplateRepository.save(factory.get());
            log.info("Seeded default email template: {}", type);
        } catch (DuplicateKeyException e) {
            // Another instance seeded it concurrently — fine, nothing to do.
        }
    }
}
