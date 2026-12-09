package discount.strategy;

import discount.core.DiscountConfig;
import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import discount.core.Money;
import discount.model.CartItem;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ThreeForTwoDiscount implements DiscountStrategy {
    private final DiscountConfig config;

    public ThreeForTwoDiscount(DiscountConfig config) {
        this.config = config;
    }

    @Override
    public String name() {
        return config.getName();
    }

    @Override
    public DiscountStage stage() {
        return DiscountStage.THREE_FOR_TWO;
    }

    @Override
    public boolean isApplicable(DiscountContext context) {
        return unitPrices(context).size() >= 3;
    }

    @Override
    public void apply(DiscountContext context) {
        List<BigDecimal> prices = unitPrices(context);
        Collections.sort(prices);

        int freeCount = prices.size() / 3;
        BigDecimal amount = Money.ZERO;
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
    private List<BigDecimal> unitPrices(DiscountContext context) {
        List<BigDecimal> prices = new ArrayList<>();
        for (CartItem item : context.getOrder().getItems()) {
            if (config.getCategory().equals(item.getProduct().getCategory())) {
                for (int i = 0; i < item.getQuantity(); i++) {
                    prices.add(item.getProduct().getBasePrice());
                }
            }
        }
        return prices;
    }
}
