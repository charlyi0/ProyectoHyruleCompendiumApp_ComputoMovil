package com.unam.hyrulecompendium.data.model

import androidx.annotation.StringRes
import com.unam.hyrulecompendium.R

// Niveles de filtro por puntos de vida (HP)
enum class HpFilterTier(@param:StringRes val labelRes: Int) {
    ALL(R.string.filter_hp_all),
    LOW(R.string.filter_hp_low),
    MEDIUM(R.string.filter_hp_medium),
    HIGH_BOSS(R.string.filter_hp_high)
}

// Catalogo local de HP para monstruos y criaturas (la API v3 no incluye el campo HP)
object MonsterStatsProvider {

    private val exactMonsterHp: Map<String, Int> = mapOf(
        "chuchu" to 20,
        "fire chuchu" to 24,
        "ice chuchu" to 24,
        "electric chuchu" to 48,
        "keese" to 1,
        "fire keese" to 1,
        "ice keese" to 1,
        "electric keese" to 1,
        "water octorok" to 8,
        "forest octorok" to 8,
        "rock octorok" to 16,
        "snow octorok" to 16,
        "treasure octorok" to 20,
        "fire wizzrobe" to 150,
        "ice wizzrobe" to 150,
        "electric wizzrobe" to 150,
        "meteo wizzrobe" to 300,
        "blizzrobe" to 300,
        "thunder wizzrobe" to 300,
        "bokoblin" to 13,
        "blue bokoblin" to 72,
        "black bokoblin" to 240,
        "stalkoblin" to 1,
        "silver bokoblin" to 720,
        "golden bokoblin" to 1080,
        "moblin" to 56,
        "blue moblin" to 144,
        "black moblin" to 360,
        "stalmoblin" to 2,
        "silver moblin" to 1080,
        "golden moblin" to 1620,
        "lizalfos" to 50,
        "blue lizalfos" to 120,
        "black lizalfos" to 288,
        "stalizalfos" to 1,
        "fire-breath lizalfos" to 160,
        "ice-breath lizalfos" to 160,
        "electric lizalfos" to 288,
        "silver lizalfos" to 864,
        "golden lizalfos" to 1296,
        "lynel" to 2000,
        "blue-maned lynel" to 3000,
        "white-maned lynel" to 4000,
        "silver lynel" to 5000,
        "golden lynel" to 7500,
        "decayed guardian" to 500,
        "guardian stalker" to 1500,
        "guardian skywatcher" to 1500,
        "guardian turret" to 1500,
        "sentry" to 1000,
        "guardian scout i" to 13,
        "guardian scout ii" to 375,
        "guardian scout iii" to 1500,
        "guardian scout iv" to 3000,
        "yiga footsoldier" to 72,
        "yiga blademaster" to 400,
        "master kohga" to 300,
        "stone pebblit" to 20,
        "igneo pebblit" to 20,
        "frost pebblit" to 20,
        "stone talus" to 300,
        "stone talus (luminous)" to 600,
        "stone talus (rare)" to 900,
        "igneo talus" to 800,
        "frost talus" to 800,
        "igneo talus titan" to 1200,
        "hinox" to 600,
        "blue hinox" to 800,
        "black hinox" to 1000,
        "stalnox" to 1000,
        "molduga" to 1500,
        "molduking" to 1600,
        "windblight ganon" to 800,
        "waterblight ganon" to 800,
        "fireblight ganon" to 800,
        "thunderblight ganon" to 800,
        "calamity ganon" to 8000,
        "dark beast ganon" to 1000,
        "cursed bokoblin" to 1,
        "cursed moblin" to 1,
        "cursed lizalfos" to 1,
        "maz koshia" to 4000,
        "monk maz koshia" to 4000
    )

    fun getHpForMonster(name: String): Int {
        val normalized = name.trim().lowercase()
        exactMonsterHp[normalized]?.let { return it }

        return when {
            normalized.contains("golden lynel") -> 7500
            normalized.contains("silver lynel") -> 5000
            normalized.contains("lynel") -> 2000
            normalized.contains("calamity") -> 8000
            normalized.contains("blight ganon") -> 800
            normalized.contains("molduking") -> 1600
            normalized.contains("molduga") -> 1500
            normalized.contains("hinox") || normalized.contains("stalnox") -> 800
            normalized.contains("talus") -> 600
            normalized.contains("guardian") -> 1500
            normalized.contains("golden") -> 1200
            normalized.contains("silver") -> 800
            normalized.contains("black") -> 300
            normalized.contains("blue") -> 120
            normalized.contains("stal") -> 2
            else -> 100
        }
    }

