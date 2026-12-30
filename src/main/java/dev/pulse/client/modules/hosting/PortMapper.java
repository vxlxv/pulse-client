package dev.pulse.client.modules.hosting;

import dev.pulse.client.modules.hosting.PortMappingException.Reason;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.NetworkInterface;
import java.net.Proxy;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Asks the home router through UPnP IGD to forward one TCP port to this computer, and takes that back.
 * Anything in the network could answer the search, so answers are only believed about the address they came from.
 */
final class PortMapper {
    private static final int MAX_RESPONSE = 256 * 1024;
    private static final int TIMEOUT = 3000;
    /** So that a crash leaves nothing open for long. */
    private static final int LEASE_SECONDS = 3600;
    private static final String[] SERVICES = {
        "urn:schemas-upnp-org:service:WANIPConnection:1", "urn:schemas-upnp-org:service:WANIPConnection:2", "urn:schemas-upnp-org:service:WANPPPConnection:1"
    };
    private static final String[] SEARCHES = {
        "urn:schemas-upnp-org:device:InternetGatewayDevice:1", "urn:schemas-upnp-org:device:InternetGatewayDevice:2", SERVICES[0], SERVICES[1], SERVICES[2]
    };

    private final URL control;
    private final String service;
    private final String localAddress;
    private int port;
    private String description;
    private int lease = LEASE_SECONDS;

