package com.example.womensafety;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class BluetoothReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)) {
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device != null) {
                String deviceName = device.getName(); // Get connected device name
                String deviceAddress = device.getAddress(); // Get device MAC address
                Toast.makeText(context, "Connected to: " + deviceName + " (" + deviceAddress + ")", Toast.LENGTH_LONG).show();
            }
        }
    }
}
