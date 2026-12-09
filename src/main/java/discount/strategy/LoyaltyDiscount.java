package discount.strategy;

import discount.core.DiscountConfig;
import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import discount.core.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LoyaltyDiscount implements DiscountStrategy {
    private final DiscountConfig config;

    public LoyaltyDiscount(DiscountConfig config) {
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
        LocalDate lastPurchase = context.getOrder().getCustomer().getLastPurchaseDate();
        LocalDate createdAt = context.getOrder().getCreatedAt();

        if (lastPurchase == null || lastPurchase.isAfter(createdAt)) {
            return false;
        }

        long days = ChronoUnit.DAYS.between(lastPurchase, createdAt);
        return days <= config.getDays() && context.getGoodsTotal().signum() > 0;
    }

    @Override
    public void apply(DiscountContext context) {
        LocalDate lastPurchase = context.getOrder().getCustomer().getLastPurchaseDate();
        LocalDate createdAt = context.getOrder().getCreatedAt();
        long days = ChronoUnit.DAYS.between(lastPurchase, createdAt);

        BigDecimal amount = Money.percent(context.getGoodsTotal(), config.getPercent());
        String reason = "Последняя покупка была " + days + " дн. назад";
        context.applyGoodsDiscount(name(), amount, reason);
    }
}
