package com.example.gamesoleplugin.adapters;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.gamesoleplugin.R;

import java.util.List;

public class DevicesAdapter extends BaseAdapter {
    private Context context;
    private List<BluetoothDevice> devices;
    private boolean devicesSelected;

    public DevicesAdapter(Context context, List<BluetoothDevice> objects) {
        this.context = context;
        this.devices = objects;
    }

    public void updateDevice(List<BluetoothDevice> deviceList){
        this.devices = deviceList;
    }

    private static class ViewHolder{
        TextView device_name;
        TextView device_mac;
        //TextView device_side;
    }


    @Override
    public int getCount() {
        return devices.size();
    }

    @Override
    public Object getItem(int position) {
        return devices.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public boolean isDevicesSelected() {
        return devicesSelected;
    }

    public void setDevicesSelected(boolean devicesSelected) {
        this.devicesSelected = devicesSelected;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        final ViewHolder viewHolder;

        if ( convertView == null){
            convertView = LayoutInflater.from(context).inflate(
                    R.layout.row_item, null);
            viewHolder = new ViewHolder();
            viewHolder.device_name = (TextView) convertView.findViewById(R.id.device_name_text_view);
            viewHolder.device_mac = (TextView) convertView.findViewById(R.id.device_mac_text_view);
            //viewHolder.device_side = (TextView) convertView.findViewById(R.id.device_side_text_view);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.device_name.setText(devices.get(position).getName());
        viewHolder.device_mac.setText(devices.get(position).getAddress());
        //viewHolder.device_side.setText(devices.get(position).getSideStr());
        return convertView;
    }
}
