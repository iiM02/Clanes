package com.pluginhome;

import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;

public class ClanListener implements Listener
{
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent e) 
    {
        if (!(e.getEntity() instanceof Player)) return;
        if (!(e.getDamager() instanceof Player)) return;

        Player victima = (Player) e.getEntity();
        Player atacante = obtenerAtacanteReal(e.getDamager());

        if(atacante == null || atacante.equals(victima)) return;

        Clan clanAtacante = ClanManager.getClanDeJugador(atacante.getUniqueId());
        Clan clanVictima = ClanManager.getClanDeJugador(victima.getUniqueId());

        if (clanAtacante == null) return;

        if (clanVictima != null && clanAtacante.getNombre().equals(clanVictima.getNombre())) 
        {
            if (!clanAtacante.isFuegoAmigoClan()) 
            {
                e.setCancelled(true);
                if(e.getDamager() instanceof Player)
                {
                    atacante.sendMessage("§cEl fuego amigo esta desactivado en tu clan.");
                }
            }

            return;
        }

        if (clanVictima != null && clanAtacante.tieneAlianza(clanVictima.getNombre())) 
        {
            if (!clanAtacante.isFuegoAmigoAliados() || !clanVictima.isFuegoAmigoAliados()) 
            {
                e.setCancelled(true);
                if(e.getDamager() instanceof Player) 
                { 
                    atacante.sendMessage("§eNo puedes atacar a tus aliados.");
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent e)
    {
        if(!(e.getHitEntity() instanceof Player)) return;

        Player victima = (Player) e.getHitEntity();
        ProjectileSource shooter = e.getEntity().getShooter();

        if(!(shooter instanceof Player)) return;

        Player atacante = (Player) shooter;
        if(atacante.equals(victima)) return;

        Clan clanAtacante = ClanManager.getClanDeJugador(atacante.getUniqueId());
        Clan clanVictima = ClanManager.getClanDeJugador(victima.getUniqueId());

        if(clanAtacante == null || clanVictima == null) return;

        if(clanAtacante.getNombre().equals(clanVictima.getNombre()) && !clanAtacante.isFuegoAmigoClan())
        {
            e.setCancelled(true);
            atacante.sendMessage("§cEl fuego amigo está desactivado en tu clan.");
        } else if(clanAtacante.tieneAlianza(clanVictima.getNombre()) && (!clanAtacante.isFuegoAmigoAliados() || !clanVictima.isFuegoAmigoAliados()))
        {
            e.setCancelled(true);
            atacante.sendMessage("§cNo puedes atacar a tus aliados.");
        }
    }

    @EventHandler
    public void onAreaEffectCloud(AreaEffectCloudApplyEvent e)
    {
        AreaEffectCloud nube = e.getEntity();

        if(!(nube.getSource() instanceof Player)) return;

        Player atacante = (Player) nube.getSource();
        Clan clanAtacante = ClanManager.getClanDeJugador(atacante.getUniqueId());
        if(clanAtacante == null) return;

        e.getAffectedEntities().removeIf(entidad -> {
            if(!(entidad instanceof Player)) return false;

            Player victima = (Player) entidad;
            if(victima.equals(atacante)) return false;

            Clan clanVictima = ClanManager.getClanDeJugador(victima.getUniqueId());
            if(clanVictima == null) return false;

            if(clanAtacante.getNombre().equals(clanVictima.getNombre()) && !clanAtacante.isFuegoAmigoClan())
            {
                return true;
            }

            if(clanAtacante.tieneAlianza(clanVictima.getNombre()) && (!clanAtacante.isFuegoAmigoAliados() || !clanVictima.isFuegoAmigoAliados()))
            {
                return true;
            }

            return false;
        });
    }

    @EventHandler
    public void onPotionSplash(PotionSplashEvent e)
    {
        ProjectileSource shooter = e.getPotion().getShooter();
        if(!(shooter instanceof Player)) return;

        Player atacante = (Player) shooter;
        Clan clanAtacante = ClanManager.getClanDeJugador(atacante.getUniqueId());
        if(clanAtacante == null) return;

        for(Entity entidad : e.getAffectedEntities())
        {
            if(!(entidad instanceof Player)) continue;
            Player victima = (Player) entidad;

            if(victima.equals(atacante)) continue;

            Clan clanVictima = ClanManager.getClanDeJugador(victima.getUniqueId());
            if(clanVictima == null) continue;

            if(clanAtacante.getNombre().equals(clanVictima.getNombre()) && !clanAtacante.isFuegoAmigoClan())
            {
                e.setIntensity(victima, 0);
            } else if(clanAtacante.tieneAlianza(clanVictima.getNombre()) && (!clanAtacante.isFuegoAmigoAliados() || !clanVictima.isFuegoAmigoAliados()))
            {
                e.setIntensity(victima, 0);
            }
        }
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent e)
    {
        if(e.getCaught() instanceof Player)
        {
            Player atacante = e.getPlayer();
            Player victima = (Player) e.getCaught();

            Clan clanAtacante = ClanManager.getClanDeJugador(atacante.getUniqueId());
            Clan clanVictima = ClanManager.getClanDeJugador(victima.getUniqueId());

            if(clanAtacante == null || clanVictima == null) return;

            if(clanAtacante.getNombre().equals(clanVictima.getNombre()) && !clanAtacante.isFuegoAmigoClan())
            {
                e.setCancelled(true);
            } else if (clanAtacante.tieneAlianza(clanVictima.getNombre()) && (!clanAtacante.isFuegoAmigoAliados() || !clanVictima.isFuegoAmigoAliados()))
            {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e)
    {
        Player victima = e.getEntity();
        Player asesino = victima.getKiller();

        if(asesino == null) return;

        Clan clanAsesino = ClanManager.getClanDeJugador(asesino.getUniqueId());

        if(clanAsesino == null) return;

        clanAsesino.setBajas(clanAsesino.getBajas() + 1);
        clanAsesino.agregarExp(10);
        clanAsesino.agregarKill(asesino.getUniqueId());
        ClanManager.guardarClanes();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e)
    {
        Player jugador = e.getPlayer();
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null) 
        {
            return;
        } if(clan.puedeRecibirXpPorConexion(jugador.getUniqueId()))
        {
            clan.agregarExp(5);
            clan.registrarXpPorConexion(jugador.getUniqueId());
            ClanManager.guardarClanes();
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e)
    {
        Player jugador = e.getPlayer();
        Clan clan = ClanManager.getClanDeJugador(jugador.getUniqueId());

        if(clan == null) return;

        clan.actualizarConexion(jugador.getUniqueId());
        ClanManager.guardarClanes();
    }

    private Player obtenerAtacanteReal(Entity damager)
    {
        if(damager instanceof Player)
        {
            return (Player) damager;
        }

        if(damager instanceof Projectile)
        {
            Projectile proyectil = (Projectile) damager;
            if(proyectil.getShooter() instanceof Player)
            {
                return (Player) proyectil.getShooter();
            }
        }

        return null;
    }
}