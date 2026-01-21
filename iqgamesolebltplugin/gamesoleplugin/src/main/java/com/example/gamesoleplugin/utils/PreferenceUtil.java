package com.example.gamesoleplugin.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Set;


public class PreferenceUtil {

    private static final String TAG = "PreferenceUtil";
    private static final String PREFERENCE = "com.example.gamesoleplugin";

    public static void save(Context context, String key, Object object){
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFERENCE, Context.MODE_PRIVATE);
            if ( object instanceof Integer ){
                prefs.edit().putInt(key, (int) object).apply();
            } else if ( object instanceof Float ){
                prefs.edit().putFloat(key, (Float) object).apply();
            } else if ( object instanceof String ){
                prefs.edit().putString(key, (String) object).apply();
            } else if ( object instanceof Boolean ){
                prefs.edit().putBoolean(key, (boolean) object).apply();
            } else if ( object instanceof Long ){
                prefs.edit().putLong(key, (long) object).apply();
            } else {
                Log.e(TAG, "Unsuitable object type by saving data to shared preference");
            }
        }catch (ClassCastException e){
            Log.e(TAG, "ClassCastException by saving data to shared preference -> " + e );
        }
    }

    public static Object read(Context context, String key, Object defaultOj){
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFERENCE, Context.MODE_PRIVATE);
            if ( defaultOj instanceof Integer ){
                return prefs.getInt(key, (int)defaultOj);
            } else if ( defaultOj instanceof Float ){
                return prefs.getFloat(key, (Float)defaultOj);
            } else if ( defaultOj instanceof String ){
                return prefs.getString(key, (String) defaultOj);
            } else if ( defaultOj instanceof Boolean ){
                return prefs.getBoolean(key, (Boolean) defaultOj);
            } else if ( defaultOj instanceof Long ){
                return prefs.getLong(key, (Long) defaultOj);
            } else {
                Log.e(TAG, "Unsuitable object type by saving data to shared preference");
                return null;
            }
        }catch (ClassCastException e){
            Log.e(TAG, "ClassCastException by saving data to shared preference -> " + e );
            return null;
        }
    }
}
