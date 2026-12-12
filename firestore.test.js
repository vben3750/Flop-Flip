const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_chef_123";
const BOB_UID = "bob_flipper_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validLevelPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    authorId: uid,
    authorName: "Chef Alice",
    title: "Portal Skillet Bounce",
    env: "wind",
    par: 2,
    shapes: [
      { kind: "box", x: 180, y: 290, w: 72, h: 16, goal: true, rot: 0, bounce: 0.25 },
      { kind: "bumper", x: 120, y: 210, w: 32, h: 32, goal: false, rot: 0, bounce: 1.4 },
    ],
    portals: [
      { x1: 110, y1: 160, x2: 190, y2: 220, colorHex: "#22D3EE" },
    ],
    likesCount: 0,
    playsCount: 0,
    published: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write community_levels or likes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("community_levels").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("community_levels").doc("lvl_1").set(validLevelPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("liked_levels").get()
  );
});

test("Authenticated author can publish, edit own level, and delete own level", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const payload = validLevelPayload(ALICE_UID);

  await assertSucceeds(
    aliceDb.collection("community_levels").doc("lvl_alice_1").set(payload)
  );

  // Author edit preserving immutable fields
  await assertSucceeds(
    aliceDb.collection("community_levels").doc("lvl_alice_1").update({
      title: "Portal Skillet Deluxe",
      par: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject extra @DocumentId 'id' key on create
  await assertFails(
    aliceDb
      .collection("community_levels")
      .doc("lvl_bad_id")
      .set(validLevelPayload(ALICE_UID, { id: "lvl_bad_id" }))
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb
      .collection("community_levels")
      .doc("lvl_future")
      .set(
        validLevelPayload(ALICE_UID, {
          createdAt: new Date(Date.now() + 60000),
          updatedAt: new Date(Date.now() + 60000),
        })
      )
  );

  // Reject invalid env enum
  await assertFails(
    aliceDb
      .collection("community_levels")
      .doc("lvl_bad_env")
      .set(validLevelPayload(ALICE_UID, { env: "lava_hack" }))
  );

  // Reject non-zero initial likes/plays spoofing
  await assertFails(
    aliceDb
      .collection("community_levels")
      .doc("lvl_spoof_likes")
      .set(validLevelPayload(ALICE_UID, { likesCount: 999 }))
  );

  // Author can delete own level
  await assertSucceeds(
    aliceDb.collection("community_levels").doc("lvl_alice_1").delete()
  );
});

test("Other signed-in players can browse published levels, increment plays/likes, but cannot hijack or delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("community_levels").doc("lvl_shared").set(validLevelPayload(ALICE_UID))
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    bobDb.collection("community_levels").where("published", "==", true).get()
  );

  // Unfiltered query on top-level collection fails (rules are not filters)
  await assertFails(bobDb.collection("community_levels").get());

  // Bob increments playsCount by exactly 1
  await assertSucceeds(
    bobDb.collection("community_levels").doc("lvl_shared").update({
      playsCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot jump playsCount by +10
  await assertFails(
    bobDb.collection("community_levels").doc("lvl_shared").update({
      playsCount: 11,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Bob likes (+1) and unlikes (-1)
  await assertSucceeds(
    bobDb.collection("community_levels").doc("lvl_shared").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    bobDb.collection("community_levels").doc("lvl_shared").update({
      likesCount: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Bob cannot hijack title or delete Alice's level
  await assertFails(
    bobDb.collection("community_levels").doc("lvl_shared").update({
      title: "Hijacked Level",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    bobDb.collection("community_levels").doc("lvl_shared").delete()
  );
});

test("Per-user liked_levels subcollection enforces strict owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("liked_levels")
      .doc("lvl_shared")
      .set({
        levelId: "lvl_shared",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("liked_levels").get()
  );

  // Bob cannot read or write Alice's liked_levels
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("liked_levels").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("liked_levels")
      .doc("lvl_shared")
      .delete()
  );

  // Alice can unlike (delete) her own marker
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("liked_levels")
      .doc("lvl_shared")
      .delete()
  );
});
