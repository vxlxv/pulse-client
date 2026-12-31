# Hosting your own server

Pulse menu > **Servers** > My server. The server runs on your computer, for the Minecraft version you are playing, and stops when you close the game. The world stays in `pulse/server` in the game folder.

1. Press **Accept and start**. This accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA). Pulse downloads the official server from Mojang once.
2. Press **Join**. You are the operator and can use every command, also in the console on the page.
3. Invite your friends by their Minecraft names. While "Only invited players can join" is on, nobody else gets in.

Players in your home network use the address shown on the page.

## Making it public

**Make public** asks your router to forward the port, and shows the address for your friends. Making the server private, stopping it or closing the game takes that back. After a crash the router ends it within an hour. Some old routers only know forwardings without an end; those stay until you make a server public and private again, or remove them in the router.

It works if

- UPnP port forwarding is allowed in the router. Many routers have it switched off, and a FritzBox allows it for each computer separately.
- your connection has a public IPv4 address. With many cable, fibre and mobile connections several customers share one (DS-Lite, CGNAT), and then nobody can reach you from outside.
- the Windows firewall lets Java through. Windows asks when the server starts for the first time.

Without UPnP you can forward the TCP port to your computer in the router's settings. The page shows which.

## Before you do it

- Everybody you give the address to learns your home IP address. That tells roughly where you live, and allows overloading your connection. Give it only to people you trust.
- Pulse has no public list of servers. Only people who know the address find yours, but programs search the internet for open servers. Leave "Only invited players can join" on.
- Every player is checked with Mojang, so nobody can join under someone else's name. Pulse does not let you switch that off.
- The 1.8.9 server is from 2015. Pulse starts it with Mojang's protection against Log4Shell, but it gets no other security updates. For a public server a newer version is the better choice.
- The server needs memory of its own, 2 GB by default, besides the game.
