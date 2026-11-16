package com.example.studentmanager.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import com.example.studentmanager.utils.NetworkUtils;

public class NetworkChangeReceiver extends BroadcastReceiver {

    public interface NetworkChangeListener {
        void onNetworkChanged(boolean isConnected);
    }

    private static NetworkChangeListener listener;

    public static void setListener(NetworkChangeListener newListener) {
        listener = newListener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.getAction())) {
            boolean isConnected = NetworkUtils.isNetworkAvailable(context);
            if (listener != null) {
                listener.onNetworkChanged(isConnected);
            }
        }
    }
}
