package dev.pulse.client.event;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Delivers events to listeners by the exact class of the event. Lists are replaced, never changed, so listeners may unregister while called. */
public final class EventBus {
    public static final EventBus INSTANCE = new EventBus();

    private record Listener(Object owner, MethodHandle method, EventPriority priority) { }

    private final Map<Class<?>, List<Listener>> listeners = new ConcurrentHashMap<>();

    public synchronized void register(Object owner) {
        for (Method method : owner.getClass().getMethods()) {
            SubscribeEvent mark = method.getAnnotation(SubscribeEvent.class);
            if (mark == null) continue;
            try {
                method.setAccessible(true);
                MethodHandle handle = MethodHandles.lookup().unreflect(method).bindTo(owner);
                List<Listener> list = new ArrayList<>(listeners.getOrDefault(method.getParameterTypes()[0], List.of()));
                list.add(new Listener(owner, handle, mark.priority()));
                list.sort(Comparator.comparing(Listener::priority));
                listeners.put(method.getParameterTypes()[0], List.copyOf(list));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    public synchronized void unregister(Object owner) {
        listeners.replaceAll((type, list) -> list.stream().filter(listener -> listener.owner() != owner).toList());
    }

    public boolean hasListeners(Class<? extends Event> type) { return !listeners.getOrDefault(type, List.of()).isEmpty(); }

    /** @return the event, for reading what listeners changed */
    public <T extends Event> T post(T event) {
        for (Listener listener : listeners.getOrDefault(event.getClass(), List.of())) {
            try {
                listener.method().invoke(event);
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable e) {
                throw new IllegalStateException(e);
            }
        }
        return event;
    }
}
