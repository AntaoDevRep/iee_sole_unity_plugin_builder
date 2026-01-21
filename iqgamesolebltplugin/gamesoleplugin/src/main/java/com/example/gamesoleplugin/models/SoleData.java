package com.example.gamesoleplugin.models;

import android.util.Log;

public class SoleData {
    private final static String TAG = SoleData.class.getSimpleName();
    public final static int SOLE_DATA_LENGTH = 41;
    private int side;
    private int timeStamp;
    private String mac;

    private int halluxPre;
    private int toesPre;
    private int met1Pre;
    private int met3Pre;
    private int met5Pre;
    private int archPre;
    private int heelLPre;
    private int heelRPre;

    private int accX;
    private int accY;
    private int accZ;

    private int gyroX;
    private int gyroY;
    private int gyroZ;

    private int magX;
    private int magY;
    private int magZ;

    private int temp;

    public SoleData(byte[] data, String macAddress){
        this.mac = macAddress;
        if ( data.length != SOLE_DATA_LENGTH ){
            Log.e(TAG, "SoleData: invalid data array" + data.length);
        } else {
            this.side = bytes2Int(data[0]);
            this.timeStamp = bytes2Int(data[1] , data[2], data[3], data[4]);

            this.halluxPre = bytes2Int( data[5] , data[6]);
            this.toesPre = bytes2Int( data[7] , data[8]);
            this.met1Pre = bytes2Int( data[9] , data[10]);
            this.met3Pre = bytes2Int( data[11],  data[12]);
            this.met5Pre = bytes2Int( data[13],  data[14]);
            this.archPre = bytes2Int( data[15],  data[16]);
            this.heelLPre =bytes2Int(  data[17] , data[18]);
            this.heelRPre =bytes2Int(  data[19] , data[20]);

            this.accX = bytes2Int( data[21] , data[22]);
            this.accY = bytes2Int( data[23] , data[24]);
            this.accZ = bytes2Int( data[25] , data[26]);

            this.gyroX =bytes2Int(  data[27], data[28]);
            this.gyroY =bytes2Int(  data[29], data[30]);
            this.gyroZ =bytes2Int(  data[31], data[32]);

            this.magX = bytes2Int( data[33] , data[34]);
            this.magY = bytes2Int( data[35] , data[36]);
            this.magZ = bytes2Int( data[37] , data[38]);

            this.temp = bytes2Int( data[39] , data[40]);
        }
    }

    // byte数组长度为4, bytes[3]为高8位
    public static int bytes2Int(byte byte1, byte byte2, byte byte3, byte byte4){
        int value=0;
        value = ((byte4 & 0xff)<<24)|
                ((byte3 & 0xff)<<16)|
                ((byte2 & 0xff)<<8)|
                (byte1 & 0xff);
        return value;
    }

    public static int bytes2Int(byte byte1, byte byte2){
        int value=0;
        value = ((byte2 & 0xff)<<8)|
                (byte1 & 0xff);
        return value;
    }

    public static int bytes2Int(byte byte1){
        int value=0;
        value = byte1 & 0xff;
        return value;
    }

    public int getSide() {
        return side;
    }

    public void setSide(int side) {
        this.side = side;
    }

    public int getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(int timeStamp) {
        this.timeStamp = timeStamp;
    }

    public int getHalluxPre() {
        return halluxPre;
    }

    public void setHalluxPre(int halluxPre) {
        this.halluxPre = halluxPre;
    }

    public int getToesPre() {
        return toesPre;
    }

    public void setToesPre(int toesPre) {
        this.toesPre = toesPre;
    }

    public int getMet1Pre() {
        return met1Pre;
    }

    public void setMet1Pre(int met1Pre) {
        this.met1Pre = met1Pre;
    }

    public int getMet3Pre() {
        return met3Pre;
    }

    public void setMet3Pre(int met3Pre) {
        this.met3Pre = met3Pre;
    }

    public int getMet5Pre() {
        return met5Pre;
    }

    public void setMet5Pre(int met5Pre) {
        this.met5Pre = met5Pre;
    }

    public int getArchPre() {
        return archPre;
    }

    public void setArchPre(int archPre) {
        this.archPre = archPre;
    }

    public int getHeelLPre() {
        return heelLPre;
    }

    public void setHeelLPre(int heelLPre) {
        this.heelLPre = heelLPre;
    }

    public int getHeelRPre() {
        return heelRPre;
    }

    public void setHeelRPre(int heelRPre) {
        this.heelRPre = heelRPre;
    }

    public int getAccX() {
        return accX;
    }

    public void setAccX(int accX) {
        this.accX = accX;
    }

    public int getAccY() {
        return accY;
    }

    public void setAccY(int accY) {
        this.accY = accY;
    }

    public int getAccZ() {
        return accZ;
    }

    public void setAccZ(int accZ) {
        this.accZ = accZ;
    }

    public int getGyroX() {
        return gyroX;
    }

    public void setGyroX(int gyroX) {
        this.gyroX = gyroX;
    }

    public int getGyroY() {
        return gyroY;
    }

    public void setGyroY(int gyroY) {
        this.gyroY = gyroY;
    }

    public int getGyroZ() {
        return gyroZ;
    }

    public void setGyroZ(int gyroZ) {
        this.gyroZ = gyroZ;
    }

    public int getMagX() {
        return magX;
    }

    public void setMagX(int magX) {
        this.magX = magX;
    }

    public int getMagY() {
        return magY;
    }

    public void setMagY(int magY) {
        this.magY = magY;
    }

    public int getMagZ() {
        return magZ;
    }

    public void setMagZ(int magZ) {
        this.magZ = magZ;
    }

    public int getTemp() {
        return temp;
    }

    public void setTemp(int temp) {
        this.temp = temp;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String ToString(Context mContext){
        return "Not implemented!!!";
    }
}
