package dev.pulse.client.modules.hosting;

import dev.pulse.client.service.Tasks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/** Mojang's own server, run as a second process on this computer, and optionally opened to the internet. */
public final class ServerHost {
    enum State { OFF, PREPARING, STARTING, RUNNING, STOPPING }
    enum Reach { PRIVATE, OPENING, PUBLIC, BLOCKED }

    private static final Logger LOG = LogManager.getLogger("Pulse/Host");
    private static final int STOP_SECONDS = 30;
    private static final int RENEW_MINUTES = 20;

    private final Path folder;
    private final HostSettings settings;
    private final ServerLog log = new ServerLog();

    private volatile State state = State.OFF;
    private volatile Reach reach = Reach.PRIVATE;
    private volatile String problem = "";
    private volatile String reachProblem = "";
    private volatile String publicAddress = "";
    private volatile String localAddress = "";
    private volatile float progress;
    private volatile int port;
    private volatile Process process;
    private PortMapper mapper;
    private ScheduledFuture<?> renewal;
    private Boolean eula;

    public ServerHost(Path folder, HostSettings settings) {
        this.folder = folder;
        this.settings = settings;
    }

    public boolean isOff() { return state == State.OFF; }
    public boolean isRunning() { return state == State.RUNNING; }
    public List<String> players() { return log.players(); }

    /** Joins with this game. */
    public void join() { HostGame.join(port); }

    HostSettings settings() { return settings; }
    ServerLog log() { return log; }
    State state() { return state; }
    Reach reach() { return reach; }
    /** Why the server is not running, or empty. */
    public String problem() { return problem; }
    String reachProblem() { return reachProblem; }
    float progress() { return progress; }
    int port() { return port; }
    Path folder() { return folder; }

    /** For players anywhere, once the server is public. */
    String publicAddress() { return publicAddress; }

    /** For players in the same home network. */
    String localAddress() { return localAddress; }

    private String withPort(String address) { return port == HostSettings.DEFAULT_PORT ? address : address + ":" + port; }

    boolean eulaAccepted() {
        if (eula == null) eula = ServerProperties.eulaAccepted(folder);
        return eula;
    }

    /** Only ever called by the player's own click on the button that says so. */
    public void acceptEula() {
        try {
            Files.createDirectories(folder);
            Files.write(folder.resolve("eula.txt"), Collections.singletonList("eula=true"), StandardCharsets.UTF_8);
            eula = true;
        } catch (IOException e) {
            problem = "The server folder cannot be written";
            LOG.warn("Could not write eula.txt", e);
        }
    }

    public synchronized void start() {
        if (state != State.OFF || !eulaAccepted()) return;
        problem = "";
        port = settings.port();
        if (port < 0) {
            problem = "The port must be a number from 1024 to 65535";
            return;
        }
        log.clear();
        progress = 0;
        state = State.PREPARING;
        Tasks.network().execute(() -> {
            try {
                for (HostGame.Download file : HostGame.DOWNLOADS) fetch(file);
                launch();
            } catch (IOException | RuntimeException e) {
                LOG.warn("The server could not be started", e);
                fail(e instanceof IOException && e.getMessage() != null ? e.getMessage() : "The server could not be started");
            }
        });
    }

    private void fail(String reason) {
        problem = reason;
        state = State.OFF;
    }

