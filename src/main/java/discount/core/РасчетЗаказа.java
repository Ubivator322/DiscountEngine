package discount.core;

import discount.model.ПримененнаяСкидка;
import discount.model.Заказ;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Изменяемое состояние одного расчёта.
 * Здесь хранится текущая сумма товаров, доставка и breakdown.
 */
public class РасчетЗаказа {
    private final Заказ order;
    private BigDecimal goodsTotal;
    private BigDecimal deliveryCost;
    private final List<ПримененнаяСкидка> appliedDiscounts = new ArrayList<>();
    private String appliedPromoCode;

    public РасчетЗаказа(Заказ order) {
        if (order == null) {
            throw new IllegalArgumentException("заказ не может быть null");
        }

        this.order = order;
        this.goodsTotal = order.getGoodsTotal();
        this.deliveryCost = order.getDeliveryCost();
    }

    public Заказ getOrder() {
        return order;
    }

    public BigDecimal getGoodsTotal() {
        return goodsTotal;
    }

    public BigDecimal getDeliveryCost() {
        return deliveryCost;
    }

    public List<ПримененнаяСкидка> getAppliedDiscounts() {
        return List.copyOf(appliedDiscounts);
    }

    public String getPromoCode() {
        return order.getPromoCode();
    }

    public String getAppliedPromoCode() {
        return appliedPromoCode;
    }

    public void applyGoodsDiscount(String name, BigDecimal amount, String reason) {
        BigDecimal value = Деньги.of(amount).min(goodsTotal).max(Деньги.ZERO);
        if (value.signum() == 0) {
            return;
        }

        goodsTotal = Деньги.of(goodsTotal.subtract(value));
        appliedDiscounts.add(new ПримененнаяСкидка(name, value, reason));
    }

    public void applyDeliveryDiscount(String name, BigDecimal amount, String reason) {
        BigDecimal value = Деньги.of(amount).min(deliveryCost).max(Деньги.ZERO);
        if (value.signum() == 0) {
            return;
        }

        deliveryCost = Деньги.of(deliveryCost.subtract(value));
        appliedDiscounts.add(new ПримененнаяСкидка(name, value, reason));
    }

    public void markPromoApplied(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("код промокода не может быть пустым");
        }
        appliedPromoCode = code;
    }


    public РасчетЗаказа copyForPreview() {
        РасчетЗаказа copy = new РасчетЗаказа(order);
        copy.goodsTotal = goodsTotal;
        copy.deliveryCost = deliveryCost;
        copy.appliedPromoCode = appliedPromoCode;
        return copy;
    }
}
