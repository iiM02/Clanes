package com.pluginhome;

public enum Rango 
{
    LIDER("Líder", "👑", 5),
    COFUNDADOR("Cofundador", "⭐", 4),
    OFICIAL("Oficial", "🔰", 3),
    VETERANO("Veterano", "⚔️", 2),
    MIEMBRO("Miembro", "🛡️", 1);

    private final String nombre;
    private final String simbolo;
    private final int nivel;

    Rango(String nombre, String simbolo, int nivel)
    {
        this.nombre = nombre;
        this.simbolo = simbolo;
        this.nivel = nivel;
    }

    public String getNombre() {return nombre;}
    public String getSimbolo() {return simbolo;}
    public int getNivel() {return nivel;}

    public Rango degradar() 
    {
        switch (this) 
        {
            case COFUNDADOR: return OFICIAL;
            case OFICIAL: return VETERANO;
            case VETERANO: return MIEMBRO;
            default: return this;
        }
    }

    public Rango ascender() 
    {
        switch (this) 
        {
            case MIEMBRO: return VETERANO;
            case VETERANO: return OFICIAL;
            case OFICIAL: return COFUNDADOR;
            default: return this;
        }
    }
}