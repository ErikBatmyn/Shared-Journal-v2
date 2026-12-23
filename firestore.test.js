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
const OWNER_UID = "owner_erik";
const OWNER_EMAIL = "erikphiri2304@gmail.com";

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

function validPost(uid, text = "Stillness teaches more than noise ever will.") {
  return {
    userId: uid,
    text,
    authorLabel: "Anonymous Thinker",
    createdAt: new Date(Date.now() - 1000),
  };
}

test("Unauthenticated user cannot read or write shared_room, reports, or admin", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("shared_room").orderBy("createdAt", "desc").limit(50).get()
  );
  await assertFails(unauthDb.collection("shared_room").doc("post_1").set(validPost(ALICE_UID)));
  await assertFails(unauthDb.collection("admin").doc("today_override").get());
  await assertFails(
    unauthDb.collection("reports").doc("post_1").collection("entries").doc(ALICE_UID).set({
      postId: "post_1",
      reporterId: ALICE_UID,
      reportedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Signed-in user can create valid post and read newest 50", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("shared_room").doc("post_1").set(validPost(ALICE_UID))
  );
  await assertSucceeds(
    bobDb.collection("shared_room").orderBy("createdAt", "desc").limit(50).get()
  );
  await assertFails(bobDb.collection("shared_room").get());
  await assertFails(
    bobDb.collection("shared_room").orderBy("createdAt", "desc").limit(100).get()
  );
});

test("Post moderation and schema bounds enforced server-side", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("shared_room").doc("p_short").set(validPost(ALICE_UID, "Too short"))
  );
  await assertFails(
    aliceDb.collection("shared_room").doc("p_long").set(validPost(ALICE_UID, "a".repeat(501)))
  );
  const blocked = [
    "This contains an insult aimed at someone.",
    "Full of HATE and anger today.",
    "This is totally spam message for you.",
    "Visit http://example.com right now please.",
    "Check out https://example.org for more.",
    "Please follow me back for great tips.",
    "Don't forget to subscribe to my page.",
    "Hey friend dm me later for details.",
    "Explicit sex topic should be blocked.",
    "No porn allowed inside the sanctuary.",
    "Quiet first line\nvisit https://spam.example here",
  ];
  for (let i = 0; i < blocked.length; i++) {
    await assertFails(
      aliceDb.collection("shared_room").doc(`p_blk_${i}`).set(validPost(ALICE_UID, blocked[i]))
    );
  }
});

test("Posts are immutable; author or verified owner admin may delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const spoofedOwnerDb = testEnv
    .authenticatedContext("spoof", { email: OWNER_EMAIL, email_verified: false })
    .firestore();
  const verifiedOwnerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("shared_room").doc("post_1").set(validPost(ALICE_UID))
  );
  await assertFails(
    aliceDb.collection("shared_room").doc("post_1").update({
      text: "Attempting to alter an immutable thought.",
    })
  );
  await assertFails(bobDb.collection("shared_room").doc("post_1").delete());
  await assertFails(spoofedOwnerDb.collection("shared_room").doc("post_1").delete());
  await assertSucceeds(verifiedOwnerDb.collection("shared_room").doc("post_1").delete());
});

test("Verified owner admin can manage today_override and community_principles; unverified/others cannot", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedOwnerDb = testEnv
    .authenticatedContext("spoof", { email: OWNER_EMAIL, email_verified: false })
    .firestore();
  const verifiedOwnerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();

  const overridePayload = {
    title: "Hold Your Peace",
    text: "Quiet preparation outweighs loud urgency every single morning.",
    thoughtQuestion: "What quiet truth am I overlooking today?",
    journalPrompt: "Where did I keep my composure this week?",
    updatedAt: new Date(Date.now() - 1000),
  };

  await assertFails(aliceDb.collection("admin").doc("today_override").set(overridePayload));
  await assertFails(
    spoofedOwnerDb.collection("admin").doc("today_override").set(overridePayload)
  );
  await assertSucceeds(
    verifiedOwnerDb.collection("admin").doc("today_override").set(overridePayload)
  );
  await assertSucceeds(aliceDb.collection("admin").doc("today_override").get());

  const principlesPayload = {
    text: "Speak thoughtfully, listen patiently, leave every conversation calmer than you found it.",
    updatedAt: new Date(Date.now() - 1000),
  };
  await assertFails(
    aliceDb.collection("admin").doc("community_principles").set(principlesPayload)
  );
  await assertSucceeds(
    verifiedOwnerDb.collection("admin").doc("community_principles").set(principlesPayload)
  );
  await assertSucceeds(aliceDb.collection("admin").doc("community_principles").get());
});

test("Reports allow owner list/read and forbid non-owner list/read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const verifiedOwnerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("shared_room").doc("post_1").set(validPost(ALICE_UID))
  );
  await assertSucceeds(
    bobDb.collection("reports").doc("post_1").collection("entries").doc(BOB_UID).set({
      postId: "post_1",
      reporterId: BOB_UID,
      reportedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("reports").doc("post_1").collection("entries").doc(BOB_UID).get()
  );
  await assertFails(
    aliceDb.collection("reports").doc("post_1").collection("entries").doc(BOB_UID).get()
  );
  await assertFails(bobDb.collection("reports").doc("post_1").collection("entries").get());
  await assertSucceeds(
    verifiedOwnerDb.collection("reports").doc("post_1").collection("entries").get()
  );
});
