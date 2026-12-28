package net.stln.magitech.feature.tool.tool_category;

import com.google.common.base.Suppliers;
import net.stln.magitech.feature.tool.property.IToolProperty;
import net.stln.magitech.feature.tool.property.ToolProperties;
import net.stln.magitech.feature.tool.property.ToolPropertyLike;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public record ToolCategory(Supplier<List<ToolPropertyLike<?>>> keys) implements ToolCategoryLike {

    private static final Map<ToolCategory, Set<IToolProperty<?>>> PROP_SETS = new ConcurrentHashMap<>();

    public ToolCategory {
        keys = Suppliers.memoize(keys::get);
    }

    public boolean has(ToolPropertyLike<?> prop) {
        return PROP_SETS.computeIfAbsent(this, category -> category.getKeys().stream()
                        .map(key -> (IToolProperty<?>) key.asToolProperty())
                        .collect(Collectors.toUnmodifiableSet()))
                .contains(prop.asToolProperty());
    }

    public ToolProperties cast(ToolProperties properties) {
        Map<IToolProperty<?>, Object> map = new HashMap<>(properties.getValues());
        map.keySet().retainAll(new HashSet<>(getProps()));
        return new ToolProperties(this, map);
    }

    public List<ToolPropertyLike<?>> getKeys() {
        return keys.get();
    }

    public List<? extends IToolProperty<?>> getProps() {
        return getKeys().stream().map(ToolPropertyLike::asToolProperty).toList();
    }

    @Override
    public @NotNull ToolCategory asToolCategory() {
        return this;
    }
}
