package ru.xuipenic.minevisuals;

import net.fabricmc.loader.api.FabricLoader;
import javax.sound.sampled.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MusicPlayer {
    private static final File DIRECTORY = FabricLoader.getInstance().getConfigDir().resolve("mine-visuals-music").toFile();
    private static final List<File> TRACKS = new ArrayList<>();
    private static Clip clip;
    private static int trackIndex = -1;
    private static float volume = 0.65f;
    private static boolean playing;
    private static String error = "";

    private MusicPlayer() {}

    public static void init() {
        if (!DIRECTORY.exists()) DIRECTORY.mkdirs();
        scan();
    }

    private static void scan() {
        TRACKS.clear();
        File[] files = DIRECTORY.listFiles((dir, name) -> (name.toLowerCase(java.util.Locale.ROOT).endsWith(".wav") || name.toLowerCase(java.util.Locale.ROOT).endsWith(".mp3")));
        if (files != null) {
            java.util.Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
            TRACKS.addAll(List.of(files));
        }
        if (trackIndex >= TRACKS.size()) trackIndex = TRACKS.isEmpty() ? -1 : 0;
    }

    public static void toggle() {
        if (playing) pause();
        else if (clip != null && clip.isOpen()) resume();
        else playFirst();
    }

    public static void playFirst() {
        scan();
        if (TRACKS.isEmpty()) {
            error = "Добавь .mp3 или .wav в config/mine-visuals-music";
            playing = false;
            return;
        }
        play(0);
    }

    public static void next() {
        scan();
        if (TRACKS.isEmpty()) { error = "Нет MP3/WAV-треков"; return; }
        play((trackIndex + 1 + TRACKS.size()) % TRACKS.size());
    }

    public static void previous() {
        scan();
        if (TRACKS.isEmpty()) { error = "Нет WAV-треков"; return; }
        play((trackIndex - 1 + TRACKS.size()) % TRACKS.size());
    }

    private static void play(int index) {
        closeClip();
        try {
            trackIndex = index;
            AudioInputStream source = AudioSystem.getAudioInputStream(TRACKS.get(trackIndex));
            AudioFormat input = source.getFormat();
            AudioFormat pcm = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    input.getSampleRate(),
                    16,
                    input.getChannels(),
                    input.getChannels() * 2,
                    input.getSampleRate(),
                    false
            );
            AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, source);
            clip = AudioSystem.getClip();
            clip.open(decoded);
            decoded.close();
            source.close();
            applyVolume();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP && clip != null && clip.isOpen()
                        && clip.getMicrosecondPosition() >= clip.getMicrosecondLength() - 10000) {
                    playing = false;
                }
            });
            clip.start();
            playing = true;
            error = "";
        } catch (Exception exception) {
            playing = false;
            error = "Ошибка аудио: " + exception.getClass().getSimpleName();
            closeClip();
        }
    }

    public static void pause() {
        if (clip != null && clip.isOpen()) clip.stop();
        playing = false;
    }

    public static void resume() {
        if (clip != null && clip.isOpen()) {
            if (clip.getMicrosecondPosition() >= clip.getMicrosecondLength()) clip.setMicrosecondPosition(0);
            clip.start();
            playing = true;
        } else playFirst();
    }

    public static void volumeUp() {
        volume = Math.min(1.0f, volume + 0.1f);
        applyVolume();
    }

    public static void volumeDown() {
        volume = Math.max(0.0f, volume - 0.1f);
        applyVolume();
    }

    private static void applyVolume() {
        if (clip != null && clip.isOpen() && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float min = control.getMinimum();
            float max = control.getMaximum();
            float gain = volume <= 0.001f ? min : (float)(20.0 * Math.log10(volume));
            control.setValue(Math.max(min, Math.min(max, gain)));
        }
    }

    private static void closeClip() {
        if (clip != null) {
            try { clip.stop(); clip.close(); } catch (Exception ignored) {}
            clip = null;
        }
    }

    public static String trackName() {
        return trackIndex >= 0 && trackIndex < TRACKS.size() ? TRACKS.get(trackIndex).getName() : "Трек не выбран";
    }
    public static String status() { return error.isEmpty() ? (playing ? "ИГРАЕТ" : "ПАУЗА") : error; }
    public static int trackCount() { return TRACKS.size(); }
    public static int volumePercent() { return Math.round(volume * 100); }
    public static double positionSeconds() {
        return clip != null && clip.isOpen() ? clip.getMicrosecondPosition() / 1_000_000.0 : 0.0;
    }
    public static double durationSeconds() {
        return clip != null && clip.isOpen() ? clip.getMicrosecondLength() / 1_000_000.0 : 0.0;
    }
    public static String karaokeLine() {
        return KaraokeLyrics.currentLine(positionSeconds());
    }
    public static String karaokeNextLine() {
        return KaraokeLyrics.nextLine(positionSeconds());
    }
    public static int progressPercent() {
        double duration = durationSeconds();
        return duration <= 0 ? 0 : (int)Math.min(100, positionSeconds() * 100.0 / duration);
    }
    public static String timeLabel() {
        long pos = (long)positionSeconds(), len = (long)durationSeconds();
        return String.format(java.util.Locale.ROOT, "%d:%02d / %d:%02d", pos / 60, pos % 60, len / 60, len % 60);
    }
}
