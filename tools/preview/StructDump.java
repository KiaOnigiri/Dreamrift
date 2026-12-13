import java.lang.reflect.*;
import java.util.*;

/**
 * Writes down what a builder of the mod builds, as JSON for tools/preview/blocks.py, without a world: the game's registries are started,
 * opened again, and the mod's blocks are put into them as they would be at start. Not part of the mod.
 *   args: outFile class method [long args...]   (the method is static and returns a Build.Sketch)
 */
public class StructDump {
    static Field F(Class<?> c, String n) throws Exception { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; }

    public static void main(String[] a) throws Exception {
        net.minecraft.SharedConstants.createGameVersion();
        net.minecraft.Bootstrap.initialize();
        Class<?> simple = Class.forName("net.minecraft.registry.SimpleRegistry");
        for (Object r : net.minecraft.registry.Registries.REGISTRIES) {
            if (simple.isInstance(r)) {
                F(simple, "frozen").setBoolean(r, false);
                Field intrusive = F(simple, "intrusiveValueToEntry");
                if (r == net.minecraft.registry.Registries.BLOCK || r == net.minecraft.registry.Registries.ITEM || r == net.minecraft.registry.Registries.ENTITY_TYPE
                    || r == net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE || r == net.minecraft.registry.Registries.FLUID || r == net.minecraft.registry.Registries.GAME_EVENT) {
                    intrusive.set(r, new IdentityHashMap<>());
                }
            }
        }
        try {
            Class.forName("com.windykindy49.dreamrift.registry.ModBlocks");
        } catch (Throwable t) {
            Throwable c = t;
            while (c.getCause() != null) c = c.getCause();
            System.err.println("mod blocks: " + c);
            c.printStackTrace();
        }
        Class<?> k = Class.forName(a[1]);
        Method m = null;
        for (Method x : k.getDeclaredMethods()) {
            if (x.getName().equals(a[2]) && x.getParameterCount() == a.length - 3) m = x;
        }
        m.setAccessible(true);
        Object[] args = new Object[a.length - 3];
        for (int i = 3; i < a.length; i++) {
            Class<?> t = m.getParameterTypes()[i - 3];
            args[i - 3] = t == long.class ? (Object) Long.parseLong(a[i]) : t == int.class ? (Object) Integer.parseInt(a[i]) : t == boolean.class ? (Object) Boolean.parseBoolean(a[i]) : a[i];
        }
        Object sketch = m.invoke(null, args);
        try {
            sketch = sketch.getClass().getMethod("whole").invoke(sketch);      // a draft: all of it
        } catch (NoSuchMethodException none) {
        }
        StringBuilder out = new StringBuilder("{\"name\":\"" + a[2] + "\",\"blocks\":[");
        boolean[] first = {true};
        java.util.function.BiConsumer<net.minecraft.util.math.BlockPos, net.minecraft.block.BlockState> each = (p, s) -> {
            if (s.isAir()) return;
            if (!first[0]) out.append(',');
            first[0] = false;
            String id = net.minecraft.registry.Registries.BLOCK.getId(s.getBlock()).toString();
            StringBuilder props = new StringBuilder();
            for (Map.Entry<net.minecraft.state.property.Property<?>, Comparable<?>> e : s.getEntries().entrySet()) {
                if (props.length() > 0) props.append(',');
                props.append(e.getKey().getName()).append('=').append(e.getValue() instanceof net.minecraft.util.StringIdentifiable si ? si.asString() : e.getValue().toString());
            }
            out.append('[').append(p.getX()).append(',').append(p.getY()).append(',').append(p.getZ()).append(",\"").append(id).append(props.length() > 0 ? "[" + props + "]" : "").append("\"]");
        };
        sketch.getClass().getMethod("each", java.util.function.BiConsumer.class).invoke(sketch, each);
        out.append("]}");
        java.nio.file.Files.writeString(java.nio.file.Path.of(a[0]), out);
    }
}
