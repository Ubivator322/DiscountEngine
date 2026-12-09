package discount.factory;

import discount.core.DiscountConfig;
import discount.core.DiscountStrategy;
import discount.strategy.FirstOrderDiscount;
import discount.strategy.FixedDiscount;
import discount.strategy.FreeDeliveryDiscount;
import discount.strategy.LoyaltyDiscount;
import discount.strategy.PercentDiscount;
import discount.strategy.ThreeForTwoDiscount;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Singleton-реестр фабричных создателей скидок.
 * Не хранит состояние заказа — только рецепты создания стратегий.
 */
public final class DiscountRegistry {
    private static final DiscountRegistry INSTANCE = new DiscountRegistry();

    private final Map<String, Function<DiscountConfig, DiscountStrategy>> creators = new HashMap<>();

    private DiscountRegistry() {
        register("percent", PercentDiscount::new);
        register("fixed", FixedDiscount::new);
        register("threeForTwo", ThreeForTwoDiscount::new);
        register("loyalty", LoyaltyDiscount::new);
        register("firstOrder", FirstOrderDiscount::new);
        register("freeDelivery", FreeDeliveryDiscount::new);
    }

    public static DiscountRegistry getInstance() {
        return INSTANCE;
    }

    public void register(String type, Function<DiscountConfig, DiscountStrategy> creator) {
        if (type == null || type.isBlank() || creator == null) {
            throw new IllegalArgumentException("тип и создатель скидки не могут быть пустыми");
        }
        creators.put(type, creator);
    }

    public DiscountStrategy create(DiscountConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("конфигурация скидки не может быть null");
        }

        Function<DiscountConfig, DiscountStrategy> creator = creators.get(config.getType());
        if (creator == null) {
            throw new IllegalArgumentException("Неизвестный тип скидки: " + config.getType());
        }
        return creator.apply(config);
    }
}
