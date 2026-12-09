package discount.strategy;

import discount.core.НастройкиСкидки;
import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import java.math.BigDecimal;

public class ФиксированнаяСкидка implements Скидка {
    private final НастройкиСкидки config;

    public ФиксированнаяСкидка(НастройкиСкидки config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public ЭтапСкидки stage() {
        return ЭтапСкидки.FIXED;
    }

    @Override
    public boolean isApplicable(РасчетЗаказа context) {
        return context.getGoodsTotal().signum() > 0
                && context.getGoodsTotal().compareTo(config.getThreshold()) >= 0;
    }

    @Override
    public void apply(РасчетЗаказа context) {
        String reason = "Фиксированная скидка " + plain(config.getValue())
                + " ₽ при сумме товаров от " + plain(config.getThreshold()) + " ₽";
        context.applyGoodsDiscount(name(), config.getValue(), reason);
    }

    private String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
