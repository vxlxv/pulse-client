#version 120
// Animated main-menu backdrop: charcoal base, drifting glow in the accent colours, faint grid.
varying vec2 uv;
uniform vec2 size;
uniform float time;
uniform vec4 first;
uniform vec4 second;

float glow(vec2 p, vec2 center, float r) {
    float d = length(p - center) / r;
    return exp(-d * d * 2.2);
}

void main() {
    float aspect = size.x / size.y;
    vec2 p = vec2(uv.x * aspect, uv.y);
    vec3 color = mix(vec3(0.035, 0.037, 0.050), vec3(0.018, 0.018, 0.026), uv.y);
    float a = glow(p, vec2(aspect * (0.20 + 0.06 * sin(time * 0.21)), 0.22 + 0.07 * cos(time * 0.17)), 0.62);
    float b = glow(p, vec2(aspect * (0.84 + 0.05 * cos(time * 0.16)), 0.80 + 0.08 * sin(time * 0.23)), 0.58);
    color += first.rgb * a * 0.26;
    color += second.rgb * b * 0.19;
    vec2 cell = abs(fract(p * 18.0) - 0.5);
    float line = smoothstep(0.485, 0.5, max(cell.x, cell.y));
    color += vec3(0.45, 0.50, 0.75) * line * 0.05 * (a + b);
    // Dither hides banding in the dark gradients.
    color += (fract(sin(dot(gl_FragCoord.xy, vec2(12.9898, 78.233))) * 43758.5453) - 0.5) / 255.0;
    gl_FragColor = vec4(color, 1.0);
}
