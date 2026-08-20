package com.pluginhome;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.entity.Player;

public class ClanChatListener implements Listener
{
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerChat(AsyncPlayerChatEvent e)
    {
        Player jugador = e.getPlayer();
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null) return;

        Rango rango = clan.getRango(jugador.getUniqueId());

         String formato = "§e[" + clan.getEtiqueta() + "] " 
            + rango.getSimbolo() + " §f" + jugador.getName() 
            + "§7: §f%2$s";

        e.setFormat(formato);
    }
}