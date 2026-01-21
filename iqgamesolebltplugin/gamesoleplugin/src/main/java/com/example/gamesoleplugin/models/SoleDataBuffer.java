package com.example.gamesoleplugin.models;

import android.util.Log;

import com.example.gamesoleplugin.MyPluginClass;

import java.util.ArrayList;
import java.util.List;

public class SoleDataBuffer {
    private static final String TAG = SoleDataBuffer.class.getSimpleName();
    private String mac;
    private List<byte[]> packets;
    private boolean dataAvailable;

    public SoleDataBuffer(String mac) {
        this.mac = mac;
        this.packets = new ArrayList<>();
        this.dataAvailable = false;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public List<byte[]> getPackets() {
        return packets;
    }

    public void setPackets(List<byte[]> packets) {
        this.packets = packets;
    }

    public void addPackets(byte[] data) {
        this.packets.add(data);
    }

    public int getPacketsLength() {
        return this.packets.size();
    }

    public byte[] getLastPackets() {
        byte[] last = this.packets.get(this.packets.size()-1);
        this.packets.remove(this.packets.size()-1);
        if ( this.packets.size() > 1 ){
            Log.w(TAG, mac+ " getLastPackets: " +  this.packets.size() );
        }
        if ( this.packets.size() > 10 ){
            Log.w(TAG, mac+ " clear the data packets list " );
            this.packets.clear();
        }
        return last;
    }

    public byte[] getAllPackets(){
        return null;
    }

    public boolean isDataAvailable() {
        return dataAvailable;
    }

    public void setDataAvailable(boolean dataAvailable) {
        this.dataAvailable = dataAvailable;
    }
}
