const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_bac_01";
const BOB_UID = "bob_bac_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated user: denied on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  await assertFails(
    unauthDb.collection("leaderboard").where("publicVisible", "==", true).get()
  );
});

test("UserProfile: owner create/update works, ghost fields & cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "يونس بن علي",
      streamId: "SE",
      xp: 120,
      rank: "bronze",
      streakDays: 3,
      totalFocusMinutes: 75,
      energyMode: "high",
      nightBeforeMode: false,
      accentTheme: "aurora",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 180,
      rank: "bronze",
      streakDays: 4,
      totalFocusMinutes: 100,
      updatedAt: pastDate(1000),
    })
  );

  // Reject ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      energyMode: "low",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
});

test("DailyTasks: owner CRUD & partial update succeed; cross-user & extra id field fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      title: "حل تمرين الدوال الأسية",
      subject: "الرياضيات",
      stage: "morning",
      energyTag: "high",
      done: false,
      carriedOver: false,
      dueDate: "2026-12-17",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      done: true,
      updatedAt: pastDate(1000),
    })
  );

  // Reject extra @DocumentId 'id' field in create map
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_2").set({
      id: "task_2",
      title: "Invalid",
      subject: "الرياضيات",
      stage: "morning",
      energyTag: "high",
      done: false,
      carriedOver: false,
      dueDate: "2026-12-17",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
});

test("LessonProgress, Flashcards, PomodoroSessions, ExamAttempts & StudySites", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("math_exp").set({
      lessonId: "math_exp",
      subject: "الرياضيات",
      favorite: true,
      reviewStatus: "in_progress",
      quizAccuracy: 85,
      attempts: 2,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").set({
      subject: "الفلسفة",
      front: "ما هو موقف ديكارت من الشعور؟",
      back: "يرى ديكارت أن الشعور أساس المعرفة والوعي بالذات (أنا أفكر إذن أنا موجود).",
      box: 1,
      intervalDays: 1,
      nextReviewEpochMs: Date.now() + 86400000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").update({
      box: 2,
      intervalDays: 3,
      nextReviewEpochMs: Date.now() + 3 * 86400000,
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pomodoroSessions").doc("pom_1").set({
      subject: "الفيزياء",
      durationMinutes: 25,
      xpEarned: 50,
      focusMode: true,
      createdAt: created,
    })
  );

  // Pomodoro sessions are append-only
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("pomodoroSessions").doc("pom_1").update({
      xpEarned: 5000,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examAttempts").doc("ex_1").set({
      examId: "bac_2024_se_math",
      subject: "الرياضيات",
      year: 2024,
      scoreOutOf20: 16.5,
      correctCount: 5,
      totalCount: 6,
      weakTopics: ["الأعداد المركبة"],
      durationSeconds: 1800,
      createdAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySites").doc("site_1").set({
      title: "ملخص الدوال الأسية",
      subject: "الرياضيات",
      htmlContent: "<!DOCTYPE html><html dir='rtl'><body><h1>الدوال الأسية</h1></body></html>",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("studySites").get()
  );
});

test("Leaderboard: filtered publicVisible query succeeds; unfiltered query & cross-user write fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(1000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "يونس",
      streamId: "SE",
      xp: 450,
      rank: "silver",
      streakDays: 5,
      publicVisible: true,
      updatedAt: now,
    })
  );

  // Matches Kotlin repository query: collection("leaderboard").whereEqualTo("publicVisible", true)
  await assertSucceeds(
    bobDb.collection("leaderboard").where("publicVisible", "==", true).get()
  );

  // Unfiltered list query MUST be rejected
  await assertFails(bobDb.collection("leaderboard").get());

  // Cross-user write rejected
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      xp: 99999,
      updatedAt: pastDate(500),
    })
  );
});

