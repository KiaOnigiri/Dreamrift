import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.model.*;

/** Dumps the geometry of an entity model, and how its parts stand after setAngles, as JSON for tools/preview.py. Not part of the mod. */
public class Dump {
    /** The game takes System.err for its log once it has started, and the log is silent here: errors are told to what it was before. */
    static final java.io.PrintStream OUT = System.err;
    static StringBuilder out = new StringBuilder();
    static Field F(Class<?> c, String n) throws Exception { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; }

    static void part(String name, ModelPart p, boolean geometry) throws Exception {
        out.append("{\"name\":\"").append(name).append("\",\"pivot\":[").append(p.pivotX).append(',').append(p.pivotY).append(',').append(p.pivotZ)
            .append("],\"rot\":[").append(p.pitch).append(',').append(p.yaw).append(',').append(p.roll)
            .append("],\"scale\":[").append(p.xScale).append(',').append(p.yScale).append(',').append(p.zScale)
            .append("],\"visible\":").append(p.visible && !p.hidden);
        if (geometry) {
            out.append(",\"quads\":[");
            List<?> cuboids = (List<?>) F(ModelPart.class, "cuboids").get(p);
            boolean first = true;
            for (Object c : cuboids) {
                Object[] sides = (Object[]) F(c.getClass(), "sides").get(c);
                for (Object q : sides) {
                    Object[] vs = (Object[]) F(q.getClass(), "vertices").get(q);
                    if (!first) out.append(',');
                    first = false;
                    out.append('[');
                    for (int i = 0; i < vs.length; i++) {
                        org.joml.Vector3f pos = (org.joml.Vector3f) F(vs[i].getClass(), "pos").get(vs[i]);
                        float u = F(vs[i].getClass(), "u").getFloat(vs[i]), v = F(vs[i].getClass(), "v").getFloat(vs[i]);
                        if (i > 0) out.append(',');
                        out.append('[').append(pos.x).append(',').append(pos.y).append(',').append(pos.z).append(',').append(u).append(',').append(v).append(']');
                    }
                    out.append(']');
                }
            }
            out.append(']');
        }
        out.append(",\"children\":[");
        @SuppressWarnings("unchecked") Map<String, ModelPart> kids = (Map<String, ModelPart>) F(ModelPart.class, "children").get(p);
        boolean first = true;
        for (Map.Entry<String, ModelPart> e : kids.entrySet()) {
            if (!first) out.append(',');
            first = false;
            part(e.getKey(), e.getValue(), geometry);
        }
        out.append("]}");
    }

