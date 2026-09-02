package vip.gruhasti.pen2paper.seed;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.model.ProductReview;
import vip.gruhasti.pen2paper.model.ProductSpec;
import vip.gruhasti.pen2paper.model.VariantOption;
import vip.gruhasti.pen2paper.repository.BrandRepository;
import vip.gruhasti.pen2paper.repository.CategoryRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Order(2)
public class DataSeeder implements CommandLineRunner {

    private static final String DEFAULT_BRAND = "Gruhasti Basics";

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        productRepository.saveAll(List.of(
                product("Heritage Fountain Pen", "Pens & ink", "Editors' pick", "Fine · Indigo",
                        "A refillable fountain pen with a stainless-steel nib and a resin barrel that balances beautifully in the hand. Comes with a converter and two ink cartridges — smooth, skip-free lines whether you're journalling or signing.",
                        "https://placehold.co/440x320/E2E4F2/37417F?text=Fountain+Pen",
                        "Nib", List.of(variant("Fine", 899), variant("Medium", 899), variant("Broad", 920)),
                        null, 34, 4.8, 64,
                        List.of(spec("Nib material", "Stainless steel"), spec("Filling", "Cartridge / converter"), spec("Body", "Resin"), spec("In box", "Pen + 2 cartridges")),
                        List.of(review("MS", "Meera S.", 5, "Writes like a dream and looks far more expensive than it is. The fine nib is perfect for my small handwriting."),
                                review("DV", "Dev V.", 5, "Bought one for my son's exams. Comfortable grip and the converter means no more buying cartridges."))),

                product("Classic Ruled Notebook", "Notebooks", "Everyday essential", "A5 · 200 pages",
                        "A dependable 200-page ruled notebook with 70gsm paper that resists ink bleed-through — the everyday notebook for notes, journalling and to-do lists.",
                        "https://placehold.co/440x320/F4F3EE/55556A?text=Ruled+Notebook",
                        "Format", List.of(variant("A5", 149), variant("A4", 180), variant("Dotted", 160)),
                        null, 120, 4.5, 87,
                        List.of(spec("Pages", "200"), spec("Paper", "70 gsm"), spec("Binding", "Sewn hardcover"), spec("Ruling", "Ruled")),
                        List.of(review("RS", "Rohan S.", 4, "No bleed-through even with fountain pens. Great value."))),

                product("Gel Pen Set", "Pens & ink", "Sale", "Pack of 10",
                        "Ten smooth-writing gel pens in assorted colours — quick-drying ink that resists smudging, ideal for planners, notes and colour-coding.",
                        "https://placehold.co/440x320/E2E4F2/37417F?text=Gel+Pen+Set",
                        "Pack", List.of(variant("Pack of 10", 220), variant("Pack of 20", 400)),
                        280.0, 4, 4.4, 52,
                        List.of(spec("Ink", "Quick-dry gel"), spec("Tip size", "0.5 mm"), spec("Colours", "10 assorted"), spec("In box", "10 pens")),
                        List.of(review("AK", "Ayesha K.", 4, "Vivid colours, no smudging on my planner pages."))),

                product("Sketch Pad · 120gsm", "Art supplies", "Studio grade", "A4 · 50 sheets",
                        "Heavyweight 120gsm sheets that hold up to pencil, charcoal and light washes — 50 sheets bound in a tear-off pad for sketching on the go.",
                        "https://placehold.co/440x320/F4F3EE/55556A?text=Sketch+Pad",
                        "Format", List.of(variant("A4", 340), variant("A3", 520)),
                        null, 41, 4.6, 29,
                        List.of(spec("Weight", "120 gsm"), spec("Sheets", "50"), spec("Texture", "Medium grain"), spec("Binding", "Tear-off pad")),
                        List.of(review("NV", "Nikhil V.", 5, "Holds up well to light watercolour washes without buckling."))),

                product("Dotted Bullet Journal", "Notebooks", "Sale", "A5 · dotted",
                        "A5 dot-grid journal with 160 pages, an elastic closure and a back pocket — built for bullet journalling, sketching and planning.",
                        "https://placehold.co/440x320/F4F3EE/55556A?text=Bullet+Journal",
                        "Format", List.of(variant("A5", 199)),
                        260.0, 58, 4.7, 71,
                        List.of(spec("Pages", "160"), spec("Ruling", "Dot grid"), spec("Closure", "Elastic band"), spec("Extras", "Back pocket")),
                        List.of(review("PS", "Priya S.", 5, "The dot grid is light enough to not distract from my layouts."))),

                product("Hardbound Journal", "Notebooks", "Premium", "A5 · 240 pages",
                        "A thick 240-page hardbound journal with a linen cover and ribbon bookmark — built to last a full year of daily writing.",
                        "https://placehold.co/440x320/F4F3EE/55556A?text=Hardbound+Journal",
                        "Format", List.of(variant("A5", 399)),
                        null, 3, 4.8, 33,
                        List.of(spec("Pages", "240"), spec("Cover", "Linen hardbound"), spec("Extras", "Ribbon bookmark"), spec("Ruling", "Ruled")),
                        List.of(review("TJ", "Tanvi J.", 5, "Feels premium and the paper quality is excellent."))),

                product("Desk Organiser Set", "Office", "Tidy desk", "5 compartments",
                        "A bamboo desk organiser with five compartments for pens, sticky notes, clips and cards — keeps your desk tidy without taking up much space.",
                        "https://placehold.co/440x320/E2E4F2/37417F?text=Desk+Organiser",
                        "Colour", List.of(variant("Walnut", 890), variant("Black", 890)),
                        null, 15, 4.5, 26,
                        List.of(spec("Material", "Bamboo"), spec("Compartments", "5"), spec("Dimensions", "24 x 12 x 10 cm"), spec("Assembly", "None required")),
                        List.of(review("SK", "Sameer K.", 4, "Sturdy build and looks great on my desk."))),

                product("Watercolour Set (12)", "Art supplies", "Artist grade", "12 colours",
                        "Artist-grade watercolours in 20ml tubes, highly pigmented and transparent — a versatile 12-colour set for canvas, paper and craft projects.",
                        "https://placehold.co/440x320/F4F3EE/55556A?text=Watercolour+Set",
                        "Set size", List.of(variant("12 colours", 456), variant("24 colours", 780)),
                        480.0, 22, 4.6, 18,
                        List.of(spec("Format", "20 ml tubes"), spec("Pigmentation", "Artist grade"), spec("Colours", "12"), spec("Use", "Paper & canvas")),
                        List.of(review("IL", "Ira L.", 5, "Rich, transparent colours — better than I expected at this price."))),

                product("Leather Diary 2026", "Planners", "Dated planner", "A5 · dated",
                        "A dated A5 diary in genuine leather with a week-on-two-pages layout, monthly planners and a ribbon marker — the planner for a well-organised year.",
                        "https://placehold.co/440x320/E2E4F2/37417F?text=Leather+Diary",
                        "Format", List.of(variant("A5 dated", 525)),
                        null, 19, 4.7, 24,
                        List.of(spec("Cover", "Genuine leather"), spec("Layout", "Week-on-two-pages"), spec("Year", "2026 dated"), spec("Extras", "Ribbon marker")),
                        List.of(review("VN", "Varun N.", 5, "Beautiful leather finish, worth the price for a full-year planner.")))
        ));
    }

    private Product product(String name, String category, String tagline, String description, String longDescription,
                             String image, String variantLabel, List<VariantOption> variants, Double originalPrice,
                             int stockCount, double rating, int reviewCount, List<ProductSpec> specs, List<ProductReview> reviews) {
        String categoryId = categoryRepository.findByName(category)
                .orElseThrow(() -> new IllegalStateException("Category seed missing: " + category))
                .getId();
        String brandId = brandRepository.findByName(DEFAULT_BRAND)
                .orElseThrow(() -> new IllegalStateException("Brand seed missing: " + DEFAULT_BRAND))
                .getId();

        Product p = new Product();
        p.setName(name);
        p.setCategoryId(categoryId);
        p.setBrandId(brandId);
        p.setMinimumOrderQuantity(1);
        p.setTagline(tagline);
        p.setDescription(description);
        p.setLongDescription(longDescription);
        p.setImages(List.of(image));
        p.setVariantLabel(variantLabel);
        p.setVariants(variants);
        p.setOriginalPrice(originalPrice);
        p.setStockCount(stockCount);
        p.setRating(rating);
        p.setReviewCount(reviewCount);
        p.setSpecs(specs);
        p.setReviews(reviews);
        return p;
    }

    private VariantOption variant(String label, double price) {
        VariantOption v = new VariantOption();
        v.setLabel(label);
        v.setPrice(price);
        return v;
    }

    private ProductSpec spec(String label, String value) {
        return new ProductSpec(label, value);
    }

    private ProductReview review(String initials, String name, int rating, String comment) {
        return new ProductReview(initials, name, rating, comment);
    }
}
