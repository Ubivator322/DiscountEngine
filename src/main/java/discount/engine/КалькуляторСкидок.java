package discount.engine;

import discount.core.РасчетЗаказа;
import discount.core.ЭтапСкидки;
import discount.core.Скидка;
import discount.core.Деньги;
import discount.model.Заказ;
import discount.model.РезультатРасчета;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Оркестратор расчёта. Сам не содержит формул скидок:
 * только вызывает стратегии в правильном порядке.
 */
public class КалькуляторСкидок {
    private final List<Скидка> strategies;
    private final List<Скидка> promoCodes;

    public КалькуляторСкидок(List<Скидка> strategies, List<Скидка> promoCodes) {
        this.strategies = List.copyOf(strategies);
        this.promoCodes = List.copyOf(promoCodes);
    }

    public РезультатРасчета calculate(Заказ order) {
        РасчетЗаказа context = new РасчетЗаказа(order);
        BigDecimal baseTotal = Деньги.of(order.getGoodsTotal().add(order.getDeliveryCost()));

        applyStage(context, ЭтапСкидки.THREE_FOR_TWO);
        applyPercentageStage(context);
        applyStage(context, ЭтапСкидки.FIXED);
        applyFixedPromo(context);
        applyStage(context, ЭтапСкидки.DELIVERY);

        BigDecimal finalTotal = Деньги.of(context.getGoodsTotal().add(context.getDeliveryCost()));
        return new РезультатРасчета(baseTotal, context.getAppliedDiscounts(), finalTotal);
    }

    private void applyStage(РасчетЗаказа context, ЭтапСкидки stage) {
        for (Скидка strategy : strategies) {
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
    private void applyPercentageStage(РасчетЗаказа context) {
        Скидка percentPromo = findApplicablePercentPromo(context);

        List<Скидка> regularPercents = new ArrayList<>();
        for (Скидка strategy : strategies) {
            if (strategy.stage() == ЭтапСкидки.PERCENTAGE && strategy.isRegularPercent()) {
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
        for (Скидка strategy : strategies) {
            if (strategy.stage() != ЭтапСкидки.PERCENTAGE) {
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

    private Скидка findApplicablePercentPromo(РасчетЗаказа context) {
        for (Скидка promo : promoCodes) {
            if (promo.stage() == ЭтапСкидки.PERCENTAGE && promo.isApplicable(context)) {
                return promo;
            }
        }
        return null;
    }

    private void applyFixedPromo(РасчетЗаказа context) {
        for (Скидка promo : promoCodes) {
            if (promo.stage() == ЭтапСкидки.FIXED && promo.isApplicable(context)) {
                promo.apply(context);
                return;
            }
        }
    }

    private BigDecimal previewBenefit(List<Скидка> list, РасчетЗаказа context) {
        РасчетЗаказа preview = context.copyForPreview();
        BigDecimal before = preview.getGoodsTotal();

        for (Скидка strategy : list) {
            if (strategy.isApplicable(preview)) {
                strategy.apply(preview);
            }
        }

        return Деньги.of(before.subtract(preview.getGoodsTotal()));
    }
}
