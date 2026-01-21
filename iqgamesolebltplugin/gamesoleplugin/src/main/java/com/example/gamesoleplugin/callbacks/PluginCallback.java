package com.example.gamesoleplugin.callbacks;

import com.example.gamesoleplugin.models.DeviceInfo;

public interface PluginCallback {
    public void onTest(String mes);

    public void onNoSoleFound();

    public void onOneSoleFound();

    public void onMoreSoleFound();

    public void onLeftSoleSelected(String name, String mac);

    public void onRightSoleSelected(String name, String mac);

    public void onInsoleDataReceived(int side, byte[] data);

}
