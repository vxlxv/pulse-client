#version 120
// Rounded rectangle: fill, outline or soft shadow, with a two-colour gradient.
varying vec2 uv;
uniform vec2 halfSize;
uniform vec2 gradient;
uniform vec4 colorA;
uniform vec4 colorB;
uniform float radius;
uniform float stroke;
uniform float softness;

void main() {
    vec2 q = abs(uv) - halfSize + radius;
    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
    if (stroke > 0.0) dist = abs(dist + stroke * 0.5) - stroke * 0.5;
    float edge = max(length(vec2(dFdx(uv.x), dFdy(uv.y))) * 0.7, 0.0001);
    float alpha = softness > 0.0
        ? pow(1.0 - smoothstep(-softness, softness, dist), 2.0)
        : 1.0 - smoothstep(-edge * 0.5, edge * 0.5, dist);
    float t = clamp(dot(uv / max(halfSize, vec2(0.001)), gradient) * 0.5 + 0.5, 0.0, 1.0);
    vec4 color = mix(colorA, colorB, t);
    gl_FragColor = vec4(color.rgb, color.a * alpha);
}
