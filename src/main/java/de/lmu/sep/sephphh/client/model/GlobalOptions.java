package de.lmu.sep.sephphh.client.model;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import javafx.beans.property.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.util.Scanner;

/**
 * Data model containing all programm setting and options (volume, server-ip/port, music, zoom, ...)
 *
 * @author Mario Sögtrop, Oliver Kühle
 */
public class GlobalOptions {

    private static GlobalOptions singleton = null;
    public static final String PROTOCOL_VERSION = "Version 2.0";
    private boolean isAi = false;
    private final StringProperty serverIp;
    private final StringProperty serverPort;
    private final DoubleProperty deskZoomScale;
    private final DoubleProperty checkpointOpacityScale;
    private final BooleanProperty isScrollBarVisible;
    private final BooleanProperty isMusicMute;
    private final BooleanProperty isSoundsMute;
    private final DoubleProperty musicVolume;
    private final DoubleProperty soundVolume;
    private final BooleanProperty isUsbHubPinned;
    private final IntegerProperty selectedBackgroundTrack;
    private final BooleanProperty serverOptionsReadOnly;
    private static final Logger LOGGER = LogManager.getLogger(GlobalOptions.class);


    private GlobalOptions(String serverIp, String serverPort, Double deskZoomScale, Double checkpointOpacityScale, Boolean isScrollBarVisible, Boolean isMusicMute, Boolean isSoundsMute, Double musicVolume, Double soundVolume, Boolean isUsbHubPinned, Integer selectedBackgroundTrack) {
        this.serverIp = new SimpleStringProperty(serverIp);
        this.serverPort = new SimpleStringProperty(serverPort);
        this.deskZoomScale = new SimpleDoubleProperty(deskZoomScale);
        this.checkpointOpacityScale = new SimpleDoubleProperty(checkpointOpacityScale);
        this.isScrollBarVisible = new SimpleBooleanProperty(isScrollBarVisible);
        this.isMusicMute = new SimpleBooleanProperty(isMusicMute);
        this.isSoundsMute = new SimpleBooleanProperty(isSoundsMute);
        this.musicVolume = new SimpleDoubleProperty(musicVolume);
        this.soundVolume = new SimpleDoubleProperty(soundVolume);
        this.isUsbHubPinned = new SimpleBooleanProperty(isUsbHubPinned);
        this.selectedBackgroundTrack = new SimpleIntegerProperty(selectedBackgroundTrack);
        this.serverOptionsReadOnly = new SimpleBooleanProperty(false);
    }

    /**
     * Gets or generates a new singleton instance of GlobalOptions
     *
     * @return Instance of GlobalOptions
     */
    public static GlobalOptions getInstance() {
        if (singleton == null) {
            File f = new File("options.json");
            if (f.isFile()) {
                try {
                    GlobalOptionsWrapper wrapper = GlobalOptionsWrapper.unwrapFromJson(readFileAsString(new FileInputStream(f)));
                    LOGGER.info("options.json found! Loading following values:\n" + wrapper.wrapInJson());
                    singleton = new GlobalOptions(wrapper.serverIp, wrapper.serverPort, wrapper.deskZoomScale, wrapper.checkPointOpacityScale, wrapper.isScrollBarVisible, wrapper.isMusicMute, wrapper.isSoundsMute,
                            wrapper.musicVolume, wrapper.soundVolume, wrapper.isUsbHubPinned, wrapper.selectedBackgroundTrack);
                } catch (IOException | AssertionError e) {
                    LOGGER.info("No options.json found. Creating GlobalOptions with default values...");
                    singleton = new GlobalOptions("127.0.0.1", "6666", 1.0, 0.7, false, false, false, 0.08, 0.5, false, 0);
                }
            } else {
                LOGGER.info("No options.json found. Creating GlobalOptions with default values...");
                singleton = new GlobalOptions("127.0.0.1", "6666", 1.0, 0.7, false, false, false, 0.08, 0.5, false, 0);
            }
        }
        return singleton;
    }

    public void resetInstance() {
        singleton = null;
    }

