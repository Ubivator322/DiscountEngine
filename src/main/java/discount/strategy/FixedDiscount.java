package discount.strategy;

import discount.core.DiscountConfig;
import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import java.math.BigDecimal;

public class FixedDiscount implements DiscountStrategy {
    private final DiscountConfig config;

    public FixedDiscount(DiscountConfig config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public DiscountStage stage() {
        return DiscountStage.FIXED;
    }

    @Override
    public boolean isApplicable(DiscountContext context) {
        return context.getGoodsTotal().signum() > 0
                && context.getGoodsTotal().compareTo(config.getThreshold()) >= 0;
    }

    @Override
    public void apply(DiscountContext context) {
        String reason = "Фиксированная скидка " + plain(config.getValue())
                + " ₽ при сумме товаров от " + plain(config.getThreshold()) + " ₽";
        context.applyGoodsDiscount(name(), config.getValue(), reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
