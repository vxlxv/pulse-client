package dev.pulse.client.smoke;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Part "audit" of the test: loads every class that has a mixin, so the result names all that do not fit this version of the game. */
public final class MixinAudit {
    private static final ClassLoader LOADER = MixinAudit.class.getClassLoader();

    private MixinAudit() { }

    public static void run() {
        try {
            Files.writeString(Path.of("smoke-result.txt"), result());
        } catch (IOException e) {
            e.printStackTrace();
        }
        Runtime.getRuntime().halt(0);
    }

    private static String result() throws IOException {
        Set<String> targets = targets();
        Set<String> failures = new TreeSet<>();
        for (String target : targets) {
            try {
                Class.forName(target, false, LOADER);
            } catch (Throwable e) {
                Throwable cause = e;
                while (cause.getCause() != null) cause = cause.getCause();
                failures.add(target + ": " + cause.getMessage());
            }
        }
        return failures.isEmpty() && !targets.isEmpty() ? "PASS the mixins for " + targets.size() + " classes apply" : "FAIL " + String.join("\n", failures);
    }

    private static Set<String> targets() throws IOException {
        Set<String> targets = new TreeSet<>();
        JsonObject config = JsonParser.parseString(new String(read("pulse.core.mixins.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        for (JsonElement mixin : config.getAsJsonArray("client")) {
            ClassNode node = new ClassNode();
            new ClassReader(read("dev/pulse/client/mixin/" + mixin.getAsString().replace('.', '/') + ".class")).accept(node, ClassReader.SKIP_CODE);
            for (AnnotationNode annotation : node.invisibleAnnotations) {
                if (!annotation.desc.endsWith("/Mixin;")) continue;
                for (Object value : annotation.values) {
                    if (!(value instanceof List<?> list)) continue;
                    for (Object target : list) targets.add(target instanceof Type type ? type.getClassName() : target.toString());
                }
            }
        }
        return targets;
    }

    private static byte[] read(String resource) throws IOException {
        try (InputStream in = LOADER.getResourceAsStream(resource)) {
            if (in == null) throw new IOException(resource + " is missing");
            return in.readAllBytes();
        }
    }
}
