package com.example.data

object KathaSeedData {

    val supportedLanguages = listOf(
        AppLanguageOption("en", "English", "English"),
        AppLanguageOption("hi", "हिंदी", "Hindi"),
        AppLanguageOption("ta", "தமிழ்", "Tamil"),
        AppLanguageOption("te", "తెలుగు", "Telugu"),
        AppLanguageOption("bn", "বাংলা", "Bengali"),
        AppLanguageOption("kn", "ಕನ್ನಡ", "Kannada"),
        AppLanguageOption("mr", "मराठी", "Marathi"),
        AppLanguageOption("ml", "മലയാളം", "Malayalam"),
        AppLanguageOption("gu", "ગુજરાતી", "Gujarati"),
        AppLanguageOption("pa", "ਪੰਜਾਬੀ", "Punjabi"),
        AppLanguageOption("or", "ଓଡ଼ିଆ", "Odia"),
        AppLanguageOption("as", "অসমীয়া", "Assamese"),
        AppLanguageOption("ur", "اردو", "Urdu"),
        AppLanguageOption("es", "Español", "Spanish"),
        AppLanguageOption("fr", "Français", "French"),
        AppLanguageOption("de", "Deutsch", "German"),
        AppLanguageOption("ja", "日本語", "Japanese")
    )

    // 100% Free Reward Coin Bundles (no real-money charges; earned via loyalty & cloud check-ins)
    val coinPacks = listOf(
        CoinPackItem("pack_starter", 25, 10, 15, "FREE", "DAILY REWARD BUNDLE", true),
        CoinPackItem("pack_streak", 50, 25, 25, "FREE", "STREAK BONUS • 100% FREE", true),
        CoinPackItem("pack_marathon", 100, 40, 35, "FREE", "BINGE LISTENER GIFT", true),
        CoinPackItem("pack_classic", 150, 60, 50, "FREE", "PUBLIC DOMAIN PATRON", false),
        CoinPackItem("pack_studio", 250, 100, 80, "FREE", "COMMUNITY APPRECIATION", false)
    )

    val streakFaqs = listOf(
        FaqItem(
            "What is a Listening Streak?",
            "A Listening Streak tracks consecutive days you tune into any copyright-free KathaFM audio drama. Keep your flame alive daily to unlock bonus coins and Jackpot chests."
        ),
        FaqItem(
            "How do Jackpot Days work?",
            "Every 5th consecutive day unlocks a Golden Jackpot Day worth 10 to 25 bonus coins, synced securely to your Google account in the cloud."
        ),
        FaqItem(
            "What happens if I miss a day?",
            "Your streak pauses until you check in again. Claiming your daily listening check-in restores momentum and adds instant coins to your cloud wallet."
        )
    )

    val storeFaqs = listOf(
        FaqItem(
            "Are all KathaFM audio series completely free and legal?",
            "Yes! Every audio drama on KathaFM is 100% free and legally licensed under Public Domain (CC0 / Pre-1928 classics adapted for audio drama) or Original CC0 1.0 Audio Dramas."
        ),
        FaqItem(
            "How do I earn free coins to unlock bonus episodes?",
            "Watch short spotlights in Watch & Earn (1 Ad = 1 Coin, 7 Ads = 10 Coins, 13 Ads = 20 Coins), claim daily free bundles, maintain streaks, solve story trivia, or redeem promo codes like KATHA50."
        ),
        FaqItem(
            "Do my coins and listening progress sync across devices?",
            "Yes! Signing in with Google securely backs up your coin wallet, family profiles, unlocked episodes, streaks, and playback progress to Firebase Cloud Firestore."
        ),
        FaqItem(
            "Does KathaFM charge real money or collect UPI/card info?",
            "Never. KathaFM is 100% free with zero real-money purchases, zero subscriptions, and zero payment credentials collected."
        )
    )

    val triviaQuestions = listOf(
        TriviaQuestion(
            1,
            "In 'Surya Kavacham - The Eclipse Blade', what awakens when the twin moons align?",
            listOf("The Solar Armor", "The Iron Compass", "The Jade Lantern", "The River Bell"),
            0,
            15
        ),
        TriviaQuestion(
            2,
            "Which timeless public-domain revenge classic inspires 'Count of Obsidian'?",
            listOf("The Count of Monte Cristo", "Treasure Island", "Pride and Prejudice", "The Time Machine"),
            0,
            20
        ),
        TriviaQuestion(
            3,
            "In 'Vikram & The Shadow Spirit', what does the riddle spirit demand on every midnight walk?",
            listOf("A truthful verdict", "A golden crown", "A silver flute", "A stolen map"),
            0,
            25
        ),
        TriviaQuestion(
            4,
            "Which ancient public-domain treatise inspires the financial thriller 'Chanakya's Cipher'?",
            listOf("The Arthashastra", "The Odyssey", "The Iliad", "The Inferno"),
            0,
            20
        )
    )

