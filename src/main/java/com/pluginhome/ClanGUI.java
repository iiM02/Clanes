package com.pluginhome;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import java.text.SimpleDateFormat;
import java.util.*;

public class ClanGUI 
{
    private static final SimpleDateFormat FECHA = new SimpleDateFormat("dd/MM/yyyy");

    public static void abrir(Player jugador, Clan clan)
    {
        Inventory gui = Bukkit.createInventory(null, 54, "§6[" + clan.getEtiqueta() + "] §e" + clan.getNombre());

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName("§6§l🏰 " + clan.getNombre() + " [" + clan.getEtiqueta() + "]");
        List<String> infoLore = new ArrayList<>();
        infoLore.add("§7Descripción: §f" + clan.getDescripcion());
        infoLore.add("§7Nivel: §e" + clan.getNivel());
        String expTexto = clan.getNivel() == 5 ? "§aNivel máximo" : "§e" + clan.getExp() + "§7/§e" + clan.getExpNecesaria();
        infoLore.add("§7EXP: " + expTexto);
        infoLore.add("§7Bajas: §e⚔ " + clan.getBajas());
        infoLore.add("§7Miembros: §e" + clan.getTotalMiembros() + "§7/§e" + clan.getMiembrosMaximos());
        infoMeta.setLore(infoLore);
        info.setItemMeta(infoMeta);
        gui.setItem(0, info);

        boolean fuegoAmigoClan = clan.isFuegoAmigoClan();
        ItemStack fuegoClan = new ItemStack(fuegoAmigoClan ? Material.FIRE_CHARGE : Material.SNOWBALL);
        ItemMeta fuegoMetaClan = fuegoClan.getItemMeta();
        fuegoMetaClan.setDisplayName(fuegoAmigoClan ? "§a🔥 Fuego Amigo Clan: ACTIVADO" : "§c🔥 Fuego Amigo Clan: DESACTIVADO");
        List<String> fuegoLoreClan = new ArrayList<>();
        fuegoLoreClan.add("§7Click para " + (fuegoAmigoClan ? "§cdesactivar" : "§aactivar"));
        fuegoLoreClan.add("");
        fuegoLoreClan.add("§7Solo Líder y Cofundador pueden cambiarlo.");
        fuegoMetaClan.setLore(fuegoLoreClan);
        fuegoClan.setItemMeta(fuegoMetaClan);
        gui.setItem(7, fuegoClan);

        boolean fuegoAmigoAliados = clan.isFuegoAmigoAliados();
        ItemStack fuegoAliados = new ItemStack(fuegoAmigoAliados ? Material.FIRE_CHARGE : Material.SNOWBALL);
        ItemMeta fuegoMetaAliados = fuegoAliados.getItemMeta();
        fuegoMetaAliados.setDisplayName(fuegoAmigoAliados ? "§a🤝 Fuego Amigo Aliados: ACTIVADO" : "§c🤝 Fuego Amigo Aliados: DESACTIVADO");
        List<String> fuegoLoreAliados = new ArrayList<>();
        fuegoLoreAliados.add("§7Click para " + (fuegoAmigoAliados ? "§cdesactivar" : "§aactivar"));
        fuegoLoreAliados.add("");
        fuegoLoreAliados.add("§7Solo Líder y Cofundador pueden cambiarlo.");
        fuegoMetaAliados.setLore(fuegoLoreAliados);
        fuegoAliados.setItemMeta(fuegoMetaAliados);
        gui.setItem(8, fuegoAliados);

        ItemStack separador = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta sepMeta = separador.getItemMeta();
        sepMeta.setDisplayName("§r");
        separador.setItemMeta(sepMeta);
        for(int i = 9; i < 18; i++) gui.setItem(i, separador);

        int slot = 18;
        for(Map.Entry<UUID, Rango> entry : clan.getMiembros().entrySet())
        {
            if(slot > 44) break;

            UUID uuid = entry.getKey();
            Rango rango = entry.getValue();

            ItemStack cabeza = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullMeta = (SkullMeta) cabeza.getItemMeta();

            Player miembroOnline = Bukkit.getPlayer(uuid);
            String nombreMiembro = miembroOnline != null ? miembroOnline.getName() : Bukkit.getOfflinePlayer(uuid).getName();
            if (nombreMiembro == null) nombreMiembro = uuid.toString().substring(0, 8);

            skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(uuid));
            skullMeta.setDisplayName((miembroOnline != null ? "§a" : "§7") + rango.getSimbolo() + " " + nombreMiembro);

            List<String> lore = new ArrayList<>();
            lore.add("§7Rango: §e" + rango.getSimbolo() + " " + rango.getNombre());
            lore.add("§7Estado: " + (miembroOnline != null ? "§aEn línea" : "§7Desconectado"));

            Long fechaUnion = clan.getFechasUnion().get(uuid);
            if (fechaUnion != null) {
                lore.add("§7Se unió: §e" + FECHA.format(new Date(fechaUnion)));
            }

            Long ultimaConexion = clan.getUltimasConexiones().get(uuid);
            if (ultimaConexion != null) {
                lore.add("§7Última conexión: §e" + FECHA.format(new Date(ultimaConexion)));
            } else {
                lore.add("§7Última conexión: §eActualmente en línea");
            }

            lore.add("§7Kills: §e⚔ " + clan.getKills(uuid));

            skullMeta.setLore(lore);
            cabeza.setItemMeta(skullMeta);
            gui.setItem(slot, cabeza);
            slot++;
        }

