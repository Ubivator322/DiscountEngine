package discount.engine;

import discount.core.DiscountContext;
import discount.core.DiscountStage;
import discount.core.DiscountStrategy;
import discount.core.Money;
import discount.model.Order;
import discount.model.PricingResult;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Оркестратор расчёта. Сам не содержит формул скидок:
 * только вызывает стратегии в правильном порядке.
 */
public class PricingEngine {
    private final List<DiscountStrategy> strategies;
    private final List<DiscountStrategy> promoCodes;

    public PricingEngine(List<DiscountStrategy> strategies, List<DiscountStrategy> promoCodes) {
        this.strategies = List.copyOf(strategies);
        this.promoCodes = List.copyOf(promoCodes);
    }

    public PricingResult calculate(Order order) {
        DiscountContext context = new DiscountContext(order);
        BigDecimal baseTotal = Money.of(order.getGoodsTotal().add(order.getDeliveryCost()));

        applyStage(context, DiscountStage.THREE_FOR_TWO);
        applyPercentageStage(context);
        applyStage(context, DiscountStage.FIXED);
        applyFixedPromo(context);
        applyStage(context, DiscountStage.DELIVERY);

        BigDecimal finalTotal = Money.of(context.getGoodsTotal().add(context.getDeliveryCost()));
        return new PricingResult(baseTotal, context.getAppliedDiscounts(), finalTotal);
    }

    private void applyStage(DiscountContext context, DiscountStage stage) {
        for (DiscountStrategy strategy : strategies) {
            if (strategy.stage() == stage && strategy.isApplicable(context)) {
                strategy.apply(context);
            }
        }
    }

    /**
     * Процентная стадия:
     * 1. обычный процент и процентный промокод сравниваются на одной сумме;
     * 2. выигрывает большая выгода, при равенстве — промокод;
     * 3. лояльность и первый заказ применяются отдельно.
     */
    private void applyPercentageStage(DiscountContext context) {
        DiscountStrategy percentPromo = findApplicablePercentPromo(context);

        List<DiscountStrategy> regularPercents = new ArrayList<>();
        for (DiscountStrategy strategy : strategies) {
            if (strategy.stage() == DiscountStage.PERCENTAGE && strategy.isRegularPercent()) {
                regularPercents.add(strategy);
            }
        }

        boolean promoWins = false;
        if (percentPromo != null) {
            BigDecimal regularBenefit = previewBenefit(regularPercents, context);
            BigDecimal promoBenefit = previewBenefit(List.of(percentPromo), context);
            promoWins = promoBenefit.compareTo(regularBenefit) >= 0;
        }

        if (percentPromo != null && regularPercents.isEmpty()) {
            percentPromo.apply(context);
        }

        boolean promoApplied = percentPromo != null && regularPercents.isEmpty();
        for (DiscountStrategy strategy : strategies) {
            if (strategy.stage() != DiscountStage.PERCENTAGE) {
                continue;
            }

            if (strategy.isRegularPercent()) {
                if (promoWins) {
                    if (!promoApplied) {
                        percentPromo.apply(context);
                        promoApplied = true;
                    }
                } else if (strategy.isApplicable(context)) {
                    strategy.apply(context);
                }
            } else if (strategy.isApplicable(context)) {
                strategy.apply(context);
            }
        }
    }

    private DiscountStrategy findApplicablePercentPromo(DiscountContext context) {
        for (DiscountStrategy promo : promoCodes) {
            if (promo.stage() == DiscountStage.PERCENTAGE && promo.isApplicable(context)) {
                return promo;
            }
        }
        return null;
    }

    private void applyFixedPromo(DiscountContext context) {
        for (DiscountStrategy promo : promoCodes) {
            if (promo.stage() == DiscountStage.FIXED && promo.isApplicable(context)) {
                promo.apply(context);
                return;
            }
        }
    }

    private BigDecimal previewBenefit(List<DiscountStrategy> list, DiscountContext context) {
        DiscountContext preview = context.copyForPreview();
        BigDecimal before = preview.getGoodsTotal();

        for (DiscountStrategy strategy : list) {
            if (strategy.isApplicable(preview)) {
                strategy.apply(preview);
            }
        }

        return Money.of(before.subtract(preview.getGoodsTotal()));
    }
}
