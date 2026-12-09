package discount.core;

import java.math.BigDecimal;

/**
 * Данные одной обычной скидки из конфигурации.
 * Конкретные значения полей зависят от типа скидки.
 */
public final class НастройкиСкидки {
    private final String type;
    private final String name;
    private final BigDecimal value;
    private final BigDecimal threshold;
    private final String category;
    private final BigDecimal percent;
    private final int days;

    private НастройкиСкидки(String type, String name, BigDecimal value, BigDecimal threshold,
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

    public static НастройкиСкидки percent(String name, BigDecimal percent) {
        return new НастройкиСкидки("percent", name, percent, null, null, percent, 0);
    }

    public static НастройкиСкидки fixed(String name, BigDecimal value, BigDecimal threshold) {
        return new НастройкиСкидки("fixed", name, value, threshold, null, null, 0);
    }

    public static НастройкиСкидки threeForTwo(String name, String category) {
        return new НастройкиСкидки("threeForTwo", name, null, null, category, null, 0);
    }

    public static НастройкиСкидки loyalty(String name, BigDecimal percent, int days) {
        return new НастройкиСкидки("loyalty", name, null, null, null, percent, days);
    }

    public static НастройкиСкидки firstOrder(String name, BigDecimal percent) {
        return new НастройкиСкидки("firstOrder", name, null, null, null, percent, 0);
    }

    public static НастройкиСкидки freeDelivery(String name, BigDecimal threshold) {
        return new НастройкиСкидки("freeDelivery", name, null, threshold, null, null, 0);
    }

    /**
     * Для расширения: новый тип может использовать эти же поля.
     */
    public static НастройкиСкидки custom(String type, String name, BigDecimal value, BigDecimal threshold,
                                        String category, BigDecimal percent, int days) {
        return new НастройкиСкидки(type, name, value, threshold, category, percent, days);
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
        return Деньги.of(value);
    }
}
