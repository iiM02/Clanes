package com.pluginhome;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class ClanGUIListener implements Listener
{
    @EventHandler
    public void onInventoryClick(InventoryClickEvent e)
    {
        if(!(e.getWhoClicked() instanceof Player)) return;

        Player jugador = (Player) e.getWhoClicked();
        String titulo = e.getView().getTitle();

        if(!titulo.contains("§6[") || !titulo.contains("§e")) return;

        e.setCancelled(true);

        if(e.getCurrentItem() == null) return;

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());
        if(clan == null) return;

        Rango rango = clan.getRango(jugador.getUniqueId());

        if(e.getSlot() == 7)
        {
            if(rango != Rango.LIDER && rango != Rango.COFUNDADOR)
            {
                jugador.sendMessage("§cNecesitas ser Cofundador o Líder para cambiar el fuego amigo.");
                return;
            }

            clan.setFuegoAmigoClan(!clan.isFuegoAmigoClan());
            ClanManager.guardarClanes();
            jugador.sendMessage("§aFuego amigo del clan " + (clan.isFuegoAmigoClan() ? "§aactivado" : "§cdesactivado") + "§a.");
            jugador.getOpenInventory().getTopInventory().setItem(7, ClanGUI.crearBotonFuegoAmigo(clan));
        }

        if(e.getSlot() == 8)
        {
            if(rango != Rango.LIDER && rango != Rango.COFUNDADOR)
            {
                jugador.sendMessage("§cNecesitas ser Cofundador o Líder para cambiar el fuego amigo de aliados.");
                return;
            }

            clan.setFuegoAmigoAliados(!clan.isFuegoAmigoAliados());
            ClanManager.guardarClanes();
            jugador.sendMessage("§aFuego amigo de aliados " + (clan.isFuegoAmigoAliados() ? "§aactivado" : "§cdesactivado") + "§a.");
            jugador.getOpenInventory().getTopInventory().setItem(8, ClanGUI.crearBotonFuegoAmigoAliados(clan));
        }
    }
}