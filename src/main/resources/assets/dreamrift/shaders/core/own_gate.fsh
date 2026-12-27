#version 150

// What is behind a door that leads into another world: it has been drawn already, as it would be seen from here, and is laid into the doorway where it belongs.
uniform sampler2D Sampler0;
uniform vec2 ScreenSize;

in vec4 vertexColor;

out vec4 fragColor;

void main() {
    fragColor = vec4(texture(Sampler0, gl_FragCoord.xy / ScreenSize).rgb * vertexColor.rgb, vertexColor.a);
}
