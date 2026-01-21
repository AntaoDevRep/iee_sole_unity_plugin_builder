package com.example.gamesoleplugin.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.widget.Toast;

import com.example.gamesoleplugin.callbacks.DialogCallback;
import com.example.gamesoleplugin.callbacks.PluginCallback;
import com.unity3d.player.UnityPlayer;

public class BasicUtil {

    private Context context;
    private String unityGameObject;

    public BasicUtil(Context context, String gameObjectName) {
        this.context = context;
        this.unityGameObject = gameObjectName;
    }

    public void SayHello()
    {
        UnityPlayer.UnitySendMessage(this.unityGameObject,"PluginCallBack","Hello Unity!");
    }

    public void showToast(String info){
        Toast.makeText(this.context, info, Toast.LENGTH_SHORT).show();
    }

    public void showDialog(String title, String mes, String positiveBtnMes, String negativeBtnMes, final DialogCallback dialogCallback){
        AlertDialog.Builder builder=new AlertDialog.Builder(this.context);
        builder.setCancelable(true);
        builder.setTitle(title);
        builder.setMessage(mes);

        builder.setNegativeButton(negativeBtnMes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                dialogCallback.onNegativeButtonClicked();
            }
        });

        builder.setPositiveButton(positiveBtnMes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                dialogCallback.onPositiveButtonClicked();
            }
        });
        builder.show();
    }
}
