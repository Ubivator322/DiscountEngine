package discount.core;

import discount.model.AppliedDiscount;
import discount.model.Order;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Изменяемое состояние одного расчёта.
 * Здесь хранится текущая сумма товаров, доставка и breakdown.
 */
public class DiscountContext {
    private final Order order;
    private BigDecimal goodsTotal;
    private BigDecimal deliveryCost;
    private final List<AppliedDiscount> appliedDiscounts = new ArrayList<>();
    private String appliedPromoCode;

    public DiscountContext(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("заказ не может быть null");
        }

        this.order = order;
        this.goodsTotal = order.getGoodsTotal();
        this.deliveryCost = order.getDeliveryCost();
    }

    public Order getOrder() {
        return order;
    }

    public BigDecimal getGoodsTotal() {
        return goodsTotal;
    }

    public BigDecimal getDeliveryCost() {
        return deliveryCost;
    }

    public List<AppliedDiscount> getAppliedDiscounts() {
        return List.copyOf(appliedDiscounts);
    }

    public String getPromoCode() {
        return order.getPromoCode();
    }

    public String getAppliedPromoCode() {
        return appliedPromoCode;
    }

    public void applyGoodsDiscount(String name, BigDecimal amount, String reason) {
        BigDecimal value = Money.of(amount).min(goodsTotal).max(Money.ZERO);
        if (value.signum() == 0) {
            return;
        }

        goodsTotal = Money.of(goodsTotal.subtract(value));
        appliedDiscounts.add(new AppliedDiscount(name, value, reason));
    }

    public void applyDeliveryDiscount(String name, BigDecimal amount, String reason) {
        BigDecimal value = Money.of(amount).min(deliveryCost).max(Money.ZERO);
        if (value.signum() == 0) {
            return;
        }

        deliveryCost = Money.of(deliveryCost.subtract(value));
        appliedDiscounts.add(new AppliedDiscount(name, value, reason));
    }

    public void markPromoApplied(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("код промокода не может быть пустым");
        }
        appliedPromoCode = code;
    }

    /**
     * Копия контекста для предварительного расчёта выгоды.
     * Нужна для сравнения обычного процента и процентного промокода.
     */
    public DiscountContext copyForPreview() {
        DiscountContext copy = new DiscountContext(order);
        copy.goodsTotal = goodsTotal;
        copy.deliveryCost = deliveryCost;
        copy.appliedPromoCode = appliedPromoCode;
        return copy;
    }
}
