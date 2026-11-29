package enchantmentcontrol.core;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Wraps Mixin's bytecode provider so that whenever Mixin reads the given mixin class, its @Mixin targets are replaced.
 */
public final class MixinTargetPatcher {
    private static final String MIXIN_DESC = Type.getDescriptor(Mixin.class);

    private MixinTargetPatcher() {}

    public static void install(String mixinClassName, List<String> targets) {
        IMixinService service = MixinService.getService();
        try {
            Field field = findField(service.getClass(), "bytecodeProvider");
            field.setAccessible(true);
            IClassBytecodeProvider delegate = (IClassBytecodeProvider) field.get(service);
            field.set(service, new PatchingBytecodeProvider(delegate, mixinClassName, targets));
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("EnchantmentControl failed to hook the Mixin service " + service.getClass().getName(), e);
        }
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name + " in " + clazz.getName());
    }

    private static void setTargets(ClassNode classNode, List<String> targets) {
        if (classNode.invisibleAnnotations == null) return;
        for (AnnotationNode annotation : classNode.invisibleAnnotations) {
            if (!MIXIN_DESC.equals(annotation.desc)) continue;
            List<Object> values = new ArrayList<>();
            if (annotation.values != null) {
                for (int i = 0; i < annotation.values.size(); i += 2) {
                    Object key = annotation.values.get(i);
                    if (key.equals("value") || key.equals("targets")) continue;
                    values.add(key);
                    values.add(annotation.values.get(i + 1));
                }
            }
            values.add("targets");
            values.add(new ArrayList<>(targets));
            annotation.values = values;
        }
    }

    private static class PatchingBytecodeProvider implements IClassBytecodeProvider {
        private final IClassBytecodeProvider delegate;
        private final String mixinClassName;
        private final List<String> targets;

        PatchingBytecodeProvider(IClassBytecodeProvider delegate, String mixinClassName, List<String> targets) {
            this.delegate = delegate;
            this.mixinClassName = mixinClassName;
            this.targets = targets;
        }

        @Override
        public ClassNode getClassNode(String name) throws ClassNotFoundException, IOException {
            return this.patch(name, this.delegate.getClassNode(name));
        }

        @Override
        public ClassNode getClassNode(String name, boolean runTransformers) throws ClassNotFoundException, IOException {
            return this.patch(name, this.delegate.getClassNode(name, runTransformers));
        }

        private ClassNode patch(String name, ClassNode classNode) {
            if (classNode != null && name.replace('/', '.').equals(this.mixinClassName))
                setTargets(classNode, this.targets);
            return classNode;
        }
    }
}
