package com.example.gamesoleplugin.services;

import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;
import com.example.gamesoleplugin.attributes.SampleGattAttributes;
import com.example.gamesoleplugin.callbacks.SoleBleServiceCallback;
import com.example.gamesoleplugin.enums.SoleCommand;
import com.example.gamesoleplugin.models.SoleDataBuffer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;


public class SoleBleService extends Service {
    private final static String TAG = SoleBleService.class.getSimpleName();

    private BluetoothManager mBluetoothManager;
    private BluetoothAdapter mBluetoothAdapter;

    private List<BluetoothGatt> activeGatts;
    private SoleBleServiceCallback callback;

    private static final int STATE_DISCONNECTED = 0;
    private static final int STATE_CONNECTING = 1;
    private static final int STATE_CONNECTED = 2;
    private static final int SERVICES_DISCOVERED = 3;

    private Date lastPacketReceivedAt;

    public void setCallback(SoleBleServiceCallback callback) {
        this.callback = callback;
    }

    // Implements callback methods for GATT events that the app cares about.  For example,
    // connection change and services discovered.
    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            if ( newState == BluetoothProfile.STATE_CONNECTED ){
                //TODO inform the activity that device is connected
                if ( callback != null ){
                    callback.onBluetoothGattConnected(gatt.getDevice());
                }
                Log.d(TAG, "onConnectionStateChange: connected to Gatt server " + gatt.getDevice().getAddress());
                gatt.discoverServices();
                Log.d(TAG, "onConnectionStateChange: Attempting to start service discovery:");
            } else if ( newState == BluetoothProfile.STATE_DISCONNECTED ){
                //TODO inform the activity that device is disconnected
                if ( callback != null ){
                    callback.onBluetoothGattDisconnected(gatt.getDevice());
                }
                Log.d(TAG, "onConnectionStateChange: disconnected to Gatt server " + gatt.getDevice().getAddress());
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {

            if (status == BluetoothGatt.GATT_SUCCESS) {
                //TODO inform activity that services are available
                // broadcastUpdate(ACTION_GATT_SERVICES_DISCOVERED);

                BluetoothGattService service = gatt.getService(UUID.fromString(SampleGattAttributes.PRESSURE_MEASUREMENT_SERVICE));
                BluetoothGattCharacteristic notifyChara = service.getCharacteristic(UUID.fromString(SampleGattAttributes.TX_CHARACTERISTIC));
                setCharacteristicNotification(gatt, notifyChara, true);
            } else {
                Log.w(TAG, "onServicesDiscovered received: " + status);
            }
        }

        @Override
        public void onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            Log.d(TAG, "onDescriptorWrite: "+ gatt.getDevice().getAddress() + "status: " + status);
            if ( callback != null ){
                callback.onDescriptorWrite(gatt.getDevice().getAddress());
            }
            // BluetoothGattService service = gatt.getService(UUID.fromString(SampleGattAttributes.PRESSURE_MEASUREMENT_SERVICE));
            // BluetoothGattCharacteristic writeChara = service.getCharacteristic(UUID.fromString(SampleGattAttributes.RX_CHARACTERISTIC));
            // writeBluetoothData("0", writeChara, gatt);
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            Log.d(TAG, "onCharacteristicWrite: command was successfully sent to device " + gatt.getDevice().getAddress() + "status: " + status);
            if ( callback != null ){
                callback.onCharacteristicWrite(gatt.getDevice().getAddress());
            }
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt,
                                         BluetoothGattCharacteristic characteristic,
                                         int status) {
            Log.d(TAG, "onCharacteristicRead: " + characteristic.getUuid());
            if (status == BluetoothGatt.GATT_SUCCESS) {
                saveSoleData(gatt, characteristic );

                //TODO inform activity that data is available
                //broadcastUpdate(ACTION_DATA_AVAILABLE, characteristic);
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt gatt,
                                            BluetoothGattCharacteristic characteristic) {
            //Log.d(TAG, "onCharacteristicChanged: " + gatt.getDevice().getAddress() );

            saveSoleData(gatt, characteristic );

            //TODO inform activity that data is available
            //broadcastUpdate(ACTION_DATA_AVAILABLE, characteristic);
        }
    };

