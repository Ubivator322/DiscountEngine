package discount.engine;

import discount.core.DiscountConfig;
import discount.core.DiscountStrategy;
import discount.core.PromoCodeConfig;
import discount.factory.DiscountFactory;
import discount.model.CartItem;
import discount.model.Customer;
import discount.model.Order;
import discount.model.PricingResult;
import discount.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PricingEngineTest {
    private static final LocalDate CREATED = LocalDate.of(2026, 12, 10);

    @Test
    void threeForTwoAppliesBeforePercent() {
        Order order = order(
                List.of(item("1000", 3, "Книги")),
                null,
                customer(null, false),
                "0"
        );

        PricingEngine engine = engine(
                List.of(
                        DiscountFactory.create(DiscountConfig.threeForTwo("3 по цене 2", "Книги")),
                        DiscountFactory.create(DiscountConfig.percent("10%", bd("10")))
                ),
                List.of()
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("3000.00"), result.getBaseTotal());
        assertEquals(bd("1800.00"), result.getFinalTotal());
        assertEquals(2, result.getAppliedDiscounts().size());
        assertEquals("3 по цене 2", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("1000.00"), result.getAppliedDiscounts().get(0).getAmount());
        assertEquals("10%", result.getAppliedDiscounts().get(1).getName());
        assertEquals(bd("200.00"), result.getAppliedDiscounts().get(1).getAmount());
    }

    @Test
    void promoWinsWhenBenefitsAreEqual() {
        Order order = order(
                List.of(item("1000", 1, "Книги")),
                "SALE10",
                customer(null, false),
                "0"
        );

        PricingEngine engine = engine(
                List.of(DiscountFactory.create(DiscountConfig.percent("Обычный процент", bd("10")))),
                List.of(promoPercent("SALE10", "10"))
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("900.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Промокод SALE10", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("100.00"), result.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void biggerPromoBeatsRegularPercent() {
        Order order = order(
                List.of(item("1000", 1, "Книги")),
                "SALE10",
                customer(null, false),
                "0"
        );

        PricingEngine engine = engine(
                List.of(DiscountFactory.create(DiscountConfig.percent("Обычный процент", bd("8")))),
                List.of(promoPercent("SALE10", "10"))
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("900.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Промокод SALE10", result.getAppliedDiscounts().get(0).getName());
    }

    @Test
    void biggerRegularPercentBeatsPromo() {
        Order order = order(
                List.of(item("1000", 1, "Книги")),
                "SALE10",
                customer(null, false),
                "0"
        );

        PricingEngine engine = engine(
                List.of(DiscountFactory.create(DiscountConfig.percent("Обычный процент", bd("12")))),
                List.of(promoPercent("SALE10", "10"))
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("880.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Обычный процент", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("120.00"), result.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void fixedPromoStacksWithRegularPercent() {
        Order order = order(
                List.of(item("1000", 1, "Книги")),
                "MINUS500",
                customer(null, false),
                "0"
        );

        PricingEngine engine = engine(
                List.of(DiscountFactory.create(DiscountConfig.percent("Обычный процент", bd("10")))),
                List.of(DiscountFactory.createPromo(
                        new PromoCodeConfig("MINUS500", "fixed", bd("500"), null, true)
                ))
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("400.00"), result.getFinalTotal());
        assertEquals(2, result.getAppliedDiscounts().size());
        assertEquals("Обычный процент", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("100.00"), result.getAppliedDiscounts().get(0).getAmount());
        assertEquals("Промокод MINUS500", result.getAppliedDiscounts().get(1).getName());
        assertEquals(bd("500.00"), result.getAppliedDiscounts().get(1).getAmount());
    }

    @Test
    void allCompatibleDiscountsProduceExpectedBreakdown() {
        Customer customer = new Customer("C-1", CREATED.minusDays(12), true);
        Order order = order(
                List.of(
                        item("1000", 3, "Книги"),
                        item("4000", 1, "Электроника")
                ),
                "SALE10",
                customer,
                "300"
        );

        PricingEngine engine = engine(
                List.of(
                        DiscountFactory.create(DiscountConfig.threeForTwo("3 по цене 2", "Книги")),
                        DiscountFactory.create(DiscountConfig.percent("Осенняя распродажа", bd("8"))),
                        DiscountFactory.create(DiscountConfig.loyalty("Лояльность", bd("5"), 30)),
                        DiscountFactory.create(DiscountConfig.firstOrder("Первый заказ", bd("10"))),
                        DiscountFactory.create(DiscountConfig.fixed("500 рублей от 3000", bd("500"), bd("3000"))),
                        DiscountFactory.create(DiscountConfig.freeDelivery("Бесплатная доставка", bd("4000")))
                ),
                List.of(promoPercent("SALE10", "10"))
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("7300.00"), result.getBaseTotal());
        assertEquals(bd("4117.00"), result.getFinalTotal());
        assertEquals(6, result.getAppliedDiscounts().size());

        assertEquals("3 по цене 2", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("1000.00"), result.getAppliedDiscounts().get(0).getAmount());

        assertEquals("Промокод SALE10", result.getAppliedDiscounts().get(1).getName());
        assertEquals(bd("600.00"), result.getAppliedDiscounts().get(1).getAmount());

        assertEquals("Лояльность", result.getAppliedDiscounts().get(2).getName());
        assertEquals(bd("270.00"), result.getAppliedDiscounts().get(2).getAmount());

        assertEquals("Первый заказ", result.getAppliedDiscounts().get(3).getName());
        assertEquals(bd("513.00"), result.getAppliedDiscounts().get(3).getAmount());

        assertEquals("500 рублей от 3000", result.getAppliedDiscounts().get(4).getName());
        assertEquals(bd("500.00"), result.getAppliedDiscounts().get(4).getAmount());

        assertEquals("Бесплатная доставка", result.getAppliedDiscounts().get(5).getName());
        assertEquals(bd("300.00"), result.getAppliedDiscounts().get(5).getAmount());

        assertTrue(result.getAppliedDiscounts().get(0).getReason().contains("Книги"));
        assertTrue(result.getAppliedDiscounts().get(1).getReason().contains("SALE10"));
        assertTrue(result.getAppliedDiscounts().get(2).getReason().contains("12"));
    }

    @Test
    void emptyCartKeepsOnlyDelivery() {
        Order order = order(List.of(), null, customer(null, false), "300");
        PricingEngine engine = engine(
                List.of(DiscountFactory.create(DiscountConfig.freeDelivery("Бесплатная доставка", bd("0")))),
                List.of()
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("300.00"), result.getBaseTotal());
        assertEquals(bd("300.00"), result.getFinalTotal());
        assertEquals(0, result.getAppliedDiscounts().size());
    }

    @Test
    void unknownPromoCodeIsIgnored() {
        Order order = order(
                List.of(item("1000", 1, "Книги")),
                "UNKNOWN",
                customer(null, false),
                "0"
        );

        PricingEngine engine = engine(
                List.of(DiscountFactory.create(DiscountConfig.percent("Обычный процент", bd("10")))),
                List.of(promoPercent("SALE10", "10"))
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("900.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Обычный процент", result.getAppliedDiscounts().get(0).getName());
    }

    @Test
    void engineRoundingUsesHalfEven() {
        Order order = order(
                List.of(item("10.10", 1, "Книги")),
                null,
                customer(null, false),
                "0"
        );

        PricingEngine engine = engine(
                List.of(DiscountFactory.create(DiscountConfig.percent("5%", bd("5")))),
                List.of()
        );

        PricingResult result = engine.calculate(order);

        assertEquals(bd("9.60"), result.getFinalTotal());
        assertEquals(bd("0.50"), result.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void factoryRejectsUnknownType() {
        DiscountConfig config = DiscountConfig.custom(
                "unknown", "Неизвестная скидка", null, null, null, null, 0
        );

        assertThrows(IllegalArgumentException.class, () -> DiscountFactory.create(config));
    }

    private static PricingEngine engine(List<DiscountStrategy> discounts, List<DiscountStrategy> promos) {
        return new PricingEngine(discounts, promos);
    }

    private static DiscountStrategy promoPercent(String code, String value) {
        return DiscountFactory.createPromo(
                new PromoCodeConfig(code, "percent", bd(value), null, true)
        );
    }

    private static CartItem item(String price, int quantity, String category) {
        return new CartItem(new Product("P-" + price, "Товар " + price, bd(price), category), quantity);
    }

    private static Customer customer(LocalDate lastPurchase, boolean firstOrder) {
        return new Customer("C-1", lastPurchase, firstOrder);
    }

    private static Order order(List<CartItem> items, String promoCode, Customer customer, String delivery) {
        return new Order("O-1", customer, items, promoCode, CREATED, bd(delivery));
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
