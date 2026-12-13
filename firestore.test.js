const { describe, it, before, after, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  query,
  where,
  serverTimestamp,
  setLogLevel,
} = require('@firebase/firestore');

const PROJECT_ID = 'kathafm-rules-test';
const DATABASE_ID = 'ai-studio-android-kathafm-4142f58a-ebbc-4d56-b14d-d4f57681f0e7';
const ALICE = 'user_alice_123';
const BOB = 'user_bob_456';

let testEnv;

function validSeriesPayload(uid = ALICE) {
  return {
    title: 'Surya Kavacham - The Eclipse Blade',
    localizedTitle: 'సూర్య కవచం',
    author: 'KathaFM Original Studio (CC0)',
    genre: 'Epic Fantasy',
    language: 'తెలుగు',
    tagsCsv: 'Action|Epic Fantasy|CC0 Original',
    synopsis: 'A gripping copyright-free epic audio drama set across nine ancient realms.',
    playsLabel: '1.2M',
    rating: 4.9,
    totalEpisodes: 120,
    coverVariant: 0,
    tintHex: 0xFF6A1B9A,
    likesCount: 540,
    featuredHero: true,
    newArrival: false,
    trailer: true,
    topPick: true,
    popularRank: 1,
    completed: false,
    topRated: true,
    licenseInfo: 'Original CC0 1.0 Public Domain • 100% Free',
    freePublicDomain: true,
    createdBy: uid,
    createdAt: serverTimestamp(),
  };
}

function validEpisodePayload(seriesId, uid = ALICE) {
  return {
    seriesId,
    episodeNumber: 1,
    title: 'The Eclipse Awakening',
    durationSeconds: 185,
    lockedByDefault: false,
    coinCost: 0,
    scriptText: 'Thunder cracks across the obsidian sky as the eclipse blade awakens.',
    freePublicDomain: true,
    createdBy: uid,
    createdAt: serverTimestamp(),
  };
}

