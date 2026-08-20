package com.pluginhome;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Clan 
{
    private String nombre;
    private String etiqueta;
    private String descripcion;
    private UUID lider;
    private int nivel;
    private int exp;
    private int bajas;
    private boolean fuegoAmigoClan;
    private boolean fuegoAmigoAliados;
    private Map<UUID, Rango> miembros;
    private List<String> alianzas;
    private List<String> guerras;
    private Map<UUID, Long> fechasUnion;
    private Map<UUID, Long> ultimasConexiones;
    private Map<UUID, Long> ultimasConexionesXP = new HashMap<>();
    private Map<UUID, Integer> killsMiembros = new HashMap<>();

    public Clan(String nombre, String etiqueta, UUID lider)
    {
       this.nombre = nombre;
       this.etiqueta = etiqueta.toUpperCase();
       this.descripcion = "Sin descripción";
       this.lider = lider;
       this.nivel = 1;
       this.exp = 0;
       this.bajas = 0;
       this.fuegoAmigoClan = false;
       this.fuegoAmigoAliados = false;
       this.miembros = new HashMap<>();
       this.alianzas = new ArrayList<>();
       this.guerras = new ArrayList<>();
       this.fechasUnion = new HashMap<>();
       this.ultimasConexiones = new HashMap<>();
       
       miembros.put(lider, Rango.LIDER);
       fechasUnion.put(lider, System.currentTimeMillis());
    }

    public String getNombre() {return nombre;}
    public String getEtiqueta() {return etiqueta;}
    public String getDescripcion() {return descripcion;}
    public UUID getLider() {return lider;}
    public int getNivel() {return nivel;}
    public int getExp() {return exp;}
    public int getBajas() {return bajas;}
    public boolean isFuegoAmigoClan() {return fuegoAmigoClan;}
    public boolean isFuegoAmigoAliados() {return fuegoAmigoAliados;}
    public Map<UUID, Rango> getMiembros() {return miembros;}
    public List<String> getAlianzas() {return alianzas;}
    public List<String> getGuerras() {return guerras;}
    public Map<UUID, Long> getFechasUnion() {return fechasUnion;}
    public Map<UUID, Long> getUltimasConexiones() {return ultimasConexiones;}

    public void setEtiqueta(String etiqueta) {this.etiqueta = etiqueta.toUpperCase();}
    public void setDescripcion(String descripcion) {this.descripcion = descripcion;}
    public void setLider(UUID lider) {this.lider = lider;}
    public void setNivel(int nivel) {this.nivel = nivel;}
    public void setExp(int exp) {this.exp = exp;}
    public void setBajas(int bajas) {this.bajas = bajas;}
    public void setFuegoAmigoClan(boolean fuegoAmigoClan) {this.fuegoAmigoClan = fuegoAmigoClan;}
    public void setFuegoAmigoAliados(boolean fuegoAmigoAliados) {this.fuegoAmigoAliados = fuegoAmigoAliados;} 

    public void agregarExp(int cantidad)
    {
        this.exp += cantidad;
        verificarNivel();
    }

    private void verificarNivel()
    {
        if(nivel < 2 && exp >= 500) nivel = 2;
        else if(nivel < 3 && exp >= 1500) nivel = 3;
        else if(nivel < 4 && exp >= 3000) nivel = 4;
        else if(nivel < 5 && exp >= 6000) nivel = 5;
    }

    public int getMiembrosMaximos()
    {
        switch (nivel)
        {
            case 1: return 10;
            case 2: return 15;
            case 3: return 20;
            case 4: return 25;
            case 5: return 30;
            default: return 10;
        }
    }

    public int getExpNecesaria()
    {
        switch (nivel)
        {
            case 1: return 500;
            case 2: return 1500;
            case 3: return 3000;
            case 4: return 6000;
            case 5: return -1;
            default: return 500;
        }
    }

    public void agregarMiembro(UUID uuid)
    {
        miembros.put(uuid, Rango.MIEMBRO);
        fechasUnion.put(uuid, System.currentTimeMillis());
    }

    public void removerMiembro(UUID uuid)
    {
        miembros.remove(uuid);
        fechasUnion.remove(uuid);
        ultimasConexiones.remove(uuid);
    }

    public boolean esMiembro(UUID uuid)
    {
        return miembros.containsKey(uuid);
    }

    public Rango getRango(UUID uuid)
    {
        return miembros.getOrDefault(uuid, null);
    }

    public void setRango(UUID uuid, Rango rango)
    {
        if(miembros.containsKey(uuid))
        {
            miembros.put(uuid, rango);
            if(rango == Rango.LIDER) this.lider = uuid;
        }
    }

    public int getCantidadOficiales()
    {
        return (int) miembros.values().stream().filter(r -> r == Rango.OFICIAL).count();
    }

    public int getCantidadCofundadores()
    {
        return (int) miembros.values().stream().filter(r -> r == Rango.COFUNDADOR).count();
    }

    public void actualizarConexion(UUID uuid)
    {
        ultimasConexiones.put(uuid, System.currentTimeMillis());
    }

    public void agregarAlianza(String clan)
    {
        if (!alianzas.contains(clan.toLowerCase())) alianzas.add(clan.toLowerCase());
    }

    public void removerAlianza(String clan) 
    {
        alianzas.remove(clan.toLowerCase());
    }

    public boolean tieneAlianza(String clan)
    {
        return alianzas.contains(clan.toLowerCase());
    }

    public void declararGuerra(String clan)
    {
        if (!guerras.contains(clan.toLowerCase())) guerras.add(clan.toLowerCase());
    }

    public void terminarGuerra(String clan)
    {
        guerras.remove(clan.toLowerCase());
    }

    public boolean enGuerra(String clan)
    {
        return guerras.contains(clan.toLowerCase());
    }

    public int getTotalMiembros()
    {
        return miembros.size();
    }

    public boolean puedeRecibirXpPorConexion(UUID uuid)
    {
        if(!ultimasConexionesXP.containsKey(uuid))
        {
            return true;
        }

        long ultimaConexion = ultimasConexionesXP.get(uuid);
        long tiempoActual = System.currentTimeMillis();
        long veinticuatroHoras = 24 * 60 * 1000L;

        return(tiempoActual - ultimaConexion) >= veinticuatroHoras;
    }

    public void registrarXpPorConexion(UUID uuid)
    {
        ultimasConexionesXP.put(uuid, System.currentTimeMillis());
    }

    public void agregarKill(UUID uuid)
    {
        killsMiembros.put(uuid, killsMiembros.getOrDefault(uuid, 0) + 1);
    }

    public int getKills(UUID uuid)
    {
        return killsMiembros.getOrDefault(uuid, 0);
    }

    public Map<UUID, Integer> getKillsMiembros()
    {
        return killsMiembros;
    }
}