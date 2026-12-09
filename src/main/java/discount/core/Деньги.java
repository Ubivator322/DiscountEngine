package discount.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Все денежные значения в проекте хранятся с масштабом 2
 * и округляются банковским способом: HALF_EVEN.
 */
public final class Деньги {
    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, ROUNDING);

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Деньги() {
    }

    public static BigDecimal of(BigDecimal value) {
        return value.setScale(SCALE, ROUNDING);
    }

    public static BigDecimal of(String value) {
        return new BigDecimal(value).setScale(SCALE, ROUNDING);
    }

    public static BigDecimal percent(BigDecimal base, BigDecimal percent) {
        return base.multiply(percent).divide(HUNDRED, SCALE, ROUNDING);
    }
}
