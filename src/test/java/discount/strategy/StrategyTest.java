package discount.strategy;

import discount.core.DiscountConfig;
import discount.core.DiscountContext;
import discount.core.PromoCodeConfig;
import discount.model.CartItem;
import discount.model.Customer;
import discount.model.Order;
import discount.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrategyTest {
    private static final LocalDate CREATED = LocalDate.of(2026, 12, 10);

    @Test
    void threeForTwoTakesCheapestInEachTriple() {
        Order order = order(
                List.of(
                        item("100", 1, "Книги"),
                        item("200", 1, "Книги"),
                        item("300", 1, "Книги"),
                        item("400", 1, "Книги"),
                        item("500", 1, "Книги"),
                        item("600", 1, "Книги")
                ),
                null,
                customer(null, false),
                "0"
        );
        DiscountContext context = new DiscountContext(order);
        ThreeForTwoDiscount discount = threeForTwo();

        assertTrue(discount.isApplicable(context));
        discount.apply(context);

        assertEquals(bd("1600.00"), context.getGoodsTotal());
        assertEquals(bd("500.00"), context.getAppliedDiscounts().get(0).getAmount());
        assertTrue(context.getAppliedDiscounts().get(0).getReason().contains("6 ед., 2 бесплатно"));
    }

    @Test
    void threeForTwoDoesNotApplyForTwoUnits() {
        Order order = order(
                List.of(item("100", 1, "Книги"), item("200", 1, "Книги")),
                null,
                customer(null, false),
                "0"
        );
        DiscountContext context = new DiscountContext(order);
        assertFalse(threeForTwo().isApplicable(context));
    }

    @Test
    void percentDiscountUsesCurrentGoodsTotal() {
        DiscountContext context = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), null, customer(null, false), "0")
        );
        PercentDiscount discount = new PercentDiscount(
                DiscountConfig.percent("Осенняя распродажа", bd("10"))
        );

        assertTrue(discount.isApplicable(context));
        discount.apply(context);

        assertEquals(bd("900.00"), context.getGoodsTotal());
        assertEquals(bd("100.00"), context.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void percentDiscountIsNotAppliedToEmptyCart() {
        DiscountContext context = new DiscountContext(
                order(List.of(), null, customer(null, false), "0")
        );
        PercentDiscount discount = new PercentDiscount(
                DiscountConfig.percent("Осенняя распродажа", bd("10"))
        );

        assertFalse(discount.isApplicable(context));
    }

    @Test
    void fixedDiscountThresholdIsInclusive() {
        FixedDiscount discount = new FixedDiscount(
                DiscountConfig.fixed("500 рублей от 3000", bd("500"), bd("3000"))
        );

        DiscountContext atThreshold = new DiscountContext(
                order(List.of(item("3000", 1, "Книги")), null, customer(null, false), "0")
        );
        assertTrue(discount.isApplicable(atThreshold));
        discount.apply(atThreshold);
        assertEquals(bd("2500.00"), atThreshold.getGoodsTotal());
        assertEquals(bd("500.00"), atThreshold.getAppliedDiscounts().get(0).getAmount());

        DiscountContext belowThreshold = new DiscountContext(
                order(List.of(item("2999", 1, "Книги")), null, customer(null, false), "0")
        );
        assertFalse(discount.isApplicable(belowThreshold));
    }

    @Test
    void fixedDiscountCannotMakeGoodsNegative() {
        DiscountContext context = new DiscountContext(
                order(List.of(item("100", 1, "Книги")), null, customer(null, false), "0")
        );
        FixedDiscount discount = new FixedDiscount(
                DiscountConfig.fixed("Слишком большая скидка", bd("500"), bd("0"))
        );

        discount.apply(context);

        assertEquals(bd("0.00"), context.getGoodsTotal());
        assertEquals(bd("100.00"), context.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void loyaltyBoundaryIsThirtyDays() {
        LoyaltyDiscount discount = new LoyaltyDiscount(
                DiscountConfig.loyalty("Лояльность", bd("5"), 30)
        );

        DiscountContext atBoundary = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), null,
                        customer(CREATED.minusDays(30), false), "0")
        );
        assertTrue(discount.isApplicable(atBoundary));
        discount.apply(atBoundary);
        assertEquals(bd("50.00"), atBoundary.getAppliedDiscounts().get(0).getAmount());

        DiscountContext tooOld = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), null,
                        customer(CREATED.minusDays(31), false), "0")
        );
        assertFalse(discount.isApplicable(tooOld));

        DiscountContext future = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), null,
                        customer(CREATED.plusDays(1), false), "0")
        );
        assertFalse(discount.isApplicable(future));
    }

    @Test
    void firstOrderAppliesOnlyForFirstOrder() {
        FirstOrderDiscount discount = new FirstOrderDiscount(
                DiscountConfig.firstOrder("Первый заказ", bd("10"))
        );

        DiscountContext first = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), null, customer(null, true), "0")
        );
        assertTrue(discount.isApplicable(first));
        discount.apply(first);
        assertEquals(bd("100.00"), first.getAppliedDiscounts().get(0).getAmount());

        DiscountContext repeat = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), null, customer(null, false), "0")
        );
        assertFalse(discount.isApplicable(repeat));
    }

    @Test
    void freeDeliveryUsesStrictlyGreaterThreshold() {
        FreeDeliveryDiscount discount = new FreeDeliveryDiscount(
                DiscountConfig.freeDelivery("Бесплатная доставка", bd("4000"))
        );

        DiscountContext atThreshold = new DiscountContext(
                order(List.of(item("4000", 1, "Книги")), null, customer(null, false), "300")
        );
        assertFalse(discount.isApplicable(atThreshold));

        DiscountContext aboveThreshold = new DiscountContext(
                order(List.of(item("4000.01", 1, "Книги")), null, customer(null, false), "300")
        );
        assertTrue(discount.isApplicable(aboveThreshold));
        discount.apply(aboveThreshold);
        assertEquals(bd("0.00"), aboveThreshold.getDeliveryCost());
        assertEquals(bd("300.00"), aboveThreshold.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void promoCodeRulesAreChecked() {
        PromoCodeConfig config = new PromoCodeConfig(
                "SALE10", "percent", bd("10"), CREATED, true
        );
        PromoCodeDiscount promo = new PromoCodeDiscount(config);

        DiscountContext valid = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), "sale10", customer(null, false), "0")
        );
        assertTrue(promo.isApplicable(valid));
        promo.apply(valid);
        assertEquals(bd("100.00"), valid.getAppliedDiscounts().get(0).getAmount());
        assertEquals("SALE10", valid.getAppliedPromoCode());

        PromoCodeDiscount expired = new PromoCodeDiscount(new PromoCodeConfig(
                "SALE10", "percent", bd("10"), CREATED.minusDays(1), true
        ));
        DiscountContext expiredContext = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), "SALE10", customer(null, false), "0")
        );
        assertFalse(expired.isApplicable(expiredContext));

        PromoCodeDiscount inactive = new PromoCodeDiscount(new PromoCodeConfig(
                "SALE10", "percent", bd("10"), null, false
        ));
        assertFalse(inactive.isApplicable(expiredContext));

        DiscountContext wrongCode = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), "OTHER", customer(null, false), "0")
        );
        assertFalse(promo.isApplicable(wrongCode));
    }

    @Test
    void fixedPromoCodeRemovesFixedAmount() {
        PromoCodeDiscount promo = new PromoCodeDiscount(new PromoCodeConfig(
                "MINUS500", "fixed", bd("500"), null, true
        ));
        DiscountContext context = new DiscountContext(
                order(List.of(item("1000", 1, "Книги")), "MINUS500", customer(null, false), "0")
        );

        assertTrue(promo.isApplicable(context));
        promo.apply(context);

        assertEquals(bd("500.00"), context.getGoodsTotal());
        assertEquals(bd("500.00"), context.getAppliedDiscounts().get(0).getAmount());
    }

    private static ThreeForTwoDiscount threeForTwo() {
        return new ThreeForTwoDiscount(DiscountConfig.threeForTwo("3 по цене 2", "Книги"));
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
