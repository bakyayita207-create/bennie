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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users_public").where("discoverable", "==", true).get());
  await assertFails(unauthDb.collection("chats").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("stories").where("active", "==", true).get());
  await assertFails(unauthDb.collection("communities").where("discoverable", "==", true).get());
  await assertFails(unauthDb.collection("calls").where("participantUids", "array-contains", ALICE_UID).get());
});

test("Users public & private PII isolation + query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users_public").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      about: "Hey there!",
      discoverable: true,
      online: true,
      lastSeenAt: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users_private").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      phoneNumber: "+15551234567",
      phoneHash: "hash_alice_phone_123",
      appLockEnabled: true,
      appPinHash: "pin_hash_abc",
      appLockTimeoutSec: 0,
      blockedUids: [],
      storyVisibility: "CONTACTS",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice registers her hashed phone directory entry (get-only, list forbidden)
  await assertSucceeds(
    aliceDb.collection("phone_directory").doc("hash_alice_phone_123").set({
      userId: ALICE_UID,
      displayName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can look up exact phoneHash via get(), cannot list phone_directory, cannot read Alice's private PII
  await assertSucceeds(bobDb.collection("phone_directory").doc("hash_alice_phone_123").get());
  await assertFails(bobDb.collection("phone_directory").get());
  await assertSucceeds(bobDb.collection("users_public").where("discoverable", "==", true).get());
  await assertFails(bobDb.collection("users_public").get());
  await assertFails(bobDb.collection("users_private").doc(ALICE_UID).get());

  // Bob saves Alice to his personal contacts subcollection; Alice cannot read Bob's contacts
  await assertSucceeds(
    bobDb.collection("users_private").doc(BOB_UID).collection("contacts").doc("c_1").set({
      ownerId: BOB_UID,
      name: "Alice Bestie",
      phoneNumber: "+15551234567",
      phoneHash: "hash_alice_phone_123",
      matchedUserId: ALICE_UID,
      registered: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("users_private").doc(BOB_UID).collection("contacts").get());
  await assertFails(aliceDb.collection("users_private").doc(BOB_UID).collection("contacts").get());

  // Alice can activate BatBuk Premium trial/plan, Ghost Mode, theme, and GoldenBat badge
  await assertSucceeds(
    aliceDb.collection("users_private").doc(ALICE_UID).update({
      premiumPlan: "TRIAL_1M",
      premiumExpiresAtMs: Date.now() + 30 * 86400000,
      trialClaimed: true,
      ghostModeEnabled: true,
      selectedTheme: "GOLDEN_BAT",
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users_public").doc(ALICE_UID).update({
      goldenBatBadge: true,
      updatedAt: new Date(Date.now() - 700),
    })
  );
  await assertFails(
    aliceDb.collection("users_private").doc(ALICE_UID).update({
      premiumPlan: "INVALID_TIER",
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Bob cannot spoof Alice's public profile
  await assertFails(
    bobDb.collection("users_public").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Group chats & denormalized messages enforce membership, voice notes, and Mr. Bennie replies", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("chats").doc("grp_1").set({
      chatType: "GROUP",
      title: "Weekend Builders",
      description: "Planning & voice notes",
      avatarEmoji: "🚀",
      publicGroup: false,
      announcementOnly: false,
      aiEnabled: true,
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      adminUids: [ALICE_UID],
      lastMessageText: "Group created",
      lastMessageSenderName: "Alice",
      lastMessageKind: "TEXT",
      lastMessageAt: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member Bob can read group and send a voice note message
  await assertSucceeds(bobDb.collection("chats").where("memberUids", "array-contains", BOB_UID).get());
  await assertSucceeds(
    bobDb.collection("chats").doc("grp_1").collection("messages").doc("msg_1").set({
      chatId: "grp_1",
      senderId: BOB_UID,
      senderName: "Bob",
      messageKind: "VOICE_NOTE",
      text: "Voice message (0:04)",
      audioBase64: "AAAA",
      audioDurationMs: 4200,
      waveformPeaks: [12, 45, 80, 32],
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member Alice can post Mr. Bennie response with her authenticated senderId
  await assertSucceeds(
    aliceDb.collection("chats").doc("grp_1").collection("messages").doc("msg_2").set({
      chatId: "grp_1",
      senderId: ALICE_UID,
      senderName: "Mr. Bennie",
      messageKind: "AI_BENNIE",
      text: "Here is a quick summary of your chat!",
      replyToMessageId: "msg_1",
      replyToSenderName: "Bob",
      replyToPreview: "Voice message (0:04)",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member Bob can query messages with memberUids filter
  await assertSucceeds(
    bobDb.collection("chats").doc("grp_1").collection("messages")
      .where("memberUids", "array-contains", BOB_UID).get()
  );

  // Non-member Charlie cannot read private group, direct message doc, unfiltered list, or spoof senderId
  await assertFails(charlieDb.collection("chats").doc("grp_1").get());
  await assertFails(charlieDb.collection("chats").doc("grp_1").collection("messages").get());
  await assertFails(charlieDb.collection("chats").doc("grp_1").collection("messages").doc("msg_1").get());
  await assertFails(
    charlieDb.collection("chats").doc("grp_1").collection("messages").doc("msg_3").set({
      chatId: "grp_1",
      senderId: ALICE_UID,
      senderName: "Alice",
      messageKind: "TEXT",
      text: "Spoof",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost field & future timestamp
  await assertFails(
    aliceDb.collection("chats").doc("grp_1").collection("messages").doc("msg_bad").set({
      id: "msg_bad",
      chatId: "grp_1",
      senderId: ALICE_UID,
      senderName: "Alice",
      messageKind: "TEXT",
      text: "Invalid @DocumentId key",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("chats").doc("grp_1").collection("messages").doc("msg_future").set({
      chatId: "grp_1",
      senderId: ALICE_UID,
      senderName: "Alice",
      messageKind: "TEXT",
      text: "Future",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: now,
    })
  );

  // Real-time typing indicators: members can set & list their own typing doc; non-members & spoofing rejected
  await assertSucceeds(
    bobDb.collection("chats").doc("grp_1").collection("typing").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      typing: true,
      expiresAtMs: Date.now() + 7000,
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc("grp_1").collection("typing").doc(BOB_UID).update({
      displayName: "Bob",
      typing: false,
      expiresAtMs: 0,
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc("grp_1").collection("typing")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
  // Cannot spoof another member's typing doc
  await assertFails(
    bobDb.collection("chats").doc("grp_1").collection("typing").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      typing: true,
      expiresAtMs: Date.now() + 7000,
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  // Non-member Charlie cannot read or write typing status
  await assertFails(
    charlieDb.collection("chats").doc("grp_1").collection("typing").get()
  );
  await assertFails(
    charlieDb.collection("chats").doc("grp_1").collection("typing").doc(BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("chats").doc("grp_1").collection("typing")
      .where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("chats").doc("grp_1").collection("typing").doc(CHARLIE_UID).set({
      userId: CHARLIE_UID,
      displayName: "Charlie",
      typing: true,
      expiresAtMs: Date.now() + 7000,
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Communities & Stories allow discovery/viewing while protecting ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("communities").doc("comm_1").set({
      name: "Android Builders",
      description: "Kotlin & Compose enthusiasts",
      iconEmoji: "🤖",
      ownerId: ALICE_UID,
      announcementChatId: "comm_1_ann",
      memberUids: [ALICE_UID],
      discoverable: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can discover and join community, cannot overwrite ownerId
  await assertSucceeds(bobDb.collection("communities").where("discoverable", "==", true).get());
  await assertSucceeds(
    bobDb.collection("communities").doc("comm_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("communities").doc("comm_1").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Stories (with likes, audience, and video)
  await assertSucceeds(
    aliceDb.collection("stories").doc("story_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      storyKind: "VIDEO",
      caption: "Building BATBUK!",
      backgroundHex: "#0B3B36",
      videoBase64: "AAAA",
      audience: "EVERYONE",
      likedByUids: [],
      expiresAtMs: Date.now() + 86400000,
      active: true,
      viewerUids: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("stories").where("active", "==", true).get());
  await assertSucceeds(
    bobDb.collection("stories").doc("story_1").update({
      viewerUids: [BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("stories").doc("story_1").update({
      likedByUids: [BOB_UID],
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(
    bobDb.collection("stories").doc("story_1").update({
      likedByUids: [],
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertFails(
    bobDb.collection("stories").doc("story_1").update({
      caption: "Tampered",
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Notes (24h DM top status)
  await assertSucceeds(
    aliceDb.collection("notes").doc(ALICE_UID).set({
      authorId: ALICE_UID,
      authorName: "Alice",
      text: "Grabbing coffee!",
      emoji: "☕",
      audience: "EVERYONE",
      expiresAtMs: Date.now() + 86400000,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("notes").get());
  await assertFails(
    bobDb.collection("notes").doc(ALICE_UID).update({
      text: "Spoofed note",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Calls enforce participant scoping and terminal state locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("calls").doc("call_1").set({
      callerId: ALICE_UID,
      callerName: "Alice",
      calleeId: BOB_UID,
      calleeName: "Bob",
      chatId: "grp_1",
      callType: "VIDEO",
      status: "RINGING",
      participantUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Callee Bob can accept and later end call
  await assertSucceeds(
    bobDb.collection("calls").doc("call_1").update({
      status: "CONNECTED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("calls").doc("call_1").update({
      status: "ENDED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: cannot reopen an ENDED call
  await assertFails(
    bobDb.collection("calls").doc("call_1").update({
      status: "CONNECTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Outsider Charlie cannot read or query Alice/Bob call
  await assertFails(charlieDb.collection("calls").doc("call_1").get());
  await assertFails(charlieDb.collection("calls").get());
});
