package discount.engine;

import discount.core.НастройкиСкидки;
import discount.core.Скидка;
import discount.core.НастройкиПромокода;
import discount.factory.ФабрикаСкидок;
import discount.model.ПозицияЗаказа;
import discount.model.Покупатель;
import discount.model.Заказ;
import discount.model.РезультатРасчета;
import discount.model.Товар;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class КалькуляторСкидокTest {
    private static final LocalDate CREATED = LocalDate.of(2026, 12, 10);

    @Test
    void threeForTwoAppliesBeforePercent() {
        Заказ order = order(
                List.of(item("1000", 3, "Книги")),
                null,
                customer(null, false),
                "0"
        );

        КалькуляторСкидок engine = engine(
                List.of(
                        ФабрикаСкидок.create(НастройкиСкидки.threeForTwo("3 по цене 2", "Книги")),
                        ФабрикаСкидок.create(НастройкиСкидки.percent("10%", bd("10")))
                ),
                List.of()
        );

        РезультатРасчета result = engine.calculate(order);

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
        Заказ order = order(
                List.of(item("1000", 1, "Книги")),
                "SALE10",
                customer(null, false),
                "0"
        );

        КалькуляторСкидок engine = engine(
                List.of(ФабрикаСкидок.create(НастройкиСкидки.percent("Обычный процент", bd("10")))),
                List.of(promoPercent("SALE10", "10"))
        );

        РезультатРасчета result = engine.calculate(order);

        assertEquals(bd("900.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Промокод SALE10", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("100.00"), result.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void biggerPromoBeatsRegularPercent() {
        Заказ order = order(
                List.of(item("1000", 1, "Книги")),
                "SALE10",
                customer(null, false),
                "0"
        );

        КалькуляторСкидок engine = engine(
                List.of(ФабрикаСкидок.create(НастройкиСкидки.percent("Обычный процент", bd("8")))),
                List.of(promoPercent("SALE10", "10"))
        );

        РезультатРасчета result = engine.calculate(order);

        assertEquals(bd("900.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Промокод SALE10", result.getAppliedDiscounts().get(0).getName());
    }

    @Test
    void biggerRegularPercentBeatsPromo() {
        Заказ order = order(
                List.of(item("1000", 1, "Книги")),
                "SALE10",
                customer(null, false),
                "0"
        );

        КалькуляторСкидок engine = engine(
                List.of(ФабрикаСкидок.create(НастройкиСкидки.percent("Обычный процент", bd("12")))),
                List.of(promoPercent("SALE10", "10"))
        );

        РезультатРасчета result = engine.calculate(order);

        assertEquals(bd("880.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Обычный процент", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("120.00"), result.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void fixedPromoStacksWithRegularPercent() {
        Заказ order = order(
                List.of(item("1000", 1, "Книги")),
                "MINUS500",
                customer(null, false),
                "0"
        );

        КалькуляторСкидок engine = engine(
                List.of(ФабрикаСкидок.create(НастройкиСкидки.percent("Обычный процент", bd("10")))),
                List.of(ФабрикаСкидок.createPromo(
                        new НастройкиПромокода("MINUS500", "fixed", bd("500"), null, true)
                ))
        );

        РезультатРасчета result = engine.calculate(order);

        assertEquals(bd("400.00"), result.getFinalTotal());
        assertEquals(2, result.getAppliedDiscounts().size());
        assertEquals("Обычный процент", result.getAppliedDiscounts().get(0).getName());
        assertEquals(bd("100.00"), result.getAppliedDiscounts().get(0).getAmount());
        assertEquals("Промокод MINUS500", result.getAppliedDiscounts().get(1).getName());
        assertEquals(bd("500.00"), result.getAppliedDiscounts().get(1).getAmount());
    }

    @Test
    void allCompatibleDiscountsProduceExpectedBreakdown() {
        Покупатель customer = new Покупатель("C-1", CREATED.minusDays(12), true);
        Заказ order = order(
                List.of(
                        item("1000", 3, "Книги"),
                        item("4000", 1, "Электроника")
                ),
                "SALE10",
                customer,
                "300"
        );

        КалькуляторСкидок engine = engine(
                List.of(
                        ФабрикаСкидок.create(НастройкиСкидки.threeForTwo("3 по цене 2", "Книги")),
                        ФабрикаСкидок.create(НастройкиСкидки.percent("Осенняя распродажа", bd("8"))),
                        ФабрикаСкидок.create(НастройкиСкидки.loyalty("Лояльность", bd("5"), 30)),
                        ФабрикаСкидок.create(НастройкиСкидки.firstOrder("Первый заказ", bd("10"))),
                        ФабрикаСкидок.create(НастройкиСкидки.fixed("500 рублей от 3000", bd("500"), bd("3000"))),
                        ФабрикаСкидок.create(НастройкиСкидки.freeDelivery("Бесплатная доставка", bd("4000")))
                ),
                List.of(promoPercent("SALE10", "10"))
        );

        РезультатРасчета result = engine.calculate(order);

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
        Заказ order = order(List.of(), null, customer(null, false), "300");
        КалькуляторСкидок engine = engine(
                List.of(ФабрикаСкидок.create(НастройкиСкидки.freeDelivery("Бесплатная доставка", bd("0")))),
                List.of()
        );

        РезультатРасчета result = engine.calculate(order);

        assertEquals(bd("300.00"), result.getBaseTotal());
        assertEquals(bd("300.00"), result.getFinalTotal());
        assertEquals(0, result.getAppliedDiscounts().size());
    }

    @Test
    void unknownPromoCodeIsIgnored() {
        Заказ order = order(
                List.of(item("1000", 1, "Книги")),
                "UNKNOWN",
                customer(null, false),
                "0"
        );

        КалькуляторСкидок engine = engine(
                List.of(ФабрикаСкидок.create(НастройкиСкидки.percent("Обычный процент", bd("10")))),
                List.of(promoPercent("SALE10", "10"))
        );

        РезультатРасчета result = engine.calculate(order);

        assertEquals(bd("900.00"), result.getFinalTotal());
        assertEquals(1, result.getAppliedDiscounts().size());
        assertEquals("Обычный процент", result.getAppliedDiscounts().get(0).getName());
    }

    @Test
    void engineRoundingUsesHalfEven() {
        Заказ order = order(
                List.of(item("10.10", 1, "Книги")),
                null,
                customer(null, false),
                "0"
        );

        КалькуляторСкидок engine = engine(
                List.of(ФабрикаСкидок.create(НастройкиСкидки.percent("5%", bd("5")))),
                List.of()
        );

        РезультатРасчета result = engine.calculate(order);

        assertEquals(bd("9.60"), result.getFinalTotal());
        assertEquals(bd("0.50"), result.getAppliedDiscounts().get(0).getAmount());
    }

    @Test
    void factoryRejectsUnknownType() {
        НастройкиСкидки config = НастройкиСкидки.custom(
                "unknown", "Неизвестная скидка", null, null, null, null, 0
        );

        assertThrows(IllegalArgumentException.class, () -> ФабрикаСкидок.create(config));
    }

    private static КалькуляторСкидок engine(List<Скидка> discounts, List<Скидка> promos) {
        return new КалькуляторСкидок(discounts, promos);
    }

    private static Скидка promoPercent(String code, String value) {
        return ФабрикаСкидок.createPromo(
                new НастройкиПромокода(code, "percent", bd(value), null, true)
        );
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
