package dev.pulse.client.render;

import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Minimal GLSL 1.20 program loaded from assets/pulse/shaders. */
final class ShaderProgram {
    private final int program;
    private final Map<String, Integer> uniforms = new HashMap<>();

    ShaderProgram(String vertex, String fragment) throws IOException {
        int vert = compile(GL20.GL_VERTEX_SHADER, vertex);
        int frag = compile(GL20.GL_FRAGMENT_SHADER, fragment);
        program = GL20.glCreateProgram();
        GL20.glAttachShader(program, vert);
        GL20.glAttachShader(program, frag);
        GL20.glLinkProgram(program);
        GL20.glDeleteShader(vert);
        GL20.glDeleteShader(frag);
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new IOException("Link failed: " + GL20.glGetProgramInfoLog(program, 2048));
        }
    }

    private static int compile(int type, String name) throws IOException {
        String source;
        try (InputStream in = ShaderProgram.class.getResourceAsStream("/assets/pulse/shaders/" + name)) {
            if (in == null) throw new IOException("Missing shader " + name);
            source = IOUtils.toString(in, StandardCharsets.UTF_8);
        }
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            throw new IOException(name + ": " + GL20.glGetShaderInfoLog(shader, 2048));
        }
        return shader;
    }

    void use() { GL20.glUseProgram(program); }

    int uniform(String name) { return uniforms.computeIfAbsent(name, n -> GL20.glGetUniformLocation(program, n)); }

    void set(String name, float x) { GL20.glUniform1f(uniform(name), x); }
    void set(String name, float x, float y) { GL20.glUniform2f(uniform(name), x, y); }

    void setColor(String name, int argb) {
        GL20.glUniform4f(uniform(name), (argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
    }
}
