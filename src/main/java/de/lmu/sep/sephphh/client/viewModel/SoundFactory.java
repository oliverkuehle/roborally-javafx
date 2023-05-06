package de.lmu.sep.sephphh.client.viewModel;

import de.lmu.sep.sephphh.client.Main;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Creates and plays MediaPlayer for all sound effects and the background music
 *
 * @author Luise Donat, Tatev Gevorgyan, Oliver Kühle
 */
public class SoundFactory {
    private static volatile MediaPlayer backgroundMusicPlayer;
    private static final GlobalOptions globalOptions = GlobalOptions.getInstance();
    public static final ArrayList<String> backgroundMusicTracks = new ArrayList<>(List.of("8 Bit Adventure", "8 Bit Retro Funk", "8 Bit Party", "Arcade Kid", "Love Letter"));


    /**
     * Stops the currently playing music, creates a new MediaPlayer and starts playing it.
     * Also binds the volume and mute properties.
     *
     * @param trackName selected music track's name
     */
    public static void setBackgroundMusic(String trackName) {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.stop();
        }

        backgroundMusicPlayer = createMediaPlayer(trackName.replace(' ', '_'));
        backgroundMusicPlayer.setCycleCount(Integer.MAX_VALUE);
        backgroundMusicPlayer.muteProperty().bind(globalOptions.isMusicMuteProperty());
        backgroundMusicPlayer.volumeProperty().bind(globalOptions.musicVolumeProperty());

        backgroundMusicPlayer.play();
    }

    /**
     * If the sounds are not muted, it creates a new MediaPlayer for this sound file and plays it.
     * Binds the volume to the set volume.
     *
     * @param uri the audio file name
     */
    public static void playAudio(String uri) {
        if (!globalOptions.isIsSoundsMute()) {
            MediaPlayer soundEffect = createMediaPlayer(uri);
            soundEffect.volumeProperty().bind(globalOptions.soundVolumeProperty());
            soundEffect.play();
        }
    }

    private static MediaPlayer createMediaPlayer(String uri) {
        try {
            return new MediaPlayer(new Media(Objects.requireNonNull(Main.class.getResource("/de/lmu/sep/sephphh/client/audio/" + uri + ".mp3")).toURI().toString()));
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public static void addListener() {
        GlobalOptions.getInstance().selectedBackgroundTrackProperty().addListener((observable, oldValue, selectedTrackIndex) -> {
            if ((Integer) selectedTrackIndex != 100) {
                setBackgroundMusic(backgroundMusicTracks.get(selectedTrackIndex.intValue()));
            }
        });
    }
}