    fun initialProfiles(): List<UserProfileEntity> = listOf(
        UserProfileEntity(
            id = "profile_primary",
            name = "Listener",
            avatarStyle = 0,
            avatarColorHex = 0xFF3A2D4F,
            isPrimary = true,
            isJoined = true,
            streakDays = 565,
            coinBalance = 15,
            premiumMinutesLeft = 300,
            premiumExpiry = "FREE FOREVER • CC0",
            totalMinutesListened = 1840
        ),
        UserProfileEntity(
            id = "profile_arjun",
            name = "arjun",
            avatarStyle = 1,
            avatarColorHex = 0xFF0E3D3A,
            isPrimary = false,
            isJoined = true,
            streakDays = 142,
            coinBalance = 45,
            premiumMinutesLeft = 240,
            totalMinutesListened = 640
        ),
        UserProfileEntity(
            id = "profile_meera",
            name = "meera",
            avatarStyle = 2,
            avatarColorHex = 0xFFD81B60,
            isPrimary = false,
            isJoined = true,
            streakDays = 88,
            coinBalance = 20,
            premiumMinutesLeft = 180,
            totalMinutesListened = 410
        ),
        UserProfileEntity(
            id = "profile_vikram",
            name = "vikram",
            avatarStyle = 3,
            avatarColorHex = 0xFF558B2F,
            isPrimary = false,
            isJoined = true,
            streakDays = 34,
            coinBalance = 12,
            premiumMinutesLeft = 120,
            totalMinutesListened = 290
        ),
        UserProfileEntity(
            id = "profile_guest",
            name = "family_guest",
            avatarStyle = 4,
            avatarColorHex = 0xFF37474F,
            isPrimary = false,
            isJoined = false,
            streakDays = 0,
            coinBalance = 10,
            premiumMinutesLeft = 60,
            totalMinutesListened = 0
        )
    )

