package com.example.gamesoleplugin.callbacks;

import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;

import com.example.gamesoleplugin.models.SoleData;

public interface SoleBleServiceCallback {

    void onBluetoothGattConnected(BluetoothDevice device);
    void onBluetoothGattDisconnected(BluetoothDevice device);
    void onServicesDiscovered(String MacAddress);
    void onCharacteristicRead(String MacAddress);
    void onCharacteristicChanged(String MacAddress);
    void onCharacteristicWrite(String MacAddress);
    void onDescriptorWrite(String MacAddress);

    void onSoleDataReceived(SoleData soleData);
    void onSoleDataReceived(byte[] dataPackets, final String mac);

}
