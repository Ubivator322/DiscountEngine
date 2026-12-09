package discount.factory;

import discount.core.НастройкиСкидки;
import discount.core.Скидка;
import discount.core.НастройкиПромокода;
import discount.strategy.СкидкаПоПромокоду;
import java.util.function.Function;

/**
 * Фабрика: превращает конфигурацию в объект-стратегию.
 * Сама не хранит состояние и не знает про заказ.
 */
public final class ФабрикаСкидок {
    private ФабрикаСкидок() {
    }

    public static Скидка create(НастройкиСкидки config) {
        return РеестрСкидок.getInstance().create(config);
    }

    public static Скидка create(String type, НастройкиСкидки config) {
        if (config == null) {
            throw new IllegalArgumentException("конфигурация скидки не может быть null");
        }
        if (type == null || !type.equals(config.getType())) {
            throw new IllegalArgumentException("Тип не совпадает с конфигурацией: " + type);
        }
        return create(config);
    }

    public static Скидка createPromo(НастройкиПромокода config) {
        return new СкидкаПоПромокоду(config);
    }

    public static void register(String type, Function<НастройкиСкидки, Скидка> creator) {
        РеестрСкидок.getInstance().register(type, creator);
    }
}
