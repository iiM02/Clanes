package com.pluginhome;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.UUID;

public class ClanChatCommand implements CommandExecutor
{
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args)
    {
        if (!(sender instanceof Player))
        {
            sender.sendMessage("§cEste comando solo puede ser ejecutado por un jugador.");
            return true;
        }

        Player jugador = (Player) sender;

        if (command.getName().equalsIgnoreCase("cc"))
        {
            return manejarChatClan(jugador, args);
        }

        if (command.getName().equalsIgnoreCase("ca"))
        {
            return manejarChatAliado(jugador, args);
        }

        return false;
    }

    private boolean manejarChatClan(Player emisor, String[] args)
    {
        if (args.length == 0)
        {
            emisor.sendMessage("§cUso correcto: /cc <mensaje>");
            return true;
        }

        Clan clan = ClanManager.getClanDeJugador(emisor.getUniqueId());
        if (clan == null)
        {
            emisor.sendMessage("§cNo perteneces a ningún clan.");
            return true;
        }

        StringBuilder builder = new StringBuilder();

        for (String arg : args)
        {
            builder.append(arg).append(" ");
        }

        String mensaje = builder.toString().trim();

        String mensajeFormateado = "§8[§cCC§8] §8[§e" + clan.getEtiqueta() + "§8] §f" 
                                 + emisor.getName() + "§7: §e" + mensaje;

        for (UUID uuid : clan.getMiembros().keySet())
        {
            Player miembro = Bukkit.getPlayer(uuid);
            if (miembro != null && miembro.isOnline())
            {
                miembro.sendMessage(mensajeFormateado);
            }
        }

        return true;
    }

    private boolean manejarChatAliado(Player emisor, String[] args)
    {
        if (args.length < 2)
        {
            emisor.sendMessage("§cUso correcto: /ca <etiqueta_aliado> <mensaje>");
            return true;
        }

        Clan clanEmisor = ClanManager.getClanDeJugador(emisor.getUniqueId());
        if (clanEmisor == null)
        {
            emisor.sendMessage("§cNo perteneces a ningún clan.");
            return true;
        }

        String etiquetaObjetivo = args[0];

        Clan clanAliado = null;

        for (Clan c : ClanManager.getClanes().values())
        {
            if (c.getEtiqueta().equalsIgnoreCase(etiquetaObjetivo))
            {
                clanAliado = c;
                break;
            }
        }

        if (clanAliado == null)
        {
            emisor.sendMessage("§cEl clan con etiqueta §e" + etiquetaObjetivo + " §cno existe.");
            return true;
        }

        boolean esAliado = false;

        for (String alianza : clanEmisor.getAlianzas())
        {
            if (alianza.equalsIgnoreCase(clanAliado.getNombre()) || alianza.equalsIgnoreCase(clanAliado.getEtiqueta()))
            {
                esAliado = true;
                break;
            }
        }

        if (!esAliado)
        {
            emisor.sendMessage("§cEl clan §e" + clanAliado.getNombre() + " §cno es aliado de tu clan.");
            return true;
        }

        StringBuilder builder = new StringBuilder();
        
        for (int i = 1; i < args.length; i++)
        {
            builder.append(args[i]).append(" ");
        }

        String mensaje = builder.toString().trim();

        String mensajeFormateado = "§8[§bCA§8] §8[§a" + clanEmisor.getEtiqueta() + " §7-> §a" + clanAliado.getEtiqueta() + "§8] §f" 
                                 + emisor.getName() + "§7: §b" + mensaje;

        for (UUID uuid : clanEmisor.getMiembros().keySet())
        {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline())
            {
                p.sendMessage(mensajeFormateado);
            }
        }

        for (UUID uuid : clanAliado.getMiembros().keySet())
        {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline())
            {
                p.sendMessage(mensajeFormateado);
            }
        }

        return true;
    }
}