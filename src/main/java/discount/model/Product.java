package discount.model;

import discount.core.Money;
import java.math.BigDecimal;

public class Product {
    private final String id;
    private final String name;
    private final BigDecimal basePrice;
    private final String category;

    public Product(String id, String name, BigDecimal basePrice, String category) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id товара не может быть пустым");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("название товара не может быть пустым");
        }
        if (basePrice == null || basePrice.signum() < 0) {
            throw new IllegalArgumentException("цена товара не может быть отрицательной");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("категория товара не может быть пустой");
        }

        this.id = id;
        this.name = name;
        this.basePrice = Money.of(basePrice);
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public String getCategory() {
        return category;
    }
}
