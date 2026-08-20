package com.pluginhome;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class ClanTabCompleter implements TabCompleter
{
    private static final List<String> SUBCOMANDOS = Arrays.asList
    (
        "crear", "disolver", "invitar", "aceptar", "salir", "expulsar", "info", "lista", "ascender", "degradar", "descripcion", "etiqueta", "alianza", "aceptaralianza", "romperalianza", "guerra", "paz", "aceptarpaz", "menu", "transferir"
    );

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args)
    {
        if (!(sender instanceof Player))
        {
            return Collections.emptyList();
        }

        Player jugador = (Player) sender;
        List<String> sugerencias = new ArrayList<>();

        if (command.getName().equalsIgnoreCase("ca"))
        {
            if (args.length == 1)
            {
                Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());
                if (clan != null)
                {
                    for (String nombreAliado : clan.getAlianzas())
                    {
                        Clan aliado = ClanManager.getClan(nombreAliado);
                        if (aliado != null)
                        {
                            sugerencias.add(aliado.getEtiqueta());
                        }
                    }
                }

                return StringUtil.copyPartialMatches(args[0], sugerencias, new ArrayList<>());
            }

            return Collections.emptyList();
        }

        if (command.getName().equalsIgnoreCase("cc"))
        {
            return Collections.emptyList();
        }

        if (command.getName().equalsIgnoreCase("clan"))
        {
            if (args.length == 1)
            {
                return StringUtil.copyPartialMatches(args[0], SUBCOMANDOS, new ArrayList<>());
            }

            if (args.length == 2)
            {
                String subComando = args[0].toLowerCase();
                Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

                switch (subComando)
                {
                    case "invitar":

                        for (Player p : Bukkit.getOnlinePlayers())
                        {
                            if (!ClanManager.jugadorTieneClan(p.getUniqueId()))
                            {
                                sugerencias.add(p.getName());
                            }
                        }

                        break;

                    case "expulsar":
                    case "ascender":
                    case "degradar":
                    case "transferir":

                        if (clan != null)
                        {
                            for (UUID uuid : clan.getMiembros().keySet())
                            {
                                Player miembro = Bukkit.getPlayer(uuid);
                                if (miembro != null && !miembro.getUniqueId().equals(jugador.getUniqueId()))
                                {
                                    sugerencias.add(miembro.getName());
                                }
                                else if (miembro == null)
                                {
                                    String nombreOffline = Bukkit.getOfflinePlayer(uuid).getName();
                                    if (nombreOffline != null) sugerencias.add(nombreOffline);
                                }
                            }
                        }

                        break;

                    case "info":

                        for (Clan c : ClanManager.getClanes().values())
                        {
                            sugerencias.add(c.getNombre());
                            sugerencias.add(c.getEtiqueta());
                        }

                        break;

                    case "alianza":
                    case "guerra":

                        for (Clan c : ClanManager.getClanes().values())
                        {
                            if (clan == null || !c.getNombre().equalsIgnoreCase(clan.getNombre()))
                            {
                                sugerencias.add(c.getNombre());
                            }
                        }

                        break;

                    case "romperalianza":

                        if (clan != null)
                        {
                            sugerencias.addAll(clan.getAlianzas());
                        }

                        break;

                    case "paz":

                        if (clan != null)
                        {
                            sugerencias.addAll(clan.getGuerras());
                        }

                        break;

                    default:
                        break;
                }

                return StringUtil.copyPartialMatches(args[1], sugerencias, new ArrayList<>());
            }
        }

        return Collections.emptyList();
    }
}