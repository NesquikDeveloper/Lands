package com.minecraft.lands.core.bukkit.listener.handler;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.event.IgnoreEvent;
import com.minecraft.lands.core.util.Util;
import com.minecraft.lands.core.util.list.loader.ClassLoader;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.logging.Level;

@RequiredArgsConstructor
public class ListenerHandler {

    private final BukkitCore bukkit;

    public void handle(String path) {
        Instant now = Instant.now();

        int loaded = 0;

        Lands.getLogger().info("Registrando eventos...");

        for (Class<?> listenerClass : ClassLoader.getClassesForPackage(bukkit, path)) {
            if (Listener.class.isAssignableFrom(listenerClass)) {
                if (listenerClass.isAnnotationPresent(IgnoreEvent.class)) continue;

                try {
                    Listener listener = (Listener) listenerClass.newInstance();

                    bukkit.getServer().getPluginManager().registerEvents(listener, bukkit);

                    for (Method method : listenerClass.getMethods()) {
                        if (method.isAnnotationPresent(EventHandler.class))
                            loaded++;
                    }

                } catch (Exception e) {
                    Lands.getLogger().log(Level.SEVERE, "Não foi possível registrar o evento " + listenerClass.getSimpleName(), e);
                }
            }
        }

        if (loaded > 0)
            Lands.getLogger().info("Registro de eventos concluído. (Total de eventos registrados: " + loaded + " em " + Util.formatInstant(now) + ")");
    }
}
