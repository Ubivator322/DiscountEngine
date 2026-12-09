package discount.model;

import discount.core.Деньги;
import java.math.BigDecimal;
import java.util.List;

public class РезультатРасчета {
    private final BigDecimal baseTotal;
    private final List<ПримененнаяСкидка> appliedDiscounts;
    private final BigDecimal finalTotal;

    public РезультатРасчета(BigDecimal baseTotal, List<ПримененнаяСкидка> appliedDiscounts, BigDecimal finalTotal) {
        if (baseTotal == null || finalTotal == null) {
            throw new IllegalArgumentException("итоговые суммы не могут быть null");
        }
        if (appliedDiscounts == null) {
            throw new IllegalArgumentException("список скидок не может быть null");
        }

        this.baseTotal = Деньги.of(baseTotal);
        this.appliedDiscounts = List.copyOf(appliedDiscounts);
        this.finalTotal = Деньги.of(finalTotal);
    }

    public BigDecimal getBaseTotal() {
        return baseTotal;
    }

    public List<ПримененнаяСкидка> getAppliedDiscounts() {
        return appliedDiscounts;
    }

    public BigDecimal getFinalTotal() {
        return finalTotal;
    }
}
