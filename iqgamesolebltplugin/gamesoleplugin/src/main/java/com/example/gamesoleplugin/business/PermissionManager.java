package com.example.gamesoleplugin.business;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class PermissionManager {
    private final static String TAG = PermissionManager.class.getSimpleName();
    private final int mRequestCode = 100;

    // make sure PermissionManager is a singleton
    private static PermissionManager permissionManager;
    private PermissionManager() {
    }
    public static PermissionManager getInstance() {
        if (permissionManager == null) {
            permissionManager = new PermissionManager();
        }
        return permissionManager;
    }

    // a permissions list that needs to be checked
    private String[] permissions;
    private List<String> permissionsToRequest = new ArrayList<>();
    private PermissionsResultCallback permissionsResultCallback = null;
    public static boolean showSystemSetting = true;


    public void checkPermissions(Activity context, PermissionsResultCallback callback){
        try {
            permissionsResultCallback = callback;
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS);
            if (info.requestedPermissions != null) {
                permissions = info.requestedPermissions;
                if ( permissions.length > 0 ){
                    for (String p : permissions) {
                        if (ContextCompat.checkSelfPermission(context, p) != PackageManager.PERMISSION_GRANTED) {
                            permissionsToRequest.add(p);//add denied permission to list permissionsToRequest
                            Log.d(TAG, "Permission : " + p + " needs to request ...");
                        }
                    }
                }
            }

            if ( permissionsToRequest != null && permissionsToRequest.size() > 0 ){
                ActivityCompat.requestPermissions(context, permissions, mRequestCode);
            }else {
                Log.d(TAG, "checkPermissions: all permissions are granted ...");
                if ( permissionsResultCallback != null ){
                    permissionsResultCallback.passPermissions();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //请求权限后回调的方法
    //参数： requestCode  是我们自己定义的权限请求码
    //参数： permissions  是我们请求的权限名称数组
    //参数： grantResults 是我们在弹出页面后是否允许权限的标识数组，数组的长度对应的是权限名称数组的长度，数组的数据0表示允许权限，-1表示我们点击了禁止权限
    public void onRequestPermissionsResult(Activity context, int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        boolean hasPermissionDismiss = false;//有权限没有通过
        if (mRequestCode == requestCode) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] == -1) {
                    hasPermissionDismiss = true;
                }
            }
            //如果有权限没有被允许
            if (hasPermissionDismiss) {
                if (showSystemSetting) {
                    showSystemPermissionsSettingDialog(context);//跳转到系统设置权限页面，或者直接关闭页面，不让他继续访问
                } else {
                    if ( permissionsResultCallback != null ){
                        permissionsResultCallback.forbidPermissions();
                    }
                }
            } else {
                //全部权限通过，可以进行下一步操作。。。
                if ( permissionsResultCallback != null ){
                    permissionsResultCallback.passPermissions();
                }
            }
        }
    }

    /**
     * 不再提示权限时的展示对话框
     */
    private AlertDialog mPermissionDialog;
    private void showSystemPermissionsSettingDialog(final Activity context) {
        final String mPackName = context.getPackageName();
        if (mPermissionDialog == null) {
            mPermissionDialog = new AlertDialog.Builder(context)
                    .setMessage("Permission was denied, please allow manually in Setting...")
                    .setPositiveButton("Setting", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            cancelPermissionDialog();

                            Uri packageURI = Uri.parse("package:" + mPackName);
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageURI);
                            context.startActivity(intent);
                            context.finish();
                        }
                    })
                    .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            //关闭页面或者做其他操作
                            cancelPermissionDialog();
                            //mContext.finish();
                            if ( permissionsResultCallback != null ){
                                permissionsResultCallback.forbidPermissions();
                            }
                        }
                    })
                    .create();
        }
        mPermissionDialog.show();
    }

    //关闭对话框
    private void cancelPermissionDialog() {
        if (mPermissionDialog != null) {
            mPermissionDialog.cancel();
            mPermissionDialog = null;
        }

    }

    public interface PermissionsResultCallback{
        void passPermissions();

        void forbidPermissions();
    }
}
