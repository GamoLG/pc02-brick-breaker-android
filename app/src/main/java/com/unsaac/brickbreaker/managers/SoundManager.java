package com.unsaac.brickbreaker.managers;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.ToneGenerator;

public class SoundManager {
    private ToneGenerator toneGen;
    private volatile boolean muted = false;
    private volatile boolean playingMusic = false;
    private Thread musicThread;

    public SoundManager() {
        try {
            toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 75);
        } catch (Exception e) {
            toneGen = null;
        }
    }

    public void startMusic() {
        if (playingMusic) return;
        playingMusic = true;
        musicThread = new Thread(() -> {
            int sampleRate = 22050;
            int minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );
            AudioTrack track = null;
            try {
                track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(Math.max(minBuf, 2048))
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build();
                track.play();

                // Melodía arcade de 8 notas en bucle
                double[] notes = {261.63, 329.63, 392.00, 523.25, 392.00, 329.63, 293.66, 392.00};
                int noteSamples = sampleRate / 4; // 0.25s por nota
                short[] buffer = new short[noteSamples];
                int step = 0;

                while (playingMusic) {
                    double freq = notes[step % notes.length];
                    for (int i = 0; i < noteSamples; i++) {
                        if (muted) {
                            buffer[i] = 0;
                        } else {
                            double t = (double) i / sampleRate;
                            double env = Math.max(0.0, 1.0 - (i / (double) noteSamples) * 0.6);
                            double wave = Math.sin(2.0 * Math.PI * freq * t);
                            buffer[i] = (short) (wave * 2400 * env);
                        }
                    }
                    track.write(buffer, 0, buffer.length);
                    step++;
                }
            } catch (Exception ignored) {
            } finally {
                if (track != null) {
                    try {
                        track.stop();
                        track.release();
                    } catch (Exception ignored) {
                    }
                }
            }
        });
        musicThread.start();
    }

    public void stopMusic() {
        playingMusic = false;
        if (musicThread != null) {
            musicThread.interrupt();
            musicThread = null;
        }
    }

    public boolean toggleMute() {
        muted = !muted;
        return muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void playBounce() { playTone(ToneGenerator.TONE_PROP_BEEP, 35); }
    public void playBrickHit() { playTone(ToneGenerator.TONE_PROP_ACK, 45); }
    public void playExplosion() { playTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 120); }
    public void playPowerUp() { playTone(ToneGenerator.TONE_PROP_BEEP2, 90); }
    public void playLoseLife() { playTone(ToneGenerator.TONE_SUP_ERROR, 180); }

    private void playTone(int toneType, int durationMs) {
        if (!muted && toneGen != null) {
            try {
                toneGen.startTone(toneType, durationMs);
            } catch (Exception ignored) {
            }
        }
    }

    public void release() {
        stopMusic();
        if (toneGen != null) {
            toneGen.release();
            toneGen = null;
        }
    }
}