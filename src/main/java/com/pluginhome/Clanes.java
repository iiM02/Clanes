package com.pluginhome;

import org.bukkit.plugin.java.JavaPlugin;

public class Clanes extends JavaPlugin
{
    private static Clanes instancia;

    @Override
    public void onEnable()
    {
        instancia = this;

        if(!getDataFolder().exists())
        {
            getDataFolder().mkdirs();
        }

        ClanManager.cargarClanes();

        ClanCommand clanCmd = new ClanCommand();
        ClanChatCommand chatCmd = new ClanChatCommand();
        ClanTabCompleter tabCompleter = new ClanTabCompleter();

        getCommand("clan").setExecutor(new ClanCommand());
        getCommand("cc").setExecutor(new ClanChatCommand());
        getCommand("ca").setExecutor(new ClanChatCommand());

        getCommand("clan").setTabCompleter(tabCompleter);
        getCommand("ca").setTabCompleter(tabCompleter);
        getCommand("cc").setTabCompleter(tabCompleter);

        getServer().getPluginManager().registerEvents(new ClanListener(), this);
        getServer().getPluginManager().registerEvents(new ClanGUIListener(), this);
        getServer().getPluginManager().registerEvents(new ClanChatListener(), this);

        getLogger().info("Clanes activado.");
    }

    @Override
    public void onDisable()
    {
        ClanManager.guardarClanes();
        getLogger().info("Clanes desactivado.");
    }

    public static Clanes getInstancia()
    {
        return instancia;
    }
}