const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

function validProgressPayload(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    displayName: "Sara",
    currentLevel: 0,
    xp: 20,
    streakDays: 1,
    lastActiveDate: "2026-11-28",
    lastSection: "words",
    placementCompleted: false,
    dailyChallengeDate: "",
    dailyChallengeDone: false,
    weeklyQuizScore: 0,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user: cannot read or write any user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProgressPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lesson_completions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("learned_words").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tutor_messages").get());
});

test("UserProgress: owner can create, read, and partially update; cross-user and ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProgressPayload(ALICE_UID))
  );

  // Valid partial update preserving createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 45,
      currentLevel: 1,
      lastSection: "gram",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject mutating immutable createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 999, updatedAt: new Date(Date.now() - 500) }));

  // Reject invalid level bounds
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentLevel: 9,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Subcollections: lesson_completions, learned_words, tutor_messages enforce ownership & schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // lesson_completions create + update + list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_completions").doc("0_words").set({
      userId: ALICE_UID,
      levelIndex: 0,
      sectionId: "words",
      bestScore: 90,
      completedCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_completions").doc("0_words").update({
      bestScore: 100,
      completedCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_completions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("lesson_completions").get()
  );

  // learned_words create + update + reject @DocumentId 'id' leak
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learned_words").doc("0_apple").set({
      userId: ALICE_UID,
      word: "apple",
      translation: "تفاحة",
      levelIndex: 0,
      reviewCount: 0,
      mastered: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learned_words").doc("0_apple").update({
      reviewCount: 1,
      mastered: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("learned_words").doc("0_water").set({
      id: "0_water",
      userId: ALICE_UID,
      word: "water",
      translation: "ماء",
      levelIndex: 0,
      reviewCount: 0,
      mastered: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // tutor_messages create + list + reject invalid role & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_messages").doc("msg_1").set({
      userId: ALICE_UID,
      role: "user",
      content: "Hello tutor!",
      levelIndex: 0,
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_messages").orderBy("createdAt").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_messages").doc("msg_1").update({
      content: "tampered",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutor_messages").doc("msg_2").set({
      userId: ALICE_UID,
      role: "system",
      content: "bad role",
      levelIndex: 0,
      createdAt: now,
    })
  );
});
