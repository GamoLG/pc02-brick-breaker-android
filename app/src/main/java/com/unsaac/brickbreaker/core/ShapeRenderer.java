package com.unsaac.brickbreaker.core;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public class ShapeRenderer {
    private final ShaderProgram shader;
    private final FloatBuffer rectBuffer;
    private final FloatBuffer circleBuffer;
    private static final int CIRCLE_SEGMENTS = 28;

    public ShapeRenderer(ShaderProgram shader) {
        this.shader = shader;

        ByteBuffer bbRect = ByteBuffer.allocateDirect(4 * 3 * 4);
        bbRect.order(ByteOrder.nativeOrder());
        rectBuffer = bbRect.asFloatBuffer();

        ByteBuffer bbCircle = ByteBuffer.allocateDirect((CIRCLE_SEGMENTS + 2) * 3 * 4);
        bbCircle.order(ByteOrder.nativeOrder());
        circleBuffer = bbCircle.asFloatBuffer();
    }

    public void drawRect(float left, float top, float width, float height, float[] rgba, float[] mvpMatrix) {
        float right = left + width;
        float bottom = top - height;

        float[] coords = {
                left, top, 0f,
                left, bottom, 0f,
                right, top, 0f,
                right, bottom, 0f
        };

        rectBuffer.clear();
        rectBuffer.put(coords);
        rectBuffer.position(0);

        shader.use();
        GLES20.glUniformMatrix4fv(shader.getMvpMatrixHandle(), 1, false, mvpMatrix, 0);
        GLES20.glUniform4fv(shader.getColorHandle(), 1, rgba, 0);

        int posHandle = shader.getPositionHandle();
        GLES20.glEnableVertexAttribArray(posHandle);
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, rectBuffer);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        GLES20.glDisableVertexAttribArray(posHandle);
    }

    public void drawCircle(float cx, float cy, float radius, float[] rgba, float[] mvpMatrix) {
        float[] coords = new float[(CIRCLE_SEGMENTS + 2) * 3];
        coords[0] = cx;
        coords[1] = cy;
        coords[2] = 0f;

        for (int i = 0; i <= CIRCLE_SEGMENTS; i++) {
            double angle = 2.0 * Math.PI * i / CIRCLE_SEGMENTS;
            int idx = (i + 1) * 3;
            coords[idx] = cx + (float) (radius * Math.cos(angle));
            coords[idx + 1] = cy + (float) (radius * Math.sin(angle));
            coords[idx + 2] = 0f;
        }

        circleBuffer.clear();
        circleBuffer.put(coords);
        circleBuffer.position(0);

        shader.use();
        GLES20.glUniformMatrix4fv(shader.getMvpMatrixHandle(), 1, false, mvpMatrix, 0);
        GLES20.glUniform4fv(shader.getColorHandle(), 1, rgba, 0);

        int posHandle = shader.getPositionHandle();
        GLES20.glEnableVertexAttribArray(posHandle);
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, circleBuffer);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, CIRCLE_SEGMENTS + 2);
        GLES20.glDisableVertexAttribArray(posHandle);
    }
}