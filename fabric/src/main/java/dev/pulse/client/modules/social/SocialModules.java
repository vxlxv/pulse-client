package dev.pulse.client.modules.social;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.ModuleManager;
import dev.pulse.client.service.Tasks;
import net.minecraft.client.Minecraft;

public final class SocialModules {
    private static FriendsStore friends;

    private SocialModules() { }

    public static FriendsStore friends() { return friends; }

    public static void register(ModuleManager modules) {
        friends = new FriendsStore(Minecraft.getInstance().gameDirectory.toPath().resolve("pulse/friends.json"), Tasks.io());
        modules.register(new StreamMode());
        modules.register(new FriendNotifications());
        modules.register(new TabListModule());
        PulseClient.pages().add(new FriendsPage());
    }
}
