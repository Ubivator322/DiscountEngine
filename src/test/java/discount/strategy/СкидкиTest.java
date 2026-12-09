package discount.strategy;

import discount.core.НастройкиСкидки;
import discount.core.РасчетЗаказа;
import discount.core.НастройкиПромокода;
import discount.model.ПозицияЗаказа;
import discount.model.Покупатель;
import discount.model.Заказ;
import discount.model.Товар;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class СкидкиTest {
    private static final LocalDate CREATED = LocalDate.of(2026, 12, 10);

    @Test
    void threeForTwoTakesCheapestInEachTriple() {
        Заказ order = order(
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
        РасчетЗаказа context = new РасчетЗаказа(order);
        СкидкаТриПоДва discount = threeForTwo();

        assertTrue(discount.isApplicable(context));
        discount.apply(context);

        assertEquals(bd("1600.00"), context.getGoodsTotal());
        assertEquals(bd("500.00"), context.getAppliedDiscounts().get(0).getAmount());
        assertTrue(context.getAppliedDiscounts().get(0).getReason().contains("6 ед., 2 бесплатно"));
    }

    @Test
    void threeForTwoDoesNotApplyForTwoUnits() {
        Заказ order = order(
                List.of(item("100", 1, "Книги"), item("200", 1, "Книги")),
                null,
                customer(null, false),
                "0"
        );
        РасчетЗаказа context = new РасчетЗаказа(order);
        assertFalse(threeForTwo().isApplicable(context));
    }

    @Test
    void percentDiscountUsesCurrentGoodsTotal() {
        РасчетЗаказа context = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), null, customer(null, false), "0")
        );
        ПроцентнаяСкидка discount = new ПроцентнаяСкидка(
                НастройкиСкидки.percent("Осенняя распродажа", bd("10"))
        );

        assertTrue(discount.isApplicable(context));
        discount.apply(context);

        assertEquals(bd("900.00"), context.getGoodsTotal());
        assertEquals(bd("100.00"), context.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void percentDiscountIsNotAppliedToEmptyCart() {
        РасчетЗаказа context = new РасчетЗаказа(
                order(List.of(), null, customer(null, false), "0")
        );
        ПроцентнаяСкидка discount = new ПроцентнаяСкидка(
                НастройкиСкидки.percent("Осенняя распродажа", bd("10"))
        );

        assertFalse(discount.isApplicable(context));
    }

    @Test
    void fixedDiscountThresholdIsInclusive() {
        ФиксированнаяСкидка discount = new ФиксированнаяСкидка(
                НастройкиСкидки.fixed("500 рублей от 3000", bd("500"), bd("3000"))
        );

        РасчетЗаказа atThreshold = new РасчетЗаказа(
                order(List.of(item("3000", 1, "Книги")), null, customer(null, false), "0")
        );
        assertTrue(discount.isApplicable(atThreshold));
        discount.apply(atThreshold);
        assertEquals(bd("2500.00"), atThreshold.getGoodsTotal());
        assertEquals(bd("500.00"), atThreshold.getAppliedDiscounts().get(0).getAmount());

        РасчетЗаказа belowThreshold = new РасчетЗаказа(
                order(List.of(item("2999", 1, "Книги")), null, customer(null, false), "0")
        );
        assertFalse(discount.isApplicable(belowThreshold));
    }

    @Test
    void fixedDiscountCannotMakeGoodsNegative() {
        РасчетЗаказа context = new РасчетЗаказа(
                order(List.of(item("100", 1, "Книги")), null, customer(null, false), "0")
        );
        ФиксированнаяСкидка discount = new ФиксированнаяСкидка(
                НастройкиСкидки.fixed("Слишком большая скидка", bd("500"), bd("0"))
        );

        discount.apply(context);

        assertEquals(bd("0.00"), context.getGoodsTotal());
        assertEquals(bd("100.00"), context.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void loyaltyBoundaryIsThirtyDays() {
        СкидкаЛояльности discount = new СкидкаЛояльности(
                НастройкиСкидки.loyalty("Лояльность", bd("5"), 30)
        );

        РасчетЗаказа atBoundary = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), null,
                        customer(CREATED.minusDays(30), false), "0")
        );
        assertTrue(discount.isApplicable(atBoundary));
        discount.apply(atBoundary);
        assertEquals(bd("50.00"), atBoundary.getAppliedDiscounts().get(0).getAmount());

        РасчетЗаказа tooOld = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), null,
                        customer(CREATED.minusDays(31), false), "0")
        );
        assertFalse(discount.isApplicable(tooOld));

        РасчетЗаказа future = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), null,
                        customer(CREATED.plusDays(1), false), "0")
        );
        assertFalse(discount.isApplicable(future));
    }

    @Test
    void firstOrderAppliesOnlyForFirstOrder() {
        СкидкаПервогоЗаказа discount = new СкидкаПервогоЗаказа(
                НастройкиСкидки.firstOrder("Первый заказ", bd("10"))
        );

        РасчетЗаказа first = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), null, customer(null, true), "0")
        );
        assertTrue(discount.isApplicable(first));
        discount.apply(first);
        assertEquals(bd("100.00"), first.getAppliedDiscounts().get(0).getAmount());

        РасчетЗаказа repeat = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), null, customer(null, false), "0")
        );
        assertFalse(discount.isApplicable(repeat));
    }

    @Test
    void freeDeliveryUsesStrictlyGreaterThreshold() {
        БесплатнаяДоставка discount = new БесплатнаяДоставка(
                НастройкиСкидки.freeDelivery("Бесплатная доставка", bd("4000"))
        );

        РасчетЗаказа atThreshold = new РасчетЗаказа(
                order(List.of(item("4000", 1, "Книги")), null, customer(null, false), "300")
        );
        assertFalse(discount.isApplicable(atThreshold));

        РасчетЗаказа aboveThreshold = new РасчетЗаказа(
                order(List.of(item("4000.01", 1, "Книги")), null, customer(null, false), "300")
        );
        assertTrue(discount.isApplicable(aboveThreshold));
        discount.apply(aboveThreshold);
        assertEquals(bd("0.00"), aboveThreshold.getDeliveryCost());
        assertEquals(bd("300.00"), aboveThreshold.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void promoCodeRulesAreChecked() {
        НастройкиПромокода config = new НастройкиПромокода(
                "SALE10", "percent", bd("10"), CREATED, true
        );
        СкидкаПоПромокоду promo = new СкидкаПоПромокоду(config);

        РасчетЗаказа valid = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), "sale10", customer(null, false), "0")
        );
        assertTrue(promo.isApplicable(valid));
        promo.apply(valid);
        assertEquals(bd("100.00"), valid.getAppliedDiscounts().get(0).getAmount());
        assertEquals("SALE10", valid.getAppliedPromoCode());

        СкидкаПоПромокоду expired = new СкидкаПоПромокоду(new НастройкиПромокода(
                "SALE10", "percent", bd("10"), CREATED.minusDays(1), true
        ));
        РасчетЗаказа expiredContext = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), "SALE10", customer(null, false), "0")
        );
        assertFalse(expired.isApplicable(expiredContext));

        СкидкаПоПромокоду inactive = new СкидкаПоПромокоду(new НастройкиПромокода(
                "SALE10", "percent", bd("10"), null, false
        ));
        assertFalse(inactive.isApplicable(expiredContext));

        РасчетЗаказа wrongCode = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), "OTHER", customer(null, false), "0")
        );
        assertFalse(promo.isApplicable(wrongCode));
    }

    @Test
    void fixedPromoCodeRemovesFixedAmount() {
        СкидкаПоПромокоду promo = new СкидкаПоПромокоду(new НастройкиПромокода(
                "MINUS500", "fixed", bd("500"), null, true
        ));
        РасчетЗаказа context = new РасчетЗаказа(
                order(List.of(item("1000", 1, "Книги")), "MINUS500", customer(null, false), "0")
        );

        assertTrue(promo.isApplicable(context));
        promo.apply(context);

        assertEquals(bd("500.00"), context.getGoodsTotal());
        assertEquals(bd("500.00"), context.getAppliedDiscounts().get(0).getAmount());
    }

    private static СкидкаТриПоДва threeForTwo() {
        return new СкидкаТриПоДва(НастройкиСкидки.threeForTwo("3 по цене 2", "Книги"));
    }

    private static ПозицияЗаказа item(String price, int quantity, String category) {
        return new ПозицияЗаказа(new Товар("P-" + price, "Товар " + price, bd(price), category), quantity);
    }

    private static Покупатель customer(LocalDate lastPurchase, boolean firstOrder) {
        return new Покупатель("C-1", lastPurchase, firstOrder);
    }

    private static Заказ order(List<ПозицияЗаказа> items, String promoCode, Покупатель customer, String delivery) {
        return new Заказ("O-1", customer, items, promoCode, CREATED, bd(delivery));
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
