package com.pluginhome;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.UUID;

public class ClanCommand implements CommandExecutor
{
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args)
    {
        if(!(sender instanceof Player))
        {
            sender.sendMessage("Solo los jugadores pueden usar este comando.");
            return true;
        }

        Player jugador = (Player) sender;

        if(!jugador.hasPermission("clanes.usar"))
        {
            jugador.sendMessage("§cNo tienes permiso para usar este comando.");
            return true;
        }

        if(args.length == 0)
        {
            enviarAyuda(jugador);
            return true;
        }

        switch(args[0].toLowerCase())
        {
            case "crear":
                manejarCrear(jugador, args);
                break;
            case "disolver":
                manejarDisolver(jugador);
                break;
            case "invitar":
                manejarInvitar(jugador, args);
                break;
            case "aceptar":
                manejarAceptar(jugador);
                break;
            case "salir":
                manejarSalir(jugador);
                break;
            case "expulsar":
                manejarExpulsar(jugador, args);
                break;
            case "info":
                manejarInfo(jugador, args);
                break;
            case "lista":
                manejarLista(jugador);
                break;
            case "ascender":
                manejarAscender(jugador, args);
                break;
            case "degradar":
                manejarDegradar(jugador, args);
                break;
            case "descripcion":
                manejarDescripcion(jugador, args);
                break;
            case "etiqueta":
                manejarEtiqueta(jugador, args);
                break;
            case "alianza":
                manejarAlianza(jugador, args);
                break;
            case "aceptaralianza":
                manejarAceptarAlianza(jugador);
                break;
            case "romperalianza":
                manejarRomperAlianza(jugador, args);
                break;
            case "guerra":
                manejarGuerra(jugador, args);
                break;
            case "paz":
                manejarPaz(jugador, args);
                break;
            case "aceptarpaz":
                manejarAceptarPaz(jugador);
                break;
            case "menu":
                manejarMenu(jugador);
                break;
            case "transferir":
                manejarTransferir(jugador, args);
                break;
            default: 
                enviarAyuda(jugador);
                break;
        }

        return true;
    }

    private void enviarAyuda(Player jugador)
    {
        jugador.sendMessage("§6§l━━━ Comandos de Clanes ━━━");
        jugador.sendMessage("§e/clan crear <nombre> <etiqueta>");
        jugador.sendMessage("§e/clan disolver");
        jugador.sendMessage("§e/clan invitar <jugador>");
        jugador.sendMessage("§e/clan aceptar");
        jugador.sendMessage("§e/clan salir");
        jugador.sendMessage("§e/clan expulsar <jugador>");
        jugador.sendMessage("§e/clan ascender <jugador>");
        jugador.sendMessage("§e/clan degradar <jugador>");
        jugador.sendMessage("§e/clan descripcion <texto>");
        jugador.sendMessage("§e/clan etiqueta <etiqueta>");
        jugador.sendMessage("§e/clan info [clan]");
        jugador.sendMessage("§e/clan lista");
        jugador.sendMessage("§e/clan alianza <clan>");
        jugador.sendMessage("§e/clan aceptaralianza");
        jugador.sendMessage("§e/clan romperalianza <clan>");
        jugador.sendMessage("§e/clan guerra <clan>");
        jugador.sendMessage("§e/clan paz <clan>");
        jugador.sendMessage("§e/clan aceptarpaz");
        jugador.sendMessage("§e/clan menu");
        jugador.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void notificarClan(Clan clan, String mensaje, UUID excluir)
    {
        for(UUID uuid : clan.getMiembros().keySet())
        {
            if(uuid.equals(excluir)) continue;
            Player p = Bukkit.getPlayer(uuid);
            if(p != null) p.sendMessage(mensaje);
        }
    }

    private void manejarCrear(Player jugador, String[] args)
    {
        if(args.length < 3)
        {
            jugador.sendMessage("§cUso: /clan crear <nombre> <etiqueta>");
            return;
        }

        if(ClanManager.jugadorTieneClan(jugador.getUniqueId()))
        {
            jugador.sendMessage("§cYa perteneces a un clan.");
            return;
        }

        String nombre = args[1];
        String etiqueta = args[2];

        if(etiqueta.length() != 2)
        {
            jugador.sendMessage("§cLa etiqueta del clan debe tener exactamente 2 caracteres.");
            return;
        }

        if(!etiqueta.matches("[a-zA-Z0-9]+"))
        {
            jugador.sendMessage("§cla etiqueta solo puede contener letras y números.");
            return;
        }

        if(!nombre.matches("[a-zA-Z0-9_]{3,16}"))
        {
            jugador.sendMessage("§cNombre inválido. Usa letras, números o guion bajo (3-16 caracteres).");
            return;
        }

        if(ClanManager.existeClan(nombre))
        {
            jugador.sendMessage("§cYa existe un clan con ese nombre.");
            return;
        }

        if(ClanManager.existeEtiqueta(etiqueta))
        {
            jugador.sendMessage("§cYa existe un clan con esa etiqueta.");
            return;
        }

        ClanManager.crearClan(nombre, etiqueta, jugador.getUniqueId());
        jugador.sendMessage("§a¡Clan §e" + nombre + " §a[" + etiqueta.toUpperCase() + "] §acreado! Eres el líder. 👑");
    }

    private void manejarDisolver(Player jugador) 
    {
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        if(!clan.getLider().equals(jugador.getUniqueId()))
        {
            jugador.sendMessage("§cSolo el líder puede disolver el clan.");
            return;
        }

        notificarClan(clan, "§cEl clan §e" + clan.getNombre() + " §cha sido disuelto.", jugador.getUniqueId());
        ClanManager.disolverClan(clan.getNombre());
        jugador.sendMessage("§aHas disuelto el clan.");
    }

    private void manejarInvitar(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan invitar <jugador>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rango = clan.getRango(jugador.getUniqueId());
        if(rango != Rango.LIDER && rango != Rango.COFUNDADOR && rango != Rango.OFICIAL)
        {
            jugador.sendMessage("§cNecesitas ser Oficial o superior para invitar jugadores.");
            return;
        }

        if (clan.getTotalMiembros() >= clan.getMiembrosMaximos()) 
        {
            jugador.sendMessage("§cEl clan está lleno. §e(" + clan.getTotalMiembros() + "/" + clan.getMiembrosMaximos() + ")");
            return;
        }

        Player objetivo = Bukkit.getPlayer(args[1]);

        if(objetivo == null)
        {
            jugador.sendMessage("§cEl jugador §e" + args[1] + " §cno está en línea.");
            return;
        }

        if(ClanManager.jugadorTieneClan(objetivo.getUniqueId()))
        {
            jugador.sendMessage("§e" + objetivo.getName() + " §cya pertenece a un clan.");
            return;
        }

        if(ClanManager.tieneInvitacion(objetivo.getUniqueId()))
        {
            jugador.sendMessage("§e" + objetivo.getName() + " §cya tiene una invitación pendiente.");
            return;
        }

        ClanManager.agregarInvitacion(objetivo.getUniqueId(), clan.getNombre());
        jugador.sendMessage("§aInvitación enviada a §e" + objetivo.getName() + "§a.");
        objetivo.sendMessage("§e" + jugador.getName() + " §ate ha invitado al clan §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + "§7. Usa §a/clan aceptar §7para unirte.");

        Bukkit.getScheduler().runTaskLater(Clanes.getInstancia(), () -> {
            if(ClanManager.tieneInvitacion(objetivo.getUniqueId()))
            {
                ClanManager.removerInvitacion(objetivo.getUniqueId());
                objetivo.sendMessage("§cLa invitación al clan §e" + clan.getNombre() + " §cha expirado.");
            }
        }, 1200L);
    }

    private void manejarAceptar(Player jugador) 
    {
        if(!ClanManager.tieneInvitacion(jugador.getUniqueId()))
        {
            jugador.sendMessage("§cNo tienes ninguna invitación pendiente.");
            return;
        }

        String nombreClan = ClanManager.getInvitacion(jugador.getUniqueId());
        Clan clan = ClanManager.getClan(nombreClan);

        if(clan == null)
        {
            jugador.sendMessage("§cEl clan ya no existe.");
            ClanManager.removerInvitacion(jugador.getUniqueId());
            return;
        }

        if(clan.getTotalMiembros() >= clan.getMiembrosMaximos())
        {
            jugador.sendMessage("§cEl clan está lleno.");
            ClanManager.removerInvitacion(jugador.getUniqueId());
            return;
        }

        ClanManager.removerInvitacion(jugador.getUniqueId());
        ClanManager.agregarMiembro(nombreClan, jugador.getUniqueId());

        jugador.sendMessage("§a¡Te has unido al clan §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + "§a!");
        notificarClan(clan, "§e" + jugador.getName() + " §ase ha unido al clan. 🛡️", jugador.getUniqueId());
    }

    private void manejarSalir(Player jugador) 
    {
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        if(clan.getLider().equals(jugador.getUniqueId()))
        {
            jugador.sendMessage("§cEres el líder. Transfiere el liderazgo primero con §e/clan ascender <jugador> §co disuelve el clan con §e/clan disolver§c.");
            return;
        }

         notificarClan(clan, "§e" + jugador.getName() + " §aha salido del clan.", jugador.getUniqueId());
        ClanManager.removerMiembro(clan.getNombre(), jugador.getUniqueId());
        jugador.sendMessage("§aHas salido del clan §e" + clan.getNombre() + "§a.");
    }

    private void manejarExpulsar(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan expulsar <jugador>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rangoJugador = clan.getRango(jugador.getUniqueId());

        if(rangoJugador != Rango.LIDER && rangoJugador != Rango.COFUNDADOR && rangoJugador != Rango.OFICIAL)
        {
            jugador.sendMessage("§cNecesitas ser Oficial o superior para expulsar miembros.");
            return;
        }

        OfflinePlayer objetivo = Bukkit.getOfflinePlayer(args[1]);

        if(!clan.esMiembro(objetivo.getUniqueId()))
        {
            jugador.sendMessage("§cEl jugador §e" + args[1] + " §cno pertenece a tu clan.");
            return;
        }

        if(clan.getLider().equals(objetivo.getUniqueId()))
        {
            jugador.sendMessage("§cNo puedes expulsar al líder.");
            return;
        }

        Rango rangoObjetivo = clan.getRango(objetivo.getUniqueId());

        if(rangoJugador == Rango.OFICIAL && (rangoObjetivo == Rango.OFICIAL || rangoObjetivo == Rango.COFUNDADOR)) 
        {
            jugador.sendMessage("§cNo puedes expulsar a alguien de mayor o igual rango.");
            return;
        }

        ClanManager.removerMiembro(clan.getNombre(), objetivo.getUniqueId());

        String nombreObjetivo = objetivo.getName() != null ? objetivo.getName() : args[1];
        jugador.sendMessage("§aHas expulsado a §e" + nombreObjetivo + " §adel clan.");

        if(objetivo.isOnline() && objetivo.getPlayer() != null)
        {
            objetivo.getPlayer().sendMessage("§cHas sido expulsado del clan §e" + clan.getNombre() + "§c.");
        }

        notificarClan(clan, "§e" + objetivo.getName() + " §aha sido expulsado del clan.", objetivo.getUniqueId());
    }   

    private void manejarInfo(Player jugador, String[] args) 
    {
        Clan clan;

        if(args.length >= 2)
        {
            clan = null;
            for(Clan c : ClanManager.getClanes().values())
            {
                if(c.getEtiqueta().equalsIgnoreCase(args[1]))
                {
                    clan = c;
                    break;
                }
            }

            if(clan == null) clan = ClanManager.getClan(args[1]);

            if(clan == null)
            {
                jugador.sendMessage("§cNo existe ningún clan con ese nombre o etiqueta.");
                return;
            }

            Player lider = Bukkit.getPlayer(clan.getLider());
            String nombreLider = lider != null ? lider.getName() : "Desconectado";

            String expTexto = clan.getNivel() == 5 ? "Nivel máximo" : clan.getExp() + "/" + clan.getExpNecesaria();

            jugador.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
            jugador.sendMessage("§6 [" + clan.getEtiqueta() + "] §e" + clan.getNombre());
            jugador.sendMessage("§6 Descripción: §f" + clan.getDescripcion());
            jugador.sendMessage("§6 Líder: §e👑 " + nombreLider);
            jugador.sendMessage("§6 Nivel: §e" + clan.getNivel() + " §7| EXP: §e" + expTexto);
            jugador.sendMessage("§6 Miembros: §e" + clan.getTotalMiembros() + "/" + clan.getMiembrosMaximos());
            jugador.sendMessage("§6 Bajas: §e⚔ " + clan.getBajas());
            jugador.sendMessage("§6 Fuego amigo clan: " + (clan.isFuegoAmigoClan() ? "§aActivado" : "§cDesactivado"));
            jugador.sendMessage("§6 Fuego amigo aliados: " + (clan.isFuegoAmigoAliados() ? "§aActivado" : "§cDesactivado"));
            jugador.sendMessage("§6 Alianzas: §a" + (clan.getAlianzas().isEmpty() ? "§7Ninguna" : String.join(", ", clan.getAlianzas())));
            jugador.sendMessage("§6 Guerras: §c" + (clan.getGuerras().isEmpty() ? "§7Ninguna" : String.join(", ", clan.getGuerras())));
            jugador.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
        }
    }

    private void manejarLista(Player jugador) 
    {
        if (ClanManager.getClanes().isEmpty()) 
        {
            jugador.sendMessage("§cNo hay ningún clan creado.");
            return;
        }

        jugador.sendMessage("§6§l━━━ Clanes ━━━");
        for (Clan clan : ClanManager.getClanes().values()) 
        {
            jugador.sendMessage("§e[" + clan.getEtiqueta() + "] §f" + clan.getNombre() 
                + " §7| Nv.§e" + clan.getNivel() 
                + " §7| §e" + clan.getTotalMiembros() + "/" + clan.getMiembrosMaximos() + " miembros"
                + " §7| ⚔ §e" + clan.getBajas());
        }

        jugador.sendMessage("§6§l━━━━━━━━━━━━━━");
    }

    private void manejarAscender(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan ascender <jugador>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }
        
        Rango rangoJugador = clan.getRango(jugador.getUniqueId());
        Player objetivo = Bukkit.getPlayer(args[1]);
        
        if(objetivo == null || !clan.esMiembro(objetivo.getUniqueId()))
        {
            jugador.sendMessage("§cEl jugador no está en línea o no es miembro de tu clan.");
            return;
        }

        Rango rangoObjetivo = clan.getRango(objetivo.getUniqueId());

        if(rangoObjetivo.getNivel() >= rangoJugador.getNivel())
        {
            jugador.sendMessage("§cNo puedes ascender a alguien de igual o mayor rango que tú.");
            return;
        }

        if(rangoObjetivo.ascender() == Rango.OFICIAL && clan.getCantidadOficiales() >= 3)
        {
            jugador.sendMessage("§cYa hay 3 oficiales en el clan. Degrada a uno primero.");
            return;
        }

        if(rangoObjetivo.ascender() == Rango.COFUNDADOR && clan.getCantidadCofundadores() >= 1)
        {
            jugador.sendMessage("§cYa hay un cofundador en el clan.");
            return;
        }

        Rango nuevoRango = rangoObjetivo.ascender();
        clan.setRango(objetivo.getUniqueId(), nuevoRango);
        ClanManager.guardarClanes();

        jugador.sendMessage("§e" + objetivo.getName() + " §aahora es §e" + nuevoRango.getSimbolo() + " " + nuevoRango.getNombre() + "§a.");
        objetivo.sendMessage("§aHas sido ascendido a §e" + nuevoRango.getSimbolo() + " " + nuevoRango.getNombre() + " §adel clan §e" + clan.getNombre() + "§a!");
        notificarClan(clan, "§e" + objetivo.getName() + " §aha sido ascendido a §e" + nuevoRango.getNombre() + "§a.", objetivo.getUniqueId());
    }

    private void manejarDegradar(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan degradar <jugador>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rangoJugador =  clan.getRango(jugador.getUniqueId());
        Player objetivo = Bukkit.getPlayer(args[1]);

        if(objetivo == null || !clan.esMiembro(objetivo.getUniqueId()))
        {
            jugador.sendMessage("§cEl jugador no está en línea o no es miembro de tu clan.");
            return;
        }

        Rango rangoObjetivo = clan.getRango(objetivo.getUniqueId());

        if(rangoObjetivo == Rango.MIEMBRO)
        {
            jugador.sendMessage("§e" + objetivo.getName() + " §cya tiene el rango mínimo.");
            return;
        }

        if(rangoObjetivo == Rango.LIDER)
        {
            jugador.sendMessage("§cNo puedes degradar al líder.");
            return;
        }

        if(rangoObjetivo.getNivel() >= rangoJugador.getNivel())
        {
            jugador.sendMessage("§cNo puedes degradar a alguien de igual o mayor rango que tú.");
            return;
        }

        Rango nuevoRango = rangoObjetivo.degradar();
        clan.setRango(objetivo.getUniqueId(), nuevoRango);
        ClanManager.guardarClanes();

        jugador.sendMessage("§e" + objetivo.getName() + " §aahora es §e" + nuevoRango.getSimbolo() + " " + nuevoRango.getNombre() + "§a.");
        objetivo.sendMessage("§cHas sido degradado a §e" + nuevoRango.getSimbolo() + " " + nuevoRango.getNombre() + " §cdel clan §e" + clan.getNombre() + "§c.");
        notificarClan(clan, "§e" + objetivo.getName() + " §aha sido degradado a §e" + nuevoRango.getNombre() + "§a.", objetivo.getUniqueId());
    }

    private void manejarDescripcion(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan descripcion <texto>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }
        
        Rango rango = clan.getRango(jugador.getUniqueId());

        if(rango != Rango.LIDER && rango != Rango.COFUNDADOR)
        {
            jugador.sendMessage("§cNecesitas ser Cofundador o Líder para cambiar la descripción.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for(int i = 1; i < args.length; i++)
        {
            sb.append(args[i]);
            if(i < args.length - 1) sb.append(" ");
        }

        String descripcion = sb.toString();

        if(descripcion.length() > 150)
        {
            jugador.sendMessage("§cLa descripción no puede superar los §e150 §ccaracteres. §7(" + descripcion.length() + "/150)");
            return;
        }

        clan.setDescripcion(descripcion);
        ClanManager.guardarClanes();
        jugador.sendMessage("§aDescripción del clan actualizada.");
    }

    private void manejarEtiqueta(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan etiqueta <etiqueta>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        if(!clan.getLider().equals(jugador.getUniqueId()))
        {
            jugador.sendMessage("§cSolo el líder puede cambiar la etiqueta.");
            return;  
        }

        String etiqueta = args[1];

        if(!etiqueta.matches("[a-zA-Z0-9]{2}"))
        {
            jugador.sendMessage("§cEtiqueta inválida. Debe tener exactamente 2 caracteres alfanuméricos.");
            return;
        }

        if(ClanManager.existeEtiqueta(etiqueta) && !clan.getEtiqueta().equalsIgnoreCase(etiqueta))
        {
            jugador.sendMessage("§cYa existe un clan con esa etiqueta.");
            return;
        }

        clan.setEtiqueta(etiqueta);
        ClanManager.guardarClanes();
        jugador.sendMessage("§aEtiqueta del clan actualizada a §e[" + etiqueta.toUpperCase() + "]§a.");
        notificarClan(clan, "§aLa etiqueta del clan ha cambiado a §e[" + etiqueta.toUpperCase() + "]§a.", jugador.getUniqueId());
    }

    private void manejarAlianza(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan alianza <clan>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rango = clan.getRango(jugador.getUniqueId());

        if(rango != Rango.LIDER && rango != rango.COFUNDADOR)
        {
            jugador.sendMessage("§cNecesitas ser Cofundador o Líder para proponer alianzas.");
            return;
        }

        String nombreObjetivo = args[1];
        Clan clanObjetivo = ClanManager.getClan(nombreObjetivo);

        if(clanObjetivo == null)
        {
            jugador.sendMessage("§cNo existe ningún clan llamado §e" + nombreObjetivo);
            return;
        }

        if(clan.getNombre().equalsIgnoreCase(nombreObjetivo))
        {
            jugador.sendMessage("§cNo puedes aliarte contigo mismo.");
            return;
        }

        if(clan.tieneAlianza(nombreObjetivo))
        {
            jugador.sendMessage("§cYa son aliados con ese clan.");
            return;
        }

        if(clan.enGuerra(nombreObjetivo))
        {
            jugador.sendMessage("§cEstán en guerra con ese clan. Primero hagan las paces.");
            return;
        }

        if(ClanManager.tienePropuestaAlianza(nombreObjetivo.toLowerCase()))
        {
            jugador.sendMessage("§cYa enviaste una propuesta de alianza a ese clan.");
            return;
        }

        ClanManager.agregarPropuestaAlianza(nombreObjetivo, clan.getNombre());
        jugador.sendMessage("§aPropuesta de alianza enviada al clan §e[" + clanObjetivo.getEtiqueta() + "] " + nombreObjetivo + "§a.");

        Player liderObjetivo = Bukkit.getPlayer(clanObjetivo.getLider());
        if(liderObjetivo != null)
        {
            liderObjetivo.sendMessage("§eEl clan §6[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §ete propone una alianza. Usa §a/clan aceptaralianza §epara aceptar.");
        }
    }

    private void manejarAceptarAlianza(Player jugador) 
    {
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rango = clan.getRango(jugador.getUniqueId());

        if(rango != Rango.LIDER && rango !=Rango.COFUNDADOR)
        {
            jugador.sendMessage("§cNecesitas ser Cofundador o Líder para aceptar alianzas.");
            return;
        }

        if(!ClanManager.tienePropuestaAlianza(clan.getNombre()))
        {
            jugador.sendMessage("§cNo tienes ninguna propuesta de alianza pendiente.");
            return;
        }

        String nombreProponente = ClanManager.getPropuestaAlianza(clan.getNombre());
        Clan clanProponente = ClanManager.getClan(nombreProponente);
        ClanManager.removerPropuestaAlianza(clan.getNombre());

        if(clanProponente == null)
        {
            jugador.sendMessage("§cEl clan que propuso la alianza ya no existe.");
            return;
        }

        clan.agregarAlianza(nombreProponente);
        clanProponente.agregarAlianza(clan.getNombre());
        ClanManager.guardarClanes();

        notificarClan(clan, "§a¡Alianza formada con el clan §e[" + clanProponente.getEtiqueta() + "] " + nombreProponente + "§a!", null);
        notificarClan(clanProponente, "§a¡El clan §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §aha aceptado la alianza!", null);
    }

    private void manejarRomperAlianza(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan romperalianza <clan>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rango = clan.getRango(jugador.getUniqueId());

        if(rango != Rango.LIDER && rango != Rango.COFUNDADOR)
        {
            jugador.sendMessage("§cNecesitas ser Cofundador o Líder para romper alianzas.");
            return;
        }

        String nombreObjetivo = args[1];
        Clan clanObjetivo = ClanManager.getClan(nombreObjetivo);

        if(clanObjetivo == null || !clan.tieneAlianza(nombreObjetivo))
        {
            jugador.sendMessage("§cNo tienes ninguna alianza con ese clan.");
            return;
        }

        clan.removerAlianza(nombreObjetivo);
        clanObjetivo.removerAlianza(clan.getNombre());
        ClanManager.guardarClanes();

        jugador.sendMessage("§aHas roto la alianza con el clan §e[" + clanObjetivo.getEtiqueta() + "] " + nombreObjetivo + "§a.");
        notificarClan(clan, "§cLa alianza con §e[" + clanObjetivo.getEtiqueta() + "] " + nombreObjetivo + " §cha sido rota.", null);
        notificarClan(clanObjetivo, "§cEl clan §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §cha roto la alianza con ustedes.", null);
    }

    private void manejarGuerra(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan guerra <clan>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rango = clan.getRango(jugador.getUniqueId());

        if(rango != Rango.LIDER && rango != Rango.COFUNDADOR)
        {
            jugador.sendMessage("§cNecesitas ser Cofundador o Líder para declarar guerras.");
            return;
        }

        String nombreObjetivo = args[1];
        Clan clanObjetivo = ClanManager.getClan(nombreObjetivo);

        if(clanObjetivo == null)
        {
            jugador.sendMessage("§cNo existe ningún clan llamado §e" + nombreObjetivo);
            return;
        }

        if(clan.getNombre().equalsIgnoreCase(nombreObjetivo))
        {
            jugador.sendMessage("§cNo puedes declararte la guerra a ti mismo.");
            return;
        }

        if(clan.enGuerra(nombreObjetivo))
        {
            jugador.sendMessage("§cYa están en guerra con ese clan.");
            return;
        }

        if(clan.tieneAlianza(nombreObjetivo))
        {
            jugador.sendMessage("§cSon aliados. Primero rompe la alianza con §e/clan romperalianza " + nombreObjetivo);
            return;
        }

        clan.declararGuerra(nombreObjetivo);
        clanObjetivo.declararGuerra(clan.getNombre());
        ClanManager.guardarClanes();

        jugador.sendMessage("§c¡Has declarado la guerra al clan §e[" + clanObjetivo.getEtiqueta() + "] " + nombreObjetivo + "§c!");
        notificarClan(clan, "§c⚔ ¡Guerra declarada contra §e[" + clanObjetivo.getEtiqueta() + "] " + nombreObjetivo + "§c!", null);
        notificarClan(clanObjetivo, "§c⚔ ¡El clan §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §cha declarado la guerra!", null);

        for(Player p : Bukkit.getOnlinePlayers())
        {
            p.sendMessage("§4⚔ §cGuerra declarada: §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §cvs §e[" + clanObjetivo.getEtiqueta() + "] " + nombreObjetivo);
        }
    }

    private void manejarPaz(Player jugador, String[] args) 
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan paz <clan>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rango = clan.getRango(jugador.getUniqueId());

        if(rango != Rango.LIDER && rango != Rango.COFUNDADOR)
        {
            jugador.sendMessage("§cNecesitas ser Cofundador o Líder para proponer la paz.");
            return;
        }

        String nombreObjetivo = args[1];
        Clan clanObjetivo = ClanManager.getClan(nombreObjetivo); 

        if(clanObjetivo == null)
        {
            jugador.sendMessage("§cNo existe ningún clan llamado §e" + nombreObjetivo);
            return;
        }

        if(clan.getNombre().equalsIgnoreCase(clanObjetivo.getNombre()))
        {
            jugador.sendMessage("§cNo puedes proponer la paz a tu propio clan.");
            return;
        }

        if(!clan.enGuerra(clanObjetivo.getNombre()))
        {
            jugador.sendMessage("§cNo estás en guerra con el clan §e" + clanObjetivo.getNombre() + "§c.");
            return;
        }

        if(ClanManager.tienePropuestaAlianza(nombreObjetivo.toLowerCase()))
        {
            jugador.sendMessage("§cYa enviaste una propuesta de paz a ese clan.");
            return;
        }

        ClanManager.agregarPropuestaPaz(clanObjetivo.getNombre(), clan.getNombre());
        jugador.sendMessage("§aPropuesta de paz enviada al clan §e[" + clanObjetivo.getEtiqueta() + "] " + clanObjetivo.getNombre() + "§a.");

        Player liderObjetivo = Bukkit.getPlayer(clanObjetivo.getLider());
        if(liderObjetivo != null)
        {
            liderObjetivo.sendMessage("§eEl clan §6[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §epropone la paz. Usa §a/clan aceptarpaz §epara aceptar.");    
        }
    }

    private void manejarAceptarPaz(Player jugador) 
    {
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        Rango rango = clan.getRango(jugador.getUniqueId());

        if(rango != Rango.LIDER && rango != Rango.COFUNDADOR)
        {
            jugador.sendMessage("§cNecesitas ser Cofundador o Líder para aceptar la paz.");
            return;
        }

        if(!ClanManager.tienePropuestaPaz(clan.getNombre()))
        {
            jugador.sendMessage("§cNo tienes ninguna propuesta de paz pendiente.");
            return;
        }

        String nombreProponente = ClanManager.getPropuestaPaz(clan.getNombre());
        Clan clanProponente = ClanManager.getClan(nombreProponente);
        ClanManager.removerPropuestaPaz(clan.getNombre());

        if(clanProponente == null)
        {
            jugador.sendMessage("§cEl clan que propuso la paz ya no existe.");
            return;
        }

        ClanManager.removerGuerra(clan.getNombre(), clanProponente.getNombre());
        ClanManager.guardarClanes();

        jugador.sendMessage("§a¡Paz acordada con el clan §e[" + clanProponente.getEtiqueta() + "] " + nombreProponente + "§a!");
        notificarClan(clanProponente, "§a🕊 ¡El clan §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §aha aceptado la paz!", null);

        for (Player p : Bukkit.getOnlinePlayers()) 
        {
            p.sendMessage("§a🕊 Paz acordada: §e[" + clan.getEtiqueta() + "] " + clan.getNombre() + " §ay §e[" + clanProponente.getEtiqueta() + "] " + nombreProponente);
        }
    }

    private void manejarMenu(Player jugador) 
    {
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        ClanGUI.abrir(jugador, clan);
    }

    public void manejarTransferir(Player jugador, String[] args)
    {
        if(args.length < 2)
        {
            jugador.sendMessage("§cUso: /clan transferir <jugador>");
            return;
        }

        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null)
        {
            jugador.sendMessage("§cNo perteneces a ningún clan.");
            return;
        }

        if(!clan.getLider().equals(jugador.getUniqueId()))
        {
            jugador.sendMessage("§cSolo el líder del clan puede transferir el liderazgo.");
            return;
        }

        Player objetivo = Bukkit.getPlayer(args[1]);

        if(objetivo == null)
        {
            jugador.sendMessage("§cEl jugador debe estar en línea para transferirle el liderazgo.");
            return;
        }

        if(objetivo.getUniqueId().equals(jugador.getUniqueId()))
        {
            jugador.sendMessage("§cYa eres el líder del clan.");
            return;
        }

        if(!clan.esMiembro(objetivo.getUniqueId()))
        {
            jugador.sendMessage("§cEl jugador no es miembro de tu clan.");
            return;
        }

        clan.setLider(objetivo.getUniqueId());
        clan.setRango(jugador.getUniqueId(), Rango.COFUNDADOR);
        clan.setRango(objetivo.getUniqueId(), Rango.LIDER);

        ClanManager.guardarClanes();

        jugador.sendMessage("§aHas transferido el liderazgo del clan a §e" + objetivo.getName() + "§a. Ahora eres Cofundador.");
        objetivo.sendMessage("§a¡Felicidades! §e" + jugador.getName() + " §ate ha transferido el liderazgo del clan §e" + clan.getNombre() + "§a.");

        notificarClan(clan, "§e" + objetivo.getName() + " §aes ahora el nuevo líder del clan.", objetivo.getUniqueId());
    }
}