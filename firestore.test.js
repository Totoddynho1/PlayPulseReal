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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("posts").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("channels").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_play",
      channelId: "ch_1",
      channelSlug: "neon-arcade",
      mediaType: "GAME",
      title: "Pulse Dash",
      caption: "Beat my run",
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      playsCount: 0,
      highScore: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Private user PII doc is strictly isolated to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Public profile create, update, filtered query, and ghost field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      handle: "alice_arcade",
      bio: "Speedrunner & indie creator",
      avatarColorIndex: 1,
      visibility: "public",
      postsCount: 0,
      totalHighScore: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    bobDb.collection("public_profiles").where("visibility", "==", "public").get()
  );
  await assertFails(bobDb.collection("public_profiles").get());

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      bio: "Updated bio",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("public_profiles").doc(ALICE_UID).update({
      bio: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("public_profiles").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      handle: "bob_dev",
      avatarColorIndex: 2,
      visibility: "public",
      postsCount: 0,
      totalHighScore: 0,
      isAdmin: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Feed posts create, query alignment, action-based updates, comments, and bookmarks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);

  // Create Game Post (mirrors Kotlin toCreateMap with NO id key)
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_game_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_arcade",
      channelId: "ch_arcade",
      channelSlug: "neon-arcade",
      mediaType: "GAME",
      title: "Neon Pulse Dash",
      caption: "Tap to dodge cyber gates!",
      visibility: "public",
      gameType: "PULSE_DASH",
      gameDifficulty: 2,
      gameAccentIndex: 0,
      likesCount: 0,
      commentsCount: 0,
      playsCount: 0,
      highScore: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered For You query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("posts").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("posts").get());

  // Bob cannot hijack caption
  await assertFails(
    bobDb.collection("posts").doc("post_game_1").update({
      caption: "Hijacked caption",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can like (+1) and bookmark
  await assertSucceeds(
    bobDb.collection("posts").doc("post_game_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("liked_posts").doc("post_game_1").set({
      userId: BOB_UID,
      postId: "post_game_1",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("post_game_1").set({
      userId: BOB_UID,
      postId: "post_game_1",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot jump likesCount by +50
  await assertFails(
    bobDb.collection("posts").doc("post_game_1").update({
      likesCount: 50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can record a game play & new high score
  await assertSucceeds(
    bobDb.collection("posts").doc("post_game_1").update({
      playsCount: 1,
      highScore: 42,
      topScorerName: "Bob",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can comment and query comments with postId filter
  await assertSucceeds(
    bobDb.collection("posts").doc("post_game_1").collection("comments").doc("c_1").set({
      postId: "post_game_1",
      authorId: BOB_UID,
      authorName: "Bob",
      authorHandle: "bob_dev",
      body: "Super smooth controls!",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb
      .collection("posts")
      .doc("post_game_1")
      .collection("comments")
      .where("postId", "==", "post_game_1")
      .get()
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("posts").doc("post_future").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_arcade",
      channelId: "ch_arcade",
      channelSlug: "neon-arcade",
      mediaType: "IMAGE",
      title: "Future Shot",
      caption: "Invalid timestamp",
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      playsCount: 0,
      highScore: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Community channels create, join/leave, messages, and cross-user protections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("channels").doc("ch_arcade").set({
      ownerId: ALICE_UID,
      name: "Neon Arcade",
      slug: "neon-arcade",
      description: "Share playable mini-games and beat top scores.",
      category: "Arcade",
      accentIndex: 0,
      visibility: "public",
      membersCount: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Query alignment on channels
  await assertSucceeds(bobDb.collection("channels").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("channels").get());

  // Bob joins channel
  await assertSucceeds(
    bobDb.collection("channels").doc("ch_arcade").collection("members").doc(BOB_UID).set({
      userId: BOB_UID,
      channelId: "ch_arcade",
      displayName: "Bob",
      handle: "bob_dev",
      joinedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("joined_channels").doc("ch_arcade").set({
      userId: BOB_UID,
      channelId: "ch_arcade",
      joinedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("channels").doc("ch_arcade").update({
      membersCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot rename Alice's channel
  await assertFails(
    bobDb.collection("channels").doc("ch_arcade").update({
      name: "Hacked Channel",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob posts a channel message and queries with channelId filter
  await assertSucceeds(
    bobDb.collection("channels").doc("ch_arcade").collection("messages").doc("msg_1").set({
      channelId: "ch_arcade",
      authorId: BOB_UID,
      authorName: "Bob",
      authorHandle: "bob_dev",
      body: "Just hit 42 on Neon Pulse Dash!",
      messageType: "TEXT",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb
      .collection("channels")
      .doc("ch_arcade")
      .collection("messages")
      .where("channelId", "==", "ch_arcade")
      .get()
  );

  // Bob cannot delete Alice's channel
  await assertFails(bobDb.collection("channels").doc("ch_arcade").delete());
});
