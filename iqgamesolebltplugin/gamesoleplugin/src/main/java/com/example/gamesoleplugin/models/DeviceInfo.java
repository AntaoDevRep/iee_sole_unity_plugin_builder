package com.example.gamesoleplugin.models;

import android.bluetooth.BluetoothDevice;
import android.view.View;
import android.widget.Toast;

import com.example.gamesoleplugin.models.InsoleSide;

public class DeviceInfo {
    private String name;
    private String mac;
    private InsoleSide side;

    public DeviceInfo(String name, String mac) {
        this.name = name;
        this.mac = mac;
        this.side = InsoleSide.NULL;
    }

    public DeviceInfo(BluetoothDevice device) {
        this.name = device.getName();
        this.mac = device.getAddress();
        this.side = InsoleSide.NULL;
    }

    public DeviceInfo(BluetoothDevice device, int id) {
        this.name = device.getName()+ " "+ id;
        this.mac = device.getAddress();
        this.side = InsoleSide.NULL;
    }

    public View.OnClickListener onClickDeviceItem(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(v.getContext(),"clicked on "+ name, Toast.LENGTH_SHORT).show();
                side = InsoleSide.LEFT;
            }
        };
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public InsoleSide getSide() {
        return side;
    }

    public String getSideStr() {
        return side.getText();
    }

    public void setSide(InsoleSide side) {
        this.side = side;
    }

    public String getData(){
        return name + "\n" + mac;
    }
}
