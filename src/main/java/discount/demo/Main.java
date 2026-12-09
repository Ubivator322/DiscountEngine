package discount.demo;

import discount.core.DiscountConfig;
import discount.core.DiscountStrategy;
import discount.core.PromoCodeConfig;
import discount.engine.PricingEngine;
import discount.factory.DiscountFactory;
import discount.model.AppliedDiscount;
import discount.model.CartItem;
import discount.model.Customer;
import discount.model.Order;
import discount.model.PricingResult;
import discount.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        LocalDate createdAt = LocalDate.of(2026, 12, 10);

        Customer customer = new Customer("C-1", createdAt.minusDays(12), true);

        List<CartItem> items = List.of(
                new CartItem(new Product("P-1", "Книга по Java", bd("1000"), "Книги"), 3),
                new CartItem(new Product("P-2", "Ноутбук", bd("4000"), "Электроника"), 1)
        );

        Order order = new Order("ORDER-1", customer, items, "SALE10", createdAt, bd("300"));

        // Конфигурация скидок. Значения не спрятаны внутри движка.
        List<DiscountStrategy> discounts = List.of(
                DiscountFactory.create(DiscountConfig.threeForTwo("3 по цене 2", "Книги")),
                DiscountFactory.create(DiscountConfig.percent("Осенняя распродажа", bd("8"))),
                DiscountFactory.create(DiscountConfig.loyalty("Лояльность", bd("5"), 30)),
                DiscountFactory.create(DiscountConfig.firstOrder("Первый заказ", bd("10"))),
                DiscountFactory.create(DiscountConfig.fixed("500 рублей от 3000", bd("500"), bd("3000"))),
                DiscountFactory.create(DiscountConfig.freeDelivery("Бесплатная доставка", bd("4000")))
        );

        List<DiscountStrategy> promoCodes = List.of(
                DiscountFactory.createPromo(new PromoCodeConfig("SALE10", "percent", bd("10"), null, true)),
                DiscountFactory.createPromo(new PromoCodeConfig("MINUS500", "fixed", bd("500"), null, true))
        );

        PricingEngine engine = new PricingEngine(discounts, promoCodes);
        PricingResult result = engine.calculate(order);

        System.out.println("Заказ: " + order.getId());
        System.out.println("baseTotal: " + result.getBaseTotal().toPlainString());
        System.out.println("appliedDiscounts:");
        for (AppliedDiscount discount : result.getAppliedDiscounts()) {
            System.out.println("  - " + discount.getName() + ": "
                    + discount.getAmount().toPlainString() + " | " + discount.getReason());
        }
        System.out.println("finalTotal: " + result.getFinalTotal().toPlainString());
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
