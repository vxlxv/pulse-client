package dev.pulse.client.modules.hosting;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import dev.pulse.client.modules.hosting.PortMappingException.Reason;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Against a stand-in for a router on this computer. */
class PortMapperTest {
    private static final String OURS = "127.0.0.1";
    private static final String FREE = "GetSpecificPortMappingEntry";
    private final List<String> calls = new CopyOnWriteArrayList<>();
    private final List<String> bodies = new CopyOnWriteArrayList<>();
    /** Per action: an error number, or the content of a good answer. */
    private final Map<String, String> answers = new ConcurrentHashMap<>();
    private HttpServer router;
    private String description;
    private int errorStatus = 500;

    @BeforeEach void start() throws IOException {
        router = HttpServer.create(new InetSocketAddress(OURS, 0), 0);
        router.createContext("/description.xml", exchange -> send(exchange, 200, description));
        router.createContext("/moved.xml", exchange -> {
            exchange.getResponseHeaders().add("Location", "/description.xml");
            send(exchange, 302, "");
        });
        router.createContext("/control", this::control);
        router.start();
        description = device("WANIPConnection:1", "/control");
        answers.put(FREE, "714");
        answers.put("GetExternalIPAddress", "<NewExternalIPAddress>203.0.113.9</NewExternalIPAddress>");
    }

    @AfterEach void stop() { router.stop(0); }

    private static String device(String service, String control) {
        return "<?xml version=\"1.0\"?><root xmlns=\"urn:schemas-upnp-org:device-1-0\"><device><serviceList><service><serviceType>urn:schemas-upnp-org:service:" + service
                + "</serviceType><controlURL>" + control + "</controlURL></service></serviceList></device></root>";
    }

    private void control(HttpExchange exchange) throws IOException {
        String action = exchange.getRequestHeaders().getFirst("SOAPAction").replaceAll(".*#|\"", "");
        Scanner body = new Scanner(exchange.getRequestBody(), "UTF-8").useDelimiter("\\A");
        calls.add(action);
        bodies.add(body.hasNext() ? body.next() : "");
        String answer = answers.getOrDefault(action, "");
        if (action.equals("AddPortMapping") && answer.equals("725") && bodies.get(bodies.size() - 1).contains("<NewLeaseDuration>0<")) answer = "";
        boolean error = answer.matches("\\d+|silent");
        String content = error ? "<s:Fault><faultstring>UPnPError</faultstring><detail>" + (answer.equals("silent") ? "" : "<UPnPError><errorCode>" + answer + "</errorCode></UPnPError>") + "</detail></s:Fault>"
                : "<u:" + action + "Response xmlns:u=\"urn:x\">" + answer + "</u:" + action + "Response>";
        send(exchange, error ? errorStatus : 200, "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body>" + content + "</s:Body></s:Envelope>");
    }

    private static void send(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private String at(String path) { return "http://" + OURS + ":" + router.getAddress().getPort() + path; }

    private PortMapper mapper() throws PortMappingException { return PortMapper.fromDescription(at("/description.xml"), OURS); }

    private static void fails(Reason reason, org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(PortMappingException.class, action).reason());
    }

    private static String entry(String client, String text) {
        return "<NewInternalClient>" + client + "</NewInternalClient><NewPortMappingDescription>" + text + "</NewPortMappingDescription>";
    }

    @Test void opensRenewsAndClosesOnce() throws Exception {
        PortMapper mapper = mapper();
        assertEquals("203.0.113.9", mapper.externalAddress());
        mapper.open(25565, "Pulse <&>");
        mapper.renew();
        mapper.close();
        mapper.close();
        assertEquals(Arrays.asList("GetExternalIPAddress", FREE, "AddPortMapping", "AddPortMapping", "DeletePortMapping"), calls);
        String add = bodies.get(2);
        for (String part : new String[] {"<NewExternalPort>25565<", "<NewInternalPort>25565<", "<NewProtocol>TCP<", "<NewInternalClient>127.0.0.1<", "<NewLeaseDuration>3600<", ">Pulse &lt;&amp;&gt;<"}) {
            assertTrue(add.contains(part), part);
        }
    }

