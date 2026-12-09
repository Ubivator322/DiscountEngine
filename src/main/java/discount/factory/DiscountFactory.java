package discount.factory;

import discount.core.DiscountConfig;
import discount.core.DiscountStrategy;
import discount.core.PromoCodeConfig;
import discount.strategy.PromoCodeDiscount;
import java.util.function.Function;

/**
 * Фабрика: превращает конфигурацию в объект-стратегию.
 * Сама не хранит состояние и не знает про заказ.
 */
public final class DiscountFactory {
    private DiscountFactory() {
    }

    public static DiscountStrategy create(DiscountConfig config) {
        return DiscountRegistry.getInstance().create(config);
    }

    public static DiscountStrategy create(String type, DiscountConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("конфигурация скидки не может быть null");
        }
        if (type == null || !type.equals(config.getType())) {
            throw new IllegalArgumentException("Тип не совпадает с конфигурацией: " + type);
        }
        return create(config);
    }

    public static DiscountStrategy createPromo(PromoCodeConfig config) {
        return new PromoCodeDiscount(config);
    }

    public static void register(String type, Function<DiscountConfig, DiscountStrategy> creator) {
        DiscountRegistry.getInstance().register(type, creator);
    }
}