    private val exactCreatureHp: Map<String, Int> = mapOf(
        "lord of the mountain" to 500,
        "giant horse" to 300,
        "blupee" to 250,
        "white horse" to 220,
        "cucco" to 999,
        "patricia" to 200,
        "grizzlemaw bear" to 200,
        "great-horned rhinoceros" to 180,
        "tabantha moose" to 160,
        "horse" to 160,
        "stalhorse" to 150,
        "honeyvore bear" to 150,
        "water buffalo" to 150,
        "sand seal" to 150,
        "donkey" to 100,
        "hateno cow" to 80,
        "cold-footed wolf" to 60,
        "hylian retriever" to 60,
        "red-tusked boar" to 45,
        "eldin ostrich" to 45,
        "maraudo wolf" to 40,
        "wasteland coyote" to 35,
        "mountain buck" to 35,
        "woodland boar" to 30,
        "snowcoat fox" to 30,
        "highland sheep" to 30,
        "mountain doe" to 25,
        "grassland fox" to 25,
        "mountain goat" to 25,
        "white goat" to 25,
        "islander hawk" to 25,
        "blue-winged heron" to 25,
        "pink heron" to 25,
        "mountain crow" to 25,
        "seagull" to 20,
        "wood pigeon" to 20,
        "rainbow pigeon" to 20,
        "hotfeather pigeon" to 20,
        "white pigeon" to 20,
        "bright-chested duck" to 20,
        "fairy" to 1
    )

    fun getHpForCreature(name: String): Int {
        val normalized = name.trim().lowercase()
        exactCreatureHp[normalized]?.let { return it }

        return when {
            normalized.contains("horse") || normalized.contains("bear") ||
                normalized.contains("rhino") || normalized.contains("moose") ||
                normalized.contains("buffalo") || normalized.contains("seal") -> 150
            normalized.contains("wolf") || normalized.contains("boar") ||
                normalized.contains("cow") || normalized.contains("ostrich") ||
                normalized.contains("coyote") || normalized.contains("buck") -> 40
            normalized.contains("fox") || normalized.contains("doe") ||
                normalized.contains("goat") || normalized.contains("sheep") ||
                normalized.contains("hawk") || normalized.contains("heron") ||
                normalized.contains("crow") || normalized.contains("pigeon") ||
                normalized.contains("gull") || normalized.contains("duck") -> 20
            normalized.contains("sparrow") || normalized.contains("butterfly") ||
                normalized.contains("darner") || normalized.contains("beetle") ||
                normalized.contains("firefly") || normalized.contains("cricket") ||
                normalized.contains("lizard") || normalized.contains("frog") ||
                normalized.contains("crab") || normalized.contains("snail") ||
                normalized.contains("bass") || normalized.contains("carp") ||
                normalized.contains("trout") || normalized.contains("salmon") ||
                normalized.contains("porgy") || normalized.contains("arowana") -> 5
            else -> 10
        }
    }

    fun getHpForEntry(entry: CompendiumEntry): Int {
        return when {
            entry.category.equals(CompendiumCategory.MONSTERS.apiPath, ignoreCase = true) ->
                getHpForMonster(entry.name)
            entry.category.equals(CompendiumCategory.CREATURES.apiPath, ignoreCase = true) ->
                getHpForCreature(entry.name)
            else -> 0
        }
    }

    fun getHpTier(entry: CompendiumEntry): HpFilterTier {
        val hp = getHpForEntry(entry)
        return when {
            entry.category.equals(CompendiumCategory.MONSTERS.apiPath, ignoreCase = true) -> when {
                hp < 100 -> HpFilterTier.LOW
                hp < 600 -> HpFilterTier.MEDIUM
                else -> HpFilterTier.HIGH_BOSS
            }
            entry.category.equals(CompendiumCategory.CREATURES.apiPath, ignoreCase = true) -> when {
                hp < 20 -> HpFilterTier.LOW
                hp < 150 -> HpFilterTier.MEDIUM
                else -> HpFilterTier.HIGH_BOSS
            }
            else -> HpFilterTier.ALL
        }
    }
}