    private void fetch(HostGame.Download file) throws IOException {
        Path target = folder.resolve(file.name);
        if (Files.exists(target) && file.sha1.equals(sha1(target))) return;
        Path part = folder.resolve(file.name + ".part");
        HttpURLConnection connection = (HttpURLConnection) new URL(file.url).openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(20_000);
        try (InputStream in = connection.getInputStream(); OutputStream out = Files.newOutputStream(part)) {
            byte[] buffer = new byte[1 << 16];
            long done = 0;
            for (int count; (count = in.read(buffer)) >= 0 && state == State.PREPARING; ) {
                out.write(buffer, 0, count);
                done += count;
                progress = Math.min(1, done / (float) file.size);
            }
        } catch (IOException e) {
            Files.deleteIfExists(part);
            throw new IOException("The server could not be downloaded from Mojang", e);
        } finally {
            connection.disconnect();
        }
        if (!file.sha1.equals(sha1(part))) {
            Files.deleteIfExists(part);
            throw new IOException("The downloaded server file is damaged");
        }
        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private static String sha1(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[1 << 16];
            for (int count; (count = in.read(buffer)) >= 0; ) digest.update(buffer, 0, count);
            StringBuilder hex = new StringBuilder();
            for (byte b : digest.digest()) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private synchronized void launch() throws IOException {
        if (state != State.PREPARING) return;
        // Also catches a server that is still running with this world.
        try (ServerSocket probe = new ServerSocket()) {
            probe.setReuseAddress(false);
            probe.bind(new InetSocketAddress(port));
        } catch (IOException e) {
            throw new IOException("Port " + port + " is already used by another program", e);
        }
        Map<String, String> values = HostGame.properties(settings);
        values.put("server-port", String.valueOf(port));
        values.put("motd", settings.motd.get());
        values.put("max-players", String.valueOf(settings.slots.asInt()));
        values.put("view-distance", String.valueOf(settings.distance.asInt()));
        values.put("pvp", String.valueOf(settings.pvp.on()));
        values.put("white-list", String.valueOf(settings.invitedOnly.on()));
        // Checks every player with Mojang, so nobody can join under someone else's name. Only the test has no account.
        boolean online = System.getProperty("pulse.smoke") == null;
        values.put("online-mode", String.valueOf(online));
        values.put("enable-rcon", "false");
        values.put("enable-query", "false");
        ServerProperties.update(folder.resolve("server.properties"), values);
        String owner = HostGame.playerName();
        ServerLists.addOwner(folder, online ? HostGame.playerId() : UUID.nameUUIDFromBytes(("OfflinePlayer:" + owner).getBytes(StandardCharsets.UTF_8)), owner);

        Path runner = folder.resolve("runner");
        Path runnerClass = runner.resolve(HostRunner.class.getName().replace('.', '/') + ".class");
        Files.createDirectories(runnerClass.getParent());
        try (InputStream in = HostRunner.class.getResourceAsStream("HostRunner.class")) {
            Files.copy(in, runnerClass, StandardCopyOption.REPLACE_EXISTING);
        }

        List<String> command = new ArrayList<>();
        command.add(ThisComputer.java());
        command.add("-Xmx" + Math.round(settings.memory.get() * 1024) + "M");
        command.addAll(HostGame.JVM);
        command.add("-cp");
        command.add(HostGame.DOWNLOADS[0].name + File.pathSeparator + "runner");
        command.add(HostRunner.class.getName());
        command.add(HostGame.MAIN);
        command.add("nogui");
        Process started = new ProcessBuilder(command).directory(folder.toFile()).redirectErrorStream(true).start();
        process = started;
        localAddress = withPort(ThisComputer.localAddress());
        state = State.STARTING;
        Thread reader = new Thread(() -> read(started), "Pulse Server Console");
        reader.setDaemon(true);
        reader.start();
    }

    private void read(Process running) {
        boolean portInUse = false;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(running.getInputStream(), StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null; ) {
                ServerLog.Event event = log.add(line);
                if (event == ServerLog.Event.READY && state == State.STARTING) ready();
                portInUse |= event == ServerLog.Event.PORT_IN_USE;
            }
            running.waitFor();
        } catch (IOException e) {
            LOG.debug("The console ended: {}", e.toString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        ended(portInUse);
    }

    private synchronized void ready() {
        state = State.RUNNING;
        for (String name : settings.invited()) command("whitelist add " + name);
    }

    private synchronized void ended(boolean portInUse) {
        boolean expected = state == State.STOPPING;
        process = null;
        closePort();
        if (portInUse) problem = "Port " + port + " is already used by another program";
        else if (!expected) problem = "The server stopped by itself. The last lines below may say why";
        state = State.OFF;
    }

    /** Sends one line to the server console. */
    public synchronized void command(String line) {
        Process running = process;
        if (running == null) return;
        try {
            running.getOutputStream().write((line.replaceAll("[\\r\\n]", " ") + "\n").getBytes(StandardCharsets.UTF_8));
            running.getOutputStream().flush();
        } catch (IOException e) {
            LOG.debug("The server no longer reads commands: {}", e.toString());
        }
    }

    public synchronized void stop() {
        if (state == State.PREPARING) {
            state = State.OFF;
            return;
        }
        Process running = process;
        if (running == null || state == State.STOPPING) return;
        state = State.STOPPING;
        command("stop");
        Tasks.network().execute(this::closePort);
        Tasks.network().schedule(() -> { if (running.isAlive()) running.destroyForcibly(); }, STOP_SECONDS, TimeUnit.SECONDS);
    }

    /** When the game closes: waits until the world is saved. */
    public void shutdown() {
        Process running = process;
        stop();
        if (running == null) return;
        try {
            if (!running.waitFor(STOP_SECONDS, TimeUnit.SECONDS)) running.destroyForcibly();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        closePort();
    }

    void setInvitedOnly(boolean on) {
        settings.invitedOnly.set(on);
        if (state == State.RUNNING) command(on ? "whitelist on" : "whitelist off");
    }

    boolean invite(String name) {
        if (!settings.invite(name)) return false;
        if (state == State.RUNNING) command("whitelist add " + name);
        return true;
    }

    void uninvite(String name) {
        settings.uninvite(name);
        if (state != State.RUNNING) return;
        command("whitelist remove " + name);
        if (settings.invitedOnly.on()) command("kick " + name);
    }

    /** Asks the router to forward the port. Needs UPnP, which many routers offer and some people switch off. */
    synchronized void openToInternet() {
        if (state != State.RUNNING || reach == Reach.OPENING || reach == Reach.PUBLIC) return;
        reach = Reach.OPENING;
        reachProblem = "";
        Tasks.network().execute(() -> {
            PortMapper found = null;
            try {
                found = PortMapper.discover(4000);
                found.open(port, "Pulse Client server");
                String address = found.externalAddress();
                if (!PortMapper.isPublic(address)) {
                    found.close();
                    blocked("Your internet provider shares one address between several customers, so nobody can reach you from outside. Ask it for a public IPv4 address");
                    return;
                }
                opened(found, address);
            } catch (PortMappingException e) {
                if (found != null) found.close();
                LOG.info("No port forwarding: {} {}", e.reason(), e.getMessage());
                blocked(explain(e.reason()));
            }
        });
    }

    private String explain(PortMappingException.Reason reason) {
        String byHand = "forward TCP port " + port + " to " + localAddress.replaceFirst(":\\d+$", "") + " in its settings";
        switch (reason) {
            case NO_ROUTER: return "Your router does not answer. Switch on UPnP in its settings, or " + byHand;
            case PORT_TAKEN: return "Your router already forwards port " + port + ", perhaps to another computer. Choose another port";
            default: return "Your router refused. Allow UPnP port forwarding, or " + byHand;
        }
    }

    private synchronized void opened(PortMapper found, String address) {
        // Stopped or switched back in the meantime.
        if (state != State.RUNNING || reach != Reach.OPENING) {
            found.close();
            return;
        }
        mapper = found;
        publicAddress = withPort(address);
        reach = Reach.PUBLIC;
        renewal = Tasks.network().scheduleWithFixedDelay(() -> {
            try {
                found.renew();
            } catch (PortMappingException e) {
                LOG.info("The router ended the forwarding: {}", e.getMessage());
                closePort();
                blocked("Your router ended the forwarding");
            }
        }, RENEW_MINUTES, RENEW_MINUTES, TimeUnit.MINUTES);
    }

    private synchronized void blocked(String reason) {
        if (state != State.RUNNING) return;
        reachProblem = reason;
        reach = Reach.BLOCKED;
    }

    void closeToInternet() {
        reach = Reach.PRIVATE;
        Tasks.network().execute(this::closePort);
    }

    private synchronized void closePort() {
        if (renewal != null) renewal.cancel(false);
        if (mapper != null) mapper.close();
        renewal = null;
        mapper = null;
        publicAddress = "";
        reach = Reach.PRIVATE;
    }
}
