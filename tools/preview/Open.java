import java.lang.instrument.*;
import java.security.ProtectionDomain;
import org.objectweb.asm.*;

/** A java agent for tools/preview: makes everything in net.minecraft public, as the mod loader does in a development run. Not part of the mod. */
public class Open {
    static int open(int access) {
        return (access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED)) | Opcodes.ACC_PUBLIC;
    }

    public static void premain(String args, Instrumentation inst) {
        inst.addTransformer(new ClassFileTransformer() {
            @Override
            public byte[] transform(ClassLoader loader, String name, Class<?> redefined, ProtectionDomain domain, byte[] bytes) {
                if (name == null || !(name.startsWith("net/minecraft/") || name.startsWith("com/mojang/"))) {
                    return null;
                }
                ClassReader reader = new ClassReader(bytes);
                ClassWriter writer = new ClassWriter(0);
                reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
                    @Override
                    public void visit(int version, int access, String n, String sig, String sup, String[] ifs) {
                        super.visit(version, open(access), n, sig, sup, ifs);
                    }
                    @Override
                    public void visitInnerClass(String n, String outer, String inner, int access) {
                        super.visitInnerClass(n, outer, inner, open(access));
                    }
                    @Override
                    public FieldVisitor visitField(int access, String n, String d, String s, Object v) {
                        return super.visitField(open(access), n, d, s, v);
                    }
                    @Override
                    public MethodVisitor visitMethod(int access, String n, String d, String s, String[] e) {
                        // a private method made public could be overridden by chance: only the package-private and protected ones are opened, and constructors
                        return super.visitMethod((access & Opcodes.ACC_PRIVATE) != 0 && !n.equals("<init>") ? access : open(access), n, d, s, e);
                    }
                }, 0);
                return writer.toByteArray();
            }
        });
    }
}
