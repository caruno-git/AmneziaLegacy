import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;

class LegacyQt {
    static final String AUTHOR = "carunodev @stfu";
    static int changes;

    public static void main(String[] args) throws Exception {
        try (FileSystem jar = FileSystems.newFileSystem(Path.of(args[0]), Map.of())) {
            Path window = jar.getPath("/org/qtproject/qt/android/QtWindow.class");
            ClassReader reader = new ClassReader(Files.readAllBytes(window));
            ClassWriter writer = new ClassWriter(reader, 0);
            reader.accept(new ClassVisitor(Opcodes.ASM8, writer) {
                public MethodVisitor visitMethod(int flags, String name, String desc, String sig, String[] errors) {
                    return new MethodVisitor(Opcodes.ASM8, super.visitMethod(flags, name, desc, sig, errors)) {
                        public void visitMethodInsn(int op, String owner, String method, String type, boolean itf) {
                            if (op == Opcodes.INVOKEVIRTUAL && owner.equals("android/view/WindowInsets")
                                    && method.equals("getDisplayCutout") && type.equals("()Landroid/view/DisplayCutout;")) {
                                visitInsn(Opcodes.POP);
                                visitInsn(Opcodes.ACONST_NULL);
                                changes++;
                            } else {
                                super.visitMethodInsn(op, owner, method, type, itf);
                            }
                        }
                    };
                }
            }, 0);
            if (changes == 0) throw new IllegalStateException("Unexpected QtWindow bytecode");
            Files.write(window, writer.toByteArray());
        }
    }
}
