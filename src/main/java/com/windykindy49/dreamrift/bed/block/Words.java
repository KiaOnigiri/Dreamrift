package com.windykindy49.dreamrift.bed.block;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.state.property.Property;

/** A property of a block whose values are words: the tone of a wood, the colour of a yarn, which part of a pencil. */
public final class Words extends Property<String> {
    private final List<String> values;

    private Words(String name, List<String> values) {
        super(name, String.class);
        this.values = values;
    }

    public static Words of(String name, String... values) {
        return new Words(name, List.of(values));
    }

    @Override
    public Collection<String> getValues() {
        return this.values;
    }

    @Override
    public String name(String value) {
        return value;
    }

    @Override
    public Optional<String> parse(String name) {
        return this.values.contains(name) ? Optional.of(name) : Optional.empty();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Words w && super.equals(o) && this.values.equals(w.values);
    }

    @Override
    public int computeHashCode() {
        return 31 * super.computeHashCode() + this.values.hashCode();
    }
}
