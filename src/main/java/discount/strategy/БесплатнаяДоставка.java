package discount.strategy;

import discount.core.НастройкиСкидки;
import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import java.math.BigDecimal;

public class БесплатнаяДоставка implements Скидка {
    private final НастройкиСкидки config;

    public БесплатнаяДоставка(НастройкиСкидки config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public ЭтапСкидки stage() {
        return ЭтапСкидки.DELIVERY;
    }

    @Override
    public boolean isApplicable(РасчетЗаказа context) {
        return context.getGoodsTotal().compareTo(config.getThreshold()) > 0
                && context.getDeliveryCost().signum() > 0;
    }

    @Override
    public void apply(РасчетЗаказа context) {
        BigDecimal amount = context.getDeliveryCost();
        String reason = "Сумма товаров больше " + plain(config.getThreshold())
                + " ₽, доставка бесплатно";
        context.applyDeliveryDiscount(name(), amount, reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
