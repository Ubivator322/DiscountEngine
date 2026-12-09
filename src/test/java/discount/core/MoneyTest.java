package discount.core;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MoneyTest {
    @Test
    void roundsHalfToEven() {
        assertEquals(new BigDecimal("0.50"),
                Money.percent(new BigDecimal("10.10"), new BigDecimal("5")));
        assertEquals(new BigDecimal("0.52"),
                Money.percent(new BigDecimal("10.30"), new BigDecimal("5")));
    }

    @Test
    void roundsExactHalfToEven() {
        assertEquals(new BigDecimal("10.00"), Money.of("10.005"));
        assertEquals(new BigDecimal("10.02"), Money.of("10.015"));
    }
}
