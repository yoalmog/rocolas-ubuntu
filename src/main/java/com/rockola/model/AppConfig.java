package com.rockola.model;

/**
 * Runtime configuration loaded from the SQLite {@code config} and {@code teclado} tables.
 */
public class AppConfig {
    private String mediaPath = "/media/VIDEOS/VIDEOX";
    private int creditPerCoin = 1;
    private boolean freePlay = false;
    private boolean demoEnabled = false;
    private int demoIntervalSec = 180;
    private int volume = 85;
    private boolean fullscreen = true;
    private String pwdConfig = "1234";
    private String pwdReport = "1234";

    private String keyLeft = "LEFT";
    private String keyRight = "RIGHT";
    private String keyUp = "UP";
    private String keyDown = "DOWN";
    private String keyPlay = "ENTER";
    private String keyCoin = "C";
    private String keyDelete = "DELETE";
    private String keyReport = "F2";
    private String keyConfig = "F1";
    private String keyFreeCredit = "F4";

    public String getMediaPath() { return mediaPath; }
    public void setMediaPath(String mediaPath) { this.mediaPath = mediaPath; }

    public int getCreditPerCoin() { return creditPerCoin; }
    public void setCreditPerCoin(int creditPerCoin) { this.creditPerCoin = creditPerCoin; }

    public boolean isFreePlay() { return freePlay; }
    public void setFreePlay(boolean freePlay) { this.freePlay = freePlay; }

    public boolean isDemoEnabled() { return demoEnabled; }
    public void setDemoEnabled(boolean demoEnabled) { this.demoEnabled = demoEnabled; }

    public int getDemoIntervalSec() { return demoIntervalSec; }
    public void setDemoIntervalSec(int demoIntervalSec) { this.demoIntervalSec = demoIntervalSec; }

    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }

    public boolean isFullscreen() { return fullscreen; }
    public void setFullscreen(boolean fullscreen) { this.fullscreen = fullscreen; }

    public String getPwdConfig() { return pwdConfig; }
    public void setPwdConfig(String pwdConfig) { this.pwdConfig = pwdConfig; }

    public String getPwdReport() { return pwdReport; }
    public void setPwdReport(String pwdReport) { this.pwdReport = pwdReport; }

    public String getKeyLeft() { return keyLeft; }
    public void setKeyLeft(String keyLeft) { this.keyLeft = keyLeft; }

    public String getKeyRight() { return keyRight; }
    public void setKeyRight(String keyRight) { this.keyRight = keyRight; }

    public String getKeyUp() { return keyUp; }
    public void setKeyUp(String keyUp) { this.keyUp = keyUp; }

    public String getKeyDown() { return keyDown; }
    public void setKeyDown(String keyDown) { this.keyDown = keyDown; }

    public String getKeyPlay() { return keyPlay; }
    public void setKeyPlay(String keyPlay) { this.keyPlay = keyPlay; }

    public String getKeyCoin() { return keyCoin; }
    public void setKeyCoin(String keyCoin) { this.keyCoin = keyCoin; }

    public String getKeyDelete() { return keyDelete; }
    public void setKeyDelete(String keyDelete) { this.keyDelete = keyDelete; }

    public String getKeyReport() { return keyReport; }
    public void setKeyReport(String keyReport) { this.keyReport = keyReport; }

    public String getKeyConfig() { return keyConfig; }
    public void setKeyConfig(String keyConfig) { this.keyConfig = keyConfig; }

    public String getKeyFreeCredit() { return keyFreeCredit; }
    public void setKeyFreeCredit(String keyFreeCredit) { this.keyFreeCredit = keyFreeCredit; }
}
