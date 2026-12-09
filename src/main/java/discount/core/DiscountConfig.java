package discount.core;

import java.math.BigDecimal;

/**
 * Данные одной обычной скидки из конфигурации.
 * Конкретные значения полей зависят от типа скидки.
 */
public final class DiscountConfig {
    private final String type;
    private final String name;
    private final BigDecimal value;
    private final BigDecimal threshold;
    private final String category;
    private final BigDecimal percent;
    private final int days;

    private DiscountConfig(String type, String name, BigDecimal value, BigDecimal threshold,
                           String category, BigDecimal percent, int days) {
        this.type = requireText(type, "type");
        this.name = requireText(name, "name");
        this.value = optionalMoney(value, "value");
        this.threshold = optionalMoney(threshold, "threshold");
        this.category = category == null ? null : requireText(category, "category");
        this.percent = optionalMoney(percent, "percent");
        this.days = days;

        if ("threeForTwo".equals(this.type) && this.category == null) {
            throw new IllegalArgumentException("для threeForTwo нужна категория");
        }
        if ("loyalty".equals(this.type) && (this.percent == null || days <= 0)) {
            throw new IllegalArgumentException("для loyalty нужны percent и days > 0");
        }
        if ("firstOrder".equals(this.type) && this.percent == null) {
            throw new IllegalArgumentException("для firstOrder нужен percent");
        }
        if ("percent".equals(this.type) && this.value == null) {
            throw new IllegalArgumentException("для percent нужен value");
        }
        if ("fixed".equals(this.type) && (this.value == null || this.threshold == null)) {
            throw new IllegalArgumentException("для fixed нужны value и threshold");
        }
        if ("freeDelivery".equals(this.type) && this.threshold == null) {
            throw new IllegalArgumentException("для freeDelivery нужен threshold");
        }
    }

    public static DiscountConfig percent(String name, BigDecimal percent) {
        return new DiscountConfig("percent", name, percent, null, null, percent, 0);
    }

    public static DiscountConfig fixed(String name, BigDecimal value, BigDecimal threshold) {
        return new DiscountConfig("fixed", name, value, threshold, null, null, 0);
    }

    public static DiscountConfig threeForTwo(String name, String category) {
        return new DiscountConfig("threeForTwo", name, null, null, category, null, 0);
    }

    public static DiscountConfig loyalty(String name, BigDecimal percent, int days) {
        return new DiscountConfig("loyalty", name, null, null, null, percent, days);
    }

    public static DiscountConfig firstOrder(String name, BigDecimal percent) {
        return new DiscountConfig("firstOrder", name, null, null, null, percent, 0);
    }

    public static DiscountConfig freeDelivery(String name, BigDecimal threshold) {
        return new DiscountConfig("freeDelivery", name, null, threshold, null, null, 0);
    }

    /**
     * Для расширения: новый тип может использовать эти же поля.
     */
    public static DiscountConfig custom(String type, String name, BigDecimal value, BigDecimal threshold,
                                        String category, BigDecimal percent, int days) {
        return new DiscountConfig(type, name, value, threshold, category, percent, days);
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getValue() {
        return value;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPercent() {
        return percent;
    }

    public int getDays() {
        return days;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " не может быть пустым");
        }
        return value;
    }

    private static BigDecimal optionalMoney(BigDecimal value, String field) {
        if (value == null) {
            return null;
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException(field + " не может быть отрицательным");
        }
        return Money.of(value);
    }
}
