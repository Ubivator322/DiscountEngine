package discount.core;

/**
 * Общий контракт всех скидок.
 * КалькуляторСкидок не знает конкретные классы — только этот интерфейс.
 */
public interface Скидка {
    String name();

    ЭтапСкидки stage();

    /**
     * Обычная процентная скидка из конфигурации.
     * Нужна, чтобы движок мог сравнить её с процентным промокодом.
     */
    default boolean isRegularPercent() {
        return false;
    }

    boolean isApplicable(РасчетЗаказа context);

    void apply(РасчетЗаказа context);
}