    /**
     * save the data packet from the characteristic to a BleConnectionContainer
     * @param bleConnectionContainer the container of a sole connection
     * @param characteristic the characteristic that sends data
     */
    private final static int INSOLE_PACKET_LENGTH = 44;
    private final static int SAMPLE_NO_INDEX = 2;
    private void saveSoleData(final BluetoothGatt gatt, final BluetoothGattCharacteristic characteristic){
        new Thread(new Runnable() {
            @Override
            public void run() {
                if (SampleGattAttributes.TX_CHARACTERISTIC.equals(characteristic.getUuid().toString())) {
                    byte[] dataPackets = characteristic.getValue();
                    String mac = gatt.getDevice().getAddress();
                    if ( callback != null ){
                        callback.onSoleDataReceived(dataPackets, mac);
                    }
                } else {
                    Log.e(TAG, "saveSoleData: received data from other profiles!!!!");
                }
            }
        }).start();


    }

    public class LocalBinder extends Binder {
        public SoleBleService getService() {
            return SoleBleService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        // TODO After using a given device, you should make sure that BluetoothGatt.close() is called
        // such that resources are cleaned up properly.  In this particular example, close() is
        // invoked when the UI is disconnected from the Service.
        close();
        return super.onUnbind(intent);
    }

    private final IBinder mBinder = new SoleBleService.LocalBinder();

    /**
     * Initializes a reference to the local Bluetooth adapter.
     *
     * @return Return true if the initialization is successful.
     */
    public boolean initialize() {
        // For API level 18 and above, get a reference to BluetoothAdapter through
        // BluetoothManager.
        if (mBluetoothManager == null) {
            mBluetoothManager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
            if (mBluetoothManager == null) {
                Log.e(TAG, "Unable to initialize BluetoothManager.");
                return false;
            }
        }
        // get the Bluetooth Adapter
        mBluetoothAdapter = mBluetoothManager.getAdapter();
        if (mBluetoothAdapter == null) {
            Log.e(TAG, "Unable to obtain a BluetoothAdapter.");
            return false;
        }
        // initialize the variables
        activeGatts = new ArrayList<>();
        lastPacketReceivedAt = new Date();
        return true;
    }

    /**
     *  connect to devices with the provided MAC addresses
     * @param deviceList A list of the destination devices.
     * @return if success, return True; otherwise, false
     */
    public boolean connectDevices(final List<BluetoothDevice> deviceList){
        if (mBluetoothAdapter == null) {
            Log.w(TAG, "BluetoothAdapter not initialized.");
            return false;
        }

        for (final BluetoothDevice device: deviceList) {
            connectOneDevice(device.getAddress());
        }
        return true;
    }

    /**
     * Connect to a device with the provided MAC address
     * @param mac The device address of the destination device.
     * @return if success, return True; otherwise, false
     */
    private void connectOneDevice(final String mac){
        new Thread(new Runnable() {
            @Override
            public void run() {
                if (mac == null || mac.equals("")) {
                    Log.w(TAG, "unspecified address.");
                }

                BluetoothGatt activeGatt = getGattFromMac(mac);
                // Previously connected device.  Try to reconnect.
                if ( activeGatt != null ){
                    if ( activeGatt.connect()){
                        //bleConnectionContainer1.setStatus(STATE_CONNECTING);
                        //bleConnectionContainer1.setMacAddress(mac);
                        Log.d(TAG, "Trying to reconnect to the device." + mac);
                    } else {
                        Log.e(TAG, "run: unable to connect the Gatt " + mac);
                    }
                } else {
                    // no previous connection
                    final BluetoothDevice device = mBluetoothAdapter.getRemoteDevice(mac);
                    if ( device == null) {
                        Log.w(TAG, "Device not found.  Unable to connect." + mac);
                    }
                    // We want to directly connect to the device, so we are setting the autoConnect
                    // parameter to false.
                    activeGatt = device.connectGatt(getBaseContext(), false, mGattCallback);
                    activeGatts.add(activeGatt);
                    Log.d(TAG, "Trying to create a new connection." + mac);
                }
            }
        }).start();

    }


    private BluetoothGatt getGattFromMac(String mac){
        if ( activeGatts == null || activeGatts.size() == 0 ){
            return null;
        }
        for (BluetoothGatt gatt: activeGatts ) {
            if (gatt.getDevice().getAddress().equals(mac)){
                return gatt;
            }
        }
        return null;
    }

