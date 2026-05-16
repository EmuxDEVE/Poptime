package com.example.memall2.mapping
//mappa tra mood/situazioni e generi e keywords
object RecommendationMapper {

    val availableMoods = listOf(
        "Divertente/Leggero", "Triste/Commovente", "Teso/Spaventoso",
        "Romantico", "Riflessivo", "Avventuroso/Adrenalinico"
    )

    val availableSituations = listOf(
        "Da solo", "Con amici", "Con il partner", "Con la famiglia"
    )

    val moodToCriteria = mapOf(
        "Divertente/Leggero" to MappingCriteria(
            genres = listOf("Commedia", "Animazione"),
            keywordNames = listOf("comedy", "funny", "humor", "laugh", "joke","friendship","unlikely friendship","buddy",
                "feel good", "lighthearted", "parody", "satire", "slapstick","comedy of errors","euphoric","stupidity",
                "romcom","best friends","buddy film","misadventure","friends","buddy comedy","joyful","animated comedy",
                "physical comedy", "workplace comedy", "fish out of water", "mistaken identity", "underdog", "cheerful",
                "uplifting", "carefree", "witty", "clever", "heartwarming comedy"),
            negativeKeywordNames = listOf("tragedy", "death", "sadness", "war", "horror", "drama", "depression", "dark", "serious", "disturbing")
        ),
        "Triste/Commovente" to MappingCriteria(
            genres = listOf("Dramma"),
            keywordNames = listOf("death","tragedy", "loss","funeral", "cry", "sad", "emotional", "tear", "depression", "sadness",
                "grief", "heartbreak", "melancholy", "moving","mental health","depressed","tragic","great depression",
                "death row","nazi","distressing","dramatic","unsociability","insanity","regret","death of father",
                "terminal illness", "cancer", "alzheimer's", "dementia", "sacrifice", "loss of parent", "childhood trauma",
                "coming of age drama", "bittersweet", "poignant", "tearjerker", "emotional journey", "family drama", "separation"),
            negativeKeywordNames = listOf("comedy", "funny", "slapstick", "party", "lighthearted", "mindless")
        ),
        "Teso/Spaventoso" to MappingCriteria(
            genres = listOf("Horror", "Thriller", "Mistero"),
            keywordNames = listOf("horror", "thriller", "suspense", "murder", "death", "fear", "scary","ambiguous","psychological thriller",
                "mutilation", "ghost", "entity","supernatural horror", "exorcism", "paranormal investigation","detective",
                "demonic","paranormal","curse", "demon", "supernatural", "slasher", "monster", "jump scare","serial killer",
                "creepy", "haunting", "terror","frightened","psychological horror","survival horror","body horror","tense",
                "disturbed","psychological warfare", "mind games", "stalker", "kidnapping", "home invasion", "isolation",
                "claustrophobic", "woods", "cabin in the woods", "found footage", "gore", "blood", "zombie", "vampire",
                "werewolf", "possessed", "occult", "ritual"),
            negativeKeywordNames = listOf("comedy", "funny", "romance", "feel-good", "musical", "wholesome", "family-friendly")
        ),
        "Romantico" to MappingCriteria(
            genres = listOf("Romance", "Commedia"),
            keywordNames = listOf("love", "romance", "relationship", "marriage", "wedding","secret love",
                "couple", "romantic", "passion", "dating", "crush", "heartwarming", "valentine's day",
                "date","friends in love","break-up","sentimental","teenage crush","soulmates","second chance romance",
                "enemies to lovers", "arranged marriage", "workplace romance", "long distance relationship", "reunion",
                "first kiss", "proposal", "engagement", "anniversary", "romantic drama", "love triangle", "unrequited love"),
            negativeKeywordNames = listOf("horror", "gore", "suspense", "thriller", "war", "death", "cynical", "bleak", "disturbing")
        ),
        "Riflessivo" to MappingCriteria(
            genres = listOf("Dramma", "Documentario", "Fantascienza"),
            keywordNames = listOf(
                "philosophy", "life", "meaning", "deep", "hopeful", "thought", "existential",
                "existentialist", "introspective", "mind-bending", "complex", "meditative",
                "biography", "unsociability", "metaphysical", "consciousness", "free will",
                "dreams", "regret", "choice", "fleeting", "identity", "reality", "being human","time loop",
                "alternate reality", "moral dilemma", "ethics", "human condition", "social commentary", "coming of age",
                "midlife crisis", "aging", "memory", "legacy", "purpose", "spiritual journey", "philosophical discussion"),
            negativeKeywordNames = listOf("slapstick", "party", "mindless action", "superficial", "simple", "action-packed")
        ),
        "Avventuroso/Adrenalinico" to MappingCriteria(
            genres = listOf("Azione", "Avventura", "Fantascienza"),
            keywordNames = listOf(
                "action", "adventure", "chase", "fight", "explosion",
                "war", "battle", "quest", "journey", "epic", "stunts", "superhero",
                "fast-paced", "spy", "mission", "shotgun", "time travel", "action hero", "aggressive",
                "powerful", "rescue", "ex special forces", "ex-cia agent", "army veteran",
                "marvel cinematic universe (mcu)", "battlefield", "mercenary", "martial arts",
                "car chase", "street racing", "fast cars",
                "heist", "undercover", "double agent",
                "assassin", "hitman", "underworld", "bounty hunter",
                "post-apocalyptic", "wasteland", "survival", "dystopia",
                "gladiator", "arena", "sword fight", "ancient war",
                "alien invasion", "space battle", "galactic war", "starship",
                "cyberpunk", "artificial intelligence", "virtual reality",
                "revenge", "vigilante", "justice",
                "espionage", "secret agent", "covert ops",
                "explosive finale", "final showdown", "one man army","pirates",
                "treasure hunt", "jungle", "desert", "mountain climbing", "extreme sports",
                "racing", "motorcycle", "prison break", "escape", "survival thriller", "disaster",
                "natural disaster", "tsunami", "earthquake", "volcano", "tornado"
            ),

            negativeKeywordNames = listOf("slow burn", "dialogue-heavy", "romance", "drama", "philosophical", "quiet")
        )
    )

