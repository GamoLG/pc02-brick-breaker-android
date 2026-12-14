package com.unsaac.brickbreaker.core;

import android.opengl.GLES20;

public class ShaderProgram {
    private static final String VERTEX_SHADER_CODE =
            "uniform mat4 uMVPMatrix;" +
                    "attribute vec4 vPosition;" +
                    "void main() {" +
                    "  gl_Position = uMVPMatrix * vPosition;" +
                    "}";

    private static final String FRAGMENT_SHADER_CODE =
            "precision mediump float;" +
                    "uniform vec4 vColor;" +
                    "void main() {" +
                    "  gl_FragColor = vColor;" +
                    "}";

    private final int programId;
    private final int positionHandle;
    private final int colorHandle;
    private final int mvpMatrixHandle;

    public ShaderProgram() {
        int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER_CODE);
        int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER_CODE);

        programId = GLES20.glCreateProgram();
        GLES20.glAttachShader(programId, vertexShader);
        GLES20.glAttachShader(programId, fragmentShader);
        GLES20.glLinkProgram(programId);

        positionHandle = GLES20.glGetAttribLocation(programId, "vPosition");
        colorHandle = GLES20.glGetUniformLocation(programId, "vColor");
        mvpMatrixHandle = GLES20.glGetUniformLocation(programId, "uMVPMatrix");
    }

    private int loadShader(int type, String shaderCode) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);
        return shader;
    }

    public void use() {
        GLES20.glUseProgram(programId);
    }

    public int getPositionHandle() { return positionHandle; }
    public int getColorHandle() { return colorHandle; }
    public int getMvpMatrixHandle() { return mvpMatrixHandle; }
}