package com.example.gamesoleplugin.utils;

import android.app.Activity;
import android.widget.Toast;

import com.example.gamesoleplugin.enums.LogType;

public class ToastUtil {

    /**
     * Make short toast in runOnUiThread
     * @param activity  an instance of activity
     * @param logType   the type of the logout: Error, Debug, Info, or Warning
     * @param container the container/activity that this message generated
     * @param message   the content of the message
     */
    public static void toast(final Activity activity, final LogType logType, final String container, final String message){
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(activity,
                        container + " " + logType.getText() + " " + message,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    /**
     * Make long toast in runOnUiThread
     * @param activity  an instance of activity
     * @param logType   the type of the logout: Error, Debug, Info, or Warning
     * @param container the container/activity that this message generated
     * @param message   the content of the message
     */
    public static void toastLong(final Activity activity, final LogType logType, final String container, final String message){
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(activity,
                        container + " " + logType.getText() + " " + message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
