package dev.pulse.client.modules.hosting;

import java.io.File;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.net.UnknownHostException;

/** Where things are on this computer. */
final class ThisComputer {
    private ThisComputer() { }

    /** The Java the game itself runs on, which is also the right one for the server of the same version. */
    static String java() {
        File windows = new File(System.getProperty("java.home"), "bin/java.exe");
        return (windows.isFile() ? windows : new File(System.getProperty("java.home"), "bin/java")).getPath();
    }

    /** The address in the home network. Connecting a datagram socket only looks up the route, nothing is sent. */
    static String localAddress() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(new InetSocketAddress(InetAddress.getByAddress(new byte[] {(byte) 192, 0, 2, 1}), 9));
            InetAddress address = socket.getLocalAddress();
            return address.isAnyLocalAddress() ? "localhost" : address.getHostAddress();
        } catch (SocketException | UnknownHostException e) {
            return "localhost";
        }
    }
}