function validUserAccountPayload(uid = ALICE) {
  return {
    userId: uid,
    displayName: 'Alice Listener',
    email: 'alice@example.com',
    selectedLanguage: 'తెలుగు',
    activeProfileId: 'profile_primary',
    reminderDismissed: false,
    playbackSpeed: 1.0,
    autoPlayNext: true,
    downloadWifiOnly: true,
    audioQuality: 'High (320 kbps)',
    adsWatchedToday: 0,
    claimedAdMilestone7: false,
    claimedAdMilestone13: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validProfilePayload(uid = ALICE, primary = true) {
  return {
    userId: uid,
    name: primary ? 'Alice' : 'Guest',
    avatarStyle: 0,
    avatarColorHex: 0xFF3A2D4F,
    primary,
    joined: true,
    streakDays: 12,
    coinBalance: 25,
    premiumMinutesLeft: 300,
    premiumExpiry: 'FREE FOREVER • CC0',
    totalMinutesListened: 180,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validLibraryPayload(uid = ALICE, seriesId = 'surya_kavacham') {
  return {
    userId: uid,
    seriesId,
    currentEpisode: 3,
    progressFraction: 0.45,
    inMyList: true,
    downloaded: false,
    inHistory: true,
    liked: true,
    savedEpisodesCount: 2,
    lastPlayedAt: Date.now(),
    updatedAt: serverTimestamp(),
  };
}

function validEpisodeStatePayload(uid = ALICE, seriesId = 'surya_kavacham') {
  return {
    userId: uid,
    seriesId,
    unlocked: true,
    downloaded: true,
    saved: true,
    listenedSeconds: 92,
    updatedAt: serverTimestamp(),
  };
}

function validStreakPayload(uid = ALICE) {
  return {
    userId: uid,
    year: 2026,
    month: 12,
    dayOfMonth: 13,
    completed: false,
    rewardCoins: 2,
    jackpotDay: false,
    updatedAt: serverTimestamp(),
  };
}

function validTxPayload(uid = ALICE) {
  return {
    userId: uid,
    title: 'Watched Ad #1 (1 Ad = 1 Coin)',
    coinsDelta: 1,
    category: 'AD_REWARD',
    timestampMs: Date.now(),
    createdAt: serverTimestamp(),
  };
}

describe('KathaFM Firestore Security Rules', () => {
  before(async () => {
    setLogLevel('error');
    const rules = fs.readFileSync('firestore.rules', 'utf8');
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host: '127.0.0.1',
        port: 8085,
        rules,
      },
    });
  });

  after(async () => {
    await testEnv.cleanup();
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  it('denies all unauthenticated reads and writes', async () => {
    const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
    await assertFails(getDoc(doc(unauthDb, 'catalog_series', 'surya_kavacham')));
    await assertFails(setDoc(doc(unauthDb, 'catalog_series', 'surya_kavacham'), validSeriesPayload()));
    await assertFails(getDoc(doc(unauthDb, 'users', ALICE)));
    await assertFails(setDoc(doc(unauthDb, 'users', ALICE), validUserAccountPayload()));
  });

  it('allows authenticated users to seed and list free public-domain catalog series and episodes', async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE).firestore(DATABASE_ID);
    const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

    await assertSucceeds(setDoc(doc(aliceDb, 'catalog_series', 'surya_kavacham'), validSeriesPayload(ALICE)));
    await assertSucceeds(
      setDoc(
        doc(aliceDb, 'catalog_series', 'surya_kavacham', 'episodes', 'surya_kavacham_ep1'),
        validEpisodePayload('surya_kavacham', ALICE)
      )
    );

    // Filtered list queries succeed for any signed-in user
    const seriesQuery = query(collection(bobDb, 'catalog_series'), where('freePublicDomain', '==', true));
    const seriesSnap = await assertSucceeds(getDocs(seriesQuery));
    assert.equal(seriesSnap.size, 1);

    const epsQuery = query(
      collection(bobDb, 'catalog_series', 'surya_kavacham', 'episodes'),
      where('freePublicDomain', '==', true)
    );
    const epsSnap = await assertSucceeds(getDocs(epsQuery));
    assert.equal(epsSnap.size, 1);

    // Rejects non-public-domain series or spoofed createdBy
    await assertFails(
      setDoc(doc(bobDb, 'catalog_series', 'bad_series'), {
        ...validSeriesPayload(BOB),
        freePublicDomain: false,
      })
    );
    await assertFails(
      setDoc(doc(bobDb, 'catalog_series', 'spoof_series'), validSeriesPayload(ALICE))
    );

    // Rejects Bob updating or deleting Alice's catalog entry
    await assertFails(
      updateDoc(doc(bobDb, 'catalog_series', 'surya_kavacham'), { likesCount: 999 })
    );
    await assertFails(deleteDoc(doc(aliceDb, 'catalog_series', 'surya_kavacham')));
  });

  it('enforces strict per-user isolation on users/{uid} and all subcollections', async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE).firestore(DATABASE_ID);
    const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

    await assertSucceeds(setDoc(doc(aliceDb, 'users', ALICE), validUserAccountPayload(ALICE)));
    await assertSucceeds(getDoc(doc(aliceDb, 'users', ALICE)));

    // Alice can update allowed preference fields
    await assertSucceeds(
      updateDoc(doc(aliceDb, 'users', ALICE), {
        adsWatchedToday: 7,
        claimedAdMilestone7: true,
        updatedAt: serverTimestamp(),
      })
    );

    // Rejects out-of-range adsWatchedToday (> 13)
    await assertFails(
      updateDoc(doc(aliceDb, 'users', ALICE), {
        adsWatchedToday: 99,
        updatedAt: serverTimestamp(),
      })
    );

    // Bob cannot read, list, or write Alice's user document
    await assertFails(getDoc(doc(bobDb, 'users', ALICE)));
    await assertFails(getDocs(collection(bobDb, 'users')));
    await assertFails(updateDoc(doc(bobDb, 'users', ALICE), { selectedLanguage: 'Hindi', updatedAt: serverTimestamp() }));
  });

  it('validates profiles, library, episode_states, streaks, and append-only transactions', async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE).firestore(DATABASE_ID);
    const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

    // Profiles: create primary + secondary, update coins, delete secondary, block deleting primary
    await assertSucceeds(setDoc(doc(aliceDb, 'users', ALICE, 'profiles', 'profile_primary'), validProfilePayload(ALICE, true)));
    await assertSucceeds(setDoc(doc(aliceDb, 'users', ALICE, 'profiles', 'profile_kid'), validProfilePayload(ALICE, false)));
    await assertSucceeds(
      updateDoc(doc(aliceDb, 'users', ALICE, 'profiles', 'profile_primary'), {
        coinBalance: 50,
        updatedAt: serverTimestamp(),
      })
    );
    await assertFails(deleteDoc(doc(aliceDb, 'users', ALICE, 'profiles', 'profile_primary')));
    await assertSucceeds(deleteDoc(doc(aliceDb, 'users', ALICE, 'profiles', 'profile_kid')));
    await assertFails(getDocs(collection(bobDb, 'users', ALICE, 'profiles')));

    // Library entries
    await assertSucceeds(setDoc(doc(aliceDb, 'users', ALICE, 'library', 'surya_kavacham'), validLibraryPayload(ALICE, 'surya_kavacham')));
    await assertSucceeds(
      updateDoc(doc(aliceDb, 'users', ALICE, 'library', 'surya_kavacham'), {
        progressFraction: 0.8,
        updatedAt: serverTimestamp(),
      })
    );
    await assertFails(getDocs(collection(bobDb, 'users', ALICE, 'library')));

    // Episode states
    await assertSucceeds(
      setDoc(doc(aliceDb, 'users', ALICE, 'episode_states', 'surya_kavacham_ep1'), validEpisodeStatePayload(ALICE, 'surya_kavacham'))
    );
    await assertFails(getDocs(collection(bobDb, 'users', ALICE, 'episode_states')));

    // Streaks
    await assertSucceeds(setDoc(doc(aliceDb, 'users', ALICE, 'streaks', '2026-12-13'), validStreakPayload(ALICE)));
    await assertSucceeds(
      updateDoc(doc(aliceDb, 'users', ALICE, 'streaks', '2026-12-13'), {
        completed: true,
        updatedAt: serverTimestamp(),
      })
    );
    await assertFails(deleteDoc(doc(aliceDb, 'users', ALICE, 'streaks', '2026-12-13')));

    // Transactions (append-only)
    await assertSucceeds(setDoc(doc(aliceDb, 'users', ALICE, 'transactions', 'tx_001'), validTxPayload(ALICE)));
    await assertFails(updateDoc(doc(aliceDb, 'users', ALICE, 'transactions', 'tx_001'), { coinsDelta: 9999 }));
    await assertFails(deleteDoc(doc(aliceDb, 'users', ALICE, 'transactions', 'tx_001')));
    await assertFails(getDocs(collection(bobDb, 'users', ALICE, 'transactions')));
  });
});
