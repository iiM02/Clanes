package com.pluginhome;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClanManager 
{
    private static Map<String, Clan> clanes = new HashMap<>();
    private static Map<UUID, String> jugadorClan = new HashMap<>();
    private static Map<UUID, String> invitaciones = new HashMap<>();
    private static Map<String, String> propuestasAlianza = new HashMap<>();
    private static Map<String, String> propuestasPaz = new HashMap<>();

    public static Clan getClan(String nombre)
    {
        return clanes.get(nombre.toLowerCase());
    }

    public static Clan getClanDeJugador(UUID uuid)
    {
        String nombre = jugadorClan.get(uuid);
        return nombre != null ? clanes.get(nombre) : null;
    }

    public static boolean existeClan(String nombre)
    {
        return clanes.containsKey(nombre.toLowerCase());
    }

    public static boolean existeEtiqueta(String etiqueta)
    {
        for (Clan clan : clanes.values())
        {
            if(clan.getEtiqueta().equalsIgnoreCase(etiqueta)) return true;
        }

        return false;
    }

    public static boolean jugadorTieneClan(UUID uuid)
    {
        return jugadorClan.containsKey(uuid);
    }

    public static Map<String, Clan> getClanes()
    {
        return clanes;
    }

    public static void agregarInvitacion(UUID uuid, String clan)
    {
        invitaciones.put(uuid, clan.toLowerCase());
    }

    public static String getInvitacion(UUID uuid)
    {
        return invitaciones.get(uuid);
    }

    public static void removerInvitacion(UUID uuid)
    {
        invitaciones.remove(uuid);
    }

    public static boolean tieneInvitacion(UUID uuid)
    {
        return invitaciones.containsKey(uuid);
    }

    public static void agregarPropuestaAlianza(String receptor, String proponente)
    {
        propuestasAlianza.put(receptor.toLowerCase(), proponente.toLowerCase());
    }

    public static String getPropuestaAlianza(String clan) 
    {
        return propuestasAlianza.get(clan.toLowerCase());
    }

    public static void removerPropuestaAlianza(String clan)
    {
        propuestasAlianza.remove(clan.toLowerCase());
    }

    public static boolean tienePropuestaAlianza(String clan)
    {
        return propuestasAlianza.containsKey(clan.toLowerCase());
    }

    public static void agregarPropuestaPaz(String receptor, String proponente)
    {
        propuestasPaz.put(receptor.toLowerCase(), proponente.toLowerCase());
    }

    public static String getPropuestaPaz(String clan)
    {
        return propuestasPaz.get(clan.toLowerCase());
    }

    public static void removerPropuestaPaz(String clan)
    {
        propuestasPaz.remove(clan.toLowerCase());
    }

    public static boolean tienePropuestaPaz(String clan)
    {
        return propuestasPaz.containsKey(clan.toLowerCase());
    }

    public static void crearClan(String nombre, String etiqueta, UUID lider)
    {
        Clan clan = new Clan(nombre, etiqueta, lider);
        clanes.put(nombre.toLowerCase(), clan);
        jugadorClan.put(lider, nombre.toLowerCase());
        guardarClanes();
    }

    public static void disolverClan(String nombre)
    {
        Clan clan = clanes.get(nombre.toLowerCase());
        if(clan == null) return;

        for(UUID uuid : clan.getMiembros().keySet())
        {
            jugadorClan.remove(uuid);
        }

        for(String aliado : clan.getAlianzas())
        {
            Clan clanAliado = clanes.get(aliado);
            if(clanAliado != null) clanAliado.removerAlianza(nombre.toLowerCase());
        }

        for(String enemigo : clan.getGuerras())
        {
            Clan clanEnemigo = clanes.get(enemigo);
            if(clanEnemigo != null) clanEnemigo.terminarGuerra(nombre.toLowerCase());
        }

        clanes.remove(nombre.toLowerCase());
        guardarClanes();
    }

    public static void agregarMiembro(String nombreClan, UUID uuid)
    {
        Clan clan = clanes.get(nombreClan.toLowerCase());
        if(clan == null) return;
        clan.agregarMiembro(uuid);
        jugadorClan.put(uuid, nombreClan.toLowerCase());
        guardarClanes();
    }

    public static void removerMiembro(String nombreClan, UUID uuid)
    {
        Clan clan = clanes.get(nombreClan.toLowerCase());
        if(clan == null) return;
        clan.removerMiembro(uuid);
        jugadorClan.remove(uuid);
        guardarClanes();
    }

    public static void guardarClanes() 
    {
        File archivo = new File(Clanes.getInstancia().getDataFolder(), "clanes.yml");
        FileConfiguration config = new YamlConfiguration();

        for (Clan clan : clanes.values()) 
        {
            String base = "clanes." + clan.getNombre();

            config.set(base + ".etiqueta", clan.getEtiqueta());
            config.set(base + ".descripcion", clan.getDescripcion());
            config.set(base + ".nivel", clan.getNivel());
            config.set(base + ".exp", clan.getExp());
            config.set(base + ".bajas", clan.getBajas());
            config.set(base + ".fuegoAmigoClan", clan.isFuegoAmigoClan());
            config.set(base + ".fuegoAmigoAliados", clan.isFuegoAmigoAliados());
            config.set(base + ".lider", clan.getLider().toString());
            config.set(base + ".alianzas", clan.getAlianzas());
            config.set(base + ".guerras", clan.getGuerras());

            for (Map.Entry<UUID, Rango> entry : clan.getMiembros().entrySet()) 
            {
                config.set(base + ".miembros." + entry.getKey().toString(), entry.getValue().name());
            }

            for (Map.Entry<UUID, Long> entry : clan.getFechasUnion().entrySet()) 
            {
                config.set(base + ".fechasUnion." + entry.getKey().toString(), entry.getValue());
            }

            for(Map.Entry<UUID, Integer> entry : clan.getKillsMiembros().entrySet())
            {
                config.set(base + ".killsMiembros." + entry.getKey().toString(), entry.getValue());
            }

            for (Map.Entry<UUID, Long> entry : clan.getUltimasConexiones().entrySet()) 
            {
                config.set(base + ".ultimasConexiones." + entry.getKey().toString(), entry.getValue());
            }
        }

        try 
        {
            config.save(archivo);
        } catch (IOException e) 
        {
            e.printStackTrace();
        }
    }

    public static void removerGuerra(String clan1, String clan2)
    {
        Clan c1 = getClan(clan1);
        Clan c2 = getClan(clan2);

        if(c1 != null && c2 != null)
        {
            c1.getGuerras().remove(c2.getNombre().toLowerCase());
            c2.getGuerras().remove(c1.getNombre().toLowerCase());
            guardarClanes();
        }
    }

    public static void cargarClanes()
    {
        File archivo = new File(Clanes.getInstancia().getDataFolder(), "clanes.yml");
        if (!archivo.exists()) return;

        FileConfiguration config = YamlConfiguration.loadConfiguration(archivo);
        if (!config.isConfigurationSection("clanes")) return;

        for(String nombre : config.getConfigurationSection("clanes").getKeys(false))
        {
            String base = "clanes." + nombre;

            UUID lider = UUID.fromString(config.getString(base + ".lider"));
            String etiqueta = config.getString(base + ".etiqueta");

            Clan clan = new Clan(nombre, etiqueta, lider);
            clan.setDescripcion(config.getString(base + ".descripcion", "Sin descripción."));
            clan.setNivel(config.getInt(base + ".nivel", 1));
            clan.setExp(config.getInt(base + ".exp", 0));
            clan.setBajas(config.getInt(base + ".bajas", 0));
            clan.setFuegoAmigoClan(config.getBoolean(base + ".fuegoAmigoClan", false));
            clan.setFuegoAmigoAliados(config.getBoolean(base + ".fuegoAmigoAliados", false));

            if(config.isConfigurationSection(base + ".miembros"))
            {
                for (String uuidStr : config.getConfigurationSection(base + ".miembros").getKeys(false)) 
                {
                UUID uuid = UUID.fromString(uuidStr);
                Rango rango = Rango.valueOf(config.getString(base + ".miembros." + uuidStr));
                clan.getMiembros().put(uuid, rango);
                jugadorClan.put(uuid, nombre.toLowerCase());
                }
            }

            if(config.isConfigurationSection(base + ".fechasUnion"))
            {
                for (String uuidStr : config.getConfigurationSection(base + ".fechasUnion").getKeys(false)) 
                {
                    clan.getFechasUnion().put(UUID.fromString(uuidStr), config.getLong(base + ".fechasUnion." + uuidStr));
                }
            }

            if(config.isConfigurationSection(base + ".killsMiembros"))
            {
                for(String uuidStr : config.getConfigurationSection(base + ".killsMiembros").getKeys(false))
                {
                    clan.getKillsMiembros().put(UUID.fromString(uuidStr), config.getInt(base + ".killsMiembros." + uuidStr));
                }
            }

            if(config.isConfigurationSection(base + ".ultimasConexiones"))
            {
                for (String uuidStr : config.getConfigurationSection(base + ".ultimasConexiones").getKeys(false)) 
                {
                    clan.getUltimasConexiones().put(UUID.fromString(uuidStr), config.getLong(base + ".ultimasConexiones." + uuidStr));
                }
            }

            clan.getAlianzas().addAll(config.getStringList(base + ".alianzas"));
            clan.getGuerras().addAll(config.getStringList(base + ".guerras"));

            clanes.put(nombre.toLowerCase(), clan);
        }

        Clanes.getInstancia().getLogger().info("Clanes cargados: " + clanes.size());
    }
}