    public void saveOptions() throws IOException {
        GlobalOptionsWrapper wrapper = new GlobalOptionsWrapper(serverIp.getValue(), serverPort.getValue(), deskZoomScale.getValue(), checkpointOpacityScale.getValue(), isScrollBarVisible.getValue(), isMusicMute.getValue(),
                isSoundsMute.getValue(), musicVolume.getValue(), soundVolume.getValue(), isUsbHubPinned.getValue(), selectedBackgroundTrack.getValue());
        LOGGER.info("Saving following options: \n" + wrapper.wrapInJson());
        FileWriter file = new FileWriter("options.json");
        file.write(wrapper.wrapInJson());
        file.close();
    }

    /**
     * Resets all options to the default values
     *
     * @author Mario Sögtrop
     */
    public void resetOptions() {
        serverIp.set("127.0.0.1");
        serverPort.set("6666");
        deskZoomScale.set(1.0);
        checkpointOpacityScale.set(0.7);
        isScrollBarVisible.set(false);
        musicVolume.set(0.08);
        soundVolume.set(0.5);
        isUsbHubPinned.set(false);
        selectedBackgroundTrack.set(0);
    }

    private static String readFileAsString(InputStream inputStream) {
        Scanner s = new Scanner(inputStream).useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }



    // GETTER & SETTER
    public boolean isAi() {
        return isAi;
    }

    public void setAi(boolean ai) {
        isAi = ai;
    }

    public BooleanProperty serverOptionsReadOnlyProperty() {
        return serverOptionsReadOnly;
    }

    public BooleanProperty isMusicMuteProperty() {
        return isMusicMute;
    }

    public boolean isIsMusicMute() {
        return isMusicMute.get();
    }

    public BooleanProperty isSoundsMuteProperty() {
        return isSoundsMute;
    }

    public boolean isIsSoundsMute() {
        return isSoundsMute.get();
    }

    public DoubleProperty musicVolumeProperty() {
        return musicVolume;
    }

    public DoubleProperty soundVolumeProperty() {
        return soundVolume;
    }

    public DoubleProperty deskZoomScaleProperty() {
        return deskZoomScale;
    }

    public void setDeskZoomScale(double deskZoomScale) {
        this.deskZoomScale.set(deskZoomScale);
    }

    public DoubleProperty checkpointOpacityScaleProperty() {
        return checkpointOpacityScale;
    }

    public BooleanProperty isScrollBarVisibleProperty() {
        return isScrollBarVisible;
    }

    public StringProperty serverIpProperty() {
        return serverIp;
    }

    public String getServerIp() {
        return serverIp.get();
    }

    public StringProperty serverPortProperty() {
        return serverPort;
    }

    public String getServerPort() {
        return serverPort.get();
    }

    public BooleanProperty isUsbHubPinnedProperty() {
        return isUsbHubPinned;
    }

    public IntegerProperty selectedBackgroundTrackProperty() {
        return selectedBackgroundTrack;
    }

    public int getSelectedBackgroundTrack() {
        return selectedBackgroundTrack.get();
    }

    public void setSelectedBackgroundTrack(int selectedBackgroundTrack) {
        this.selectedBackgroundTrack.set(selectedBackgroundTrack);
    }


    public record GlobalOptionsWrapper(String serverIp, String serverPort, Double deskZoomScale,
                                       Double checkPointOpacityScale, Boolean isScrollBarVisible, Boolean isMusicMute,
                                       Boolean isSoundsMute, Double musicVolume, Double soundVolume,
                                       Boolean isUsbHubPinned, Integer selectedBackgroundTrack) {

        public static JsonAdapter<GlobalOptionsWrapper> createJsonAdapterInstance() {
            Moshi moshi = new Moshi.Builder().build();
            return moshi.adapter(GlobalOptionsWrapper.class);
        }

        public static GlobalOptionsWrapper unwrapFromJson(String jsonString) throws IOException {
            JsonAdapter<GlobalOptionsWrapper> jsonAdapter = createJsonAdapterInstance();
            return jsonAdapter.fromJson(jsonString);
        }

        public String wrapInJson() {
            JsonAdapter<GlobalOptionsWrapper> jsonAdapter = createJsonAdapterInstance();
            return jsonAdapter.indent("  ").toJson(this);
        }
    }
}
