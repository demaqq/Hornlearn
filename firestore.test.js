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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: can read public leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("leaderboard").orderBy("totalXp", "desc").limit(100).get());
  await assertSucceeds(unauthDb.collection("leaderboard").doc(ALICE_UID).get());
});

test("Nobody can read the whole leaderboard in one request", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("leaderboard").get());
  await assertFails(unauthDb.collection("leaderboard").limit(101).get());
});

test("Authenticated user: can read leaderboard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("leaderboard").where("selectedLanguageId", "==", "amharic").orderBy("totalXp", "desc").limit(100).get());
});

test("Authenticated user: can write their own leaderboard document", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      selectedLanguageId: "amharic",
      totalXp: 350,
      streakDays: 5,
      wordsMastered: 40,
      languageName: "Amharic",
      languageFlag: "🇪🇹"
    })
  );
});

test("Authenticated user: cannot write another user's leaderboard document", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("leaderboard").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      selectedLanguageId: "oromifa",
      totalXp: 120,
      streakDays: 2
    })
  );
});

test("Invalid schema: cannot write invalid leaderboard document", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      // Missing displayName, selectedLanguageId, totalXp, streakDays
    })
  );
});

const alice = () => testEnv.authenticatedContext(ALICE_UID).firestore().collection("leaderboard").doc(ALICE_UID);
const score = (extra = {}) => ({ userId: ALICE_UID, displayName: "Alice", selectedLanguageId: "amharic", totalXp: 350, streakDays: 5, ...extra });

test("The exact document the app sends is accepted", async () => {
  const { serverTimestamp } = require("firebase/firestore");
  await assertSucceeds(alice().set(score({
    languageName: "Amharic", languageFlag: "🇪🇹", wordsMastered: 40, updatedAt: serverTimestamp(),
  })));
  // Older versions also sent the Google profile picture.
  await alice().delete();
  await assertSucceeds(alice().set(score({ photoUrl: "https://lh3.googleusercontent.com/a/x", updatedAt: serverTimestamp() })));
});

test("Unknown fields, impossible scores and unsafe links are refused", async () => {
  await assertFails(alice().set(score({ admin: true })));
  await assertFails(alice().set(score({ totalXp: 99999999999 })));
  await assertFails(alice().set(score({ selectedLanguageId: "klingon" })));
  await assertFails(alice().set(score({ photoUrl: "javascript:alert(1)" })));
  await assertFails(alice().set(score({ photoUrl: "https://tracker.example.com/pixel.gif" })));
  await assertFails(alice().set(score({ photoUrl: "https://evil.com/x.googleusercontent.com/a" })));
  await assertFails(alice().set(score({ updatedAt: new Date(2030, 1, 1) })));
});

test("Only the owner can delete a published score", async () => {
  await assertSucceeds(alice().set(score()));
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("leaderboard").doc(ALICE_UID).delete());
  await assertSucceeds(alice().delete());
});

const seed = (data) => testEnv.withSecurityRulesDisabled((ctx) => ctx.firestore().collection("leaderboard").doc(ALICE_UID).set(data));
const hoursAgo = (h) => new Date(Date.now() - h * 3600 * 1000);

test("A first score can't jump to the top of the rankings", async () => {
  await assertSucceeds(alice().set(score({ totalXp: 100000, streakDays: 400 })));
  await alice().delete();
  await assertFails(alice().set(score({ totalXp: 100001 })));
  await assertFails(alice().set(score({ streakDays: 401 })));
});

test("Scores grow only as fast as real practice", async () => {
  const { serverTimestamp } = require("firebase/firestore");
  await seed(score({ totalXp: 1000, streakDays: 5, updatedAt: hoursAgo(2) }));
  await assertSucceeds(alice().set(score({ totalXp: 2800, streakDays: 6, updatedAt: serverTimestamp() }))); // 1,800 in 2 hours
  await seed(score({ totalXp: 1000, streakDays: 5, updatedAt: hoursAgo(2) }));
  await assertFails(alice().set(score({ totalXp: 50000, streakDays: 5, updatedAt: serverTimestamp() })));
  await assertFails(alice().set(score({ totalXp: 1000, streakDays: 30, updatedAt: serverTimestamp() })));
  await assertFails(alice().set(score({ totalXp: 1100, streakDays: 5 }))); // the server time must be sent
  await assertSucceeds(alice().set(score({ totalXp: 10, streakDays: 0, updatedAt: serverTimestamp() }))); // starting over is fine
});
