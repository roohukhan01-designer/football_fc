const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Striker_" + uid.slice(0, 4),
    countryCode: "AR",
    favoritePlayerId: "messi",
    avatarSkinTone: "tone_3",
    avatarHairStyle: "fade",
    avatarHairColor: "dark",
    jerseyNumber: 10,
    selectedKitId: "kit_ar_home",
    selectedBootId: "boot_gold_vapor",
    selectedBallId: "ball_world_gold",
    selectedStadiumId: "stadium_lusail",
    coins: 500,
    trophies: 2,
    totalGoals: 15,
    totalSaves: 6,
    matchesPlayed: 5,
    matchesWon: 4,
    rating: 1240,
    unlockedItems: ["kit_ar_home", "boot_gold_vapor", "ball_world_gold", "stadium_lusail"],
    worldCupBestStage: 4,
    uclBestStage: 2,
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboard(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    seasonId: "global_s1",
    displayName: "Striker_" + uid.slice(0, 4),
    countryCode: "AR",
    favoritePlayerId: "messi",
    selectedKitId: "kit_ar_home",
    rating: 1240,
    trophies: 2,
    totalGoals: 15,
    totalSaves: 6,
    matchesWon: 4,
    createdAt: now,
    updatedAt: now,
  };
}

function validMatch(hostUid) {
  const now = new Date(Date.now() - 2000);
  return {
    roomCode: "KICK99",
    hostUid: hostUid,
    hostName: "Alice",
    hostCountry: "AR",
    hostKitId: "kit_ar_home",
    hostBootId: "boot_gold_vapor",
    hostPlayerId: "messi",
    guestUid: "",
    guestName: "",
    guestCountry: "",
    guestKitId: "",
    guestBootId: "",
    guestPlayerId: "",
    participantUids: [hostUid],
    stadiumId: "stadium_lusail",
    ballId: "ball_world_gold",
    openLobby: true,
    status: "WAITING",
    roundNumber: 1,
    turnPhase: "SHOOTER_AIM",
    currentShooterUid: hostUid,
    hostScore: 0,
    guestScore: 0,
    hostKicks: 0,
    guestKicks: 0,
    lastShotTargetX: 0.0,
    lastShotTargetY: 0.5,
    lastShotCurve: 0.0,
    lastShotPower: 0.8,
    lastKeeperDiveX: 0.0,
    lastKeeperDiveY: 0.5,
    lastOutcome: "NONE",
    winnerUid: "",
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write users, leaderboard, or matches", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("leaderboard").where("seasonId", "==", "global_s1").get());
  await assertFails(unauthDb.collection("matches").where("openLobby", "==", true).where("status", "==", "WAITING").get());
});

test("User profile: owner create, partial update, cross-user denial, and ghost field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));

  // Partial update on mutable customization fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedKitId: "kit_br_home",
      jerseyNumber: 7,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field or immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 9999, updatedAt: new Date(Date.now() - 500) }));
});

test("Leaderboard: filtered season query succeeds, unfiltered fails, owner-only write", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboard(ALICE_UID)));
  await assertSucceeds(bobDb.collection("leaderboard").where("seasonId", "==", "global_s1").get());
  await assertFails(bobDb.collection("leaderboard").get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ rating: 99999, updatedAt: new Date(Date.now() - 500) }));
});

test("Multiplayer match room: create, lobby list, join, turn update, terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(aliceDb.collection("matches").doc("RM_KICK99").set(validMatch(ALICE_UID)));

  // Public lobby query succeeds for Bob; unfiltered query fails
  await assertSucceeds(bobDb.collection("matches").where("status", "==", "WAITING").where("openLobby", "==", true).get());
  await assertFails(bobDb.collection("matches").get());

  // Bob joins WAITING room
  await assertSucceeds(
    bobDb.collection("matches").doc("RM_KICK99").update({
      guestUid: BOB_UID,
      guestName: "Bob",
      guestCountry: "FR",
      guestKitId: "kit_fr_home",
      guestBootId: "boot_neon_pred",
      guestPlayerId: "mbappe",
      participantUids: [ALICE_UID, BOB_UID],
      status: "ACTIVE",
      turnPhase: "SHOOTER_AIM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-participant Charlie cannot update active match
  await assertFails(
    charlieDb.collection("matches").doc("RM_KICK99").update({
      hostScore: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice submits shot in ACTIVE match
  await assertSucceeds(
    aliceDb.collection("matches").doc("RM_KICK99").update({
      turnPhase: "KEEPER_DIVE",
      lastShotTargetX: 0.72,
      lastShotTargetY: 0.85,
      lastShotCurve: 0.45,
      lastShotPower: 1.05,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Match finishes and is locked against subsequent writes
  await assertSucceeds(
    bobDb.collection("matches").doc("RM_KICK99").update({
      status: "FINISHED",
      turnPhase: "FINISHED",
      winnerUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  await assertFails(
    aliceDb.collection("matches").doc("RM_KICK99").update({
      hostScore: 9,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