        for (int i = 45; i < 54; i++) gui.setItem(i, separador);

        int slotAlianza = 45;
        if(clan.getAlianzas().isEmpty())
        {
            ItemStack sinAlianzas = new ItemStack(Material.WHITE_BANNER);
            ItemMeta meta = sinAlianzas.getItemMeta();
            meta.setDisplayName("§a🤝 Alianzas");
            meta.setLore(Collections.singletonList("§7Sin alianzas"));
            sinAlianzas.setItemMeta(meta);
            gui.setItem(slotAlianza, sinAlianzas);
        } else {
            for(String aliado : clan.getAlianzas())
            {
                if(slotAlianza > 49) break;
                Clan clanAliado = ClanManager.getClan(aliado);
                ItemStack item = new ItemStack(Material.LIME_BANNER);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName("§a🤝 [" + (clanAliado != null ? clanAliado.getEtiqueta() : "??") + "] " + aliado);
                List<String> aLore = new ArrayList<>();
                if(clanAliado != null)
                {
                    aLore.add("§7Nivel: §e" + clanAliado.getNivel());
                    aLore.add("§7Miembros: §e" + clanAliado.getTotalMiembros());
                }
                meta.setLore(aLore);
                item.setItemMeta(meta);
                gui.setItem(slotAlianza, item);
                slotAlianza++;
            }
        }

        int slotGuerra = 50;

        if(clan.getGuerras().isEmpty())
        {
            ItemStack sinGuerras = new ItemStack(Material.GRAY_BANNER);
            ItemMeta meta = sinGuerras.getItemMeta();
            meta.setDisplayName("§c⚔ Guerras");
            meta.setLore(Collections.singletonList("§7Sin guerras activas"));
            sinGuerras.setItemMeta(meta);
            gui.setItem(slotGuerra, sinGuerras);
        } else {
            for(String enemigo : clan.getGuerras())
            {
                if(slotGuerra > 53) break;
                Clan clanEnemigo = ClanManager.getClan(enemigo);
                ItemStack item = new ItemStack(Material.RED_BANNER);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName("§c⚔ [" + (clanEnemigo != null ? clanEnemigo.getEtiqueta() : "??") + "] " + enemigo);
                List<String> gLore = new ArrayList<>();
                if(clanEnemigo != null)
                {
                    gLore.add("§7Nivel: §e" + clanEnemigo.getNivel());
                    gLore.add("§7Miembros: §e" + clanEnemigo.getTotalMiembros());
                }
                meta.setLore(gLore);
                item.setItemMeta(meta);
                gui.setItem(slotGuerra, item);
                slotGuerra++;
            }
        }

        jugador.openInventory(gui);
    }

    public static ItemStack crearBotonFuegoAmigo(Clan clan)
    {
        boolean fuegoAmigoClan = clan.isFuegoAmigoClan();
        ItemStack fuegoClan = new ItemStack(fuegoAmigoClan ? Material.FIRE_CHARGE : Material.SNOWBALL);
        ItemMeta fuegoMetaClan = fuegoClan.getItemMeta();
        fuegoMetaClan.setDisplayName(fuegoAmigoClan ? "§a🔥 Fuego Amigo Clan: ACTIVADO" : "§c🔥 Fuego Amigo Clan: DESACTIVADO");
        List<String> fuegoLoreClan = new ArrayList<>();
        fuegoLoreClan.add("§7Click para " + (fuegoAmigoClan ? "§cdesactivar" : "§aactivar"));
        fuegoLoreClan.add("");
        fuegoLoreClan.add("§7Solo Líder y Cofundador pueden cambiarlo.");
        fuegoMetaClan.setLore(fuegoLoreClan);
        fuegoClan.setItemMeta(fuegoMetaClan);
        return fuegoClan;
    }

    public static ItemStack crearBotonFuegoAmigoAliados(Clan clan)
    {
        boolean fuegoAmigoAliados = clan.isFuegoAmigoAliados();
        ItemStack fuegoAliados = new ItemStack(fuegoAmigoAliados ? Material.FIRE_CHARGE : Material.SNOWBALL);
        ItemMeta fuegoMetaAliados = fuegoAliados.getItemMeta();
        fuegoMetaAliados.setDisplayName(fuegoAmigoAliados ? "§a🤝 Fuego Amigo Aliados: ACTIVADO" : "§c🤝 Fuego Amigo Aliados: DESACTIVADO");
        List<String> fuegoLoreAliados = new ArrayList<>();
        fuegoLoreAliados.add("§7Click para " + (fuegoAmigoAliados ? "§cdesactivar" : "§aactivar"));
        fuegoLoreAliados.add("");
        fuegoLoreAliados.add("§7Solo Líder y Cofundador pueden cambiarlo.");
        fuegoMetaAliados.setLore(fuegoLoreAliados);
        fuegoAliados.setItemMeta(fuegoMetaAliados);
        return fuegoAliados;
    }
}