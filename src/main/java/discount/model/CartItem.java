package discount.model;

import discount.core.Money;
import java.math.BigDecimal;

public class CartItem {
    private final Product product;
    private final int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("товар не может быть null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("количество должно быть больше 0");
        }

        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return Money.of(product.getBasePrice().multiply(BigDecimal.valueOf(quantity)));
    }
}
