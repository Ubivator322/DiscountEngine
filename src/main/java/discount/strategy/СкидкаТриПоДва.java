package discount.strategy;

import discount.core.НастройкиСкидки;
import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import discount.core.Деньги;
import discount.model.ПозицияЗаказа;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class СкидкаТриПоДва implements Скидка {
    private final НастройкиСкидки config;

    public СкидкаТриПоДва(НастройкиСкидки config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public ЭтапСкидки stage() {
        return ЭтапСкидки.THREE_FOR_TWO;
    }

    @Override
    public boolean isApplicable(РасчетЗаказа context) {
        return unitPrices(context).size() >= 3;
    }

    @Override
    public void apply(РасчетЗаказа context) {
        List<BigDecimal> prices = unitPrices(context);
        Collections.sort(prices);

        int freeCount = prices.size() / 3;
        BigDecimal amount = Деньги.ZERO;
        for (int i = 0; i < freeCount; i++) {
            amount = amount.add(prices.get(i * 3));
        }

        String reason = "Категория " + config.getCategory() + ": "
                + prices.size() + " ед., " + freeCount + " бесплатно";
        context.applyGoodsDiscount(name(), amount, reason);
    }

    /**
     * Все единицы выбранной категории считаются вместе.
     * В каждой полной тройке бесплатна самая дешёвая единица.
     * Поэтому сортируем цены и берём первый элемент каждой тройки.
     */
    private List<BigDecimal> unitPrices(РасчетЗаказа context) {
        List<BigDecimal> prices = new ArrayList<>();
        for (ПозицияЗаказа item : context.getOrder().getItems()) {
            if (config.getCategory().equals(item.getProduct().getCategory())) {
                for (int i = 0; i < item.getQuantity(); i++) {
                    prices.add(item.getProduct().getBasePrice());
                }
            }
        }
        return prices;
    }
}
