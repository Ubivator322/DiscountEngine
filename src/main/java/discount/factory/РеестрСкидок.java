package discount.factory;

import discount.core.НастройкиСкидки;
import discount.core.Скидка;
import discount.strategy.СкидкаПервогоЗаказа;
import discount.strategy.ФиксированнаяСкидка;
import discount.strategy.БесплатнаяДоставка;
import discount.strategy.СкидкаЛояльности;
import discount.strategy.ПроцентнаяСкидка;
import discount.strategy.СкидкаТриПоДва;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Singleton-реестр фабричных создателей скидок.
 * Не хранит состояние заказа — только рецепты создания стратегий.
 */
public final class РеестрСкидок {
    private static final РеестрСкидок INSTANCE = new РеестрСкидок();

    private final Map<String, Function<НастройкиСкидки, Скидка>> creators = new HashMap<>();

    private РеестрСкидок() {
        register("percent", ПроцентнаяСкидка::new);
        register("fixed", ФиксированнаяСкидка::new);
        register("threeForTwo", СкидкаТриПоДва::new);
        register("loyalty", СкидкаЛояльности::new);
        register("firstOrder", СкидкаПервогоЗаказа::new);
        register("freeDelivery", БесплатнаяДоставка::new);
    }

    public static РеестрСкидок getInstance() {
        return INSTANCE;
    }

    public void register(String type, Function<НастройкиСкидки, Скидка> creator) {
        if (type == null || type.isBlank() || creator == null) {
            throw new IllegalArgumentException("тип и создатель скидки не могут быть пустыми");
        }
        creators.put(type, creator);
    }

    public Скидка create(НастройкиСкидки config) {
        if (config == null) {
            throw new IllegalArgumentException("конфигурация скидки не может быть null");
        }

        Function<НастройкиСкидки, Скидка> creator = creators.get(config.getType());
        if (creator == null) {
            throw new IllegalArgumentException("Неизвестный тип скидки: " + config.getType());
        }
        return creator.apply(config);
    }
}
