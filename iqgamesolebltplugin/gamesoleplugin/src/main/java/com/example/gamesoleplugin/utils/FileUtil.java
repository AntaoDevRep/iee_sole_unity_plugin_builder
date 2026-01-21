package com.example.gamesoleplugin.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.Date;
import com.example.gamesoleplugin.models.SoleData;

import static android.content.ContentValues.TAG;

public class FileUtil {
    private static final String SOLE_DATA_PATH = Environment.getExternalStorageDirectory().getPath() + "/sole_data_log/";
    private static final String SOLE_DATA_FILE_NAME =  "IeeSoleData.txt";
    private static final int INSOLE_PACKET_LENGTH = 44;
    private static final int SAMPLE_NO_INDEX = 2;
    private static final int SENSORS_COUNT = 8;
    private static final int SOLE_DATA_LENGTH = 41;
    // Method which write the bytes into a file
    public static void SaveSoleDataToFile(Context context, byte[] bytes, String mac)
    {
        if ( bytes.length < INSOLE_PACKET_LENGTH ){
            Log.e(TAG, "SaveSoleDataToFile: data packet is invalid, too short" );
            return;
        }

        if (bytes.length % INSOLE_PACKET_LENGTH != 0)
        {
            Log.e(TAG, "SaveSoleDataToFile: data packet is incomplete" );
            return;
        }
        int samplesNo = bytes[SAMPLE_NO_INDEX];
        byte[] data = new byte[SOLE_DATA_LENGTH];
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < samplesNo; i++){
            for (int j = 3; j < INSOLE_PACKET_LENGTH; j++)
            {
                data[j - 3] = bytes[i * INSOLE_PACKET_LENGTH + j];
            }
            SoleData soleData = new SoleData( data, mac);
            stringBuilder.append(soleData.ToString(context));
            stringBuilder.append("\n");
        }
        writeData(stringBuilder.toString());
    }

    private static void  writeData(String data){
        //create folder
        File dir = new File(SOLE_DATA_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            File file = new File(SOLE_DATA_PATH + SOLE_DATA_FILE_NAME);

            if (!file.exists()){
                file = new File(SOLE_DATA_PATH + SOLE_DATA_FILE_NAME);
            }

            OutputStreamWriter file_writer = new OutputStreamWriter(new FileOutputStream(file,true));
            BufferedWriter buffered_writer = new BufferedWriter(file_writer);
            buffered_writer.write(data);
            buffered_writer.close();
        }
        catch (Exception e) {
            System.out.println("Exception by saving IEE sole data: " + e);
        }
    }
}