    @Test void leavesForeignMappingsAlone() throws Exception {
        for (String entry : new String[] {entry("192.168.0.77", "Pulse"), entry(OURS, "Something else")}) {
            answers.put(FREE, entry);
            calls.clear();
            PortMapper mapper = mapper();
            fails(Reason.PORT_TAKEN, () -> mapper.open(25565, "Pulse"));
            mapper.close();
            assertEquals(Collections.singletonList(FREE), calls);
        }
        answers.put(FREE, entry(OURS, "Pulse"));
        mapper().open(25565, "Pulse");
    }

    @Test void explainsWhyTheRouterRefuses() throws Exception {
        for (int status : new int[] {500, 200}) {
            errorStatus = status;
            for (String error : new String[] {"718", "606", "501", "silent"}) {
                answers.put("AddPortMapping", error);
                calls.clear();
                PortMapper mapper = mapper();
                fails(error.equals("718") ? Reason.PORT_TAKEN : Reason.REFUSED, () -> mapper.open(25565, "Pulse"));
                mapper.close();
                assertFalse(calls.contains("DeletePortMapping"), "closed what it never opened after " + error);
            }
        }
    }

    @Test void continuesWhenTheRouterCannotTellWhatIsOpen() throws Exception {
        answers.put(FREE, "401");
        mapper().open(25565, "Pulse");
        assertTrue(calls.contains("AddPortMapping"));
    }

    @Test void usesPermanentMappingsOnlyIfItMust() throws Exception {
        answers.put("AddPortMapping", "725");
        PortMapper mapper = mapper();
        mapper.open(25565, "Pulse");
        mapper.renew();
        assertEquals(Arrays.asList(FREE, "AddPortMapping", "AddPortMapping", "AddPortMapping"), calls);
        assertTrue(bodies.get(1).contains("<NewLeaseDuration>3600<") && bodies.get(3).contains("<NewLeaseDuration>0<"));
    }

    @Test void believesTheRouterOnlyAboutItself() {
        for (String control : new String[] {"http://127.0.0.2/control", "https://127.0.0.1/control", "file:///C:/x", "http://a@127.0.0.1/control", "//example.com/control"}) {
            description = device("WANIPConnection:1", control);
            fails(Reason.PROTOCOL, this::mapper);
        }
        description = device("WANIPConnection:1", "control").replace("<device>", "<URLBase>http://127.0.0.2/</URLBase><device>");
        fails(Reason.PROTOCOL, this::mapper);
        fails(Reason.PROTOCOL, () -> PortMapper.fromDescription(at("/description.xml"), "192.168.0.1"));
        fails(Reason.PROTOCOL, () -> PortMapper.fromDescription(at("/moved.xml"), OURS));
    }

    @Test void rejectsDangerousAndHugeAnswers() {
        String good = description;
        description = good.replace("<root", "<!DOCTYPE root [<!ENTITY x SYSTEM \"file:///C:/Windows/win.ini\">]><root");
        fails(Reason.PROTOCOL, this::mapper);
        char[] filler = new char[300 * 1024];
        Arrays.fill(filler, ' ');
        description = good + new String(filler);
        fails(Reason.PROTOCOL, this::mapper);
        description = device("Layer3Forwarding:1", "/control");
        fails(Reason.NO_ROUTER, this::mapper);
    }

    @Test void readsSearchAnswers() {
        assertEquals("http://192.168.0.1:5000/d.xml", PortMapper.header("HTTP/1.1 200 OK\r\nST: x\r\nLocation:http://192.168.0.1:5000/d.xml \r\n\r\n", "LOCATION"));
    }

    @Test void knowsPublicAddresses() {
        for (String address : new String[] {"1.1.1.1", "9.255.255.255", "11.0.0.0", "100.63.255.255", "100.128.0.0", "126.0.0.1", "128.0.0.1", "169.253.0.1", "169.255.0.1", "172.15.255.255",
            "172.32.0.0", "192.0.1.0", "192.167.255.255", "192.169.0.0", "198.17.255.255", "198.20.0.0", "223.255.255.255"}) assertTrue(PortMapper.isPublic(address), address);
        for (String address : new String[] {"0.0.0.0", "10.0.0.1", "100.64.0.0", "100.127.255.255", "127.0.0.1", "169.254.0.1", "172.16.0.0", "172.31.255.255", "192.0.0.8", "192.168.1.1", "198.18.0.0",
            "198.19.255.255", "224.0.0.1", "255.255.255.255", "", "1.1.1", "1.1.1.256", "01.1.1.1", "1.1.1.1 ", "example.com", "::1", null}) assertFalse(PortMapper.isPublic(address), address);
    }
}
