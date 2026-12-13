package com.example.farmersmarketplaceapp.network;

import io.socket.client.IO;
import io.socket.client.Socket;
import java.net.URISyntaxException;

public class SocketHandler {
    private static Socket mSocket;
    // NOTE: Use 10.0.2.2 for Android Emulator to reach localhost
    private static final String SERVER_URL = "http://10.0.2.2:3000";

    public static synchronized Socket getSocket() {
        if (mSocket == null) {
            try {
                mSocket = IO.socket(SERVER_URL);
            } catch (URISyntaxException e) {
                e.printStackTrace();
            }
        }
        return mSocket;
    }

    public static synchronized void establishConnection() {
        if (mSocket != null && !mSocket.connected()) {
            mSocket.connect();
        }
    }

    public static synchronized void closeConnection() {
        if (mSocket != null) {
            mSocket.disconnect();
        }
    }
}