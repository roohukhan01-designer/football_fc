package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class PlayerRole {
    STRIKER,
    PLAYMAKER,
    GOALKEEPER
}

data class FootballNation(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val confederation: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val defaultKitId: String
)

data class RealFootballPlayer(
    val id: String,
    val name: String,
    val countryCode: String,
    val clubTag: String,
    val role: PlayerRole,
    val defaultNumber: Int,
    val powerRating: Int,
    val curveRating: Int,
    val accuracyRating: Int,
    val reflexRating: Int,
    val skinToneId: String,
    val hairStyleId: String,
    val hairColorId: String
)

data class KitItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val pattern: String, // "STRIPES", "SASH", "SOLID", "STARLIGHT", "CHEVRON"
    val unlockCost: Int
)

data class BootItem(
    val id: String,
    val name: String,
    val brandTag: String,
    val primaryColor: Color,
    val soleColor: Color,
    val powerBonus: Int,
    val curveBonus: Int,
    val unlockCost: Int
)

data class BallItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val baseColor: Color,
    val panelColor: Color,
    val trailColor: Color,
    val pattern: String, // "PENTAGON", "STAR", "DIAMOND", "INFERNO"
    val unlockCost: Int
)

data class StadiumItem(
    val id: String,
    val name: String,
    val city: String,
    val capacity: String,
    val skyTop: Color,
    val skyBottom: Color,
    val floodlightColor: Color,
    val turfLight: Color,
    val turfDark: Color,
    val crowdAccent: Color,
    val netColor: Color,
    val unlockCost: Int
)

enum class TournamentType(
    val title: String,
    val subtitle: String,
    val stages: List<String>,
    val rewardCoins: Int,
    val isNationalOnly: Boolean
) {
    WORLD_CUP(
        title = "World Cup",
        subtitle = "16 Nations • Knockouts to the Golden Trophy",
        stages = listOf("Round of 16", "Quarter-Final", "Semi-Final", "World Cup Final"),
        rewardCoins = 1200,
        isNationalOnly = true
    ),
    CHAMPIONS_LEAGUE(
        title = "Champions League",
        subtitle = "European Nights • Elite Starlight Shootouts",
        stages = listOf("Round of 16", "Quarter-Final", "Semi-Final", "UCL Final"),
        rewardCoins = 1100,
        isNationalOnly = false
    ),
    COPA_CONTINENTAL(
        title = "Copa Continental",
        subtitle = "3-Round Regional Cup • High Curve Pressure",
        stages = listOf("Quarter-Final", "Semi-Final", "Continental Final"),
        rewardCoins = 750,
        isNationalOnly = true
    ),
    SUDDEN_DEATH(
        title = "Sudden Death Cup",
        subtitle = "1-Kick Per Round • Zero Margin For Error",
        stages = listOf("Round 1", "Semi-Final", "Sudden Death Final"),
        rewardCoins = 900,
        isNationalOnly = false
    )
}

data class AvatarSkinPreset(val id: String, val label: String, val color: Color)
data class AvatarHairPreset(val id: String, val label: String)
data class AvatarHairColorPreset(val id: String, val label: String, val color: Color)

object GameCatalog {

    val skinTones = listOf(
        AvatarSkinPreset("tone_1", "Fair", Color(0xFFF3C6A5)),
        AvatarSkinPreset("tone_2", "Warm", Color(0xFFE0A97E)),
        AvatarSkinPreset("tone_3", "Olive", Color(0xFFC68652)),
        AvatarSkinPreset("tone_4", "Bronze", Color(0xFF8D5524)),
        AvatarSkinPreset("tone_5", "Deep", Color(0xFF5A3316))
    )

    val hairStyles = listOf(
        AvatarHairPreset("fade", "Taper Fade"),
        AvatarHairPreset("curl", "Curly Top"),
        AvatarHairPreset("mohawk", "Aero Crest"),
        AvatarHairPreset("slick", "Slick Back"),
        AvatarHairPreset("buzz", "Clean Buzz"),
        AvatarHairPreset("braids", "Braided")
    )

    val hairColors = listOf(
        AvatarHairColorPreset("dark", "Jet Black", Color(0xFF1A1A1D)),
        AvatarHairColorPreset("brown", "Chestnut", Color(0xFF4E342E)),
        AvatarHairColorPreset("blonde", "Platinum", Color(0xFFE6C875)),
        AvatarHairColorPreset("copper", "Auburn", Color(0xFFA84A28)),
        AvatarHairColorPreset("neon", "Lime Dye", Color(0xFFB8FF2C))
    )

