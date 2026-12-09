package discount.strategy;

import discount.core.НастройкиСкидки;
import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import discount.core.Деньги;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class СкидкаЛояльности implements Скидка {
    private final НастройкиСкидки config;

    public СкидкаЛояльности(НастройкиСкидки config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public ЭтапСкидки stage() {
        return ЭтапСкидки.PERCENTAGE;
    }

    @Override
    public boolean isApplicable(РасчетЗаказа context) {
        LocalDate lastPurchase = context.getOrder().getCustomer().getLastPurchaseDate();
        LocalDate createdAt = context.getOrder().getCreatedAt();

        if (lastPurchase == null || lastPurchase.isAfter(createdAt)) {
            return false;
        }

        long days = ChronoUnit.DAYS.between(lastPurchase, createdAt);
        return days <= config.getDays() && context.getGoodsTotal().signum() > 0;
    }

    @Override
    public void apply(РасчетЗаказа context) {
        LocalDate lastPurchase = context.getOrder().getCustomer().getLastPurchaseDate();
        LocalDate createdAt = context.getOrder().getCreatedAt();
        long days = ChronoUnit.DAYS.between(lastPurchase, createdAt);

        BigDecimal amount = Деньги.percent(context.getGoodsTotal(), config.getPercent());
        String reason = "Последняя покупка была " + days + " дн. назад";
        context.applyGoodsDiscount(name(), amount, reason);
    }
}
