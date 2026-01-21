package com.example.gamesoleplugin;

import android.app.AlertDialog;
import android.app.Fragment;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.support.annotation.NonNull;
import android.util.Log;
import android.widget.Button;
import android.widget.ListView;

import com.example.gamesoleplugin.adapters.DevicesAdapter;
import com.example.gamesoleplugin.attributes.SolePluginMessageConst;
import com.example.gamesoleplugin.business.PermissionManager;
import com.example.gamesoleplugin.callbacks.SoleBleServiceCallback;
import com.example.gamesoleplugin.enums.LogType;
import com.example.gamesoleplugin.enums.SoleCommand;
import com.example.gamesoleplugin.models.SoleDataBuffer;
import com.example.gamesoleplugin.services.SoleBleService;
import com.example.gamesoleplugin.utils.ToastUtil;
import com.unity3d.player.UnityPlayer;

import java.util.ArrayList;
import java.util.List;
import static android.content.Context.BIND_AUTO_CREATE;

public class MyPluginClass extends Fragment {
    private static final String TAG = MyPluginClass.class.getSimpleName();
    private static MyPluginClass Instance = null;

    private String gameObjectName;

    private BluetoothAdapter bluetoothAdapter = null;
    private final int REQUEST_ENABLE_BT = 101;
    private Handler bleScanHandler;

    private List<BluetoothDevice> bleDevices;
    private List<BluetoothDevice> selectedBleDevices;

    private SoleDataBuffer soleDataBuffer1;
    private SoleDataBuffer soleDataBuffer2;

