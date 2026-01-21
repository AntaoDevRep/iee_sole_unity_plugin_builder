package com.example.gamesoleplugin.utils;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;

import com.example.gamesoleplugin.callbacks.PluginCallback;
import com.example.gamesoleplugin.models.Constants;
import com.example.gamesoleplugin.models.DeviceInfo;
import com.unity3d.player.UnityPlayer;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class MyBluetoothUtil {
    private static final String TAG = " [SolePlugin] ";
    private static final UUID MY_UUID = UUID.fromString("76bfc8c3-00b2-414d-ac74-cb0def120b8a");
    private static final String SERVER_ONE = " SERVER_ONE ";
    private static final String SERVER_TWO = " SERVER_TWO ";
    private Context context;
    private String unityGameObject;
    private BluetoothAdapter bluetoothAdapter;
    private BasicBluetoothService mBluetoothService1 = null;
    private BasicBluetoothService mBluetoothService2 = null;
    private PluginCallback pluginCallback = null;


    public MyBluetoothUtil(Context context, String unityGameObject) {
        this.context = context;
        this.unityGameObject = unityGameObject;
    }

    private boolean getAdapter(){
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        return bluetoothAdapter != null;
    }

    private boolean isBtEnabled(){
        return bluetoothAdapter.isEnabled();
    }

    public boolean setupBluetooth(){
        try {
            if (! getAdapter()){
                Log.e(TAG, "setupBluetooth: device does not support Bluetooth" );
                return false;
            }
            if ( isBtEnabled() ){
                Log.d(TAG, "openBluetooth: Bluetooth is already enabled");
                return true;
            }
            bluetoothAdapter.enable();
            return true;
        } catch (Exception ex){
            Log.e(TAG, "enableBluetooth: " + ex);
            return false;
        }
    }

    public boolean connectToPairedDevices(ArrayList<DeviceInfo> devices, PluginCallback callback){
        try {
            this.pluginCallback = callback;
            if ( bluetoothAdapter == null ) {
                Log.e(TAG, "connectToPairedDevices:  Bluetooth Adapter is null");
                return false;
            }
            if ( mBluetoothService1 == null ){
                mBluetoothService1 = new BasicBluetoothService(context, mHandler);
            }

            if ( mBluetoothService2 == null ){
                mBluetoothService2 = new BasicBluetoothService(context, mHandler);
            }
            // find all the already paired devices
            if (devices.size() == 2) {
                mBluetoothService1.connect(bluetoothAdapter.getRemoteDevice(devices.get(0).getMac()), true);
                Log.i(TAG, "connectToPairedDevices: " + devices.get(0).getData());
                mBluetoothService2.connect(bluetoothAdapter.getRemoteDevice(devices.get(1).getMac()), true);
                Log.i(TAG, "connectToPairedDevices: "+ devices.get(1).getData());
                UnityPlayer.UnitySendMessage(unityGameObject,"PluginCallBack","connecting...");
            }
            return true;
        } catch (Exception ex){
            Log.e(TAG, "connectToPairedDevices: " + ex);
            return false;
        }
    }

    public boolean selectDevice(){
        setupBluetooth();
        try {
            if ( bluetoothAdapter == null ) {
                Log.e(TAG, "connectToPairedDevices:  Bluetooth Adapter is null");
                return false;
            }
            if ( mBluetoothService1 == null ){
                mBluetoothService1 = new BasicBluetoothService(context, mHandler);
            }
            // find all the already paired devices
            Set<BluetoothDevice> devices = bluetoothAdapter.getBondedDevices();
            //paired devices...
            if (devices.size() > 0) {


                for (BluetoothDevice bluetoothDevice : devices) {
                    mBluetoothService1.connect(bluetoothDevice, true);
                    Log.i(TAG, "connectToPairedDevices: ");
                    UnityPlayer.UnitySendMessage(unityGameObject,"PluginCallBack","connecting...");
                }
            }




            return true;
        } catch (Exception ex){
            Log.e(TAG, "connectToPairedDevices: " + ex);
            return false;
        }
    }


    /**
     * The Handler that gets information back from the BasicBluetoothService
     */
    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            UnityPlayer.UnitySendMessage(unityGameObject,"PluginCallBack",msg.what + " : " + msg.arg1);

            switch (msg.what) {
                case Constants.MESSAGE_STATE_CHANGE:
                    switch (msg.arg1) {
                        case BasicBluetoothService.STATE_CONNECTED:
                            //setStatus(getString(R.string.title_connected_to, mConnectedDeviceName));
                            //mConversationArrayAdapter.clear();
                            break;
                        case BasicBluetoothService.STATE_CONNECTING:
                            //setStatus(R.string.title_connecting);
                            break;
                        case BasicBluetoothService.STATE_LISTEN:
                        case BasicBluetoothService.STATE_NONE:
                            //setStatus(R.string.title_not_connected);
                            break;
                    }
                    break;
                case Constants.MESSAGE_WRITE:
                    byte[] writeBuf = (byte[]) msg.obj;
                    // construct a string from the buffer
                    String writeMessage = new String(writeBuf);
                    UnityPlayer.UnitySendMessage(unityGameObject,"onWriteMessage",writeMessage);
                    //mConversationArrayAdapter.add("Me:  " + writeMessage);
                    break;
                case Constants.MESSAGE_READ:
                    byte[] readBuf = (byte[]) msg.obj;
                    // construct a string from the valid bytes in the buffer
                    String readMessage = new String(readBuf, 0, msg.arg1);
                    Log.d(TAG, " MESSAGE_READ  : "+readMessage);
                    UnityPlayer.UnitySendMessage(unityGameObject,"onReadMessage",readMessage);
                    if ( pluginCallback != null ){
                        pluginCallback.onInsoleDataReceived(1, readBuf);
                    }
                    //mConversationArrayAdapter.add(mConnectedDeviceName + ":  " + readMessage);
                    break;
                case Constants.MESSAGE_DEVICE_NAME:
                    // save the connected device's name
                    //mConnectedDeviceName = msg.getData().getString(Constants.DEVICE_NAME);
                    if (null != context) {
                        Toast.makeText(context, "Connected to "
                                /*+ mConnectedDeviceName*/, Toast.LENGTH_SHORT).show();
                    }
                    break;
                case Constants.MESSAGE_TOAST:
                    if (null != context) {
                        Toast.makeText(context, msg.getData().getString(Constants.TOAST),
                                Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        }
    };


}
