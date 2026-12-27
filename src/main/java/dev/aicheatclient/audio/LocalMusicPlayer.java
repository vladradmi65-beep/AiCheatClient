package dev.aicheatclient.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Small local WAV player; audio stays on the user's machine. */
public final class LocalMusicPlayer {
    private static Clip clip;
    private static String track = "";
    private static long pausedFrame;
    private static boolean paused;
    private LocalMusicPlayer() { }

    public static Path musicDirectory() {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve("aicheatclient").resolve("music");
        try { Files.createDirectories(dir); } catch (IOException ignored) { }
        return dir;
    }

    public static synchronized String play(String fileName) {
        if (fileName == null || !fileName.toLowerCase(java.util.Locale.ROOT).endsWith(".wav")
                || !Path.of(fileName).getFileName().toString().equals(fileName)) {
            return "Use a WAV filename from config/aicheatclient/music.";
        }
        Path file = musicDirectory().resolve(fileName);
        if (!Files.isRegularFile(file)) return "File not found: " + fileName;
        stop();
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file.toFile())) {
            Clip next = AudioSystem.getClip();
            next.open(stream);
            clip = next;
            track = fileName;
            paused = false;
            pausedFrame = 0L;
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            return "Playing: " + track;
        } catch (Exception exception) {
            stop();
            return "Could not play this WAV file (unsupported audio format or device unavailable).";
        }
    }

    public static synchronized String pause() {
        if (clip == null || !clip.isRunning()) return "Music is not playing.";
        pausedFrame = clip.getLongFramePosition();
        clip.stop();
        paused = true;
        return "Paused: " + track;
    }

    public static synchronized String resume() {
        if (clip == null || !paused) return "No paused track.";
        clip.setFramePosition((int) Math.min(pausedFrame, Math.max(0L, clip.getFrameLength() - 1L)));
        clip.loop(Clip.LOOP_CONTINUOUSLY);
        paused = false;
        return "Resumed: " + track;
    }

    public static synchronized String stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
        paused = false;
        pausedFrame = 0L;
        String previous = track;
        track = "";
        return previous.isEmpty() ? "Music stopped." : "Stopped: " + previous;
    }

    public static synchronized String getDisplayStatus() {
        if (clip == null) return "Stopped";
        return (paused ? "Paused • " : "Playing • ") + track;
    }

    public static synchronized String listTracks() {
        try (var files = Files.list(musicDirectory())) {
            var names = files.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".wav"))
                    .sorted().toList();
            return names.isEmpty() ? "No WAV tracks. Add files to " + musicDirectory()
                    : "WAV tracks: " + String.join(", ", names);
        } catch (IOException exception) {
            return "Could not read music folder.";
        }
    }
}
