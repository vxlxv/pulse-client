# Task I: Opening a port on the home router

**Owned files:** `src/main/java/dev/pulse/client/modules/hosting/PortMapper.java`, `PortMappingException.java` and `src/test/java/dev/pulse/client/modules/hosting/PortMapperTest.java`, plus byte-identical copies of the three below `fabric/src/...`. Nothing else. Read `AGENTS.md` first.

**Objective.** The player hosts a Minecraft server and presses "Public". `PortMapper` asks the router through UPnP IGD to forward one TCP port to this computer, and takes it back afterwards. Java 8 language and library only, no Minecraft imports, no dependencies, no logging; every failure is a `PortMappingException` with a reason.

```java
final class PortMappingException extends Exception {
    enum Reason { NO_ROUTER, REFUSED, PORT_TAKEN, PROTOCOL }
    PortMappingException(Reason reason, String message)  // plus one with a cause
    Reason reason()
}

final class PortMapper {
    static PortMapper discover(int timeoutMillis) throws PortMappingException;   // blocking
    void open(int port, String description) throws PortMappingException;          // same external and internal port, TCP
    void renew() throws PortMappingException;                                     // called every 20 minutes
    void close();                                                                 // removes only a mapping this object made; never throws; safe to call twice
    String externalAddress() throws PortMappingException;                         // GetExternalIPAddress
    String localAddress();                                                        // the address of this computer the router sees
    static boolean isPublic(String ipv4);
}
```

**Rules.**

1. Discovery: SSDP M-SEARCH to 239.255.255.250:1900 for `urn:schemas-upnp-org:device:InternetGatewayDevice:1` and `:2`, `WANIPConnection:1`/`:2` and `WANPPPConnection:1`, sent from every IPv4 address of every interface that is up and not loopback, repeated once. The first answer whose description offers a usable service wins. Total time stays within the timeout plus 2 s.
2. Trust nothing from the network. The `LOCATION` and the control URL must be `http`, and their host must be the IP address the answer came from (relative control URLs and `URLBase` are resolved, then checked the same way). Only private or link-local router addresses. Do not follow redirects. Responses are limited to 256 KB, connections and reads to 3 s. The XML parser must reject DOCTYPE and external entities (XXE); set the features explicitly and fail closed.
3. Before `open`, ask `GetSpecificPortMappingEntry`. If the port is forwarded to another computer, or to this one but with another description, throw `PORT_TAKEN` and do not change it. Error 714 (no such entry) means free; an unsupported action (401) means go on.
4. `AddPortMapping` with a lease of 3600 s, so that a crash leaves nothing open for long. On error 725 (only permanent leases) use lease 0. 718 means `PORT_TAKEN`, 606 and other refusals `REFUSED`. `renew` repeats it.
5. `NewInternalClient` is the local address used to reach that router. Escape every value put into XML.
6. `isPublic`: false for 0/8, 10/8, 100.64/10 (carrier NAT), 127/8, 169.254/16, 172.16/12, 192.0.0/24, 192.168/16, 198.18/15, 224/4 and above, and anything that is not a plain IPv4 address. Never resolve names.

**Tests.** Against a fake router on localhost (`com.sun.net.httpserver.HttpServer`); give the class a package-private entry that starts from a description URL and an allowed address, so tests need no multicast. Cover: the whole life cycle, 725 fallback, 718, a foreign mapping left untouched, close twice, close after failed open sends no delete, control URL on another host rejected, DOCTYPE rejected, oversized response, SOAP fault without a code, all borders of `isPublic`. No test may contact a real router or the network beyond localhost.

**Acceptance.** `.\agent-build.cmd test` passes in the root, and `.\gradlew.bat test --offline --console=plain` in `fabric/` with `JAVA_HOME` on the JDK 21 below `%USERPROFILE%\.jdks`. One build at a time. Never run the code against the real router of this computer. Do not launch the game. Write `REPORT-I.md` in the worktree root.