    val situationToCriteria = mapOf(
        "Da solo" to MappingCriteria(
            genres = listOf("Thriller", "Documentario", "Fantascienza", "Dramma", "Mistero"),
            keywordNames = listOf(
                "introspective", "thought-provoking", "complex", "mind-bending",
                "slow burn", "atmospheric", "character study", "philosophy",
                "life", "meaning", "deep", "hopeful", "thought", "meditative",
                "existentialism", "psychological drama", "loneliness", "solitude",
                "isolation", "inner conflict", "self-discovery", "tragedy",
                "nihilism", "dream", "hallucination", "parallel world","minimalist", "art house",
                "experimental", "surreal", "stream of consciousness", "monologue", "one-person show",
                "cabin fever", "desert island", "trapped", "confined space"
            ),
            negativeKeywordNames = listOf("party", "kid-friendly", "family", "social", "crowd-pleaser")
        ),
        "Con amici" to MappingCriteria(
            genres = listOf("Commedia", "Horror", "Azione", "Avventura"),
            keywordNames = listOf(
                "fun", "group", "party", "friends", "social", "adventure",
                "superhero","best friends","buddy film","misadventure",
                "blockbuster", "slasher", "cult classic","comedy", "funny",
                "parody", "humor", "laugh", "joke","friendship","unlikely friendship","buddy",
                "road trip", "zombie", "teen comedy", "camp", "wild", "chaos",
                "party gone wrong", "drinking", "prank", "festival","bachelor party", "girls night out",
                "spring break", "college", "university", "fraternity", "sorority", "group dynamics",
                "ensemble cast", "multiple protagonists", "competition", "game night"
            ),
            negativeKeywordNames = listOf("slow burn", "romance", "drama", "introspective",
                "biography", "documentary")
        ),
        "Con il partner" to MappingCriteria(
            genres = listOf("Romance", "Dramma", "Commedia", "Musicale"),
            keywordNames = listOf(
                "love", "romance", "couple", "date", "relationship", "intimacy",
                "heartwarming", "passion", "emotional", "marriage", "wedding","secret love",
                "romantic", "dating", "crush", "heartwarming", "valentine's day",
                "honeymoon", "soulmates", "first love", "forbidden love",
                "desire", "romantic comedy", "triangle relationship",
                "long-distance relationship", "proposal", "true love","anniversary",
                "honeymoon", "romantic getaway", "couple's retreat", "relationship counseling",
                "rekindling romance", "mature romance", "second chance", "romantic suspense"
            ),
            negativeKeywordNames = listOf("horror", "gore", "gross-out comedy", "breakup", "cynical", "depressing")
        ),
        "Con la famiglia" to MappingCriteria(
            genres = listOf("Animazione", "Per famiglie", "Avventura", "Fantasia", "Musicale"),
            keywordNames = listOf(
                "family", "children","joyful","kid-friendly", "wholesome", "magic",
                "animated","coming-of-age", "fantasy", "feel-good","kids",
                "funny", "humor", "laugh", "feel good", "animal",
                "talking animals", "friendship", "teamwork", "holiday",
                "Christmas", "fairy tale", "musical number", "superhero family",
                "siblings", "parent-child relationship", "adventure for all ages",
                "grandparents", "multi-generational", "family reunion", "family vacation",
                "siblings rivalry", "adoption", "foster family", "single parent", "family values",
                "life lessons", "moral story", "educational", "inspirational"
            ),
            negativeKeywordNames = listOf("horror", "gore", "violence", "sex", "profanity", "murder", "thriller", "adult themes", "R-rated", "strong language", "drug use", "psychological")
        )
    )


