package discount.model;

import discount.core.Деньги;
import java.math.BigDecimal;

public class ПримененнаяСкидка {
    private final String name;
    private final BigDecimal amount;
    private final String reason;

    public ПримененнаяСкидка(String name, BigDecimal amount, String reason) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("название скидки не может быть пустым");
        }
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("сумма скидки не может быть отрицательной");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("причина скидки не может быть пустой");
        }

        this.name = name;
        this.amount = Деньги.of(amount);
        this.reason = reason;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return name + ": " + amount.toPlainString() + " (" + reason + ")";
    }
}
