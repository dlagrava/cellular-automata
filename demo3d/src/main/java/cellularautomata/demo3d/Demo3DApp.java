package cellularautomata.demo3d;

import cellularautomata.core.ca3d.BoundaryFactory3D;
import cellularautomata.core.ca3d.NeighborhoodFactory3D;
import cellularautomata.core.ca3d.Setup3D;
import cellularautomata.examples.Life3D;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL33C.*;
import static org.lwjgl.system.MemoryUtil.NULL;

/**
 * LWJGL sparse voxel view of Life-3D.
 * Drag orbit, scroll zoom, Space pause, G toggle face grid, Esc quit.
 */
public final class Demo3DApp {

    private static final int SIZE = 32;
    private static final int GRID_STEP = 4;
    private static final int WIDTH = 960;
    private static final int HEIGHT = 720;
    private static final double STEP_INTERVAL_SEC = 0.08;
    private static final int CUBE_VERTICES = 36;

    private static final String VERT = """
            #version 330 core
            layout(location = 0) in vec3 aPos;
            layout(location = 1) in vec3 aNormal;
            layout(location = 2) in vec3 aInstancePos;
            uniform mat4 uMvp;
            out vec3 vNormal;
            void main() {
                gl_Position = uMvp * vec4(aPos + aInstancePos, 1.0);
                vNormal = aNormal;
            }
            """;

    private static final String VOXEL_FRAG = """
            #version 330 core
            in vec3 vNormal;
            out vec4 fragColor;
            uniform vec3 uColor;
            uniform vec3 uLightDir;
            void main() {
                float ndl = max(dot(normalize(vNormal), normalize(uLightDir)), 0.0);
                float light = 0.35 + 0.65 * ndl;
                fragColor = vec4(uColor * light, 1.0);
            }
            """;

    private static final String LINE_VERT = """
            #version 330 core
            layout(location = 0) in vec3 aPos;
            uniform mat4 uMvp;
            void main() {
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
            """;

    private static final String LINE_FRAG = """
            #version 330 core
            out vec4 fragColor;
            uniform vec3 uColor;
            void main() {
                fragColor = vec4(uColor, 1.0);
            }
            """;

    private long window;
    private Life3D ca;
    private int voxelProgram;
    private int lineProgram;
    private int voxelVao;
    private int cubeVbo;
    private int instanceVbo;
    private int boxVao;
    private int boxVbo;
    private int gridVao;
    private int gridVbo;
    private int gridVertexCount;
    private int uVoxelMvp;
    private int uVoxelColor;
    private int uVoxelLightDir;
    private int uLineMvp;
    private int uLineColor;
    private int liveCount;
    private FloatBuffer instanceBuffer;

    private float yaw = 0.6f;
    private float pitch = 0.45f;
    private float distance = 70f;
    private boolean dragging;
    private double lastMouseX;
    private double lastMouseY;
    private boolean paused;
    private boolean showGrid = true;

    private Demo3DApp() {}

    public static void main(String[] args) {
        new Demo3DApp().run();
    }

    private void run() {
        initWindow();
        initGl();
        initCa();
        uploadVoxels();

        double lastStep = glfwGetTime();
        while (!glfwWindowShouldClose(window)) {
            glfwPollEvents();

            double now = glfwGetTime();
            if (!paused && now - lastStep >= STEP_INTERVAL_SEC) {
                ca.collisionAndPropagation();
                uploadVoxels();
                lastStep = now;
            }

            render();
            glfwSwapBuffers(window);
        }

        cleanup();
    }

