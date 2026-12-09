package discount.strategy;

import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import discount.core.Деньги;
import discount.core.НастройкиПромокода;
import java.math.BigDecimal;
import java.time.LocalDate;

public class СкидкаПоПромокоду implements Скидка {
    private final НастройкиПромокода config;
    private final boolean percent;

    public СкидкаПоПромокоду(НастройкиПромокода config) {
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
    public ЭтапСкидки stage() {
        return percent ? ЭтапСкидки.PERCENTAGE : ЭтапСкидки.FIXED;
    }

    @Override
    public boolean isApplicable(РасчетЗаказа context) {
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
    public void apply(РасчетЗаказа context) {
        if (percent) {
            BigDecimal amount = Деньги.percent(context.getGoodsTotal(), config.getValue());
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