    /**
     * 24 completely legal, 100% free Public Domain (Pre-1928 classics adapted into dark-cinema
     * episodic audio dramas) and Original CC0 1.0 KathaFM Studio audio drama series.
     * Preserves the exact same gripping cinematic audio-drama style, multilingual tags, and genres.
     */
    fun initialSeries(): List<SeriesEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            // 1. Featured Hero (Epic Fantasy — Original CC0)
            SeriesEntity(
                id = "surya_kavacham",
                title = "Surya Kavacham - The Eclipse Blade",
                localizedTitle = "సూర్య కవచం",
                author = "KathaFM Original Studio (CC0)",
                genre = "Epic Fantasy",
                language = "తెలుగు",
                tagsCsv = "Action|Epic Fantasy|Reincarnation",
                synopsis = "When an ancient solar forge awakens beneath the Deccan plateau during a total eclipse, a humble blacksmith's son inherits the legendary Surya Kavacham to stand against seven astral warlords.",
                playsLabel = "14.2M",
                rating = 4.9f,
                totalEpisodes = 180,
                currentEpisode = 4,
                progressFraction = 0.28f,
                isFeaturedHero = true,
                isTopPick = true,
                popularRank = 1,
                isTopRated = true,
                inMyList = true,
                inHistory = true,
                lastPlayedAt = now - 90_000,
                savedEpisodesCount = 3,
                coverVariant = 0,
                tintHex = 0xFF6A1B9A,
                likesCount = 1248,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            ),
            // 2. Default Mini-Player Series (Revenge Empire Drama — Public Domain Adaptation: Count of Monte Cristo)
            SeriesEntity(
                id = "count_of_obsidian",
                title = "Count of Obsidian",
                localizedTitle = "కౌంట్ ఆఫ్ ఒబ్సిడియన్",
                author = "Alexandre Dumas (Public Domain Adaptation)",
                genre = "Male Drama",
                language = "తెలుగు",
                tagsCsv = "Revenge|Crime|Empire|Audio Cinema",
                synopsis = "Betrayed on the eve of his wedding and imprisoned for fourteen years in an island fortress, a brilliant young navigator escapes with the secret of an ancient fortune—returning in disguise to dismantle the syndicate that framed him.",
                playsLabel = "18.6M",
                rating = 4.9f,
                totalEpisodes = 220,
                currentEpisode = 13,
                progressFraction = 0.62f,
                isTopPick = true,
                popularRank = 2,
                isTopRated = true,
                inMyList = true,
                isDownloaded = true,
                inHistory = true,
                lastPlayedAt = now - 30_000,
                savedEpisodesCount = 5,
                coverVariant = 1,
                tintHex = 0xFFD84315,
                likesCount = 984,
                licenseInfo = "Public Domain Adaptation (1844) • 100% Free"
            ),
            // 3. New Arrival (Original CC0 — High-Stakes Strategy Thriller)
            SeriesEntity(
                id = "dark_horse_gambit",
                title = "Dark Horse Gambit",
                localizedTitle = "డార్క్ హార్స్ గ్యాంబిట్",
                author = "KathaFM Original Studio (CC0)",
                genre = "Male Drama",
                language = "తెలుగు",
                tagsCsv = "Thriller|Power Play|Boardroom",
                synopsis = "An underestimated junior strategist enters a ruthless underground tournament of corporate dynasties, turning every betrayal into a masterstroke.",
                playsLabel = "6.4M",
                rating = 4.7f,
                totalEpisodes = 95,
                currentEpisode = 1,
                progressFraction = 0.0f,
                isNewArrival = true,
                coverVariant = 2,
                tintHex = 0xFFAD1457,
                likesCount = 412,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            ),
            // 4. New Arrival (Public Domain Adaptation: Arthashastra)
            SeriesEntity(
                id = "chanakya_cipher",
                title = "Chanakya's Cipher",
                localizedTitle = "చాణక్య రహస్యం",
                author = "Kautilya (Public Domain Adaptation)",
                genre = "Male Drama",
                language = "తెలుగు",
                tagsCsv = "Finance|Strategy|Thriller",
                synopsis = "Inspired by the ancient public-domain Arthashastra, a street-smart auditor decodes a 2,300-year-old treatise on statecraft to outmaneuver an empire of shadow bankers.",
                playsLabel = "5.8M",
                rating = 4.8f,
                totalEpisodes = 110,
                currentEpisode = 1,
                progressFraction = 0.0f,
                isNewArrival = true,
                coverVariant = 3,
                tintHex = 0xFF1565C0,
                likesCount = 389,
                licenseInfo = "Public Domain Adaptation (Ancient Text) • 100% Free"
            ),
            // 5. New Arrival (Original CC0 — System Cultivation Fantasy)
            SeriesEntity(
                id = "astral_codex_zero",
                title = "Astral Codex Zero",
                localizedTitle = "ఆస్ట్రల్ కోడెక్స్ జీరో",
                author = "KathaFM Original Studio (CC0)",
                genre = "Eastern Fantasy",
                language = "తెలుగు",
                tagsCsv = "System|Cultivation|Action",
                synopsis = "When a bronze observatory compass binds to a forgotten scholar's pulse, every martial quest and hidden ruin becomes a live mission toward celestial mastery.",
                playsLabel = "9.2M",
                rating = 4.8f,
                totalEpisodes = 260,
                currentEpisode = 2,
                progressFraction = 0.14f,
                isNewArrival = true,
                isTopPick = true,
                coverVariant = 0,
                tintHex = 0xFF4527A0,
                likesCount = 740,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            ),
            // 6. History / Epic Eastern Fantasy (Public Domain Adaptation: Baital Pachisi)
            SeriesEntity(
                id = "vikram_shadow_spirit",
                title = "Vikram & The Shadow Spirit",
                localizedTitle = "విక్రమ్ అండ్ ది షాడో స్పిరిట్",
                author = "Somadeva (Public Domain Adaptation)",
                genre = "Eastern Fantasy",
                language = "తెలుగు",
                tagsCsv = "Dark Fantasy|Mythology|Mystery",
                synopsis = "On a storm-drenched midnight, King Vikramaditya carries a cunning forest spirit across twenty-five perilous riddles—where a single false judgment means doom for the entire kingdom.",
                playsLabel = "21.4M",
                rating = 4.9f,
                totalEpisodes = 160,
                currentEpisode = 149,
                progressFraction = 0.78f,
                isTopPick = true,
                popularRank = 3,
                isTopRated = true,
                inHistory = true,
                inMyList = true,
                lastPlayedAt = now - 180_000,
                savedEpisodesCount = 4,
                coverVariant = 1,
                tintHex = 0xFF283593,
                likesCount = 1580,
                licenseInfo = "Public Domain Adaptation (Baital Pachisi) • 100% Free"
            ),
            // 7. Trailer / Discover Reel (Original CC0 — Hidden Heir Drama)
            SeriesEntity(
                id = "heir_of_ashes",
                title = "Heir of Ashes",
                localizedTitle = "బూడిద నుండి సింహాసనం",
                author = "KathaFM Original Studio (CC0)",
                genre = "Low Fantasy",
                language = "తెలుగు",
                tagsCsv = "Billionaire|Action|Drama",
                synopsis = "Mocked as a penniless courier by his in-laws, Aarav conceals the royal seal of the Eastern Maritime Guild—until one fateful banquet forces him to summon his entire fleet.",
                playsLabel = "15.1M",
                rating = 4.8f,
                totalEpisodes = 140,
                currentEpisode = 8,
                progressFraction = 0.35f,
                isTrailer = true,
                popularRank = 4,
                inMyList = true,
                coverVariant = 2,
                tintHex = 0xFF880E4F,
                likesCount = 610,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            ),
            // 8. Trailer / Discover Reel (Public Domain Historical Drama)
            SeriesEntity(
                id = "rani_iron_fort",
                title = "Rani of the Iron Fort",
                localizedTitle = "రాణి ఆఫ్ ది ఐరన్ ఫోర్ట్",
                author = "KathaFM Historical Archive (CC0)",
                genre = "Female Drama",
                language = "తెలుగు",
                tagsCsv = "Royalty|Revenge|Heroine",
                synopsis = "When treacherous generals besiege the mountain citadel, a fearless young queen commands a secret battalion of archers and spies to reclaim her dynasty's honor.",
                playsLabel = "11.3M",
                rating = 4.8f,
                totalEpisodes = 128,
                currentEpisode = 6,
                progressFraction = 0.42f,
                isTrailer = true,
                popularRank = 5,
                coverVariant = 3,
                tintHex = 0xFF6A1B9A,
                likesCount = 524,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            ),
            // 9. Trailer / Contemporary Romance (Public Domain Adaptation: Pride and Prejudice)
            SeriesEntity(
                id = "monsoon_pride",
                title = "Pride of the Monsoon",
                localizedTitle = "వర్షాకాలపు ప్రణయం",
                author = "Jane Austen (Public Domain Adaptation)",
                genre = "Contemporary Romance",
                language = "తెలుగు",
                tagsCsv = "Romance|Comedy|Classic Drama",
                synopsis = "Reimagined in a misty South Indian coffee estate, a sharp-witted writer and a proud industrialist clash over family honor before discovering the quiet devotion beneath their rivalry.",
                playsLabel = "8.7M",
                rating = 4.7f,
                totalEpisodes = 84,
                currentEpisode = 5,
                progressFraction = 0.25f,
                isTrailer = true,
                isCompleted = true,
                coverVariant = 0,
                tintHex = 0xFF00695C,
                likesCount = 478,
                licenseInfo = "Public Domain Adaptation (1813) • 100% Free"
            ),
            // 10. History / Action Adventure (Public Domain Adaptation: The Jungle Book)
            SeriesEntity(
                id = "roar_of_seoni",
                title = "Roar of Seoni",
                localizedTitle = "సియోని గర్జన",
                author = "Rudyard Kipling (Public Domain Adaptation)",
                genre = "Male Drama",
                language = "తెలుగు",
                tagsCsv = "Action|Wilderness|Mass Audio",
                synopsis = "Raised by the iron law of the wolf pack deep in the Seoni canyons, a young tracker returns to the borderlands to stop a ruthless hunter and protect the ancient forest.",
                playsLabel = "16.5M",
                rating = 4.9f,
                totalEpisodes = 190,
                currentEpisode = 35,
                progressFraction = 0.55f,
                isTopPick = true,
                popularRank = 6,
                inHistory = true,
                isDownloaded = true,
                lastPlayedAt = now - 360_000,
                savedEpisodesCount = 2,
                coverVariant = 1,
                tintHex = 0xFFBF360C,
                likesCount = 910,
                licenseInfo = "Public Domain Adaptation (1894) • 100% Free"
            ),
            // 11. History / Royal Romance (Original CC0)
            SeriesEntity(
                id = "kaveri_splendor",
                title = "Kaveri Vaibhavam",
                localizedTitle = "కావేరి వైభవం",
                author = "KathaFM Original Studio (CC0)",
                genre = "Contemporary Romance",
                language = "తెలుగు",
                tagsCsv = "Family|Royal Drama|Romance",
                synopsis = "Across three generations of a riverfront silk-weaving dynasty, a resilient daughter untangles hidden ledgers and forbidden letters to reunite her fractured household.",
                playsLabel = "12.9M",
                rating = 4.8f,
                totalEpisodes = 148,
                currentEpisode = 19,
                progressFraction = 0.44f,
                isTopRated = true,
                inHistory = true,
                inMyList = true,
                lastPlayedAt = now - 540_000,
                coverVariant = 2,
                tintHex = 0xFFAD1457,
                likesCount = 695,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            ),
            // 12. Detective Thriller (Public Domain Adaptation: Sherlock Holmes)
            SeriesEntity(
                id = "crimson_detective",
                title = "The Crimson Detective",
                localizedTitle = "ది క్రిమ్సన్ డిటెక్టివ్",
                author = "Arthur Conan Doyle (Public Domain Adaptation)",
                genre = "Male Drama",
                language = "తెలుగు",
                tagsCsv = "Detective|Mystery|Noir",
                synopsis = "From fog-shrouded harbor docks to locked clocktower studies, a razor-sharp consulting detective and his surgeon partner hunt a criminal mastermind across twelve chilling cases.",
                playsLabel = "13.4M",
                rating = 4.9f,
                totalEpisodes = 130,
                currentEpisode = 10,
                progressFraction = 0.5f,
                isTopPick = true,
                popularRank = 7,
                isCompleted = true,
                coverVariant = 3,
                tintHex = 0xFF2E7D32,
                likesCount = 820,
                licenseInfo = "Public Domain Adaptation (1887–1927) • 100% Free"
            ),
            // 13. Mythic Adventure (Public Domain Adaptation: Panchatantra)
            SeriesEntity(
                id = "crown_of_beasts",
                title = "Panchatantra: Crown of Beasts",
                localizedTitle = "పంచతంత్రం: మృగ సింహాసనం",
                author = "Vishnu Sharma (Public Domain Adaptation)",
                genre = "Epic Fantasy",
                language = "తెలుగు",
                tagsCsv = "Strategy|Mythic|Fable Drama",
                synopsis = "A dark, cinematic audio-drama retelling of the timeless Panchatantra—where rival forest courts wage battles of wit, alliance, and survival.",
                playsLabel = "9.8M",
                rating = 4.8f,
                totalEpisodes = 105,
                currentEpisode = 3,
                progressFraction = 0.18f,
                popularRank = 8,
                isTopRated = true,
                coverVariant = 0,
                tintHex = 0xFF4E342E,
                likesCount = 540,
                licenseInfo = "Public Domain Adaptation (Ancient Text) • 100% Free"
            ),
            // 14. Completed Martial Saga (Original CC0)
            SeriesEntity(
                id = "iron_vanguard",
                title = "Iron Vanguard",
                localizedTitle = "ఇనుప యోధుడు",
                author = "KathaFM Original Studio (CC0)",
                genre = "Epic Fantasy",
                language = "తెలుగు",
                tagsCsv = "War|Honor|Action",
                synopsis = "A lone border sentinel holds a narrow mountain pass with twelve volunteers against an invading armada in this thunderous full-cast audio epic.",
                playsLabel = "10.6M",
                rating = 4.8f,
                totalEpisodes = 90,
                currentEpisode = 90,
                progressFraction = 1.0f,
                isCompleted = true,
                popularRank = 9,
                coverVariant = 1,
                tintHex = 0xFF37474F,
                likesCount = 615,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            ),
            // 15. Sci-Fi Thriller (Public Domain Adaptation: The Time Machine)
            SeriesEntity(
                id = "chronicles_2500",
                title = "Chronicles of 2500 AD",
                localizedTitle = "క్రానికల్స్ ఆఫ్ 2500 AD",
                author = "H. G. Wells (Public Domain Adaptation)",
                genre = "Eastern Fantasy",
                language = "తెలుగు",
                tagsCsv = "Sci-Fi|Time Travel|Dystopia",
                synopsis = "An eccentric chrono-engineer leaps five centuries into a neon-lit subterranean world split between sky-citadels and shadow-forges, racing to repair his temporal core before time collapses.",
                playsLabel = "11.8M",
                rating = 4.9f,
                totalEpisodes = 115,
                currentEpisode = 7,
                progressFraction = 0.31f,
                popularRank = 10,
                isTopRated = true,
                coverVariant = 2,
                tintHex = 0xFF00838F,
                likesCount = 735,
                licenseInfo = "Public Domain Adaptation (1895) • 100% Free"
            ),
            // 16. Gothic Horror Thriller (Public Domain Adaptation: Dracula)
            SeriesEntity(
                id = "night_over_docks",
                title = "Dracula: Night Over the Docks",
                localizedTitle = "డ్రాకులా: చీకటి రేవు",
                author = "Bram Stoker (Public Domain Adaptation)",
                genre = "Low Fantasy",
                language = "తెలుగు",
                tagsCsv = "Horror|Gothic|Mystery",
                synopsis = "When a ghost ship drifts silently into harbor carrying fifty crates of Carpathian earth, a young solicitor's audio diaries become the only clue to stopping an immortal predator.",
                playsLabel = "14.5M",
                rating = 4.9f,
                totalEpisodes = 100,
                currentEpisode = 12,
                progressFraction = 0.4f,
                isCompleted = true,
                isTopRated = true,
                coverVariant = 3,
                tintHex = 0xFF7B1FA2,
                likesCount = 890,
                licenseInfo = "Public Domain Adaptation (1897) • 100% Free"
            ),
            // 17. High-Seas Adventure (Public Domain Adaptation: Treasure Island)
            SeriesEntity(
                id = "sunken_fleet_gold",
                title = "Treasure of the Sunken Fleet",
                localizedTitle = "మునిగిన నావల నిధి",
                author = "Robert Louis Stevenson (Public Domain Adaptation)",
                genre = "Male Drama",
                language = "తెలుగు",
                tagsCsv = "Adventure|Pirates|Treasure",
                synopsis = "An old sea captain's ciphered chart drags a fearless teenager aboard a mutinous galleon bound for Skeleton Reef—where alliances shift with every tide.",
                playsLabel = "9.1M",
                rating = 4.7f,
                totalEpisodes = 80,
                currentEpisode = 4,
                progressFraction = 0.22f,
                isCompleted = true,
                coverVariant = 0,
                tintHex = 0xFFF57F17,
                likesCount = 460,
                licenseInfo = "Public Domain Adaptation (1883) • 100% Free"
            ),
            // 18. Sci-Fi Mystery (Public Domain Adaptation: 20,000 Leagues Under the Sea)
            SeriesEntity(
                id = "nautilus_abyss",
                title = "Nautilus: Sovereign of the Abyss",
                localizedTitle = "నాటిలస్: అగాధ సామ్రాట్",
                author = "Jules Verne (Public Domain Adaptation)",
                genre = "Epic Fantasy",
                language = "తెలుగు",
                tagsCsv = "Sci-Fi|Ocean|Mystery",
                synopsis = "Captive aboard an impossible electric submarine commanded by the enigmatic Captain Nemo, three explorers witness sunken temples, giant krakens, and secrets of the deep.",
                playsLabel = "10.9M",
                rating = 4.8f,
                totalEpisodes = 112,
                currentEpisode = 9,
                progressFraction = 0.45f,
                isTopPick = true,
                coverVariant = 1,
                tintHex = 0xFF0277BD,
                likesCount = 588,
                licenseInfo = "Public Domain Adaptation (1870) • 100% Free"
            ),
            // 19. Hindi Classic Adaptation (Public Domain: Chandrakanta / Devaki Nandan Khatri)
            SeriesEntity(
                id = "tilism_fortress",
                title = "Tilism of the Emerald Labyrinth",
                localizedTitle = "तिलिस्म का रहस्य",
                author = "Devaki Nandan Khatri (Public Domain Adaptation)",
                genre = "Eastern Fantasy",
                language = "हिंदी",
                tagsCsv = "Fantasy|Tilism|Royalty",
                synopsis = "Inspired by the 1888 public-domain classic Chandrakanta, master spies and rival princes race through a mechanical labyrinth of illusions to rescue a captive princess.",
                playsLabel = "13.2M",
                rating = 4.9f,
                totalEpisodes = 135,
                currentEpisode = 5,
                progressFraction = 0.2f,
                isTopPick = true,
                isTopRated = true,
                coverVariant = 2,
                tintHex = 0xFF00695C,
                likesCount = 812,
                licenseInfo = "Public Domain Adaptation (1888) • 100% Free"
            ),
            // 20. Hindi Social Drama (Public Domain: Premchand Stories)
            SeriesEntity(
                id = "echoes_of_varanasi",
                title = "Echoes of the River Ghats",
                localizedTitle = "घाटों की गूंज",
                author = "Munshi Premchand (Public Domain Anthology)",
                genre = "Female Drama",
                language = "हिंदी",
                tagsCsv = "Classic|Emotional|Anthology",
                synopsis = "Heartfelt audio-drama adaptations of timeless public-domain stories celebrating dignity, sacrifice, wit, and resilience across Indian towns and villages.",
                playsLabel = "7.4M",
                rating = 4.8f,
                totalEpisodes = 64,
                currentEpisode = 3,
                progressFraction = 0.16f,
                isCompleted = true,
                coverVariant = 3,
                tintHex = 0xFFC62828,
                likesCount = 430,
                licenseInfo = "Public Domain Anthology (Pre-1928) • 100% Free"
            ),
            // 21. English Sci-Fi Thriller (Public Domain: The Invisible Man)
            SeriesEntity(
                id = "phantom_formula",
                title = "The Phantom Formula",
                localizedTitle = "అదృశ్య సూత్రం",
                author = "H. G. Wells (Public Domain Adaptation)",
                genre = "Low Fantasy",
                language = "English",
                tagsCsv = "Sci-Fi|Suspense|Thriller",
                synopsis = "A brilliant optical physicist discovers how to bend light around living tissue—only to realize the invisibility serum cannot be reversed as a nationwide manhunt closes in.",
                playsLabel = "8.9M",
                rating = 4.7f,
                totalEpisodes = 72,
                currentEpisode = 2,
                progressFraction = 0.1f,
                isNewArrival = true,
                coverVariant = 0,
                tintHex = 0xFF311B92,
                likesCount = 395,
                licenseInfo = "Public Domain Adaptation (1897) • 100% Free"
            ),
            // 22. English Gothic Sci-Fi (Public Domain: Frankenstein)
            SeriesEntity(
                id = "prometheus_spark",
                title = "The Prometheus Spark",
                localizedTitle = "ప్రొమెథియస్ స్పార్క్",
                author = "Mary Shelley (Public Domain Adaptation)",
                genre = "Low Fantasy",
                language = "English",
                tagsCsv = "Gothic|Sci-Fi|Tragedy",
                synopsis = "Across lightning-lit Alpine laboratories and Arctic ice fields, a driven scientist faces the heartbreaking intelligence of the creature he brought to life.",
                playsLabel = "10.1M",
                rating = 4.8f,
                totalEpisodes = 88,
                currentEpisode = 1,
                progressFraction = 0.0f,
                isCompleted = true,
                coverVariant = 1,
                tintHex = 0xFF263238,
                likesCount = 510,
                licenseInfo = "Public Domain Adaptation (1818) • 100% Free"
            ),
            // 23. English Romance Drama (Public Domain: Jane Eyre)
            SeriesEntity(
                id = "thornfield_secrets",
                title = "Secrets of Thornfield Hall",
                localizedTitle = "థార్న్‌ఫీల్డ్ రహస్యాలు",
                author = "Charlotte Brontë (Public Domain Adaptation)",
                genre = "Contemporary Romance",
                language = "English",
                tagsCsv = "Romance|Gothic Mystery|Classic",
                synopsis = "When an independent young governess arrives at a windswept manor, midnight footsteps in the locked attic threaten the deepest secret of her brooding employer.",
                playsLabel = "9.5M",
                rating = 4.8f,
                totalEpisodes = 92,
                currentEpisode = 1,
                progressFraction = 0.0f,
                isTopRated = true,
                coverVariant = 2,
                tintHex = 0xFF4A148C,
                likesCount = 472,
                licenseInfo = "Public Domain Adaptation (1847) • 100% Free"
            ),
            // 24. Original CC0 Mythic Action (Original CC0)
            SeriesEntity(
                id = "sovereign_nine_realms",
                title = "Sovereign of the Nine Realms",
                localizedTitle = "నవలోక చక్రవర్తి",
                author = "KathaFM Original Studio (CC0)",
                genre = "Epic Fantasy",
                language = "తెలుగు",
                tagsCsv = "Cultivation|Dragons|Epic",
                synopsis = "Born without a spirit crest in a valley of dragon riders, an outcast scribe decodes an ancient bronze pillar and commands the elemental storm across nine celestial continents.",
                playsLabel = "17.3M",
                rating = 4.9f,
                totalEpisodes = 240,
                currentEpisode = 11,
                progressFraction = 0.48f,
                isTopPick = true,
                isTopRated = true,
                inMyList = true,
                coverVariant = 3,
                tintHex = 0xFFE65100,
                likesCount = 1120,
                licenseInfo = "Original CC0 1.0 Audio Drama • 100% Free"
            )
        )
    }

    fun initialEpisodes(seriesList: List<SeriesEntity>): List<EpisodeEntity> {
        val episodeTitleTemplates = listOf(
            "The Awakening Oath",
            "Whispers in the Obsidian Court",
            "Blood Moon Covenant",
            "The Hidden Ledger",
            "Shadows Over the Citadel",
            "The Rival's Gambit",
            "Trial of the Silver Flame",
            "Shattered Alliances",
            "Midnight Reckoning",
            "Cunning Idea"
        )
        val result = mutableListOf<EpisodeEntity>()
        seriesList.forEach { series ->
            val startEp = when (series.id) {
                "count_of_obsidian" -> 10
                "vikram_shadow_spirit" -> 145
                "roar_of_seoni" -> 30
                else -> 1
            }
            for (i in 0 until 10) {
                val epNum = startEp + i
                val epTitle = if (series.id == "count_of_obsidian" && epNum == 13) {
                    "Cunning Idea"
                } else {
                    episodeTitleTemplates[i % episodeTitleTemplates.size]
                }
                val isLocked = i >= 6 && series.id != "count_of_obsidian"
                val coinCost = if (isLocked) 5 else 0
                val duration = 180 + (i * 23) % 140
                val listened = if (epNum == series.currentEpisode) (duration * series.progressFraction).toInt() else 0
                val script = buildDramaticScript(series, epNum, epTitle)
                result.add(
                    EpisodeEntity(
                        id = "${series.id}_ep_$epNum",
                        seriesId = series.id,
                        episodeNumber = epNum,
                        title = epTitle,
                        durationSeconds = duration,
                        listenedSeconds = listened,
                        isLocked = isLocked,
                        coinCost = coinCost,
                        isDownloaded = series.isDownloaded && i < 3,
                        isSaved = i < series.savedEpisodesCount,
                        scriptText = script
                    )
                )
            }
        }
        return result
    }

    private fun buildDramaticScript(series: SeriesEntity, epNum: Int, epTitle: String): String {
        return when (series.id) {
            "count_of_obsidian" -> "Episode $epNum: $epTitle. Rain lashes the marble courtyard of the harbor villa. Behind tinted glass, the syndicate bosses laugh over stolen shipping ledgers, unaware that the stranger in the obsidian cloak has already bought every single debt they owe. With one calm smile, the Count places the iron key from his island prison onto the mahogany table—and the room falls dead silent."
            "surya_kavacham" -> "Episode $epNum: $epTitle. Thunder splits the crimson clouds above the ancient temple steps. As the eclipse reaches totality, golden runes ignite across the iron gauntlet. Seven astral generals draw their crescent blades, yet the young blacksmith steps forward without flinching, unleashing the first solar resonance wave across the valley."
            "vikram_shadow_spirit" -> "Episode $epNum: $epTitle. Lanterns flicker along the banyan grove as midnight mist curls around King Vikramaditya's boots. The shadow spirit laughs softly from his shoulder and weaves a labyrinthine riddle of loyalty, betrayal, and royal justice—warning that silence will shatter the sword, while a false verdict will wake the valley's curse."
            "chanakya_cipher" -> "Episode $epNum: $epTitle. Inside the glass trading floor, screens flash scarlet as a hostile takeover begins. Opening a weathered palm-leaf translation of the Arthashastra, the young auditor whispers the third principle of statecraft: never fight the elephant head-on when you already control the bridge beneath its feet."
            else -> "Episode $epNum of ${series.title}: $epTitle. ${series.synopsis} Atmospheric strings swell in the dark as a sudden twist shifts the balance of power, leaving listeners breathless for the next chapter of this 100% free public-domain audio drama."
        }
    }

    fun initialStreakDays(): List<StreakDayEntity> {
        val list = mutableListOf<StreakDayEntity>()
        // November 2026 (completed history)
        for (day in 1..30) {
            val isJackpot = day % 5 == 0
            list.add(
                StreakDayEntity(
                    dayKey = "2026-11-%02d".format(day),
                    year = 2026,
                    month = 11,
                    dayOfMonth = day,
                    completed = true,
                    rewardCoins = if (isJackpot) 15 else 2,
                    isJackpotDay = isJackpot
                )
            )
        }
        // December 2026 (days 1..12 completed, day 13 ready to claim, day 15 jackpot in 2 days)
        for (day in 1..31) {
            val isJackpot = day % 5 == 0
            list.add(
                StreakDayEntity(
                    dayKey = "2026-12-%02d".format(day),
                    year = 2026,
                    month = 12,
                    dayOfMonth = day,
                    completed = day <= 12,
                    rewardCoins = if (isJackpot) 20 else 2,
                    isJackpotDay = isJackpot
                )
            )
        }
        return list
    }
}