    private void initWindow() {
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        window = glfwCreateWindow(WIDTH, HEIGHT, "Life-3D (demo3d)", NULL, NULL);
        if (window == NULL) {
            throw new IllegalStateException("Failed to create GLFW window");
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pWidth = stack.mallocInt(1);
            IntBuffer pHeight = stack.mallocInt(1);
            glfwGetWindowSize(window, pWidth, pHeight);
            GLFWVidMode vid = glfwGetVideoMode(glfwGetPrimaryMonitor());
            if (vid != null) {
                glfwSetWindowPos(
                        window,
                        (vid.width() - pWidth.get(0)) / 2,
                        (vid.height() - pHeight.get(0)) / 2);
            }
        }

        glfwSetCursorPosCallback(window, (w, xpos, ypos) -> {
            if (dragging) {
                float dx = (float) (xpos - lastMouseX);
                float dy = (float) (ypos - lastMouseY);
                yaw += dx * 0.005f;
                pitch += dy * 0.005f;
                pitch = Math.max(-1.4f, Math.min(1.4f, pitch));
            }
            lastMouseX = xpos;
            lastMouseY = ypos;
        });
        glfwSetMouseButtonCallback(window, (w, button, action, mods) -> {
            if (button == GLFW_MOUSE_BUTTON_LEFT) {
                dragging = action == GLFW_PRESS;
            }
        });
        glfwSetScrollCallback(window, (w, xoffset, yoffset) -> {
            distance *= (float) Math.pow(0.9, yoffset);
            distance = Math.max(20f, Math.min(200f, distance));
        });
        glfwSetKeyCallback(window, (w, key, scancode, action, mods) -> {
            if (action != GLFW_PRESS) {
                return;
            }
            if (key == GLFW_KEY_ESCAPE) {
                glfwSetWindowShouldClose(window, true);
            } else if (key == GLFW_KEY_SPACE) {
                paused = !paused;
            } else if (key == GLFW_KEY_G) {
                showGrid = !showGrid;
            }
        });
        glfwSetFramebufferSizeCallback(window, (w, width, height) -> {
            if (width > 0 && height > 0) {
                glViewport(0, 0, width, height);
            }
        });

        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        glfwShowWindow(window);
        GL.createCapabilities();
    }

