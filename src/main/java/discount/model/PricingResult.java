package discount.model;

import discount.core.Money;
import java.math.BigDecimal;
import java.util.List;

public class PricingResult {
    private final BigDecimal baseTotal;
    private final List<AppliedDiscount> appliedDiscounts;
    private final BigDecimal finalTotal;

    public PricingResult(BigDecimal baseTotal, List<AppliedDiscount> appliedDiscounts, BigDecimal finalTotal) {
        if (baseTotal == null || finalTotal == null) {
            throw new IllegalArgumentException("итоговые суммы не могут быть null");
        }
        if (appliedDiscounts == null) {
            throw new IllegalArgumentException("список скидок не может быть null");
        }

        this.baseTotal = Money.of(baseTotal);
        this.appliedDiscounts = List.copyOf(appliedDiscounts);
        this.finalTotal = Money.of(finalTotal);
    }

    public BigDecimal getBaseTotal() {
        return baseTotal;
    }

    public List<AppliedDiscount> getAppliedDiscounts() {
        return appliedDiscounts;
    }

    public BigDecimal getFinalTotal() {
        return finalTotal;
    }
}
