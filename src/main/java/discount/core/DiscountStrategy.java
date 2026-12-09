package discount.core;

/**
 * Общий контракт всех скидок.
 * PricingEngine не знает конкретные классы — только этот интерфейс.
 */
public interface DiscountStrategy {
    String name();

    DiscountStage stage();

    /**
     * Обычная процентная скидка из конфигурации.
     * Нужна, чтобы движок мог сравнить её с процентным промокодом.
     */
    default boolean isRegularPercent() {
        return false;
    }

    boolean isApplicable(DiscountContext context);

    void apply(DiscountContext context);
}
