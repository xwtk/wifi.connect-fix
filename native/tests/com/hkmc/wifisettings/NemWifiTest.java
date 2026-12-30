package com.hkmc.wifisettings;

import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Handler;

public final class NemWifiTest {
    static WifiManager car(int on, int lag) {
        WifiManager w = new WifiManager();
        w.on = on;
        w.lag = lag;
        return w;
    }

    static void is(String what, Object got, Object want) {
        if (!got.equals(want)) throw new AssertionError(what + ": " + got + ", not " + want);
        System.out.println("ok " + what);
    }

    public static void main(String[] a) {
        WifiManager w = car(-1, 0);
        NemWifi.connect(w, 4, null);
        is("on no network: straight away", w.log + Handler.drain(), "connect 4;0");

        w = car(4, 0);
        NemWifi.connect(w, 4, null);
        is("already on it: as stock", w.log + Handler.drain(), "connect 4 while on 4;0");

        w = car(1, 2);
        NemWifi.connect(w, 4, null);
        is("on another: leaves it", w.log, "disconnect;");
        int n = Handler.drain();
        is("then connects, one round after it is gone", w.log + n, "disconnect;connect 4;4");

        w = car(1, 0);
        NemWifi.connect(w, new WifiConfiguration(), null);
        Handler.drain();
        is("a new network, by its configuration", w.log, "disconnect;connect config;");

        w = car(1, 1000);
        NemWifi.connect(w, 4, null);
        n = Handler.drain();
        is("the old one never goes: connects after 3 s", w.log + n, "disconnect;connect 4 while on 1;30");

        w = car(1, 2);
        NemWifi.connect(w, 4, null);
        NemWifi.cancel();
        Handler.drain();
        is("cancelled meanwhile: no connect", w.log, "disconnect;");

        w = car(1, 2);
        NemWifi.connect(w, 4, null);
        NemWifi.connect(w, 5, null);
        Handler.drain();
        is("another choice meanwhile: only that one", w.log, "disconnect;disconnect;connect 5;");
        System.out.println("PASS");
    }
}