    private PortMapper(URL control, String service) throws PortMappingException {
        this.control = control;
        this.service = service;
        // Connecting a datagram socket only looks up the route, nothing is sent.
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(new InetSocketAddress(InetAddress.getByName(control.getHost()), 1900));
            localAddress = socket.getLocalAddress().getHostAddress();
        } catch (IOException e) {
            throw new PortMappingException(Reason.NO_ROUTER, "No route to the router", e);
        }
    }

    /** Blocks for at most the timeout and the few seconds a slow router needs to describe itself. */
    static PortMapper discover(int timeoutMillis) throws PortMappingException {
        List<DatagramSocket> sockets = new ArrayList<>();
        try {
            for (InetAddress address : localAddresses()) {
                try {
                    DatagramSocket socket = new DatagramSocket(new InetSocketAddress(address, 0));
                    socket.setSoTimeout(50);
                    sockets.add(socket);
                } catch (SocketException e) {
                    // One unusable adapter, for example of a virtual machine, must not end the search.
                }
            }
            long start = System.nanoTime();
            long end = start + timeoutMillis * 1_000_000L;
            boolean repeated = false;
            Set<String> seen = new HashSet<>();
            search(sockets);
            while (!sockets.isEmpty() && System.nanoTime() < end) {
                if (!repeated && System.nanoTime() - start > timeoutMillis * 400_000L) {
                    repeated = true;
                    search(sockets);
                }
                for (DatagramSocket socket : sockets) {
                    DatagramPacket packet = new DatagramPacket(new byte[4096], 4096);
                    try {
                        socket.receive(packet);
                    } catch (IOException e) {
                        continue;
                    }
                    String sender = packet.getAddress().getHostAddress();
                    String location = header(new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8), "LOCATION");
                    if (location == null || !isHomeAddress(sender) || !seen.add(sender + " " + location)) continue;
                    try {
                        return fromDescription(location, sender);
                    } catch (PortMappingException e) {
                        // Another device, or a router without this service. A later answer may be better.
                    }
                }
            }
        } catch (SocketException e) {
            throw new PortMappingException(Reason.NO_ROUTER, "No usable network", e);
        } finally {
            for (DatagramSocket socket : sockets) socket.close();
        }
        throw new PortMappingException(Reason.NO_ROUTER, "No router with UPnP answered");
    }

    private static List<InetAddress> localAddresses() throws SocketException {
        List<InetAddress> addresses = new ArrayList<>();
        for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!network.isUp() || network.isLoopback()) continue;
            for (InetAddress address : Collections.list(network.getInetAddresses())) if (address instanceof Inet4Address) addresses.add(address);
        }
        return addresses;
    }

    private static void search(List<DatagramSocket> sockets) {
        for (DatagramSocket socket : sockets) {
            for (String target : SEARCHES) {
                byte[] message = ("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 1\r\nST: " + target + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII);
                try {
                    socket.send(new DatagramPacket(message, message.length, new InetSocketAddress("239.255.255.250", 1900)));
                } catch (IOException e) {
                    break;
                }
            }
        }
    }

    static String header(String answer, String name) {
        for (String line : answer.split("\\r?\\n")) {
            if (line.regionMatches(true, 0, name + ":", 0, name.length() + 1)) return line.substring(name.length() + 1).trim();
        }
        return null;
    }

    /** Reads what the router offers. Every address in it has to be the router itself. */
    static PortMapper fromDescription(String location, String router) throws PortMappingException {
        URL url = onRouter(null, location, router);
        Document document = parse(request(url, null, null).body);
        String base = text(document.getDocumentElement(), "URLBase");
        URL root = base == null || base.isEmpty() ? url : onRouter(url, base, router);
        NodeList services = document.getElementsByTagNameNS("*", "service");
        for (String wanted : SERVICES) {
            for (int i = 0; i < services.getLength(); i++) {
                Element service = (Element) services.item(i);
                String address = text(service, "controlURL");
                if (wanted.equals(text(service, "serviceType")) && address != null) return new PortMapper(onRouter(root, address, router), wanted);
            }
        }
        throw new PortMappingException(Reason.NO_ROUTER, "The device cannot forward ports");
    }

    private static URL onRouter(URL base, String address, String router) throws PortMappingException {
        try {
            URL url = base == null ? new URL(address) : new URL(base, address);
            if (url.getProtocol().equals("http") && url.getHost().equals(router) && url.getUserInfo() == null) return url;
        } catch (MalformedURLException e) {
            throw new PortMappingException(Reason.PROTOCOL, "Unusable address in the description", e);
        }
        throw new PortMappingException(Reason.PROTOCOL, "The description points to another computer");
    }

    /** Forwards the port with the same number inside and outside. */
    void open(int port, String description) throws PortMappingException {
        Answer present = call("GetSpecificPortMappingEntry", "NewRemoteHost", "", "NewExternalPort", String.valueOf(port), "NewProtocol", "TCP");
        if (present.ok()) {
            Element entry = parse(present.body).getDocumentElement();
            boolean ours = localAddress.equals(text(entry, "NewInternalClient")) && description.equals(text(entry, "NewPortMappingDescription"));
            if (!ours) throw new PortMappingException(Reason.PORT_TAKEN, "The port is already forwarded");
        }
        // Otherwise it is free (714), or this router cannot tell. Then AddPortMapping reports a conflict.
        add(port, description);
        this.port = port;
        this.description = description;
    }

    void renew() throws PortMappingException {
        if (port == 0) throw new PortMappingException(Reason.REFUSED, "Nothing is open");
        add(port, description);
    }

    private void add(int port, String description) throws PortMappingException {
        Answer answer = call("AddPortMapping", "NewRemoteHost", "", "NewExternalPort", String.valueOf(port), "NewProtocol", "TCP", "NewInternalPort", String.valueOf(port),
                "NewInternalClient", localAddress, "NewEnabled", "1", "NewPortMappingDescription", description, "NewLeaseDuration", String.valueOf(lease));
        if (answer.ok()) return;
        if (answer.error() == 725 && lease != 0) {
            // This router only knows mappings without an end.
            lease = 0;
            add(port, description);
            return;
        }
        if (answer.error() == 718) throw new PortMappingException(Reason.PORT_TAKEN, "The port is already forwarded");
        throw new PortMappingException(Reason.REFUSED, "The router refused with error " + answer.error());
    }

    /** Removes what this object opened, and nothing else. */
    void close() {
        if (port == 0) return;
        int open = port;
        port = 0;
        try {
            call("DeletePortMapping", "NewRemoteHost", "", "NewExternalPort", String.valueOf(open), "NewProtocol", "TCP");
        } catch (PortMappingException e) {
            // The router is gone. The mapping ends with its lease.
        }
    }

    String externalAddress() throws PortMappingException {
        Answer answer = call("GetExternalIPAddress");
        String address = answer.ok() ? text(parse(answer.body).getDocumentElement(), "NewExternalIPAddress") : null;
        if (address == null) throw new PortMappingException(Reason.PROTOCOL, "The router does not tell its address");
        return address;
    }

    /** The address of this computer in the router's network. */
    String localAddress() { return localAddress; }

    /** Whether the internet can reach the address. Never looks up names. */
    static boolean isPublic(String address) {
        int[] p = parts(address);
        if (p == null || p[0] == 0 || p[0] == 127 || p[0] >= 224 || isHomeAddress(address)) return false;
        if (p[0] == 100 && p[1] >= 64 && p[1] < 128) return false;
        return !(p[0] == 192 && p[1] == 0 && p[2] == 0) && !(p[0] == 198 && (p[1] == 18 || p[1] == 19));
    }

    /** Private and link-local addresses, the only ones a home router has on the inside. */
    static boolean isHomeAddress(String address) {
        int[] p = parts(address);
        return p != null && (p[0] == 10 || p[0] == 172 && p[1] >= 16 && p[1] < 32 || p[0] == 192 && p[1] == 168 || p[0] == 169 && p[1] == 254);
    }

    private static int[] parts(String address) {
        if (address == null || !address.matches("(0|[1-9]\\d{0,2})(\\.(0|[1-9]\\d{0,2})){3}")) return null;
        int[] parts = new int[4];
        String[] texts = address.split("\\.");
        for (int i = 0; i < 4; i++) if ((parts[i] = Integer.parseInt(texts[i])) > 255) return null;
        return parts;
    }

    private static final class Answer {
        final int status;
        final String body;

        Answer(int status, String body) {
            this.status = status;
            this.body = body;
        }

        /** Some routers send their errors with status 200. */
        boolean ok() throws PortMappingException { return status == 200 && text(parse(body).getDocumentElement(), "Fault") == null; }

        /** The UPnP error, or 0 if the router did not say. */
        int error() {
            try {
                String code = text(parse(body).getDocumentElement(), "errorCode");
                return code == null ? 0 : Integer.parseInt(code);
            } catch (PortMappingException | NumberFormatException e) {
                return 0;
            }
        }
    }

    private Answer call(String action, String... arguments) throws PortMappingException {
        StringBuilder body = new StringBuilder("<?xml version=\"1.0\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" "
                + "s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:" + action + " xmlns:u=\"" + service + "\">");
        for (int i = 0; i < arguments.length; i += 2) body.append('<').append(arguments[i]).append('>').append(escape(arguments[i + 1])).append("</").append(arguments[i]).append('>');
        body.append("</u:").append(action).append("></s:Body></s:Envelope>");
        return request(control, service + "#" + action, body.toString());
    }

    private static Answer request(URL url, String action, String body) throws PortMappingException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            if (body != null) {
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "text/xml; charset=\"utf-8\"");
                connection.setRequestProperty("SOAPAction", "\"" + action + "\"");
                connection.setFixedLengthStreamingMode(bytes.length);
                connection.getOutputStream().write(bytes);
            }
            int status = connection.getResponseCode();
            if (status / 100 == 3) throw new PortMappingException(Reason.PROTOCOL, "The router redirects");
            InputStream in = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            return new Answer(status, in == null ? "" : read(in));
        } catch (SocketTimeoutException e) {
            throw new PortMappingException(Reason.NO_ROUTER, "The router does not answer", e);
        } catch (IOException e) {
            throw new PortMappingException(Reason.PROTOCOL, "The connection to the router failed", e);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        long end = System.nanoTime() + 2 * TIMEOUT * 1_000_000L;
        for (int count; (count = in.read(buffer)) >= 0; ) {
            out.write(buffer, 0, count);
            if (out.size() > MAX_RESPONSE || System.nanoTime() > end) throw new IOException("Answer too long");
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    /** Without document types, and so without entities that read files or other addresses. */
    private static Document parse(String xml) throws PortMappingException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setNamespaceAware(true);
            factory.setExpandEntityReferences(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            // The default handler prints to the console.
            builder.setErrorHandler(new DefaultHandler());
            return builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new PortMappingException(Reason.PROTOCOL, "Unreadable answer", e);
        }
    }

    private static String text(Element parent, String name) {
        NodeList found = parent.getElementsByTagNameNS("*", name);
        return found.getLength() == 0 ? null : found.item(0).getTextContent().trim();
    }

    private static String escape(String text) { return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
}