    //TODO
    private boolean disconnectAll(){
        if (activeGatts == null || activeGatts.size() == 0) {
            Log.e(TAG, "invalid bleConnectionContainerList");
            return false;
        }

        for (BluetoothGatt activeGatt : activeGatts) {
            activeGatt.disconnect();
        }
        return true;
    }

    //TODO
    private boolean disconnect(String mac){
        if (activeGatts == null || activeGatts.size() == 0) {
            Log.e(TAG, "invalid bleConnectionContainerList");
            return false;
        }

        for (BluetoothGatt gatt: activeGatts ) {
            if (gatt.getDevice().getAddress().equals(mac)){
                gatt.disconnect();
            }
        }
        return true;
    }


    /**
     * After using a given BLE device, the app must call this method to ensure resources are
     * released properly.
     */
    public boolean close() {
        if (activeGatts == null || activeGatts.size() == 0) {
            Log.e(TAG, "invalid activeGatts");
            return false;
        }
        for (BluetoothGatt activeGatt : activeGatts) {
            activeGatt.disconnect();
            activeGatt.close();
        }
        activeGatts = new ArrayList<>();
        return true;
    }


    public boolean sendCommandToSole(String mac, SoleCommand command){
        if (activeGatts == null || activeGatts.size() == 0) {
            Log.e(TAG, "invalid bleConnectionContainerList");
            return false;
        }

        for (BluetoothGatt gatt: activeGatts ) {
            if (gatt.getDevice().getAddress().equals(mac)){
                BluetoothGattService service = gatt.getService(UUID.fromString(SampleGattAttributes.PRESSURE_MEASUREMENT_SERVICE));
                BluetoothGattCharacteristic writeChara = service.getCharacteristic(UUID.fromString(SampleGattAttributes.RX_CHARACTERISTIC));
                return writeBluetoothData(command.getText(), writeChara, gatt);
            }
        }
        return false;
    }

    public boolean writeBluetoothData(String data, BluetoothGattCharacteristic characteristic, BluetoothGatt mBluetoothGatt) {
        if (mBluetoothAdapter == null || mBluetoothGatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return false;
        }
        //mBluetoothGatt.setCharacteristicNotification(characteristic, true); // set to notify
        // when the data is received by the Bluetooth, the BluetoothGattCallback:write() will be called
        characteristic.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
        byte[] value = new byte[20];
        value[0] = (byte) 0x00;
        value[1] = (byte) 0x00;
        switch (data){
            case "0": //Start BLE Stream
                value[2] = (byte) 0x00;
                break;
            case "1": //Stop BLE Stream
                value[2] = (byte) 0x01;
                break;
            case "2": //Shutdown
                value[2] = (byte) 0x02;
                break;
            case "3": //Start record trial
                value[2] = (byte) 0x03;
                break;
            case "4": //Stop record trial
                value[2] = (byte) 0x04;
                break;
            case "5": //Disconnect
                value[2] = (byte) 0x05;
                break;
            case "6": //Swap foot side
                value[2] = (byte) 0x06;
                break;
        }
        characteristic.setValue(value);
        boolean result =  mBluetoothGatt.writeCharacteristic(characteristic);
        Log.d(TAG, "writeBluetoothData: " + value + "    result " + result);
        return result;
    }


    /**
     * Enables or disables notification on a give characteristic.
     *
     * @param characteristic Characteristic to act on.
     * @param enabled If true, enable notification.  False otherwise.
     */
    public void setCharacteristicNotification(BluetoothGatt mBluetoothGatt, BluetoothGattCharacteristic characteristic,
                                              boolean enabled) {
        if (mBluetoothAdapter == null || mBluetoothGatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }

        // If there is an active notification on a characteristic, clear
        // it first so it doesn't update the data field on the user interface.
        //mBluetoothGatt.setCharacteristicNotification(characteristic, false);

        mBluetoothGatt.setCharacteristicNotification(characteristic, enabled);

        // This is specific to Heart Rate Measurement.
        if (SampleGattAttributes.TX_CHARACTERISTIC.equals(characteristic.getUuid().toString())) {
            BluetoothGattDescriptor descriptor = characteristic.getDescriptor(
                    UUID.fromString(SampleGattAttributes.CLIENT_CHARACTERISTIC_CONFIG));
            descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
            mBluetoothGatt.writeDescriptor(descriptor);
        }
    }

}
