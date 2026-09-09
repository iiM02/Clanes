# ⚔️ Clanes

Plugin de clanes con rangos, alianzas, guerras y GUI para servidores Paper/Spigot con soporte para GeyserMC (Bedrock).

Desarrollado por iiM02.

---

## 📋 Requisitos

- Paper/Spigot 1.21.x
- Java 21+

---

## 📦 Instalación

1. Descarga el `.jar` de la sección [Releases](https://github.com/iiM02/Clanes/releases)
2. Colócalo en la carpeta `plugins/` de tu servidor
3. Reinicia el servidor

---

## 👥 Rangos

| Rango | Símbolo | Límite |
|-------|---------|--------|
| Líder | 👑 | 1 |
| Cofundador | ⭐ | 1 |
| Oficial | 🔰 | 3 |
| Veterano | ⚔️ | Sin límite |
| Miembro | 🛡️ | Sin límite |

---

## 📊 Niveles

| Nivel | EXP necesaria | Miembros máx |
|-------|--------------|--------------|
| 1 | 500 | 10 |
| 2 | 1500 | 15 |
| 3 | 3000 | 20 |
| 4 | 6000 | 25 |
| 5 | Máximo | 30 |

## ⚡ EXP que se gana

| Acción | EXP |
|--------|-----|
| Miembro se conecta | +5 |
| Kill de jugador | +10 |

---

## 💬 Chat

- **Chat global** → `[CY] 👑 iiM02: mensaje`
- **Chat de clan** `/cc` → `[CC] [CY] iiM02: mensaje`
- **Chat de alianza** `/ca <etiqueta> <mensaje>` → `[CA] [CY -> RV] iiM02: mensaje`

---

## 💻 Comandos

| Comando | Descripción | Rango mínimo |
|---------|-------------|--------------|
| `/clan crear <nombre> <etiqueta>` | Crear clan | - |
| `/clan disolver` | Disolver clan | Líder |
| `/clan invitar <jugador>` | Invitar jugador | Oficial |
| `/clan aceptar` | Aceptar invitación | - |
| `/clan salir` | Salir del clan | Miembro |
| `/clan expulsar <jugador>` | Expulsar miembro | Oficial |
| `/clan ascender <jugador>` | Ascender de rango | Oficial |
| `/clan degradar <jugador>` | Degradar de rango | Oficial |
| `/clan descripcion <texto>` | Cambiar descripción (máx 100 chars) | Cofundador |
| `/clan etiqueta <etiqueta>` | Cambiar etiqueta | Líder |
| `/clan info [clan/etiqueta]` | Ver información | - |
| `/clan lista` | Ver todos los clanes | - |
| `/clan alianza <clan>` | Proponer alianza | Cofundador |
| `/clan aceptaralianza` | Aceptar alianza | Cofundador |
| `/clan romperalianza <clan>` | Romper alianza | Cofundador |
| `/clan guerra <clan>` | Declarar guerra | Cofundador |
| `/clan paz <clan>` | Proponer paz | Cofundador |
| `/clan aceptarpaz` | Aceptar paz | Cofundador |
| `/clan menu` | Abrir GUI | - |
| `/cc <mensaje>` | Chat de clan | Miembro |
| `/ca <etiqueta> <mensaje>` | Chat de alianza | Miembro |

---

## 🖥️ GUI (`/clan menu`)

- 🏰 **Info del clan** — nivel, EXP, bajas, miembros
- 🔥 **Fuego amigo clan** — activa/desactiva daño entre miembros
- 🤝 **Fuego amigo aliados** — activa/desactiva daño entre aliados
- 👤 **Miembros** — cabeza con rango, estado, fecha de unión, última conexión y kills
- 🤝 **Alianzas** — clanes aliados con nivel y miembros
- ⚔️ **Guerras** — clanes enemigos con nivel y miembros

---

## ⚔️ Sistema de combate

- Fuego amigo **desactivado** entre miembros por defecto
- Fuego amigo **desactivado** entre aliados por defecto
- Proyectiles y pociones también respetan el fuego amigo
- Para que dos aliados se dañen, **ambos clanes** deben tener el fuego amigo de aliados activado

---

## 🔨 Compilar desde código fuente

Requisitos: Java 21+, Maven 3.8+

📁 Estructura del proyecto
Clanes/
├── src/main/java/com/pluginhome/
│   ├── Clanes.java              ← Clase principal
│   ├── Clan.java                ← Modelo de datos del clan
│   ├── Rango.java               ← Enum de rangos
│   ├── ClanManager.java         ← Gestión y persistencia
│   ├── ClanCommand.java         ← /clan
│   ├── ClanChatCommand.java     ← /cc y /ca
│   ├── ClanChatListener.java    ← Chat global con etiqueta
│   ├── ClanListener.java        ← Fuego amigo, kills, EXP
│   ├── ClanGUI.java             ← Interfaz gráfica
│   ├── ClanGUIListener.java     ← Clicks en la GUI
│   └── ClanTabCompleter.java    ← Autocompletado
├── src/main/resources/
│   └── plugin.yml
└── pom.xml

```bash
cd Clanes
mvn clean package