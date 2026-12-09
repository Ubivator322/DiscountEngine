package discount.model;

import discount.core.Деньги;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Заказ {
    private final String id;
    private final Покупатель customer;
    private final List<ПозицияЗаказа> items;
    private final String promoCode;
    private final LocalDate createdAt;
    private final BigDecimal deliveryCost;

    public Заказ(String id, Покупатель customer, List<ПозицияЗаказа> items, String promoCode,
                 LocalDate createdAt, BigDecimal deliveryCost) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id заказа не может быть пустым");
        }
        if (customer == null) {
            throw new IllegalArgumentException("покупатель не может быть null");
        }
        if (items == null) {
            throw new IllegalArgumentException("список товаров не может быть null");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("дата создания заказа не может быть null");
        }
        if (deliveryCost == null || deliveryCost.signum() < 0) {
            throw new IllegalArgumentException("стоимость доставки не может быть отрицательной");
        }

        this.id = id;
        this.customer = customer;
        this.items = List.copyOf(items);
        this.promoCode = (promoCode == null || promoCode.isBlank()) ? null : promoCode.trim();
        this.createdAt = createdAt;
        this.deliveryCost = Деньги.of(deliveryCost);
    }

    public String getId() {
        return id;
    }

    public Покупатель getCustomer() {
        return customer;
    }

    public List<ПозицияЗаказа> getItems() {
        return items;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getDeliveryCost() {
        return deliveryCost;
    }

    public BigDecimal getGoodsTotal() {
        BigDecimal total = Деньги.ZERO;
        for (ПозицияЗаказа item : items) {
            total = total.add(item.getLineTotal());
        }
        return Деньги.of(total);
    }
}
