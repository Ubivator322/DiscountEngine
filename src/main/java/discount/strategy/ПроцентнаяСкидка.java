package discount.strategy;

import discount.core.НастройкиСкидки;
import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import discount.core.Деньги;
import java.math.BigDecimal;

public class ПроцентнаяСкидка implements Скидка {
    private final НастройкиСкидки config;

    public ПроцентнаяСкидка(НастройкиСкидки config) {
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
    public boolean isRegularPercent() {
        return true;
    }

    @Override
    public boolean isApplicable(РасчетЗаказа context) {
        return context.getGoodsTotal().signum() > 0;
    }

    @Override
    public void apply(РасчетЗаказа context) {
        BigDecimal amount = Деньги.percent(context.getGoodsTotal(), config.getValue());
        String reason = "Скидка " + plain(config.getValue()) + "% на сумму товаров";
        context.applyGoodsDiscount(name(), amount, reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
