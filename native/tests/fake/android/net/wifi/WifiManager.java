package android.net.wifi;

/** Compile-time stand-in for the unit's WifiManager (connect and ActionListener are hidden), and the test's fake car. */
public class WifiManager {
    public interface ActionListener {
        void onSuccess();
        void onFailure(int reason);
    }

    /** the network joined; disconnect() ends it after `lag` looks */
    public int on = -1, lag;
    public boolean leaving;
    public String log = "";

    public void connect(int id, ActionListener l) {
        log += "connect " + id + (on == -1 ? "" : " while on " + on) + ";";
    }

    public void connect(WifiConfiguration c, ActionListener l) {
        log += "connect config" + (on == -1 ? "" : " while on " + on) + ";";
    }

    public boolean disconnect() {
        log += "disconnect;";
        leaving = true;
        return true;
    }

    public WifiInfo getConnectionInfo() {
        if (leaving && lag-- <= 0) on = -1;
        WifiInfo i = new WifiInfo();
        i.id = on;
        return i;
    }
}
