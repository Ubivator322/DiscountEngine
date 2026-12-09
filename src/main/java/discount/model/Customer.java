package discount.model;

import java.time.LocalDate;

public class Customer {
    private final String id;
    private final LocalDate lastPurchaseDate;
    private final boolean firstOrder;

    public Customer(String id, LocalDate lastPurchaseDate, boolean firstOrder) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id покупателя не может быть пустым");
        }

        this.id = id;
        this.lastPurchaseDate = lastPurchaseDate;
        this.firstOrder = firstOrder;
    }

    public String getId() {
        return id;
    }

    public LocalDate getLastPurchaseDate() {
        return lastPurchaseDate;
    }

    public boolean isFirstOrder() {
        return firstOrder;
    }
}
