package com.rockola.player;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Synthesizes lightweight UI and coin sound effects without external WAV assets.
 */
public final class SoundEffects {
    private static final float SAMPLE_RATE = 22050f;

    private SoundEffects() {}

    public static void playCoin() {
        playSequence(new double[]{987.77, 1318.51}, new int[]{75, 160}, 0.25);
    }

    public static void playSelect() {
        playSequence(new double[]{660.0}, new int[]{55}, 0.18);
    }

    public static void playError() {
        playSequence(new double[]{220.0, 180.0}, new int[]{90, 120}, 0.22);
    }

    private static void playSequence(double[] freqs, int[] durationsMs, double gain) {
        Thread t = new Thread(() -> {
            AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
                line.open(fmt);
                line.start();
                for (int i = 0; i < freqs.length; i++) {
                    byte[] buf = tone(freqs[i], durationsMs[i], gain);
                    line.write(buf, 0, buf.length);
                }
                line.drain();
            } catch (Exception ignored) {
                // Audio device may be unavailable in headless environments.
            }
        }, "sfx-thread");
        t.setDaemon(true);
        t.start();
    }

    private static byte[] tone(double freqHz, int ms, double gain) {
        int samples = (int) (SAMPLE_RATE * ms / 1000.0);
        byte[] buf = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double env = 1.0 - ((double) i / samples) * 0.4;
            short val = (short) (Math.sin(2.0 * Math.PI * freqHz * i / SAMPLE_RATE) * 32767.0 * gain * env);
            buf[2 * i] = (byte) (val & 0xFF);
            buf[2 * i + 1] = (byte) ((val >> 8) & 0xFF);
        }
        return buf;
    }
}
