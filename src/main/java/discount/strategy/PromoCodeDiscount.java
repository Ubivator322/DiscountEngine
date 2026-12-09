package discount.strategy;

import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import discount.core.Money;
import discount.core.PromoCodeConfig;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PromoCodeDiscount implements DiscountStrategy {
    private final PromoCodeConfig config;
    private final boolean percent;

    public PromoCodeDiscount(PromoCodeConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("конфигурация промокода не может быть null");
        }
        this.config = config;
        this.percent = config.getType().equals("percent");
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public DiscountStage stage() {
        return percent ? DiscountStage.PERCENTAGE : DiscountStage.FIXED;
    }

    @Override
    public boolean isApplicable(DiscountContext context) {
        if (!config.isActive() || context.getGoodsTotal().signum() == 0) {
            return false;
        }
        if (context.getAppliedPromoCode() != null) {
            return false;
        }
        if (context.getPromoCode() == null
                || !context.getPromoCode().equalsIgnoreCase(config.getCode())) {
            return false;
        }

        LocalDate expiresAt = config.getExpiresAt();
        return expiresAt == null || !context.getOrder().getCreatedAt().isAfter(expiresAt);
    }

    @Override
    public void apply(DiscountContext context) {
        if (percent) {
            BigDecimal amount = Money.percent(context.getGoodsTotal(), config.getValue());
            String reason = "Промокод " + config.getCode() + ": " + plain(config.getValue()) + "%";
            context.applyGoodsDiscount(name(), amount, reason);
        } else {
            String reason = "Промокод " + config.getCode() + ": фиксированная скидка "
                    + plain(config.getValue()) + " ₽";
            context.applyGoodsDiscount(name(), config.getValue(), reason);
        }
        context.markPromoApplied(config.getCode());
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
