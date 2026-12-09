package discount.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

public final class НастройкиПромокода {
    private final String code;
    private final String type;
    private final BigDecimal value;
    private final LocalDate expiresAt;
    private final boolean active;

    public НастройкиПромокода(String code, String type, BigDecimal value, LocalDate expiresAt, boolean active) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("код промокода не может быть пустым");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("тип промокода не может быть пустым");
        }
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException("размер промокода не может быть отрицательным");
        }

        String normalizedType = type.trim().toLowerCase(Locale.ROOT);
        if (!normalizedType.equals("percent") && !normalizedType.equals("fixed")) {
            throw new IllegalArgumentException("промокод должен быть percent или fixed");
        }

        this.code = code.trim();
        this.type = normalizedType;
        this.value = Деньги.of(value);
        this.expiresAt = expiresAt;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getValue() {
        return value;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    public boolean isActive() {
        return active;
    }

    public String getName() {
        return "Промокод " + code;
    }
}
