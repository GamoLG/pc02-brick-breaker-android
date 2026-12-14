package com.unsaac.brickbreaker.managers;

import android.media.AudioManager;
import android.media.ToneGenerator;

public class SoundManager {
    private ToneGenerator toneGen;
    private boolean muted = false;

    public SoundManager() {
        try {
            toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 75);
        } catch (Exception e) {
            toneGen = null;
        }
    }

    public void playBounce() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 35);
    }

    public void playBrickHit() {
        playTone(ToneGenerator.TONE_PROP_ACK, 45);
    }

    public void playExplosion() {
        playTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 120);
    }

    public void playPowerUp() {
        playTone(ToneGenerator.TONE_PROP_BEEP2, 90);
    }

    public void playLoseLife() {
        playTone(ToneGenerator.TONE_SUP_ERROR, 180);
    }

    private void playTone(int toneType, int durationMs) {
        if (!muted && toneGen != null) {
            try {
                toneGen.startTone(toneType, durationMs);
            } catch (Exception ignored) {
            }
        }
    }

    public void release() {
        if (toneGen != null) {
            toneGen.release();
            toneGen = null;
        }
    }
}