    val weatherToCriteria = mapOf(
        "Thunderstorm" to MappingCriteria(
            genres = listOf("Horror", "Azione", "Thriller"),
            keywordNames = listOf(
                "storm", "fear", "suspense", "power", "chaos", "intensity", "danger", "claustrophobic",
                "paranoia", "survival", "lightning", "thunder", "tempest", "hurricane", "tornado",
                "natural disaster", "catastrophe", "apocalypse", "destruction", "violence", "rage",
                "fury", "explosive", "dramatic", "crisis", "emergency", "panic", "terror", "wild",
                "unleashed", "uncontrollable", "fierce", "brutal", "savage", "monster", "beast",
                "demon", "supernatural", "possessed", "haunted", "cursed", "evil", "dark forces",
                "psychological horror", "survival horror", "slasher", "serial killer", "murder",
                "revenge", "vigilante", "action hero", "explosion", "battle", "war", "combat"
            ),
            negativeKeywordNames = listOf("comedy", "feel-good", "romance", "musical", "calm", "uplifting", "wholesome", "peaceful", "gentle", "lighthearted")
        ),

        "Drizzle" to MappingCriteria(
            genres = listOf("Romance", "Dramma", "Commedia"),
            keywordNames = listOf(
                "rain", "gentle", "love", "melancholy", "soft", "nostalgia", "quiet", "intimacy",
                "atmospheric", "romantic", "tender", "sweet", "heartwarming", "cozy", "comfortable",
                "peaceful", "serene", "calm", "soothing", "contemplative", "reflective", "bittersweet",
                "relationship", "couple", "date", "first love", "romantic comedy", "wedding", "marriage",
                "paris", "cafe", "bookstore", "library", "small town", "countryside", "garden",
                "poetry", "art", "music", "piano", "acoustic", "indie", "slice of life", "coming of age",
                "friendship", "family", "warm", "comforting", "hopeful", "optimistic", "feel good"
            ),
            negativeKeywordNames = listOf("adventure", "action", "sun", "party", "epic", "explosion", "violence", "war", "horror")
        ),

        "Rain" to MappingCriteria(
            genres = listOf("Dramma", "Mistero", "Thriller", "Romance"),
            keywordNames = listOf(
                "rain", "cozy", "sadness", "investigation", "loneliness", "reflection", "noir",
                "atmospheric", "melancholy", "detective", "crime", "murder mystery", "police",
                "investigation", "secrets", "conspiracy", "betrayal", "lies", "deception", "truth",
                "psychology", "mental health", "depression", "grief", "loss", "tragedy", "death",
                "funeral", "memory", "flashback", "past", "regret", "guilt", "redemption", "forgiveness",
                "city", "urban", "street", "alley", "night", "darkness", "shadow", "grey", "bleak",
                "isolation", "solitude", "introspective", "character study", "emotional", "moving",
                "tear", "cry", "heartbreak", "separation", "divorce", "breakup", "end", "final"
            ),
            negativeKeywordNames = listOf("adventure", "action", "sun", "party", "feel-good",
                "uplifting", "epic", "comedy", "musical")
        ),

        "Snow" to MappingCriteria(
            genres = listOf("Fantasia", "Famiglia", "Avventura", "Mistero"),
            keywordNames = listOf(
                "snow", "winter", "magic", "survival", "cold", "wonder", "festive", "isolation",
                "christmas", "holiday", "cozy", "fairy tale", "fantasy", "magical", "enchanted",
                "frozen", "ice", "blizzard", "cabin", "fireplace", "family", "children", "kids",
                "animated", "talking animals", "friendship", "teamwork", "adventure", "quest",
                "journey", "discovery", "treasure", "castle", "kingdom", "princess", "prince",
                "witch", "wizard", "spell", "potion", "dragon", "forest", "mountain", "village",
                "wholesome", "innocent", "pure", "joyful", "celebration", "tradition", "legend",
                "myth", "folklore", "story", "tale", "bedtime story", "moral", "lesson", "values",
                "santa claus", "reindeer", "sleigh", "gift", "present", "miracle", "hope", "love"
            ),
            negativeKeywordNames = listOf("summer", "beach", "sun", "desert", "tropical", "horror", "violence", "war", "death")
        ),

        "Clear" to MappingCriteria(
            genres = listOf("Avventura", "Commedia", "Azione", "Animazione"),
            keywordNames = listOf(
                "sun", "adventure", "feel-good", "journey", "freedom", "bright", "optimism", "energy",
                "road trip", "summer", "uplifting", "vibrant", "beach", "vacation", "travel", "exotic",
                "tropical", "island", "ocean", "surfing", "swimming", "party", "festival", "celebration",
                "fun", "joy", "happiness", "laughter", "comedy", "funny", "humor", "joke", "friendship",
                "buddy", "team", "group", "superhero", "marvel", "action", "adventure", "quest",
                "treasure hunt", "pirate", "exploration", "discovery", "new world", "courage", "hero",
                "victory", "triumph", "success", "achievement", "dream", "aspiration", "motivation",
                "inspiration", "youth", "young", "teenager", "school", "college", "sport", "competition",
                "race", "speed", "fast", "exciting", "thrilling", "dynamic", "colorful", "musical",
                "dance", "song", "rhythm", "beat", "concert", "performance", "show", "entertainment"
            ),
            negativeKeywordNames = listOf("war", "holocaust", "death", "sadness", "drama", "tragedy", "horror", "depression", "bleak", "dystopian", "disturbing", "psychological", "dark", "noir")
        ),

        "Clouds" to MappingCriteria(
            genres = listOf("Dramma", "Fantascienza", "Documentario"),
            keywordNames = listOf(
                "thought-provoking", "life", "mystery", "grey", "calm", "introspective", "uncertainty",
                "subtle", "meditative", "character study", "philosophy", "existential", "meaning",
                "purpose", "identity", "reality", "truth", "science", "future", "technology", "ai",
                "artificial intelligence", "space", "alien", "robot", "android", "cyberpunk", "dystopia",
                "utopia", "time travel", "parallel universe", "dimension", "consciousness", "mind",
                "memory", "dream", "hallucination", "biography", "documentary", "real story", "true story",
                "historical", "period piece", "war", "politics", "social", "society", "culture",
                "human condition", "psychology", "mental", "intellectual", "academic", "research",
                "experiment", "discovery", "invention", "genius", "scientist", "professor", "student",
                "learning", "knowledge", "wisdom", "understanding", "revelation", "epiphany"
            ),
            negativeKeywordNames = listOf("action", "explosion", "slapstick", "party", "sunny", "vibrant", "blockbuster", "mindless", "shallow")
        ),

        "Mist" to MappingCriteria(
            genres = listOf("Thriller", "Mistero", "Fantascienza"),
            keywordNames = listOf(
                "fog", "unknown", "dark", "hidden", "secrets", "blurred", "enigmatic", "unclear",
                "eerie", "gothic", "paranoia", "mystery", "puzzle", "riddle", "clue", "investigation",
                "detective", "spy", "espionage", "conspiracy", "cover-up", "government", "agent",
                "surveillance", "hidden identity", "double agent", "betrayal", "deception", "lies",
                "manipulation", "mind games", "psychological", "twisted", "complex", "labyrinth",
                "maze", "confusing", "ambiguous", "uncertain", "doubt", "suspicion", "paranoid",
                "thriller", "suspense", "tension", "anticipation", "fear", "anxiety", "nervous",
                "edge", "danger", "threat", "risk", "peril", "jeopardy", "vulnerable", "exposed",
                "isolated", "alone", "abandoned", "lost", "trapped", "confined", "claustrophobic"
            ),
            negativeKeywordNames = listOf("comedy", "feel-good", "sun", "romance", "clear", "uplifting", "straightforward", "simple", "obvious")
        ),

        "Fog" to MappingCriteria(
            genres = listOf("Horror", "Thriller", "Dramma"),
            keywordNames = listOf(
                "fog", "fear", "mystery", "uncertainty", "creeping", "haunting", "claustrophobic",
                "ominous", "supernatural", "eerie", "horror", "scary", "frightening", "terrifying",
                "nightmare", "demon", "ghost", "spirit", "entity", "possession", "exorcism", "curse",
                "haunted house", "cemetery", "graveyard", "death", "murder", "killer", "serial killer",
                "slasher", "blood", "gore", "violence", "brutal", "savage", "monster", "creature",
                "beast", "werewolf", "vampire", "zombie", "undead", "apocalypse", "survival",
                "isolation", "abandoned", "deserted", "empty", "silent", "quiet", "still", "calm",
                "before the storm", "tension", "build-up", "anticipation", "dread", "foreboding",
                "premonition", "warning", "sign", "omen", "prophecy", "destiny", "fate", "doom",
                "tragic", "melancholy", "sad", "depressing", "dark", "noir", "gothic", "atmospheric"
            ),
            negativeKeywordNames = listOf("comedy", "feel-good", "sun", "romance", "adventure", "uplifting", "bright", "cheerful", "happy")
        )
    )
}

data class MappingCriteria(
    val keywordIds: List<Int> = emptyList(),
    val genres: List<String> = emptyList(),
    val keywordNames: List<String> = emptyList(),
    val negativeKeywordNames: List<String> = emptyList()
)