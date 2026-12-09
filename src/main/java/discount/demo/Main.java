package discount.demo;

import discount.core.НастройкиСкидки;
import discount.core.Скидка;
import discount.core.НастройкиПромокода;
import discount.engine.КалькуляторСкидок;
import discount.factory.ФабрикаСкидок;
import discount.model.ПримененнаяСкидка;
import discount.model.ПозицияЗаказа;
import discount.model.Покупатель;
import discount.model.Заказ;
import discount.model.РезультатРасчета;
import discount.model.Товар;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        LocalDate createdAt = LocalDate.of(2026, 12, 10);

        Покупатель customer = new Покупатель("C-1", createdAt.minusDays(12), true);

        List<ПозицияЗаказа> items = List.of(
                new ПозицияЗаказа(new Товар("P-1", "Книга по Java", bd("1000"), "Книги"), 3),
                new ПозицияЗаказа(new Товар("P-2", "Ноутбук", bd("4000"), "Электроника"), 1)
        );

        Заказ order = new Заказ("ORDER-1", customer, items, "SALE10", createdAt, bd("300"));

        // Конфигурация скидок. Значения не спрятаны внутри движка.
        List<Скидка> discounts = List.of(
                ФабрикаСкидок.create(НастройкиСкидки.threeForTwo("3 по цене 2", "Книги")),
                ФабрикаСкидок.create(НастройкиСкидки.percent("Осенняя распродажа", bd("8"))),
                ФабрикаСкидок.create(НастройкиСкидки.loyalty("Лояльность", bd("5"), 30)),
                ФабрикаСкидок.create(НастройкиСкидки.firstOrder("Первый заказ", bd("10"))),
                ФабрикаСкидок.create(НастройкиСкидки.fixed("500 рублей от 3000", bd("500"), bd("3000"))),
                ФабрикаСкидок.create(НастройкиСкидки.freeDelivery("Бесплатная доставка", bd("4000")))
        );

        List<Скидка> promoCodes = List.of(
                ФабрикаСкидок.createPromo(new НастройкиПромокода("SALE10", "percent", bd("10"), null, true)),
                ФабрикаСкидок.createPromo(new НастройкиПромокода("MINUS500", "fixed", bd("500"), null, true))
        );

        КалькуляторСкидок engine = new КалькуляторСкидок(discounts, promoCodes);
        РезультатРасчета result = engine.calculate(order);

        System.out.println("Заказ: " + order.getId());
        System.out.println("baseTotal: " + result.getBaseTotal().toPlainString());
        System.out.println("appliedDiscounts:");
        for (ПримененнаяСкидка discount : result.getAppliedDiscounts()) {
            System.out.println("  - " + discount.getName() + ": "
                    + discount.getAmount().toPlainString() + " | " + discount.getReason());
        }
        System.out.println("finalTotal: " + result.getFinalTotal().toPlainString());
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