    static Object entity(Class<?> type) throws Exception {
        Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) uf.get(null);
        Object e = unsafe.allocateInstance(type);
        Class<?> entity = Class.forName("net.minecraft.entity.Entity");
        Class<?> tracker = Class.forName("net.minecraft.entity.data.DataTracker");
        Object dt = tracker.getConstructor(entity).newInstance(e);
        F(entity, "dataTracker").set(e, dt);
        Method start = tracker.getMethod("startTracking", Class.forName("net.minecraft.entity.data.TrackedData"), Object.class);
        // what the constructors of Entity, LivingEntity and MobEntity would have tracked
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            if (c == entity) {
                start.invoke(dt, F(c, "FLAGS").get(null), (byte) 0);
                start.invoke(dt, F(c, "AIR").get(null), 300);
                start.invoke(dt, F(c, "NAME_VISIBLE").get(null), false);
                start.invoke(dt, F(c, "CUSTOM_NAME").get(null), Optional.empty());
                start.invoke(dt, F(c, "SILENT").get(null), false);
                start.invoke(dt, F(c, "NO_GRAVITY").get(null), false);
                start.invoke(dt, F(c, "POSE").get(null), Enum.valueOf((Class<Enum>) Class.forName("net.minecraft.entity.EntityPose"), "STANDING"));
                start.invoke(dt, F(c, "FROZEN_TICKS").get(null), 0);
            }
        }
        Method init = null;
        for (Class<?> c = type; c != null && init == null; c = c.getSuperclass()) {
            try { init = c.getDeclaredMethod("initDataTracker"); } catch (NoSuchMethodException x) { }
        }
        init.setAccessible(true);
        try { init.invoke(e); } catch (InvocationTargetException x) { OUT.println("initDataTracker: " + x.getCause()); }
        // what the field initialisers would have made, as far as posing asks for it
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                try {
                    if (f.getName().equals("activeStatusEffects")) f.set(e, new HashMap<>());
                    if (f.getName().equals("handItems")) f.set(e, net.minecraft.util.collection.DefaultedList.ofSize(2, net.minecraft.item.ItemStack.EMPTY));
                    if (f.getName().equals("armorItems")) f.set(e, net.minecraft.util.collection.DefaultedList.ofSize(4, net.minecraft.item.ItemStack.EMPTY));
                    if (f.getName().equals("random")) f.set(e, net.minecraft.util.math.random.Random.create(1L));
                } catch (Throwable x) { OUT.println("field " + f.getName() + ": " + x); }
            }
        }
        return e;
    }

    static Object conv(Class<?> t, String s) {
        if (t == int.class) return Integer.parseInt(s);
        if (t == float.class) return Float.parseFloat(s);
        if (t == boolean.class) return Boolean.parseBoolean(s);
        if (t == double.class) return Double.parseDouble(s);
        if (t == byte.class) return Byte.parseByte(s);
        return s;
    }

    /**
     * args: modelClass dataMethod|- entityClass|- then samples "limbAngle,limbDistance,progress,headYaw,headPitch,handSwing[;call=arg;field:=value...]"
     * modelClass may be "player" or "player_slim" for the vanilla player model data. "asleep" among the calls puts the entity to sleep.
     * A sample "sit:age,turn,nod,alone" is for a model that is seated by its renderer through sit(float, float, float, boolean).
     * A sample "pose:a,b,c..." is for a model that belongs to no creature (entityClass "-") and is set by its own pose(...) method.
     */
    public static void main(String[] a) throws Exception {
        java.io.PrintStream stdout = System.out;
        net.minecraft.SharedConstants.createGameVersion();
        if (a.length > 3 && !a[2].equals("-")) {
            net.minecraft.Bootstrap.initialize();
            // a model that asks after an effect of the mod brings its registry in: let it
            for (Object r : net.minecraft.registry.Registries.REGISTRIES) {
                try { F(net.minecraft.registry.SimpleRegistry.class, "frozen").setBoolean(r, false); } catch (Throwable x) { }
            }
        }
        TexturedModelData data;
        Class<?> mc = null;
        if (a[0].startsWith("player")) {
            data = TexturedModelData.of(net.minecraft.client.render.entity.model.PlayerEntityModel.getTexturedModelData(Dilation.NONE, a[0].endsWith("slim")), 64, 64);
        } else if (a[0].equals("biped")) {
            data = TexturedModelData.of(net.minecraft.client.render.entity.model.BipedEntityModel.getModelData(Dilation.NONE, 0.0F), 64, 32);
        } else {
            mc = Class.forName(a[0]);
            Method m = mc.getDeclaredMethod(a[1]);
            m.setAccessible(true);
            data = (TexturedModelData) m.invoke(null);
        }
        ModelPart root = data.createModel();
        out.append("{\"model\":");
        part("root", root, true);
        out.append(",\"poses\":[");
        if (a.length > 3 && mc != null && a[3].startsWith("pose:")) {
            Object model = null;
            for (Constructor<?> c : mc.getDeclaredConstructors()) {
                if (c.getParameterCount() == 1 && c.getParameterTypes()[0] == ModelPart.class) { c.setAccessible(true); model = c.newInstance(root); }
            }
            for (int i = 3; i < a.length; i++) {
                String[] v = a[i].substring(5).split(",");
                root.traverse().forEach(ModelPart::resetTransform);
                for (Method m : mc.getMethods()) {
                    if (m.getName().equals("pose") && m.getParameterCount() == v.length) {
                        Object[] given = new Object[v.length];
                        for (int k = 0; k < v.length; k++) given[k] = conv(m.getParameterTypes()[k], v[k]);
                        m.invoke(model, given);
                    }
                }
                if (i > 3) out.append(',');
                part("root", root, false);
            }
        } else if (a.length > 3 && mc != null && !a[2].equals("-")) {
            Object model = null;
            for (Constructor<?> c : mc.getDeclaredConstructors()) {
                if (c.getParameterCount() == 1 && c.getParameterTypes()[0] == ModelPart.class) { c.setAccessible(true); model = c.newInstance(root); }
            }
            Object ent = entity(Class.forName(a[2]));
            Method set = null;
            for (Method m : mc.getMethods()) {
                if (m.getName().equals("setAngles") && m.getParameterCount() == 6 && !m.isBridge()) set = m;
            }
            if (set == null) for (Method m : mc.getMethods()) if (m.getName().equals("setAngles") && m.getParameterCount() == 6) set = m;
            Method anim = null;
            for (Method m : mc.getMethods()) {
                if (m.getName().equals("animateModel") && m.getParameterCount() == 4) anim = m;
            }
            Class<?> em = Class.forName("net.minecraft.client.render.entity.model.EntityModel");
            for (int i = 3; i < a.length; i++) {
                if (a[i].startsWith("sit:")) {
                    String[] v = a[i].substring(4).split(",");
                    root.traverse().forEach(ModelPart::resetTransform);
                    mc.getMethod("sit", float.class, float.class, float.class, boolean.class).invoke(model, Float.parseFloat(v[0]), Float.parseFloat(v[1]), Float.parseFloat(v[2]), Boolean.parseBoolean(v[3]));
                    if (i > 3) out.append(',');
                    part("root", root, false);
                    continue;
                }
                String[] bits = a[i].split(";");
                String[] n = bits[0].split(",");
                float[] f = new float[6];
                for (int k = 0; k < n.length && k < 6; k++) f[k] = Float.parseFloat(n[k]);
                for (int k = 1; k < bits.length; k++) {
                    try {
                        if (bits[k].equals("asleep")) {
                            Field fld = Class.forName("net.minecraft.entity.LivingEntity").getDeclaredField("activeStatusEffects");
                            fld.setAccessible(true);
                            Object eff = Class.forName("com.windykindy49.dreamrift.registry.ModEffects").getField("SLEEP").get(null);
                            ((Map) fld.get(ent)).put(eff, new net.minecraft.entity.effect.StatusEffectInstance((net.minecraft.entity.effect.StatusEffect) eff, 200));
                        } else if (bits[k].contains("~")) {
                            // a tracked value, by the name of its static field: STATE~2
                            String[] kv = bits[k].split("~");
                            Field fld = null;
                            for (Class<?> c = ent.getClass(); c != null && fld == null; c = c.getSuperclass()) {
                                try { fld = c.getDeclaredField(kv[0]); } catch (NoSuchFieldException x) { }
                            }
                            fld.setAccessible(true);
                            Object key = fld.get(null);
                            Class<?> entity = Class.forName("net.minecraft.entity.Entity");
                            Object dt = F(entity, "dataTracker").get(ent);
                            Object now = dt.getClass().getMethod("get", Class.forName("net.minecraft.entity.data.TrackedData")).invoke(dt, key);
                            Object v = now instanceof Integer ? (Object) Integer.parseInt(kv[1]) : now instanceof Boolean ? (Object) Boolean.parseBoolean(kv[1]) : now instanceof Float ? (Object) Float.parseFloat(kv[1]) : kv[1];
                            dt.getClass().getMethod("set", Class.forName("net.minecraft.entity.data.TrackedData"), Object.class).invoke(dt, key, v);
                        } else if (bits[k].contains(":=")) {
                            String[] kv = bits[k].split(":=");
                            Field fld = null;
                            for (Class<?> c = ent.getClass(); c != null && fld == null; c = c.getSuperclass()) {
                                try { fld = c.getDeclaredField(kv[0]); } catch (NoSuchFieldException x) { }
                            }
                            fld.setAccessible(true);
                            fld.set(ent, conv(fld.getType(), kv[1]));
                        } else {
                            String[] kv = bits[k].split("=");
                            boolean done = false;
                            for (Class<?> c = ent.getClass(); c != null && !done; c = c.getSuperclass()) {
                                for (Method m : c.getDeclaredMethods()) {
                                    if (m.getName().equals(kv[0]) && m.getParameterCount() == (kv.length > 1 ? 1 : 0)) {
                                        m.setAccessible(true);
                                        if (kv.length > 1) m.invoke(ent, conv(m.getParameterTypes()[0], kv[1])); else m.invoke(ent);
                                        done = true;
                                        break;
                                    }
                                }
                            }
                            if (!done) OUT.println("no method " + kv[0]);
                        }
                    } catch (Throwable x) { OUT.println("call " + bits[k] + ": " + (x.getCause() != null ? x.getCause() : x)); }
                }
                root.traverse().forEach(ModelPart::resetTransform);
                F(em, "handSwingProgress").setFloat(model, f[5]);
                try {
                    if (anim != null) anim.invoke(model, ent, f[0], f[1], 0.0F);
                    set.invoke(model, ent, f[0], f[1], f[2], f[3], f[4]);
                } catch (InvocationTargetException x) {
                    OUT.println("setAngles: " + x.getCause());
                    x.getCause().printStackTrace();
                }
                if (i > 3) out.append(',');
                part("root", root, false);
            }
        }
        out.append("]}");
        stdout.println(out);
    }
}
