package com.example.gamesoleplugin.models;

import com.example.gamesoleplugin.enums.Side;

public class SoleConnection {
    private final static String TAG = SoleConnection.class.getSimpleName();

    private String MacAddress;
    private int status;
    private Side side;

    public String getMacAddress() {
        return MacAddress;
    }

    public void setMacAddress(String macAddress) {
        MacAddress = macAddress;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Side getSide() {
        return side;
    }

    public void setSide(Side side) {
        this.side = side;
    }
}
