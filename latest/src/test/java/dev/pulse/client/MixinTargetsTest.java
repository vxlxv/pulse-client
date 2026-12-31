package dev.pulse.client;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Compares every mixin with the game's classes. After a new Minecraft version this names each place that has to be adapted, without starting the game. */
class MixinTargetsTest {
    private final List<String> problems = new ArrayList<>();
    private String mixin;

    @Test void everyTargetExists() throws IOException, URISyntaxException {
        Path folder = Path.of(PulseClient.class.getResource("mixin/core/MinecraftMixin.class").toURI()).getParent().getParent();
        try (Stream<Path> files = Files.walk(folder)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".class")).sorted().toList()) check(parse(Files.newInputStream(file)));
        }
        assertEquals("", String.join("\n", problems));
    }

    private static ClassNode parse(InputStream in) throws IOException {
        try (in) {
            ClassNode node = new ClassNode();
            new ClassReader(in).accept(node, ClassReader.SKIP_FRAMES);
            return node;
        }
    }

    private static ClassNode load(String name) throws IOException {
        InputStream in = MixinTargetsTest.class.getClassLoader().getResourceAsStream(name + ".class");
        return in == null ? null : parse(in);
    }

    private void check(ClassNode node) throws IOException {
        AnnotationNode header = find(all(node.visibleAnnotations, node.invisibleAnnotations), "Mixin");
        if (header == null) return;
        mixin = node.name.replaceAll(".*/", "");
        List<String> targets = new ArrayList<>();
        for (Object type : list(value(header, "value"))) targets.add(((Type) type).getInternalName());
        for (Object name : list(value(header, "targets"))) targets.add(name.toString().replace('.', '/'));
        for (String name : targets) {
            ClassNode target = load(name);
            if (target == null) problems.add(mixin + ": class " + name + " is gone");
            else checkMembers(node, target);
        }
    }

    private void checkMembers(ClassNode node, ClassNode target) {
        for (FieldNode field : node.fields) {
            if (find(all(field.visibleAnnotations, field.invisibleAnnotations), "Shadow") != null && !hasField(target, field.name, field.desc)) missing(target, "field " + field.name + " " + field.desc);
        }
        for (MethodNode method : node.methods) {
            for (AnnotationNode annotation : all(method.visibleAnnotations, method.invisibleAnnotations)) {
                String kind = annotation.desc.replaceAll(".*/|;", "");
                if (kind.equals("Shadow") && !hasMethod(target, method.name + method.desc)) missing(target, "method " + method.name + method.desc);
                else if (kind.equals("Accessor")) checkAccessor(target, value(annotation, "value"), method);
                else if (kind.equals("Invoker") && !hasMethod(target, value(annotation, "value") + method.desc)) missing(target, "method " + value(annotation, "value") + method.desc);
                else if (value(annotation, "method") != null) checkInjection(target, annotation);
            }
        }
    }

    private void checkAccessor(ClassNode target, Object name, MethodNode method) {
        Type[] arguments = Type.getArgumentTypes(method.desc);
        String type = arguments.length == 0 ? Type.getReturnType(method.desc).getDescriptor() : arguments[0].getDescriptor();
        if (!hasField(target, name.toString(), type)) missing(target, "field " + name + " " + type);
    }

    private void checkInjection(ClassNode target, AnnotationNode annotation) {
        for (Object wanted : list(value(annotation, "method"))) {
            List<MethodNode> found = target.methods.stream().filter(method -> matches(method, wanted.toString())).toList();
            if (found.isEmpty()) missing(target, "method " + wanted);
            else for (Object at : list(value(annotation, "at"))) checkPoint(found, wanted.toString(), (AnnotationNode) at);
        }
    }

    private static boolean matches(MethodNode method, String wanted) {
        return wanted.contains("(") ? (method.name + method.desc).equals(wanted) : wanted.endsWith("*") ? method.name.startsWith(wanted.substring(0, wanted.length() - 1)) : method.name.equals(wanted);
    }

    private void checkPoint(List<MethodNode> methods, String name, AnnotationNode at) {
        Object target = value(at, "target");
        if (target == null) return;
        for (MethodNode method : methods) for (AbstractInsnNode instruction : method.instructions) if (describes(instruction, target.toString())) return;
        problems.add(mixin + ": " + name + " no longer contains " + target);
    }

    private static boolean describes(AbstractInsnNode instruction, String target) {
        if (instruction instanceof MethodInsnNode call) return ("L" + call.owner + ";" + call.name + call.desc).equals(target);
        if (instruction instanceof FieldInsnNode field) return ("L" + field.owner + ";" + field.name + ":" + field.desc).equals(target);
        if (instruction instanceof TypeInsnNode type) return type.desc.equals(target) || ("L" + type.desc + ";").equals(target);
        return false;
    }

    private void missing(ClassNode target, String what) { problems.add(mixin + ": " + target.name.replaceAll(".*/", "") + " has no " + what); }

    private static boolean hasField(ClassNode node, String name, String type) { return node.fields.stream().anyMatch(field -> field.name.equals(name) && field.desc.equals(type)); }
    private static boolean hasMethod(ClassNode node, String signature) { return node.methods.stream().anyMatch(method -> (method.name + method.desc).equals(signature)); }

    private static List<AnnotationNode> all(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        List<AnnotationNode> result = new ArrayList<>();
        if (visible != null) result.addAll(visible);
        if (invisible != null) result.addAll(invisible);
        return result;
    }

    private static AnnotationNode find(List<AnnotationNode> annotations, String name) {
        return annotations.stream().filter(annotation -> annotation.desc.endsWith("/" + name + ";")).findFirst().orElse(null);
    }

    private static Object value(AnnotationNode annotation, String name) {
        if (annotation.values != null) for (int i = 0; i < annotation.values.size(); i += 2) if (annotation.values.get(i).equals(name)) return annotation.values.get(i + 1);
        return null;
    }

    private static List<?> list(Object value) { return value == null ? List.of() : value instanceof List<?> list ? list : List.of(value); }
}
