package discount.strategy;

import discount.core.DiscountConfig;
import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import java.math.BigDecimal;

public class FreeDeliveryDiscount implements DiscountStrategy {
    private final DiscountConfig config;

    public FreeDeliveryDiscount(DiscountConfig config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public DiscountStage stage() {
        return DiscountStage.DELIVERY;
    }

    @Override
    public boolean isApplicable(DiscountContext context) {
        return context.getGoodsTotal().compareTo(config.getThreshold()) > 0
                && context.getDeliveryCost().signum() > 0;
    }

    @Override
    public void apply(DiscountContext context) {
        BigDecimal amount = context.getDeliveryCost();
        String reason = "Сумма товаров больше " + plain(config.getThreshold())
                + " ₽, доставка бесплатно";
        context.applyDeliveryDiscount(name(), amount, reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
