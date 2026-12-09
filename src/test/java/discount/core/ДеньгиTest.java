package discount.core;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ДеньгиTest {
    @Test
    void roundsHalfToEven() {
        assertEquals(new BigDecimal("0.50"),
                Деньги.percent(new BigDecimal("10.10"), new BigDecimal("5")));
        assertEquals(new BigDecimal("0.52"),
                Деньги.percent(new BigDecimal("10.30"), new BigDecimal("5")));
    }

    @Test
    void roundsExactHalfToEven() {
        assertEquals(new BigDecimal("10.00"), Деньги.of("10.005"));
        assertEquals(new BigDecimal("10.02"), Деньги.of("10.015"));
    }
}
