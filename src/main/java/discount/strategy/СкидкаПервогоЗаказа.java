package discount.strategy;

import discount.core.НастройкиСкидки;
import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import discount.core.Деньги;
import java.math.BigDecimal;

public class СкидкаПервогоЗаказа implements Скидка {
    private final НастройкиСкидки config;

    public СкидкаПервогоЗаказа(НастройкиСкидки config) {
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
        return context.getOrder().getCustomer().isFirstOrder()
                && context.getGoodsTotal().signum() > 0;
    }

    @Override
    public void apply(РасчетЗаказа context) {
        BigDecimal amount = Деньги.percent(context.getGoodsTotal(), config.getPercent());
        String reason = "Первый заказ: " + plain(config.getPercent()) + "%";
        context.applyGoodsDiscount(name(), amount, reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
