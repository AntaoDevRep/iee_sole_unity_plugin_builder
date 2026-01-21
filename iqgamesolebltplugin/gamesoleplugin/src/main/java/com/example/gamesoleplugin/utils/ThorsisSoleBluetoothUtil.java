package com.example.gamesoleplugin.utils;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.gamesoleplugin.models.GamingInsoleID;
import com.example.gamesoleplugin.models.InsoleData;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Set;

import de.thorsis.android.insole.gaminglibrary.SoleData;
import de.thorsis.android.insole.gaminglibrary.bluetooth.BluetoothConnection;
import de.thorsis.android.insole.gaminglibrary.bluetooth.BluetoothServer;

import static android.content.ContentValues.TAG;

public class ThorsisSoleBluetoothUtil {

    private Context context;
    private String unityGameObject;

    private BluetoothAdapter btAdapter = null;
    private BluetoothServer btServer  = null;
    private ArrayList<BluetoothDevice> bondedDevices;

    private String rightInsoleMac="";
    private String leftInsoleMac="";
    private static final int LEFT=1;
    private static final int RIGHT=2;

    private BluetoothConnection bluetoothConnection_1;
    private BluetoothConnection bluetoothConnection_2;
    private boolean isInsoleConnected =false;

    public ThorsisSoleBluetoothUtil(Context context, String unityGameObject) {
        this.context = context;
        this.unityGameObject = unityGameObject;

        bondedDevices = new ArrayList<>();
        if (btAdapter == null) {
            btAdapter = BluetoothAdapter.getDefaultAdapter();
        }
        bluetoothConnection_1 = null;
        bluetoothConnection_2 = null;
        isInsoleConnected = false;
    }

    public void setInsolesMacAddress(GamingInsoleID leftInsoleID, GamingInsoleID rightInsoleID){
        rightInsoleMac = rightInsoleID.getMac();
        leftInsoleMac = leftInsoleID.getMac();
    }

    /**
     * Enable the bluetooth
     * If the bluetooth is disabled, push a dialog to ask the user open the bluetooth
     * **/
    public void enable_bluetooth(){
        if (btAdapter == null) {
            btAdapter = BluetoothAdapter.getDefaultAdapter();
        }

        if (btAdapter != null){
            // find all the already paired devices
            Set<BluetoothDevice> devices = btAdapter.getBondedDevices();
            //paired devices...
            if (devices.size() > 0) {
                for (BluetoothDevice bluetoothDevice : devices) {
                    if(!bondedDevices.contains(bluetoothDevice)){
                        bondedDevices.add(bluetoothDevice);
                    }
                }
            }
        }

        if (!btAdapter.isEnabled()){
            btAdapter.enable();
            Log.i(TAG, "blu is re-enabled");
        }else{
            Log.i(TAG, "blu is enabled");
        }

    }


    public void startBluetoothServer(final BluetoothServer.BluetoothServerCallback bluetoothServerCallback){

        /**Init the thread to start the Bluetooth Server...**/
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BluetoothAdapter adapter=BluetoothAdapter.getDefaultAdapter();
                    btServer=new BluetoothServer(adapter, context, bluetoothServerCallback);
                    btServer.start();
                    Log.i(TAG, "try to start bluetooth server...");
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.i(TAG, "failed to start bluetooth server...");
                }
            }
        }).start();
    }

    public void closeBluetoothServer(){
        if(this.btServer!=null){
            this.btServer.close();
        }
    }

    /**
     * Connect to the bonded insoles and set the BluetoothConnectionCallback
     * **/
    public void startInsoleConnection(final BluetoothConnection.SoleDataCallback soleDataCallback){

        /**Check the Bluetooth again*/
        if (!btAdapter.isEnabled()){
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            context.startActivity(enableBtIntent);
        }else{
            Log.i(TAG, "blu is enabled");
        }

        /**When the BLU server started, try to connect to the insoles*/
        try {
            if (btAdapter != null){
                // find all the already paired devices
                Set<BluetoothDevice> devices = btAdapter.getBondedDevices();
                //paired devices...
                if (devices.size() > 0) {
                    for (BluetoothDevice bluetoothDevice : devices) {
                        if(!bondedDevices.contains(bluetoothDevice)){
                            bondedDevices.add(bluetoothDevice);
                        }
                    }
                }
            }

            if(bondedDevices.size()!=2){
                Log.e(TAG, "startInsoleConnection: wrong num of bonded devices is "+ bondedDevices.size());
            }else{

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            bluetoothConnection_1= new BluetoothConnection(bondedDevices.get(0),soleDataCallback);
                            bluetoothConnection_1.start();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            bluetoothConnection_2= new BluetoothConnection(bondedDevices.get(1),soleDataCallback);
                            bluetoothConnection_2.start();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();

                isInsoleConnected = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void closeInsoleConnection(){
        /**Check the Bluetooth again*/
        if (!btAdapter.isEnabled()){
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            context.startActivity(enableBtIntent);
        }else{
            Log.i(TAG, "blu is enabled");
        }

        /**When the BLU server started, try to connect to the insoles*/
        try {
            if(bondedDevices.size()!=2){
                Log.e(TAG, "startInsoleConnection: wrong num of bonded devices is "+ bondedDevices.size());
                //  console_text_view.setText("startInsoleConnection: wrong num of bonded devices is "+ bondedDevices.size());
            }else{
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if(bluetoothConnection_1!=null){
                                bluetoothConnection_1.close();
                            }else {
                                Log.e(TAG, "run: bluetoothConnection_1 is null");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if(bluetoothConnection_2!=null){
                                bluetoothConnection_2.close();
                            }else{
                                Log.e(TAG, "run: bluetoothConnection_2 is null");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();
            }

            isInsoleConnected = false;
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public InsoleData convertSoleDataToInsoleData(BluetoothDevice bluetoothDevice, SoleData soleData){
        InsoleData insoleData= new InsoleData();
        if(soleData!=null){
            /*** TODO Check how to recognize the right or left insole?**/
            if(bluetoothDevice.getAddress().equals(leftInsoleMac)){
                insoleData.setFoot_side(LEFT);
            }else if(bluetoothDevice.getAddress().equals(rightInsoleMac)){
                insoleData.setFoot_side(RIGHT);
            }

            insoleData.setName(bluetoothDevice.getName());
            insoleData.setMac(bluetoothDevice.getAddress());
            insoleData.setBattery(soleData.battery);
            insoleData.setPres_1(soleData.pressSensor1 );
            insoleData.setPres_2(soleData.pressSensor2 );
            insoleData.setPres_3(soleData.pressSensor3 );
            insoleData.setPres_4(soleData.pressSensor4 );
            insoleData.setPres_5(soleData.pressSensor5 );
            insoleData.setPres_6(soleData.pressSensor6 );
            insoleData.setPres_7(soleData.pressSensor7 );
            insoleData.setPres_8(soleData.pressSensor8 );
            insoleData.setPres_9(soleData.pressSensor9 );
            insoleData.setAcce_x(soleData.accelerationX);
            insoleData.setAcce_y(soleData.accelerationY);
            insoleData.setAcce_z(soleData.accelerationZ);
            insoleData.setTemp_1(soleData.tempSensor1);
            insoleData.setTemp_e(soleData.tempEnvironment);
            Calendar calendar=Calendar.getInstance();
            insoleData.setTimeSample(calendar.getTime());

            return insoleData;
        }else {
            return null;
        }
    }
}