    val nations = listOf(
        FootballNation("AR", "Argentina", "🇦🇷", "CONMEBOL", Color(0xFF56AEE8), Color.White, "kit_ar_home"),
        FootballNation("FR", "France", "🇫🇷", "UEFA", Color(0xFF143C8B), Color(0xFFE63946), "kit_fr_home"),
        FootballNation("BR", "Brazil", "🇧🇷", "CONMEBOL", Color(0xFFF6D02F), Color(0xFF138849), "kit_br_home"),
        FootballNation("PT", "Portugal", "🇵🇹", "UEFA", Color(0xFFB71C2B), Color(0xFF106B3E), "kit_pt_home"),
        FootballNation("EN", "England", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", "UEFA", Color(0xFFF4F6F9), Color(0xFF16356C), "kit_en_home"),
        FootballNation("ES", "Spain", "🇪🇸", "UEFA", Color(0xFFD3212C), Color(0xFFF4C430), "kit_es_home"),
        FootballNation("DE", "Germany", "🇩🇪", "UEFA", Color(0xFFF0F2F5), Color(0xFF191B1F), "kit_de_home"),
        FootballNation("IT", "Italy", "🇮🇹", "UEFA", Color(0xFF1565C0), Color.White, "kit_it_home"),
        FootballNation("NL", "Netherlands", "🇳🇱", "UEFA", Color(0xFFFF6D1F), Color(0xFF17253B), "kit_nl_home"),
        FootballNation("MA", "Morocco", "🇲🇦", "CAF", Color(0xFFC1272D), Color(0xFF006233), "kit_ma_home"),
        FootballNation("JP", "Japan", "🇯🇵", "AFC", Color(0xFF10327A), Color(0xFF4CA8FF), "kit_jp_home"),
        FootballNation("KR", "South Korea", "🇰🇷", "AFC", Color(0xFFE21E48), Color(0xFF111B33), "kit_kr_home"),
        FootballNation("NG", "Nigeria", "🇳🇬", "CAF", Color(0xFF008751), Color(0xFFB8FF2C), "kit_ng_home"),
        FootballNation("US", "USA", "🇺🇸", "CONCACAF", Color(0xFFF2F5FA), Color(0xFF1F3B73), "kit_us_home")
    )

    val players = listOf(
        // Argentina
        RealFootballPlayer("messi", "Lionel Messi", "AR", "Inter Miami", PlayerRole.PLAYMAKER, 10, 88, 97, 96, 40, "tone_2", "slick", "brown"),
        RealFootballPlayer("alvarez", "Julian Alvarez", "AR", "Atletico Madrid", PlayerRole.STRIKER, 9, 89, 86, 89, 45, "tone_2", "fade", "dark"),
        RealFootballPlayer("martinez", "Emiliano Martinez", "AR", "Aston Villa", PlayerRole.GOALKEEPER, 23, 72, 60, 70, 95, "tone_2", "fade", "dark"),
        // France
        RealFootballPlayer("mbappe", "Kylian Mbappe", "FR", "Real Madrid", PlayerRole.STRIKER, 10, 95, 88, 92, 42, "tone_4", "buzz", "dark"),
        RealFootballPlayer("griezmann", "Antoine Griezmann", "FR", "Atletico Madrid", PlayerRole.PLAYMAKER, 7, 86, 92, 91, 45, "tone_1", "slick", "blonde"),
        RealFootballPlayer("maignan", "Mike Maignan", "FR", "AC Milan", PlayerRole.GOALKEEPER, 16, 74, 58, 68, 93, "tone_4", "buzz", "dark"),
        // Brazil
        RealFootballPlayer("vinicius", "Vinicius Jr.", "BR", "Real Madrid", PlayerRole.STRIKER, 7, 91, 90, 89, 40, "tone_4", "fade", "dark"),
        RealFootballPlayer("neymar", "Neymar Jr.", "BR", "Santos / Brazil", PlayerRole.PLAYMAKER, 10, 87, 96, 93, 42, "tone_3", "mohawk", "dark"),
        RealFootballPlayer("alisson", "Alisson Becker", "BR", "Liverpool", PlayerRole.GOALKEEPER, 1, 74, 62, 70, 94, "tone_2", "slick", "brown"),
        // Portugal
        RealFootballPlayer("ronaldo", "Cristiano Ronaldo", "PT", "Al-Nassr", PlayerRole.STRIKER, 7, 97, 90, 93, 45, "tone_3", "fade", "dark"),
        RealFootballPlayer("bruno", "Bruno Fernandes", "PT", "Man United", PlayerRole.PLAYMAKER, 8, 89, 93, 92, 44, "tone_2", "fade", "dark"),
        RealFootballPlayer("diogocosta", "Diogo Costa", "PT", "FC Porto", PlayerRole.GOALKEEPER, 22, 72, 60, 68, 92, "tone_2", "slick", "brown"),
        // England
        RealFootballPlayer("kane", "Harry Kane", "EN", "Bayern Munich", PlayerRole.STRIKER, 9, 94, 88, 96, 45, "tone_1", "slick", "brown"),
        RealFootballPlayer("bellingham", "Jude Bellingham", "EN", "Real Madrid", PlayerRole.PLAYMAKER, 10, 90, 89, 90, 46, "tone_3", "fade", "dark"),
        RealFootballPlayer("pickford", "Jordan Pickford", "EN", "Everton", PlayerRole.GOALKEEPER, 1, 75, 58, 68, 91, "tone_1", "slick", "brown"),
        // Spain
        RealFootballPlayer("yamal", "Lamine Yamal", "ES", "FC Barcelona", PlayerRole.PLAYMAKER, 19, 86, 94, 90, 42, "tone_3", "curl", "dark"),
        RealFootballPlayer("rodri", "Rodri Hernandez", "ES", "Man City", PlayerRole.STRIKER, 16, 92, 87, 91, 48, "tone_2", "fade", "dark"),
        RealFootballPlayer("unaisimon", "Unai Simon", "ES", "Athletic Club", PlayerRole.GOALKEEPER, 23, 72, 58, 67, 91, "tone_2", "fade", "dark"),
        // Germany
        RealFootballPlayer("musiala", "Jamal Musiala", "DE", "Bayern Munich", PlayerRole.PLAYMAKER, 10, 87, 92, 91, 44, "tone_3", "fade", "dark"),
        RealFootballPlayer("wirtz", "Florian Wirtz", "DE", "Bayer Leverkusen", PlayerRole.STRIKER, 17, 88, 93, 90, 43, "tone_1", "curl", "brown"),
        RealFootballPlayer("neuer", "Manuel Neuer", "DE", "Bayern Munich", PlayerRole.GOALKEEPER, 1, 78, 62, 72, 94, "tone_1", "slick", "blonde"),
        // Italy
        RealFootballPlayer("chiesa", "Federico Chiesa", "IT", "Liverpool", PlayerRole.STRIKER, 14, 90, 88, 88, 42, "tone_2", "fade", "dark"),
        RealFootballPlayer("barella", "Nicolo Barella", "IT", "Inter Milan", PlayerRole.PLAYMAKER, 18, 88, 89, 89, 45, "tone_2", "fade", "brown"),
        RealFootballPlayer("donnarumma", "Gianluigi Donnarumma", "IT", "PSG", PlayerRole.GOALKEEPER, 99, 75, 58, 68, 94, "tone_2", "slick", "dark"),
        // Netherlands
        RealFootballPlayer("gakpo", "Cody Gakpo", "NL", "Liverpool", PlayerRole.STRIKER, 11, 91, 89, 89, 44, "tone_4", "fade", "dark"),
        RealFootballPlayer("vandijk", "Virgil van Dijk", "NL", "Liverpool", PlayerRole.PLAYMAKER, 4, 94, 80, 87, 50, "tone_3", "slick", "dark"),
        RealFootballPlayer("verbruggen", "Bart Verbruggen", "NL", "Brighton", PlayerRole.GOALKEEPER, 1, 72, 58, 67, 90, "tone_1", "slick", "blonde"),
        // Morocco
        RealFootballPlayer("hakimi", "Achraf Hakimi", "MA", "PSG", PlayerRole.STRIKER, 2, 92, 87, 88, 45, "tone_3", "fade", "dark"),
        RealFootballPlayer("ziyech", "Hakim Ziyech", "MA", "Al-Duhail", PlayerRole.PLAYMAKER, 7, 87, 95, 89, 42, "tone_3", "fade", "dark"),
        RealFootballPlayer("bounou", "Yassine Bounou", "MA", "Al-Hilal", PlayerRole.GOALKEEPER, 1, 73, 60, 68, 94, "tone_3", "curl", "dark"),
        // Japan
        RealFootballPlayer("kubo", "Takefusa Kubo", "JP", "Real Sociedad", PlayerRole.PLAYMAKER, 20, 85, 92, 90, 42, "tone_2", "slick", "dark"),
        RealFootballPlayer("mitoma", "Kaoru Mitoma", "JP", "Brighton", PlayerRole.STRIKER, 7, 88, 90, 89, 43, "tone_2", "fade", "dark"),
        RealFootballPlayer("suzuki", "Zion Suzuki", "JP", "Parma", PlayerRole.GOALKEEPER, 23, 74, 58, 67, 89, "tone_4", "fade", "dark"),
        // South Korea
        RealFootballPlayer("son", "Son Heung-min", "KR", "Tottenham", PlayerRole.STRIKER, 7, 93, 92, 94, 44, "tone_2", "slick", "dark"),
        RealFootballPlayer("leekangin", "Lee Kang-in", "KR", "PSG", PlayerRole.PLAYMAKER, 18, 86, 94, 90, 43, "tone_2", "slick", "dark"),
        RealFootballPlayer("johyeonwoo", "Jo Hyeon-woo", "KR", "Ulsan HD", PlayerRole.GOALKEEPER, 21, 72, 58, 67, 90, "tone_2", "mohawk", "dark"),
        // Nigeria
        RealFootballPlayer("osimhen", "Victor Osimhen", "NG", "Galatasaray", PlayerRole.STRIKER, 9, 95, 84, 90, 44, "tone_5", "fade", "blonde"),
        RealFootballPlayer("lookman", "Ademola Lookman", "NG", "Atalanta", PlayerRole.PLAYMAKER, 11, 89, 90, 90, 42, "tone_5", "braids", "dark"),
        RealFootballPlayer("nwabali", "Stanley Nwabali", "NG", "Chippa United", PlayerRole.GOALKEEPER, 23, 73, 58, 67, 90, "tone_5", "buzz", "dark"),
        // USA
        RealFootballPlayer("pulisic", "Christian Pulisic", "US", "AC Milan", PlayerRole.STRIKER, 10, 89, 90, 91, 43, "tone_1", "fade", "brown"),
        RealFootballPlayer("reyna", "Gio Reyna", "US", "Dortmund", PlayerRole.PLAYMAKER, 7, 86, 91, 88, 42, "tone_1", "curl", "brown"),
        RealFootballPlayer("turner", "Matt Turner", "US", "Crystal Palace", PlayerRole.GOALKEEPER, 1, 72, 58, 66, 89, "tone_1", "fade", "brown")
    )

    val kits = listOf(
        KitItem("kit_ar_home", "Albiceleste Stripes", "Argentina Classic", Color(0xFF64B5F6), Color.White, Color(0xFFFFD147), "STRIPES", 0),
        KitItem("kit_fr_home", "Les Bleus Royal", "France Home", Color(0xFF143C8B), Color(0xFF0A1D4D), Color(0xFFE63946), "SOLID", 0),
        KitItem("kit_br_home", "Selecao Canary", "Brazil Gold", Color(0xFFF6D02F), Color(0xFF138849), Color(0xFF138849), "CHEVRON", 0),
        KitItem("kit_pt_home", "Seleccao Crimson", "Portugal Home", Color(0xFFB71C2B), Color(0xFF106B3E), Color(0xFFFFD147), "SASH", 0),
        KitItem("kit_en_home", "Three Lions White", "England Classic", Color(0xFFF2F5FA), Color(0xFF16356C), Color(0xFFE63946), "SOLID", 0),
        KitItem("kit_es_home", "La Roja Scarlet", "Spain Home", Color(0xFFD3212C), Color(0xFFF4C430), Color(0xFFF4C430), "SASH", 150),
        KitItem("kit_de_home", "Die Mannschaft", "Germany Classic", Color(0xFFF0F2F5), Color(0xFF171A1F), Color(0xFFFFC107), "CHEVRON", 150),
        KitItem("kit_it_home", "Azzurri Blue", "Italy Home", Color(0xFF1565C0), Color.White, Color(0xFFFFD147), "SOLID", 150),
        KitItem("kit_nl_home", "Oranje Blaze", "Netherlands Home", Color(0xFFFF6D1F), Color(0xFF111D30), Color.White, "CHEVRON", 200),
        KitItem("kit_ma_home", "Atlas Lions Red", "Morocco Home", Color(0xFFC1272D), Color(0xFF006233), Color(0xFF006233), "SASH", 200),
        KitItem("kit_jp_home", "Samurai Blue", "Japan Origami", Color(0xFF10327A), Color(0xFF4CA8FF), Color.White, "CHEVRON", 200),
        KitItem("kit_kr_home", "Taegeuk Crimson", "South Korea Home", Color(0xFFE21E48), Color(0xFF111B33), Color(0xFF4CA8FF), "SOLID", 200),
        KitItem("kit_ng_home", "Super Eagles Neon", "Nigeria Tribute", Color(0xFF008751), Color(0xFFB8FF2C), Color.White, "ZIGZAG", 250),
        KitItem("kit_us_home", "Stars & Stripes", "USA Home", Color(0xFFF2F5FA), Color(0xFF1F3B73), Color(0xFFE63946), "SASH", 200),
        KitItem("kit_ucl_star", "UCL Starlight Midnight", "Champions Special", Color(0xFF0D1E4F), Color(0xFF3D8BFF), Color(0xFFD6E4FF), "STARLIGHT", 450),
        KitItem("kit_gold_champ", "Golden World Edition", "World Champions", Color(0xFF18181B), Color(0xFFFFD147), Color(0xFFFFD147), "SASH", 600)
    )

    val boots = listOf(
        BootItem("boot_gold_vapor", "Mercurial Gold Vapor", "Speed Pro", Color(0xFFFFD147), Color(0xFF1A1A1F), 3, 2, 0),
        BootItem("boot_neon_pred", "Predator Neon Edge", "Curve Master", Color(0xFFB8FF2C), Color(0xFF0E1D15), 2, 5, 0),
        BootItem("boot_copa_classic", "Copa Pure Heritage", "Touch Classic", Color(0xFFF3F6FA), Color(0xFF22262E), 2, 3, 180),
        BootItem("boot_phantom_blue", "Phantom Velocity", "UCL Edition", Color(0xFF3D8BFF), Color(0xFF0B1C3D), 4, 3, 300),
        BootItem("boot_crimson_flame", "Future Crimson Bolt", "Power Strike", Color(0xFFFF4D6A), Color(0xFF2B0B14), 5, 2, 420),
        BootItem("boot_emerald_pro", "Tiempo Emerald Carbon", "Elite Pro", Color(0xFF18D688), Color(0xFF062619), 4, 4, 520)
    )

    val balls = listOf(
        BallItem("ball_world_gold", "Al Rihla Gold", "World Cup Final Ball", Color(0xFFF6F7F9), Color(0xFFD4A024), Color(0xFFFFD147), "DIAMOND", 0),
        BallItem("ball_ucl_star", "UCL Starlight Pro", "Champions Night Ball", Color(0xFFF4F7FC), Color(0xFF184299), Color(0xFF3D8BFF), "STAR", 0),
        BallItem("ball_tango_classic", "Tango Heritage", "Classic Pentagon", Color(0xFFF2F2F2), Color(0xFF1D1E22), Color.White, "PENTAGON", 150),
        BallItem("ball_samba_neon", "Samba Electric", "High-Vis Lime", Color(0xFFE7FF4D), Color(0xFF0E3823), Color(0xFFB8FF2C), "DIAMOND", 250),
        BallItem("ball_galaxy_carbon", "Galaxy Carbon", "Stealth Aero", Color(0xFF232B38), Color(0xFF53A8FF), Color(0xFF53A8FF), "STAR", 380),
        BallItem("ball_inferno_strike", "Inferno Match", "Crimson Curve", Color(0xFFFFF3E0), Color(0xFFE53935), Color(0xFFFF6D00), "INFERNO", 500)
    )

    val stadiums = listOf(
        StadiumItem(
            id = "stadium_lusail",
            name = "Lusail Golden Bowl",
            city = "Lusail • World Cup Final",
            capacity = "88,966",
            skyTop = Color(0xFF07111F),
            skyBottom = Color(0xFF172C26),
            floodlightColor = Color(0xFFFFE49E),
            turfLight = Color(0xFF1F6E42),
            turfDark = Color(0xFF185834),
            crowdAccent = Color(0xFFFFD147),
            netColor = Color(0xFFF2F6F5),
            unlockCost = 0
        ),
        StadiumItem(
            id = "stadium_bernabeu",
            name = "Bernabeu Starlight",
            city = "Madrid • European Nights",
            capacity = "81,044",
            skyTop = Color(0xFF050B1F),
            skyBottom = Color(0xFF10244D),
            floodlightColor = Color(0xFFAAD0FF),
            turfLight = Color(0xFF1D6B44),
            turfDark = Color(0xFF165435),
            crowdAccent = Color(0xFF3D8BFF),
            netColor = Color(0xFFEAF2FF),
            unlockCost = 0
        ),
        StadiumItem(
            id = "stadium_maracana",
            name = "Maracana Carnival",
            city = "Rio de Janeiro • Samba Bowl",
            capacity = "78,838",
            skyTop = Color(0xFF0B1F19),
            skyBottom = Color(0xFF1F4733),
            floodlightColor = Color(0xFFE5FF9E),
            turfLight = Color(0xFF257D48),
            turfDark = Color(0xFF1C6539),
            crowdAccent = Color(0xFFB8FF2C),
            netColor = Color(0xFFF7FFF2),
            unlockCost = 280
        ),
        StadiumItem(
            id = "stadium_wembley",
            name = "Wembley Arch Night",
            city = "London • Cup Final",
            capacity = "90,000",
            skyTop = Color(0xFF090F1A),
            skyBottom = Color(0xFF1E2B42),
            floodlightColor = Color(0xFFFFFFFF),
            turfLight = Color(0xFF1C6942),
            turfDark = Color(0xFF165233),
            crowdAccent = Color(0xFFFF4D6A),
            netColor = Color.White,
            unlockCost = 350
        ),
        StadiumItem(
            id = "stadium_sansiro",
            name = "San Siro Cauldron",
            city = "Milan • Derby Stage",
            capacity = "75,817",
            skyTop = Color(0xFF140B1A),
            skyBottom = Color(0xFF281938),
            floodlightColor = Color(0xFFFFC7A6),
            turfLight = Color(0xFF1B633E),
            turfDark = Color(0xFF154E30),
            crowdAccent = Color(0xFFFF7043),
            netColor = Color(0xFFF5ECE6),
            unlockCost = 420
        ),
        StadiumItem(
            id = "stadium_tokyo",
            name = "Tokyo Neon Arena",
            city = "Tokyo • Cyber Cup",
            capacity = "68,000",
            skyTop = Color(0xFF060E1C),
            skyBottom = Color(0xFF102A3C),
            floodlightColor = Color(0xFF8CFFEB),
            turfLight = Color(0xFF19754D),
            turfDark = Color(0xFF135C3C),
            crowdAccent = Color(0xFF2CE6C8),
            netColor = Color(0xFFE0FFF9),
            unlockCost = 550
        )
    )

    fun nationByCode(code: String): FootballNation =
        nations.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: nations.first()

    fun playerById(id: String): RealFootballPlayer =
        players.firstOrNull { it.id == id } ?: players.first()

    fun playersForNation(code: String): List<RealFootballPlayer> =
        players.filter { it.countryCode.equals(code, ignoreCase = true) }

    fun goalkeeperForNation(code: String): RealFootballPlayer =
        players.firstOrNull { it.countryCode.equals(code, ignoreCase = true) && it.role == PlayerRole.GOALKEEPER }
            ?: players.first { it.role == PlayerRole.GOALKEEPER }

    fun kitById(id: String): KitItem =
        kits.firstOrNull { it.id == id } ?: kits.first()

    fun bootById(id: String): BootItem =
        boots.firstOrNull { it.id == id } ?: boots.first()

    fun ballById(id: String): BallItem =
        balls.firstOrNull { it.id == id } ?: balls.first()

    fun stadiumById(id: String): StadiumItem =
        stadiums.firstOrNull { it.id == id } ?: stadiums.first()

    fun skinById(id: String): AvatarSkinPreset =
        skinTones.firstOrNull { it.id == id } ?: skinTones[2]

    fun hairColorById(id: String): AvatarHairColorPreset =
        hairColors.firstOrNull { it.id == id } ?: hairColors.first()
}
