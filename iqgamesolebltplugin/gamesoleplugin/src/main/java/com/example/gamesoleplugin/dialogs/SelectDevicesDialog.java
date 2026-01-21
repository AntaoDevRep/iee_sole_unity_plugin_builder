package com.example.gamesoleplugin.dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.view.View;

public class SelectDevicesDialog extends AlertDialog implements View.OnClickListener {
    public SelectDevicesDialog(Context context) {
        super(context);
    }

    public SelectDevicesDialog(Context context, int themeResId) {
        super(context, themeResId);
    }

    protected SelectDevicesDialog(Context context, boolean cancelable, OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }




    @Override
    public void onClick(View v) {

    }
}