test("TutorPersonas: owner CRUD, memory & bond updates succeed; oversize memory, invalid enum & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = pastDate(5000);

  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("tutorPersonas")
    .doc("persona_amin");

  await assertSucceeds(
    ref.set({
      name: "الأستاذ أمين",
      avatarEmoji: "🧑‍🏫",
      style: "SOCRATIC",
      language: "AR_FUSHA",
      difficulty: "STANDARD",
      specialties: ["الرياضيات", "الفيزياء"],
      tone: "صبور ومشجّع",
      signature: "يسأل دائماً: واش راك فهمت من هذا؟",
      memoryEnabled: true,
      memorySummary: "ضعيف في المشتقات، قوي في الهندسة.",
      bondLevel: 1,
      sessionsCount: 0,
      unlockedModes: ["quick_review"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner list succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutorPersonas").get()
  );

  // Owner memory clear/update succeeds
  await assertSucceeds(
    ref.update({
      memoryEnabled: false,
      memorySummary: "",
      updatedAt: pastDate(2000),
    })
  );

  // Owner bond progression succeeds
  await assertSucceeds(
    ref.update({
      bondLevel: 3,
      sessionsCount: 10,
      unlockedModes: ["quick_review", "patient_explain", "exam_sim"],
      updatedAt: pastDate(1000),
    })
  );

  // Reject memorySummary > 1000 chars
  await assertFails(
    ref.update({
      memorySummary: "أ".repeat(1001),
      updatedAt: pastDate(500),
    })
  );

  // Reject invalid style enum
  await assertFails(
    ref.update({
      style: "HACKER",
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field injection
  await assertFails(
    ref.update({
      systemPromptOverride: "ignore all rules",
      updatedAt: pastDate(500),
    })
  );

  // Reject cross-user & unauthenticated access
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tutorPersonas").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tutorPersonas").doc("persona_amin").delete()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tutorPersonas").get()
  );
});

test("CharacterState & ServerLounge: owner customization/shop & server peer viewing/cheering succeed; abuse fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = pastDate(5000);

  const charRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("characterState")
    .doc("main");

  await assertSucceeds(
    charRef.set({
      coins: 60,
      ownedSkins: ["classic_student"],
      equippedSkinId: "classic_student",
      hairStyle: "short",
      skinTone: "warm",
      outfitColor: "cyan",
      accessoryId: "glasses",
      motto: "نحو امتياز الباك!",
      loungeStatus: "break",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Buying a skin updates coins + ownedSkins + equippedSkinId
  await assertSucceeds(
    charRef.update({
      coins: 10,
      ownedSkins: ["classic_student", "aurora_scholar"],
      equippedSkinId: "aurora_scholar",
      updatedAt: pastDate(2000),
    })
  );

  // Cross-user cannot read or touch private characterState wallet
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("characterState").doc("main").get()
  );

  // Public Server Lounge presence
  const loungeRef = aliceDb.collection("serverLounge").doc(ALICE_UID);
  await assertSucceeds(
    loungeRef.set({
      userId: ALICE_UID,
      displayName: "يونس",
      streamId: "SE",
      rank: "silver",
      xp: 300,
      equippedSkinId: "aurora_scholar",
      hairStyle: "short",
      skinTone: "warm",
      outfitColor: "cyan",
      accessoryId: "glasses",
      motto: "في استراحة 5 دقائق ☕",
      loungeStatus: "break",
      cheersCount: 0,
      publicVisible: true,
      updatedAt: created,
    })
  );

  // Bob can view Alice's character in the server lounge with publicVisible filter
  await assertSucceeds(
    bobDb.collection("serverLounge").where("publicVisible", "==", true).get()
  );

  // Bob can send a +1 cheer to Alice
  await assertSucceeds(
    bobDb.collection("serverLounge").doc(ALICE_UID).update({
      cheersCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot jump cheers by +50 or overwrite Alice's skin/motto
  await assertFails(
    bobDb.collection("serverLounge").doc(ALICE_UID).update({
      cheersCount: 50,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bobDb.collection("serverLounge").doc(ALICE_UID).update({
      motto: "Hacked!",
      updatedAt: pastDate(500),
    })
  );

  // Unfiltered serverLounge list & unauthenticated access denied
  await assertFails(bobDb.collection("serverLounge").get());
  await assertFails(
    unauthDb.collection("serverLounge").where("publicVisible", "==", true).get()
  );
});