    private void initGl() {
        int vert = compile(GL_VERTEX_SHADER, VERT);
        voxelProgram = linkProgram(vert, compile(GL_FRAGMENT_SHADER, VOXEL_FRAG));
        vert = compile(GL_VERTEX_SHADER, LINE_VERT);
        lineProgram = linkProgram(vert, compile(GL_FRAGMENT_SHADER, LINE_FRAG));

        uVoxelMvp = glGetUniformLocation(voxelProgram, "uMvp");
        uVoxelColor = glGetUniformLocation(voxelProgram, "uColor");
        uVoxelLightDir = glGetUniformLocation(voxelProgram, "uLightDir");
        uLineMvp = glGetUniformLocation(lineProgram, "uMvp");
        uLineColor = glGetUniformLocation(lineProgram, "uColor");

        float[] cube = unitCube();
        cubeVbo = glGenBuffers();
        instanceVbo = glGenBuffers();
        voxelVao = glGenVertexArrays();
        glBindVertexArray(voxelVao);

        glBindBuffer(GL_ARRAY_BUFFER, cubeVbo);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buf = stack.floats(cube);
            glBufferData(GL_ARRAY_BUFFER, buf, GL_STATIC_DRAW);
        }
        int stride = 6 * Float.BYTES;
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, stride, 0);
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, stride, 3 * Float.BYTES);

        glBindBuffer(GL_ARRAY_BUFFER, instanceVbo);
        glBufferData(GL_ARRAY_BUFFER, (long) SIZE * SIZE * SIZE * 3 * Float.BYTES, GL_DYNAMIC_DRAW);
        glEnableVertexAttribArray(2);
        glVertexAttribPointer(2, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glVertexAttribDivisor(2, 1);
        glBindVertexArray(0);

        instanceBuffer = BufferUtils.createFloatBuffer(SIZE * SIZE * SIZE * 3);
        initBoundingBox();
        initFaceGrid();

        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glClearColor(0.06f, 0.07f, 0.10f, 1f);
    }

    /** Unit cube centered at origin (side 1), interleaved pos+normal, CCW outward. */
    private static float[] unitCube() {
        float s = 0.5f;
        return new float[] {
                // +Z
                -s, -s,  s,  0, 0, 1,   s, -s,  s,  0, 0, 1,   s,  s,  s,  0, 0, 1,
                -s, -s,  s,  0, 0, 1,   s,  s,  s,  0, 0, 1,  -s,  s,  s,  0, 0, 1,
                // -Z
                 s, -s, -s,  0, 0, -1, -s, -s, -s,  0, 0, -1, -s,  s, -s,  0, 0, -1,
                 s, -s, -s,  0, 0, -1, -s,  s, -s,  0, 0, -1,  s,  s, -s,  0, 0, -1,
                // +Y
                -s,  s, -s,  0, 1, 0,  -s,  s,  s,  0, 1, 0,   s,  s,  s,  0, 1, 0,
                -s,  s, -s,  0, 1, 0,   s,  s,  s,  0, 1, 0,   s,  s, -s,  0, 1, 0,
                // -Y
                -s, -s,  s,  0, -1, 0, -s, -s, -s,  0, -1, 0,  s, -s, -s,  0, -1, 0,
                -s, -s,  s,  0, -1, 0,  s, -s, -s,  0, -1, 0,  s, -s,  s,  0, -1, 0,
                // +X
                 s, -s,  s,  1, 0, 0,   s, -s, -s,  1, 0, 0,   s,  s, -s,  1, 0, 0,
                 s, -s,  s,  1, 0, 0,   s,  s, -s,  1, 0, 0,   s,  s,  s,  1, 0, 0,
                // -X
                -s, -s, -s, -1, 0, 0,  -s, -s,  s, -1, 0, 0,  -s,  s,  s, -1, 0, 0,
                -s, -s, -s, -1, 0, 0,  -s,  s,  s, -1, 0, 0,  -s,  s, -s, -1, 0, 0,
        };
    }

    /** Wireframe cube around the logical grid (cell centers ± 0.5). */
    private void initBoundingBox() {
        float h = SIZE * 0.5f;
        float[] edges = {
                -h, -h, -h,  h, -h, -h,   h, -h, -h,  h,  h, -h,
                 h,  h, -h, -h,  h, -h,  -h,  h, -h, -h, -h, -h,
                -h, -h,  h,  h, -h,  h,   h, -h,  h,  h,  h,  h,
                 h,  h,  h, -h,  h,  h,  -h,  h,  h, -h, -h,  h,
                -h, -h, -h, -h, -h,  h,   h, -h, -h,  h, -h,  h,
                -h,  h, -h, -h,  h,  h,   h,  h, -h,  h,  h,  h,
        };

        boxVao = glGenVertexArrays();
        boxVbo = glGenBuffers();
        glBindVertexArray(boxVao);
        glBindBuffer(GL_ARRAY_BUFFER, boxVbo);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buf = stack.floats(edges);
            glBufferData(GL_ARRAY_BUFFER, buf, GL_STATIC_DRAW);
        }
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glBindVertexArray(0);
    }

    /** Interior division lines on the six faces (every {@link #GRID_STEP} cells). */
    private void initFaceGrid() {
        float h = SIZE * 0.5f;
        int interior = (SIZE / GRID_STEP) - 1;
        // 6 faces × 2 directions × interior lines × 2 endpoints × 3 floats
        FloatBuffer lines = BufferUtils.createFloatBuffer(6 * 2 * interior * 2 * 3);

        for (int i = GRID_STEP; i < SIZE; i += GRID_STEP) {
            float t = -h + i;
            // faces z = ±h
            line(lines, -h, t, -h, h, t, -h);
            line(lines, t, -h, -h, t, h, -h);
            line(lines, -h, t, h, h, t, h);
            line(lines, t, -h, h, t, h, h);
            // faces y = ±h
            line(lines, -h, -h, t, h, -h, t);
            line(lines, t, -h, -h, t, -h, h);
            line(lines, -h, h, t, h, h, t);
            line(lines, t, h, -h, t, h, h);
            // faces x = ±h
            line(lines, -h, -h, t, -h, h, t);
            line(lines, -h, t, -h, -h, t, h);
            line(lines, h, -h, t, h, h, t);
            line(lines, h, t, -h, h, t, h);
        }
        lines.flip();
        gridVertexCount = lines.remaining() / 3;

        gridVao = glGenVertexArrays();
        gridVbo = glGenBuffers();
        glBindVertexArray(gridVao);
        glBindBuffer(GL_ARRAY_BUFFER, gridVbo);
        glBufferData(GL_ARRAY_BUFFER, lines, GL_STATIC_DRAW);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glBindVertexArray(0);
    }

    private static void line(FloatBuffer buf, float x0, float y0, float z0,
                             float x1, float y1, float z1) {
        buf.put(x0).put(y0).put(z0).put(x1).put(y1).put(z1);
    }

    private void initCa() {
        Setup3D setup = new Setup3D(
                BoundaryFactory3D.BoundaryType.PERIODIC,
                NeighborhoodFactory3D.NeighborhoodType.MOORE,
                SIZE, SIZE, SIZE);
        ca = new Life3D(SIZE, SIZE, SIZE, setup);
    }

    private void uploadVoxels() {
        instanceBuffer.clear();
        float half = (SIZE - 1) * 0.5f;
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                for (int z = 0; z < SIZE; z++) {
                    if (ca.getValue(x, y, z) != 0) {
                        instanceBuffer.put(x - half);
                        instanceBuffer.put(y - half);
                        instanceBuffer.put(z - half);
                    }
                }
            }
        }
        instanceBuffer.flip();
        liveCount = instanceBuffer.remaining() / 3;
        glBindBuffer(GL_ARRAY_BUFFER, instanceVbo);
        glBufferSubData(GL_ARRAY_BUFFER, 0, instanceBuffer);

        int total = SIZE * SIZE * SIZE;
        int pct = total == 0 ? 0 : (int) Math.round(100.0 * liveCount / total);
        glfwSetWindowTitle(window,
                "Life-3D — " + liveCount + " / " + total + " live (" + pct + "%) · "
                        + SIZE + "³ volume");
    }

    private void render() {
        int[] fbWidth = new int[1];
        int[] fbHeight = new int[1];
        glfwGetFramebufferSize(window, fbWidth, fbHeight);
        float aspect = fbHeight[0] == 0 ? 1f : (float) fbWidth[0] / fbHeight[0];

        Vector3f center = new Vector3f(0f, 0f, 0f);
        float cosPitch = (float) Math.cos(pitch);
        Vector3f eye = new Vector3f(
                distance * cosPitch * (float) Math.sin(yaw),
                distance * (float) Math.sin(pitch),
                distance * cosPitch * (float) Math.cos(yaw));
        Matrix4f mvp = new Matrix4f()
                .perspective((float) Math.toRadians(45), aspect, 0.1f, 500f)
                .lookAt(eye, center, new Vector3f(0f, 1f, 0f));

        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer mat = stack.mallocFloat(16);
            mvp.get(mat);

            glUseProgram(lineProgram);
            glUniformMatrix4fv(uLineMvp, false, mat);
            if (showGrid) {
                glUniform3f(uLineColor, 0.22f, 0.24f, 0.30f);
                glBindVertexArray(gridVao);
                glDrawArrays(GL_LINES, 0, gridVertexCount);
            }
            glUniform3f(uLineColor, 0.45f, 0.48f, 0.55f);
            glBindVertexArray(boxVao);
            glDrawArrays(GL_LINES, 0, 24);
            glBindVertexArray(0);

            glUseProgram(voxelProgram);
            glUniformMatrix4fv(uVoxelMvp, false, mat);
            glUniform3f(uVoxelColor, 0.35f, 0.85f, 1.0f);
            glUniform3f(uVoxelLightDir, 0.4f, 0.85f, 0.35f);
            glBindVertexArray(voxelVao);
            glDrawArraysInstanced(GL_TRIANGLES, 0, CUBE_VERTICES, liveCount);
            glBindVertexArray(0);
        }
    }

    private void cleanup() {
        glDeleteBuffers(cubeVbo);
        glDeleteBuffers(instanceVbo);
        glDeleteVertexArrays(voxelVao);
        glDeleteBuffers(boxVbo);
        glDeleteVertexArrays(boxVao);
        glDeleteBuffers(gridVbo);
        glDeleteVertexArrays(gridVao);
        glDeleteProgram(voxelProgram);
        glDeleteProgram(lineProgram);
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);
        glfwTerminate();
        GLFWErrorCallback cb = glfwSetErrorCallback(null);
        if (cb != null) {
            cb.free();
        }
    }

    private static int compile(int type, String source) {
        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);
        if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Shader compile failed:\n" + glGetShaderInfoLog(shader));
        }
        return shader;
    }

    private static int linkProgram(int vert, int frag) {
        int prog = glCreateProgram();
        glAttachShader(prog, vert);
        glAttachShader(prog, frag);
        glLinkProgram(prog);
        if (glGetProgrami(prog, GL_LINK_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Program link failed:\n" + glGetProgramInfoLog(prog));
        }
        glDeleteShader(vert);
        glDeleteShader(frag);
        return prog;
    }
}
