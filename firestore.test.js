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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("scans").get());
  await assertFails(unauthDb.collection("community_warnings").where("isPublicWarning", "==", true).get());
  await assertFails(
    unauthDb.collection("community_warnings").doc("hash_001").set({
      userId: ALICE_UID,
      contentHash: "abcdef123456",
      scamCategory: "FAKE_MPESA",
      country: "Kenya",
      title: "Fake M-Pesa Reversal",
      summary: "Scammers asking for PIN reversal",
      reportCount: 1,
      isPublicWarning: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Charlyson Tester",
      phoneNumber: "+254700000001",
      region: "Kenya",
      language: "SW",
      dailyChecksUsed: 1,
      lastCheckDay: "2026-12-17",
      testUnlimitedEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "SHENG",
      dailyChecksUsed: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or write Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp or ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Private scan history isolation and partial report update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("scans").doc("scan_1").set({
      userId: ALICE_UID,
      contentHash: "a1b2c3d4e5f67890",
      mediaType: "MPESA_SCREENSHOT",
      inputLabel: "mpesa_receipt.jpg",
      verdict: "SCAM_ALERT",
      aiProbability: 94,
      confidenceScore: 96,
      reasons: ["Font spacing mismatch on transaction ID"],
      africanSignsMatched: ["DOC-01: M-Pesa transaction code format mismatch"],
      metadataSummary: "No camera EXIF; edited screenshot",
      watermarkStatus: "No C2PA / SynthID detected",
      language: "EN",
      reportedWrong: false,
      humanReviewRequested: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("scans").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("scans").doc("scan_1").update({
      reportedWrong: true,
      humanReviewRequested: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot mutate verdict or add extra id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("scans").doc("scan_1").update({
      verdict: "REAL",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("scans").get());
});

test("Community warnings allow filtered list, +1 confirmation, and block tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("community_warnings").doc("warn_mpesa_01").set({
      userId: ALICE_UID,
      contentHash: "deadbeef12345678",
      scamCategory: "FAKE_MPESA",
      country: "Kenya",
      title: "Fake M-Pesa Confirmed SMS",
      summary: "Uses wrong sender code and asks to refund Ksh 4,500.",
      reportCount: 1,
      isPublicWarning: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered list query succeeds, unfiltered fails
  await assertSucceeds(
    bobDb.collection("community_warnings").where("isPublicWarning", "==", true).get()
  );
  await assertFails(bobDb.collection("community_warnings").get());

  // Bob can +1 reportCount
  await assertSucceeds(
    bobDb.collection("community_warnings").doc("warn_mpesa_01").update({
      reportCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot jump reportCount by +10 or overwrite title
  await assertFails(
    bobDb.collection("community_warnings").doc("warn_mpesa_01").update({
      reportCount: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("community_warnings").doc("warn_mpesa_01").update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
