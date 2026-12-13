package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class KathaCloudRepository(context: Context) {

    private val databaseId: String = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    // ─── Real-Time Snapshot Streams ──────────────────────────────────────────

    fun observeCatalogSeries(): Flow<List<CatalogSeriesDto>> = callbackFlow {
        val path = "catalog_series"
        val reg = db.collection(path)
            .whereEqualTo("freePublicDomain", true)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(CatalogSeriesDto::class.java, est)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeUserAccount(uid: String): Flow<UserAccountDto?> = callbackFlow {
        val path = "users/$uid"
        val reg = db.collection("users").document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    FirestoreErrorHandler.handleFirestoreError(err, OperationType.GET, path)
                    return@addSnapshotListener
                }
                val dto = if (snap != null && snap.exists()) {
                    snap.toObject(UserAccountDto::class.java, est)
                } else {
                    null
                }
                trySend(dto)
            }
        awaitClose { reg.remove() }
    }

    fun observeProfiles(uid: String): Flow<List<ListenerProfileDto>> = callbackFlow {
        val path = "users/$uid/profiles"
        val reg = db.collection("users").document(uid).collection("profiles")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(ListenerProfileDto::class.java, est) } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeLibrary(uid: String): Flow<List<UserLibraryEntryDto>> = callbackFlow {
        val path = "users/$uid/library"
        val reg = db.collection("users").document(uid).collection("library")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(UserLibraryEntryDto::class.java, est) } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeEpisodeStates(uid: String): Flow<List<UserEpisodeStateDto>> = callbackFlow {
        val path = "users/$uid/episode_states"
        val reg = db.collection("users").document(uid).collection("episode_states")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(UserEpisodeStateDto::class.java, est) } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeStreaks(uid: String): Flow<List<UserStreakDayDto>> = callbackFlow {
        val path = "users/$uid/streaks"
        val reg = db.collection("users").document(uid).collection("streaks")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(UserStreakDayDto::class.java, est) } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeTransactions(uid: String): Flow<List<CoinTransactionDto>> = callbackFlow {
        val path = "users/$uid/transactions"
        val reg = db.collection("users").document(uid).collection("transactions")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, path)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(CoinTransactionDto::class.java, est) } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    // ─── Initial Cloud Seeding (Free Legal Catalog + User Account) ───────────

    suspend fun ensureCloudCatalogAndUserSeeded(
        uid: String,
        displayName: String?,
        email: String?
    ): Result<Unit> {
        return try {
            val seedSeries = KathaSeedData.initialSeries()
            val seedEpisodes = KathaSeedData.initialEpisodes(seedSeries)

            // 1. Seed shared 100% free Public Domain / CC0 catalog if empty
            val existingCatalog = db.collection("catalog_series")
                .whereEqualTo("freePublicDomain", true)
                .limit(1)
                .get()
                .await()

            if (existingCatalog.isEmpty) {
                // Commit 24 series docs in one batch
                val seriesBatch = db.batch()
                seedSeries.forEach { s ->
                    val ref = db.collection("catalog_series").document(s.id)
                    seriesBatch.set(ref, catalogSeriesCreateMap(s, uid))
                }
                seriesBatch.commit().await()

                // Commit 240 episode docs in chunks of 120 (< 500 batch limit)
                seedEpisodes.chunked(120).forEach { chunk ->
                    val epBatch = db.batch()
                    chunk.forEach { ep ->
                        val ref = db.collection("catalog_series")
                            .document(ep.seriesId)
                            .collection("episodes")
                            .document(ep.id)
                        epBatch.set(ref, catalogEpisodeCreateMap(ep, uid))
                    }
                    epBatch.commit().await()
                }
            }

            // 2. Seed authenticated user's account, profiles, initial library & streaks if missing
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val cleanName = displayName?.trim()?.take(60).takeIf { !it.isNullOrBlank() } ?: "Listener"
                val cleanEmail = email?.trim()?.take(200) ?: ""

                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "email" to cleanEmail,
                        "selectedLanguage" to "తెలుగు",
                        "activeProfileId" to "profile_primary",
                        "reminderDismissed" to false,
                        "playbackSpeed" to 1.0,
                        "autoPlayNext" to true,
                        "downloadWifiOnly" to true,
                        "audioQuality" to "High (320 kbps)",
                        "adsWatchedToday" to 0,
                        "claimedAdMilestone7" to false,
                        "claimedAdMilestone13" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                val initBatch = db.batch()
                KathaSeedData.initialProfiles().forEach { prof ->
                    val adjusted = if (prof.isPrimary) prof.copy(name = cleanName.take(24)) else prof
                    val profRef = userRef.collection("profiles").document(adjusted.id)
                    initBatch.set(profRef, profileCreateMap(uid, adjusted))
                }

                // Seed initial library states for series that start in history / myList
                seedSeries.filter { it.inHistory || it.inMyList || it.isDownloaded }.forEach { s ->
                    val libRef = userRef.collection("library").document(s.id)
                    initBatch.set(libRef, libraryMap(uid, s))
                }

                // Seed streak days
                KathaSeedData.initialStreakDays().forEach { day ->
                    val streakRef = userRef.collection("streaks").document(day.dayKey)
                    initBatch.set(streakRef, streakMap(uid, day))
                }

                // Welcome ledger transaction
                val welcomeTxRef = userRef.collection("transactions").document("tx_welcome")
                initBatch.set(
                    welcomeTxRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome Cloud Sync Bonus (100% Free Catalog)",
                        "coinsDelta" to 15,
                        "category" to "STREAK",
                        "timestampMs" to System.currentTimeMillis(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                initBatch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    // ─── Synced User Mutations ───────────────────────────────────────────────

    suspend fun updateUserPreferences(
        uid: String,
        updates: Map<String, Any?>
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val payload = (updates + ("updatedAt" to FieldValue.serverTimestamp())).filterValues { it != null }
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProfile(uid: String, profile: UserProfileEntity): Result<Unit> {
        val path = "users/$uid/profiles/${profile.id}"
        return try {
            val ref = db.collection("users").document(uid).collection("profiles").document(profile.id)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "name" to profile.name.take(60),
                        "avatarStyle" to profile.avatarStyle.coerceIn(0, 10),
                        "avatarColorHex" to profile.avatarColorHex,
                        "joined" to profile.isJoined,
                        "streakDays" to profile.streakDays.coerceIn(0, 10000),
                        "coinBalance" to profile.coinBalance.coerceIn(0, 1_000_000),
                        "premiumMinutesLeft" to profile.premiumMinutesLeft.coerceIn(0, 100_000),
                        "premiumExpiry" to profile.premiumExpiry.take(60),
                        "totalMinutesListened" to profile.totalMinutesListened.coerceIn(0, 10_000_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(profileCreateMap(uid, profile)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProfile(uid: String, profileId: String): Result<Unit> {
        val path = "users/$uid/profiles/$profileId"
        return try {
            db.collection("users").document(uid).collection("profiles").document(profileId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun syncLibraryEntry(uid: String, series: SeriesEntity): Result<Unit> {
        val path = "users/$uid/library/${series.id}"
        return try {
            val ref = db.collection("users").document(uid).collection("library").document(series.id)
            ref.set(libraryMap(uid, series), SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncEpisodeState(uid: String, episode: EpisodeEntity): Result<Unit> {
        val path = "users/$uid/episode_states/${episode.id}"
        return try {
            val ref = db.collection("users").document(uid).collection("episode_states").document(episode.id)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "seriesId" to episode.seriesId,
                    "unlocked" to !episode.isLocked,
                    "downloaded" to episode.isDownloaded,
                    "saved" to episode.isSaved,
                    "listenedSeconds" to episode.listenedSeconds.coerceIn(0, 14400),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markStreakDayCompleted(uid: String, dayKey: String): Result<Unit> {
        val path = "users/$uid/streaks/$dayKey"
        return try {
            db.collection("users").document(uid).collection("streaks").document(dayKey)
                .update(
                    mapOf(
                        "completed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordTransaction(
        uid: String,
        title: String,
        coinsDelta: Int,
        category: String
    ): Result<Unit> {
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "users/$uid/transactions/$txId"
        return try {
            db.collection("users").document(uid).collection("transactions").document(txId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "title" to title.take(180),
                        "coinsDelta" to coinsDelta.coerceIn(-10000, 10000),
                        "category" to category.take(40),
                        "timestampMs" to System.currentTimeMillis(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ─── Mapping Helpers (100% Parity with firestore.rules) ──────────────────

    private fun catalogSeriesCreateMap(s: SeriesEntity, uid: String): Map<String, Any> = mapOf(
        "title" to s.title.take(160),
        "localizedTitle" to s.localizedTitle.take(160),
        "author" to s.author.take(120),
        "genre" to s.genre.take(60),
        "language" to s.language.take(60),
        "tagsCsv" to s.tagsCsv.take(300),
        "synopsis" to s.synopsis.take(2000),
        "playsLabel" to s.playsLabel.take(30),
        "rating" to s.rating.toDouble().coerceIn(0.0, 5.0),
        "totalEpisodes" to s.totalEpisodes.coerceIn(1, 5000),
        "coverVariant" to s.coverVariant.coerceIn(0, 20),
        "tintHex" to s.tintHex,
        "likesCount" to s.likesCount.coerceAtLeast(0),
        "featuredHero" to s.isFeaturedHero,
        "newArrival" to s.isNewArrival,
        "trailer" to s.isTrailer,
        "topPick" to s.isTopPick,
        "popularRank" to s.popularRank.coerceIn(0, 100),
        "completed" to s.isCompleted,
        "topRated" to s.isTopRated,
        "licenseInfo" to s.licenseInfo.take(160),
        "freePublicDomain" to true,
        "createdBy" to uid,
        "createdAt" to FieldValue.serverTimestamp()
    )

    private fun catalogEpisodeCreateMap(ep: EpisodeEntity, uid: String): Map<String, Any> = mapOf(
        "seriesId" to ep.seriesId,
        "episodeNumber" to ep.episodeNumber.coerceIn(1, 5000),
        "title" to ep.title.take(180),
        "durationSeconds" to ep.durationSeconds.coerceIn(10, 14400),
        "lockedByDefault" to ep.isLocked,
        "coinCost" to ep.coinCost.coerceIn(0, 500),
        "scriptText" to ep.scriptText.take(4000),
        "freePublicDomain" to true,
        "createdBy" to uid,
        "createdAt" to FieldValue.serverTimestamp()
    )

    private fun profileCreateMap(uid: String, p: UserProfileEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "name" to p.name.take(60),
        "avatarStyle" to p.avatarStyle.coerceIn(0, 10),
        "avatarColorHex" to p.avatarColorHex,
        "primary" to p.isPrimary,
        "joined" to p.isJoined,
        "streakDays" to p.streakDays.coerceIn(0, 10000),
        "coinBalance" to p.coinBalance.coerceIn(0, 1_000_000),
        "premiumMinutesLeft" to p.premiumMinutesLeft.coerceIn(0, 100_000),
        "premiumExpiry" to p.premiumExpiry.take(60),
        "totalMinutesListened" to p.totalMinutesListened.coerceIn(0, 10_000_000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun libraryMap(uid: String, s: SeriesEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "seriesId" to s.id,
        "currentEpisode" to s.currentEpisode.coerceIn(1, 5000),
        "progressFraction" to s.progressFraction.toDouble().coerceIn(0.0, 1.0),
        "inMyList" to s.inMyList,
        "downloaded" to s.isDownloaded,
        "inHistory" to s.inHistory,
        "liked" to s.isLiked,
        "savedEpisodesCount" to s.savedEpisodesCount.coerceIn(0, 5000),
        "lastPlayedAt" to s.lastPlayedAt.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun streakMap(uid: String, d: StreakDayEntity): Map<String, Any> = mapOf(
        "userId" to uid,
        "year" to d.year.coerceIn(2020, 2100),
        "month" to d.month.coerceIn(1, 12),
        "dayOfMonth" to d.dayOfMonth.coerceIn(1, 31),
        "completed" to d.completed,
        "rewardCoins" to d.rewardCoins.coerceIn(0, 1000),
        "jackpotDay" to d.isJackpotDay,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
