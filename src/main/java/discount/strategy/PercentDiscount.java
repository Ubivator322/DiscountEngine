package discount.strategy;

import discount.core.DiscountConfig;
import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import discount.core.Money;
import java.math.BigDecimal;

public class PercentDiscount implements DiscountStrategy {
    private final DiscountConfig config;

    public PercentDiscount(DiscountConfig config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public DiscountStage stage() {
        return DiscountStage.PERCENTAGE;
    }

    @Override
    public boolean isRegularPercent() {
        return true;
    }

    @Override
    public boolean isApplicable(DiscountContext context) {
        return context.getGoodsTotal().signum() > 0;
    }

    @Override
    public void apply(DiscountContext context) {
        BigDecimal amount = Money.percent(context.getGoodsTotal(), config.getValue());
        String reason = "Скидка " + plain(config.getValue()) + "% на сумму товаров";
        context.applyGoodsDiscount(name(), amount, reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
