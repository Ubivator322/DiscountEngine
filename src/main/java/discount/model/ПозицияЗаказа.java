package discount.model;

import discount.core.Деньги;
import java.math.BigDecimal;

public class ПозицияЗаказа {
    private final Товар product;
    private final int quantity;

    public ПозицияЗаказа(Товар product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("товар не может быть null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("количество должно быть больше 0");
        }

        this.product = product;
        this.quantity = quantity;
    }

    public Товар getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return Деньги.of(product.getBasePrice().multiply(BigDecimal.valueOf(quantity)));
    }
}
