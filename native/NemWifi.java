package com.hkmc.wifisettings;

import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * wifi.connect-fix: joining a network while the car is on another one no longer ends in "network error".
 *
 * WifiManager.connect() from a joined network makes wpa_supplicant report the old network's disconnect after it has
 * begun with the new one. The firmware's WifiStateMachine takes that for a failure of the new network (it sends its own
 * "Custom Network Disconnect" with the last network id, by then the new one): SupplicantStateTracker disables the
 * network, the page shows the error, and the connection that has just come up is dropped. From no network it works.
 *
 * So the page's connect() calls come here: leave the old network, wait until the framework has seen that, then connect.
 * Shipped as smali in files/porter/delta. Main thread only, as the page's own calls are.
 */
final class NemWifi implements Runnable {
    static final String TAG = "NemWifi";
    static final int NONE = -1;
    static final long POLL_MS = 100;
    /** the old network is gone within 0.1 s as a rule; after 3 s connect anyway, as stock does */
    static final int POLLS = 30;

    private static NemWifi pending;

    private final WifiManager wm;
    private final int id;
    private final WifiConfiguration config;
    private final WifiManager.ActionListener listener;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int polls = POLLS;

    private NemWifi(WifiManager wm, int id, WifiConfiguration config, WifiManager.ActionListener listener) {
        this.wm = wm;
        this.id = id;
        this.config = config;
        this.listener = listener;
    }

    /** in place of WifiManager.connect(int, ActionListener) */
    static void connect(WifiManager wm, int id, WifiManager.ActionListener listener) {
        new NemWifi(wm, id, null, listener).start();
    }

    /** in place of WifiManager.connect(WifiConfiguration, ActionListener) */
    static void connect(WifiManager wm, WifiConfiguration config, WifiManager.ActionListener listener) {
        new NemWifi(wm, config.networkId, config, listener).start();
    }

    /** the owner cancelled the connecting popup: nothing is to follow */
    static void cancel() {
        pending = null;
    }

    private void start() {
        cancel();
        int on = joined();
        if (on == NONE || on == id) {
            connect();
            return;
        }
        Log.i(TAG, "leaving network " + on + " first");
        pending = this;
        wm.disconnect();
        handler.postDelayed(this, POLL_MS);
    }

    @Override
    public void run() {
        if (pending != this) return;
        if (joined() != NONE && --polls > 0) {
            handler.postDelayed(this, POLL_MS);
            return;
        }
        if (polls > 0) { // gone: one more round, for what the framework still does about it
            polls = 0;
            handler.postDelayed(this, POLL_MS);
            return;
        }
        pending = null;
        connect();
    }

    private void connect() {
        if (config != null) wm.connect(config, listener);
        else wm.connect(id, listener);
    }

    /** the network the car is on or joining, NONE for none */
    private int joined() {
        WifiInfo i = wm.getConnectionInfo();
        return i == null ? NONE : i.getNetworkId();
    }
}