    public static MyPluginClass GetInstance(String gameObject)
    {
        if(Instance == null)
        {
            Instance = new MyPluginClass();
            Instance.gameObjectName = gameObject;
            UnityPlayer.currentActivity.getFragmentManager().beginTransaction().add(Instance, TAG).commit();
        }
        Log.d(TAG, "GetInstance: return unity plugin");
        return Instance;
    }

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setRetainInstance(true);  // 这一句很重要，保存对该Fragment的引用，防止在旋转屏幕等操作时时丢失引用（Fragment隶属于Activity）
        bindService();
        initPlugin();
        setUpBluetooth();
    }

    @Override
    public void onDestroy() {
        unbindService();
        super.onDestroy();
    }


    private void initPlugin(){
        // ask for permissions if necessary
        //PermissionManager.getInstance().checkPermissions(getActivity(), permissionsResultCallback);
        // init variables
        initVariables();

    }


    /**
     * initialize the variables
     */
    private void initVariables(){
        if ( bleScanHandler == null ){
            bleScanHandler = new Handler();
        }
        bleDevices = new ArrayList<>();
        selectedBleDevices = new ArrayList<>();
        soleDataBuffer1 = null;
        soleDataBuffer2 = null;
    }

    /**
     * Method to initialize the Bluetooth components
     * It is better to call this method after granting all related permissions
     */
    private void setUpBluetooth(){
        BluetoothManager bluetoothManager =
                (BluetoothManager) getActivity().getSystemService(Context.BLUETOOTH_SERVICE);
        if ( bluetoothManager == null ){
            ToastUtil.toast(getActivity(), LogType.E, TAG, "BluetoothManager is null ... ");
            return;
        }
        bluetoothAdapter = bluetoothManager.getAdapter();
        // Ensures Bluetooth is available on the device and it is enabled. If not,
        // displays a dialog requesting user permission to enable Bluetooth.
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
        }
    }





    /*************************************************************************
        Methods that could be called from Unity application
     *************************************************************************/
    /**
     * Supported  method for Unity: start the Ble discovery
     * @param seconds the duration of Ble discovery in seconds
     */
    public void StartScanBleDevices(int seconds){
        ScanBleDevices(true, seconds);
        bleDevices = new ArrayList<>();
        selectedBleDevices = new ArrayList<>();
    }

    /**
     * Supported  method for Unity: stop the Ble discovery
     */
    public void StopScanBleDevices(){
        ScanBleDevices(false, 0);
    }

    /**
     * Supported  method for Unity:
     * add a device for Ble connection if it is not contained in selectedBleDevices
     * or remove it if it is already existed...
     * @param mac the mac address to identify the sole
     * @param soleSide the soleSide provided by the Unity, other 0 Left or 1 Right
     */
    public void AddOrRemoveBleDevice(String mac, int soleSide){
        if (mac == null || mac.equals("")){
            ToastUtil.toast(getActivity(), LogType.E, TAG, "Invalid Device MAC Address from Unity -> " + mac);
            return;
        }
        if (soleSide != 0 && soleSide != 1){
            ToastUtil.toast(getActivity(), LogType.E, TAG, "Invalid Device Side from Unity -> " + soleSide);
        }

        if( bleDevices == null || bleDevices.size() == 0 )
        {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "Could not find the provided Ble device in plugin ... ");
            return;
        }

        if ( bluetoothAdapter == null ){
            setUpBluetooth();
        }

        BluetoothDevice device = bluetoothAdapter.getRemoteDevice(mac);
        if ( ! bleDevices.contains(device)){
            ToastUtil.toast(getActivity(), LogType.E, TAG, "Could not find the provided Ble device in plugin ... ");
            return;
        }

        if ( selectedBleDevices == null ){
            selectedBleDevices = new ArrayList<>();
        }
        if (! selectedBleDevices.contains(device)){
            selectedBleDevices.add(device);
        } else {
            selectedBleDevices.remove(device);
        }
    }

    /**
     * Supported  method for Unity: start to connect the selected Ble devices
     * @return succeed or failed
     */
    public boolean ConnectBleDevices(){
        if ( soleBleService == null ){
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }

        if ( selectedBleDevices == null ){
            ToastUtil.toast(getActivity(), LogType.E, TAG, "selectedBleDevices is null in plugin ... ");
            return false;
        }

        if ( selectedBleDevices.size() == 0 ){
            ToastUtil.toast(getActivity(), LogType.E, TAG, "Bitte wählen Sie zuerst die zu verbindenden Geräte aus... ");
            return false;
        }

        for (final BluetoothDevice device: selectedBleDevices) {
            if ( soleDataBuffer1 == null ){
                soleDataBuffer1 = new SoleDataBuffer(device.getAddress());
            } else if ( soleDataBuffer2 == null ){
                soleDataBuffer2 = new SoleDataBuffer(device.getAddress());
            } else {
                ToastUtil.toast(getActivity(), LogType.E, TAG, "connectDevices: could not find the related sole data buffer");
            }
        }
        return soleBleService.connectDevices(selectedBleDevices);
    }

    /**
     * Supported  method for Unity: start to collect data from the sole
     * @param mac the mac address to identify the sole
     * @return succeed or failed
     */
    public boolean StartStream(String mac){
        if ( soleBleService != null ){
            return soleBleService.sendCommandToSole(mac, SoleCommand.START_STREAM);
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Supported  method for Unity: stop to collect data from the sole
     * @param mac the mac address to identify the sole
     * @return succeed or failed
     */
    public boolean StopStream(String mac){
        if ( soleBleService != null ){
            return soleBleService.sendCommandToSole(mac, SoleCommand.STOP_STREAM);
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Supported  method for Unity: start to record data in the sole
     * @param mac the mac address to identify the sole
     * @return succeed or failed
     */
    public boolean StartRecord(String mac){
        if ( soleBleService != null ){
            return soleBleService.sendCommandToSole(mac, SoleCommand.START_RECORD_TRIAL);
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Supported  method for Unity: stop to record data in the sole
     * @param mac the mac address to identify the sole
     * @return succeed or failed
     */
    public boolean StopRecord(String mac){
        if ( soleBleService != null ){
            return soleBleService.sendCommandToSole(mac, SoleCommand.STOP_RECORD_TRIAL);
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Supported  method for Unity: swap the side of the sole
     * @param mac the mac address to identify the sole
     * @return succeed or failed
     */
    public boolean SwapFootSide(String mac){
        if ( soleBleService != null ){
            return soleBleService.sendCommandToSole(mac, SoleCommand.SWAP_FOOT_SIDE);
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Supported  method for Unity: disconnect from the sole
     * @param mac the mac address to identify the sole
     * @return succeed or failed
     */
    public boolean DisconnectDevice(String mac){
        if ( soleBleService != null ){
            return soleBleService.sendCommandToSole(mac, SoleCommand.DISCONNECT);
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Supported  method for Unity: reconnect to the sole
     * @param mac
     * @return succeed or failed
     */
    public boolean ReconnectDevice(String mac){
        return true;
    }

    /**
     * Supported  method for Unity: shutdown the sole
     * @param mac the mac address to identify the sole
     * @return succeed or failed
     */
    public boolean Shutdown(String mac){
        if ( soleBleService != null ){
            return soleBleService.sendCommandToSole(mac, SoleCommand.SHUT_DOWN);
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Supported  method for Unity: close the Ble connections to soles and release resources
     * please remember to call this methods!!!
     */
    /**
     * Supported  method for Unity: close the Ble connections to soles and release resources
     * please remember to call this methods!!!
     * @return succeed or failed
     */
    public boolean CloseSoleBle(){
        if ( soleBleService != null ){
            return soleBleService.close();
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "soleBleService is null in Plugin ... ");
            return false;
        }
    }

    /**
     * Method to send the sole data packet from the plugin to Unity App
     * @param mac the mac address to identify the sole
     * @return  the data packet in byte[]
     */
    public byte[] GetSoleDataPacket(String mac){
        if ( soleDataBuffer1 != null && soleDataBuffer1.getMac().equals(mac)){
            if ( soleDataBuffer1.getPacketsLength() > 0 ){
                return soleDataBuffer1.getLastPackets();
            }
        } else if ( soleDataBuffer2 != null && soleDataBuffer2.getMac().equals(mac)){
            if ( soleDataBuffer2.getPacketsLength() > 0 ){
                return soleDataBuffer2.getLastPackets();
            }
        } else {
            ToastUtil.toast(getActivity(), LogType.E, TAG, "onSoleDataReceived: could not find the related sole data buffer");
        }

        return null;
    }

    /**
     * Method to scan for BLE devices in the nearby during provided time period
     * @param enable start or stop the scanning
     * @param duration the duration of the scanning in seconds
     */
    private void ScanBleDevices(boolean enable, int duration){
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
        }
        final BluetoothLeScanner bluetoothLeScanner = bluetoothAdapter.getBluetoothLeScanner();

        if (enable) {
            // Stops scanning after a pre-defined scan period.
            bleScanHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    bluetoothLeScanner.stopScan(leScanCallback);
                    updateSoleStatusInUnity(SolePluginMessageConst.BLE_DISCOVERY_STOPPED, "null", "null");
                }
            },  duration * 1000 );
            bluetoothLeScanner.startScan(leScanCallback);
            updateSoleStatusInUnity(SolePluginMessageConst.BLE_DISCOVERY_STARTED, "null", "null");
        } else {
            bluetoothLeScanner.stopScan(leScanCallback);
            updateSoleStatusInUnity(SolePluginMessageConst.BLE_DISCOVERY_STOPPED, "null", "null");
        }
    }

    private ScanCallback leScanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, final ScanResult result) {
            Log.d(TAG, "onScanResult: callbackType  " + callbackType);

            if ( bleDevices.contains(result.getDevice() )){
                // the device has been already added to the list
                return;
            }
            // otherwise, add the device to the list and update
            bleDevices.add(result.getDevice());
            Log.d(TAG, "onScanResult: found a new device " + result.getDevice().getName() + "  " + result.getDevice().getAddress());

            // send the info of the device to Unity
            updateSoleStatusInUnity(SolePluginMessageConst.BLE_DEVICE_FOUND, result.getDevice().getAddress(), result.getDevice().getName());
        }

        @Override
        public void onBatchScanResults(List<ScanResult> results) {
            super.onBatchScanResults(results);
        }

        @Override
        public void onScanFailed(int errorCode) {
            super.onScanFailed(errorCode);
        }
    };

    /*************************************************************************
        Override methods and Callback functions by checking permissions
     *************************************************************************/
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        PermissionManager.getInstance().onRequestPermissionsResult(getActivity(), requestCode, permissions, grantResults);
    }

    private PermissionManager.PermissionsResultCallback permissionsResultCallback = new PermissionManager.PermissionsResultCallback() {
        @Override
        public void passPermissions() {
            bindService();
            setUpBluetooth();
        }

        @Override
        public void forbidPermissions() {
            unbindService();
            getActivity().finish();
        }
    };

    /*************************************************************************
         Methods to communicate with the SoleBleService
     *************************************************************************/
    private SoleBleService soleBleService = null;

    /**
     * Method to bind the SoleBleService to this context
     */
    private void bindService(){
        Intent intent = new Intent(getActivity(), SoleBleService.class);
        getActivity().bindService(intent, mServiceConnection, BIND_AUTO_CREATE);
    }

    /**
     * Method to unbind the SoleBleService from this context
     */
    private void unbindService(){
        getActivity().unbindService(mServiceConnection);
        soleBleService = null;
    }

    /**
     * An instance of the connection between SoleBleService and this context
     */
    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            Log.d(TAG, "onServiceConnected: ");
            soleBleService = (((SoleBleService.LocalBinder) service).getService());
            if ( ! soleBleService.initialize()) {
                Log.e(TAG, "Unable to initialize Bluetooth");
                getActivity().finish();
                soleBleService = null;
            }

            if ( soleBleService != null ){
                soleBleService.setCallback(soleBleServiceCallback);
            } else {
                Log.e(TAG, "onServiceConnected: soleBleService is null");
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            Log.d(TAG, "onServiceDisconnected: ");
            soleBleService = null;
        }
    };

    /**
     * Callback functions from the SoleBleService
     */
    private SoleBleServiceCallback soleBleServiceCallback = new SoleBleServiceCallback() {
        @Override
        public void onBluetoothGattConnected(BluetoothDevice device) {
            updateSoleStatusInUnity(SolePluginMessageConst.BLE_DEVICE_CONNECTED, device.getAddress(), ""  );
        }

        @Override
        public void onBluetoothGattDisconnected(BluetoothDevice device) {
            updateSoleStatusInUnity(SolePluginMessageConst.BLE_DEVICE_DISCONNECTED, device.getAddress(), ""  );
        }

        @Override
        public void onServicesDiscovered(String MacAddress) {

        }

        @Override
        public void onCharacteristicRead(String MacAddress) {

        }

        @Override
        public void onCharacteristicChanged(String MacAddress) {

        }

        @Override
        public void onCharacteristicWrite(String MacAddress) {
            updateSoleStatusInUnity(SolePluginMessageConst.BLE_COMMAND_SUCCEED, MacAddress, ""  );
        }

        @Override
        public void onDescriptorWrite(String MacAddress) {
            updateSoleStatusInUnity(SolePluginMessageConst.BLE_NOTIFY_ENABLED, MacAddress, ""  );
        }

        @Override
        public void onSoleDataReceived(com.example.gamesoleplugin.models.SoleData soleData) {

        }

        @Override
        public void onSoleDataReceived(byte[] dataPackets, String mac) {
            if ( soleDataBuffer1 != null && soleDataBuffer1.getMac().equals(mac)){
                soleDataBuffer1.addPackets(dataPackets);
                updateSoleStatusInUnity(SolePluginMessageConst.BLE_DATA_RECEIVED, mac, ""  );
            } else if ( soleDataBuffer2 != null && soleDataBuffer2.getMac().equals(mac)){
                soleDataBuffer2.addPackets(dataPackets);
                updateSoleStatusInUnity(SolePluginMessageConst.BLE_DATA_RECEIVED, mac, ""  );
            } else {
                ToastUtil.toast(getActivity(), LogType.E, TAG, "onSoleDataReceived: could not find the related sole data buffer");
            }
        }
    };

    /*************************************************************************
        Functions to send message from Android plugin to Unity
     *************************************************************************/
    /**
     * Function to inform Unity that the status of the sole was changed
     * @param status the new status of the sole, should be a string format of the SolePluginMessageConst
     * @param mac the mac address to identify the sole
     * @param additional the additional info, i.e. side ...
     */
    private void updateSoleStatusInUnity(String status, String mac,  String additional){
        UnityPlayer.UnitySendMessage(this.gameObjectName,"OnSolePluginStatusChanged", status + mac + additional);
    }
}
