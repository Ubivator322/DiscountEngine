package discount.strategy;

import discount.core.DiscountConfig;
import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import discount.core.Money;
import java.math.BigDecimal;

public class FirstOrderDiscount implements DiscountStrategy {
    private final DiscountConfig config;

    public FirstOrderDiscount(DiscountConfig config) {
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
    public boolean isApplicable(DiscountContext context) {
        return context.getOrder().getCustomer().isFirstOrder()
                && context.getGoodsTotal().signum() > 0;
    }

    @Override
    public void apply(DiscountContext context) {
        BigDecimal amount = Money.percent(context.getGoodsTotal(), config.getPercent());
        String reason = "Первый заказ: " + plain(config.getPercent()) + "%";
        context.applyGoodsDiscount(name(), amount, reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
