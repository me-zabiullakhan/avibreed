const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_owner";
const BOB_UID = "bob_outsider";
const STAFF_UID = "sam_staff";
const VIEWER_UID = "vera_viewer";
const AVIARY_ID = "aviary_main";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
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

async function seedAviaryWithMembers(members = [ALICE_UID]) {
  const ts = pastTime(10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("aviaries").doc(AVIARY_ID).set({
      ownerId: ALICE_UID,
      memberUids: members,
      name: "Emerald Canopy Aviary",
      currencyCode: "USD",
      useMetricUnits: true,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("aviaries").doc(AVIARY_ID).collection("members").doc(ALICE_UID).set({
      aviaryId: AVIARY_ID,
      userId: ALICE_UID,
      memberUids: members,
      displayName: "Alice",
      role: "Owner",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    });
  });
}

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("aviaries").get());
  await assertFails(unauthDb.collection("aviaries").doc(AVIARY_ID).collection("birds").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredCurrency: "USD",
      useMetricUnits: true,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
});

test("User profile: owner create, partial update, cross-user isolation, and ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTime(8000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredCurrency: "USD",
      useMetricUnits: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update succeeds including themeMode and experienceMode
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredCurrency: "EUR",
      themeMode: "Auto",
      experienceMode: "Simple",
      modeSelected: true,
      updatedAt: pastTime(1000),
    })
  );

  // Invalid experienceMode fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      experienceMode: "ExpertOnly",
      updatedAt: pastTime(900),
    })
  );

  // Invalid themeMode fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themeMode: "NeonInvalid",
      updatedAt: pastTime(800),
    })
  );

  // Shadow update with ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastTime(500),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: pastTime(500) }));
});

test("User profile: legacy doc with null optional fields & null createdAt can select mode and update", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "ZABIULLA KHAN",
      email: "owner@example.com",
      phoneNumber: null,
      photoUrl: null,
      bio: null,
      preferredLanguage: null,
      activeAviaryId: null,
      createdAt: null,
      updatedAt: null,
    });
  });
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      experienceMode: "Advanced",
      modeSelected: true,
      createdAt: pastTime(2000),
      updatedAt: pastTime(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "Urdu",
      phoneNumber: "+91 9876543210",
      updatedAt: pastTime(500),
    })
  );
});

test("Aviary & Species & Birds: Kotlin-aligned create, partial update, query alignment, and cross-user denial", async () => {
  await seedAviaryWithMembers([ALICE_UID]);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTime(8000);

  // Create species
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("species").doc("sp_cockatiel").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      name: "Cockatiel",
      incubationDays: 19,
      typicalClutchMin: 4,
      typicalClutchMax: 6,
      predefined: true,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create bird (no @DocumentId `id` field, optional fields omitted)
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      birdCode: "AVB-001",
      name: "Sunny",
      ringNumber: "2026-CK-01",
      speciesId: "sp_cockatiel",
      speciesName: "Cockatiel",
      gender: "Male",
      availabilityStatus: "Available",
      purchasePrice: 85.0,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject @DocumentId `id` field in create payload
  await assertFails(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_bad_id").set({
      id: "bird_bad_id",
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      birdCode: "AVB-002",
      speciesId: "sp_cockatiel",
      speciesName: "Cockatiel",
      gender: "Female",
      availabilityStatus: "Available",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update on bird succeeds
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_1").update({
      availabilityStatus: "Reserved",
      updatedAt: pastTime(1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_1").update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_future").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      birdCode: "AVB-003",
      speciesId: "sp_cockatiel",
      speciesName: "Cockatiel",
      gender: "Male",
      availabilityStatus: "Available",
      createdBy: ALICE_UID,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Query alignment: array-contains succeeds; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").get()
  );

  // Outsider Bob denied
  await assertFails(
    bobDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_1").get()
  );
  await assertFails(
    bobDb.collection("aviaries").doc(AVIARY_ID).collection("birds")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
});

test("RBAC Enforcement: Viewer read-only, Staff operational only, ActivityLog immutable", async () => {
  await seedAviaryWithMembers([ALICE_UID, STAFF_UID, VIEWER_UID]);
  const ts = pastTime(10000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("aviaries").doc(AVIARY_ID).collection("members").doc(STAFF_UID).set({
      aviaryId: AVIARY_ID,
      userId: STAFF_UID,
      memberUids: [ALICE_UID, STAFF_UID, VIEWER_UID],
      displayName: "Sam",
      role: "Staff",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("aviaries").doc(AVIARY_ID).collection("members").doc(VIEWER_UID).set({
      aviaryId: AVIARY_ID,
      userId: VIEWER_UID,
      memberUids: [ALICE_UID, STAFF_UID, VIEWER_UID],
      displayName: "Vera",
      role: "Viewer",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const viewerDb = testEnv.authenticatedContext(VIEWER_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Staff can create operational tasks
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("tasks").doc("task_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID, STAFF_UID, VIEWER_UID],
      title: "Clean Cage A1",
      category: "Cage Cleaning",
      dueDate: "2026-12-03",
      priority: "High",
      completed: false,
      createdBy: STAFF_UID,
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );

  // Staff cannot create sales (reserved for Owner/Admin/Manager)
  await assertFails(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("sales").doc("sale_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID, STAFF_UID, VIEWER_UID],
      invoiceNumber: "INV-001",
      subjectId: "bird_1",
      subjectType: "Bird",
      customerId: "cust_1",
      customerName: "John",
      sellingPrice: 120.0,
      saleDate: "2026-12-02",
      paymentStatus: "Paid",
      createdBy: STAFF_UID,
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );

  // Viewer can read tasks via scoped query, but cannot create or update
  await assertSucceeds(
    viewerDb.collection("aviaries").doc(AVIARY_ID).collection("tasks")
      .where("memberUids", "array-contains", VIEWER_UID).get()
  );
  await assertFails(
    viewerDb.collection("aviaries").doc(AVIARY_ID).collection("tasks").doc("task_1").update({
      completed: true,
      updatedAt: pastTime(500),
    })
  );

  // Activity log is append-only
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("activity_logs").doc("log_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID, STAFF_UID, VIEWER_UID],
      actorUid: ALICE_UID,
      actorName: "Alice",
      action: "CREATE",
      entityType: "Bird",
      summary: "Registered Sunny (AVB-001)",
      createdBy: ALICE_UID,
      createdAt: pastTime(1000),
    })
  );
  await assertFails(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("activity_logs").doc("log_1").update({
      summary: "Tampered",
    })
  );
  await assertFails(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("activity_logs").doc("log_1").delete()
  );
});

test("PetAnimals, AviaryAlarms, and AviaryShowcases: visibility controls and aviary isolation", async () => {
  await seedAviaryWithMembers([ALICE_UID, STAFF_UID]);
  const ts = pastTime(8000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("aviaries").doc(AVIARY_ID).collection("members").doc(STAFF_UID).set({
      aviaryId: AVIARY_ID,
      userId: STAFF_UID,
      memberUids: [ALICE_UID, STAFF_UID],
      displayName: "Sam",
      role: "Staff",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Species with category & animalClass
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("species").doc("sp_rabbit").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID, STAFF_UID],
      name: "Holland Lop Rabbit",
      incubationDays: 31,
      typicalClutchMin: 3,
      typicalClutchMax: 8,
      category: "Small Mammals",
      animalClass: "Animal",
      predefined: true,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // PetAnimal create/list/isolation
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("animals").doc("animal_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID, STAFF_UID],
      animalCode: "ANM-001",
      name: "Mochi",
      speciesId: "sp_rabbit",
      speciesName: "Holland Lop Rabbit",
      category: "Small Mammals",
      gender: "Female",
      availabilityStatus: "Available",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("animals")
      .where("memberUids", "array-contains", STAFF_UID).get()
  );
  await assertFails(
    bobDb.collection("aviaries").doc(AVIARY_ID).collection("animals").doc("animal_1").get()
  );

  // AviaryAlarm create/toggle
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("alarms").doc("alarm_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID, STAFF_UID],
      title: "Morning handfeeding",
      category: "Feeding",
      hour: 7,
      minute: 30,
      repeatDays: [1, 2, 3, 4, 5, 6, 7],
      enabled: true,
      soundEnabled: true,
      vibrateEnabled: true,
      createdBy: STAFF_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("alarms").doc("alarm_1").update({
      enabled: false,
      updatedAt: pastTime(500),
    })
  );
  await assertFails(
    bobDb.collection("aviaries").doc(AVIARY_ID).collection("alarms").doc("alarm_1").get()
  );

  // AviaryShowcase: Owner and staff member can get showcases/{aviaryId} even before it exists (observeMyShowcase), outsider Bob cannot
  await assertSucceeds(aliceDb.collection("showcases").doc(AVIARY_ID).get());
  await assertSucceeds(staffDb.collection("showcases").doc(AVIARY_ID).get());
  await assertFails(bobDb.collection("showcases").doc(AVIARY_ID).get());

  // AviaryShowcase: Public -> list/get by Bob, Private -> get by Bob (no list), Off -> denied to Bob
  await assertSucceeds(
    aliceDb.collection("showcases").doc(AVIARY_ID).set({
      aviaryId: AVIARY_ID,
      ownerId: ALICE_UID,
      aviaryName: "Emerald Canopy Aviary",
      visibility: "Public",
      contactPhone: "+919876543210",
      items: [{ id: "bird_1", type: "Bird", title: "Sunny", tag: "For Sale", note: "Tame" }],
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("showcases").where("visibility", "==", "Public").get()
  );
  await assertFails(
    bobDb.collection("showcases").doc(AVIARY_ID).update({ aviaryName: "Stolen", updatedAt: pastTime(400) })
  );

  // Switch to Private -> Bob can get by ID, cannot list Private
  await assertSucceeds(
    aliceDb.collection("showcases").doc(AVIARY_ID).update({
      visibility: "Private",
      privateAccessCode: "AVI999",
      updatedAt: pastTime(300),
    })
  );
  await assertSucceeds(bobDb.collection("showcases").doc(AVIARY_ID).get());
  await assertFails(bobDb.collection("showcases").where("visibility", "==", "Private").get());

  // Switch to Off -> Bob cannot even get by ID, Alice still can
  await assertSucceeds(
    aliceDb.collection("showcases").doc(AVIARY_ID).update({
      visibility: "Off",
      updatedAt: pastTime(200),
    })
  );
  await assertFails(bobDb.collection("showcases").doc(AVIARY_ID).get());
  await assertSucceeds(aliceDb.collection("showcases").doc(AVIARY_ID).get());
});

test("BreedingPair Not Breeding & Staff operational breedingStatus update", async () => {
  await seedAviaryWithMembers([ALICE_UID, STAFF_UID]);
  const ts = pastTime(8000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("aviaries").doc(AVIARY_ID).collection("members").doc(STAFF_UID).set({
      aviaryId: AVIARY_ID,
      userId: STAFF_UID,
      memberUids: [ALICE_UID, STAFF_UID],
      displayName: "Sam",
      role: "Staff",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("m1").set({
      aviaryId: AVIARY_ID, memberUids: [ALICE_UID, STAFF_UID], birdCode: "M-1",
      speciesId: "sp_1", speciesName: "Zebra Finch", gender: "Male",
      availabilityStatus: "Paired", breedingStatus: "Breeding",
      createdBy: ALICE_UID, createdAt: ts, updatedAt: ts,
    });
    await db.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("f1").set({
      aviaryId: AVIARY_ID, memberUids: [ALICE_UID, STAFF_UID], birdCode: "F-1",
      speciesId: "sp_1", speciesName: "Zebra Finch", gender: "Female",
      availabilityStatus: "Paired", breedingStatus: "Breeding",
      createdBy: ALICE_UID, createdAt: ts, updatedAt: ts,
    });
    await db.collection("aviaries").doc(AVIARY_ID).collection("breeding_pairs").doc("p1").set({
      aviaryId: AVIARY_ID, memberUids: [ALICE_UID, STAFF_UID], pairCode: "PAIR-1",
      maleBirdId: "m1", femaleBirdId: "f1", speciesId: "sp_1",
      status: "Breeding", createdBy: ALICE_UID, createdAt: ts, updatedAt: ts,
    });
  });

  const staffDb = testEnv.authenticatedContext(STAFF_UID).firestore();
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("breeding_pairs").doc("p1").update({
      status: "Not Breeding",
      hatchedCount: 2,
      updatedAt: pastTime(500),
    })
  );
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("m1").update({
      breedingStatus: "Not Breeding",
      updatedAt: pastTime(500),
    })
  );
});

test("AviaryDirectory, Selected-Aviary Showcase, and Cross-Aviary Bird Transfers", async () => {
  await seedAviaryWithMembers([ALICE_UID]);
  const ts = pastTime(10000);
  const BOB_AVIARY = "aviary_bob";
  const CAROL_UID = "carol_outsider";

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("aviaries").doc(BOB_AVIARY).set({
      ownerId: BOB_UID,
      memberUids: [BOB_UID],
      name: "Bob Crest Aviary",
      currencyCode: "USD",
      useMetricUnits: true,
      aviaryCode: "AV-BOB999",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("aviary_directory").doc("AV-BOB999").set({
      aviaryCode: "AV-BOB999",
      aviaryId: BOB_AVIARY,
      aviaryName: "Bob Crest Aviary",
      ownerId: BOB_UID,
      ownerName: "Bob",
      memberUids: [BOB_UID],
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("b_transfer").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      birdCode: "TR-01",
      name: "Sky",
      speciesId: "sp_zebra",
      speciesName: "Zebra Finch",
      gender: "Female",
      fatherName: "Storm",
      motherName: "Pearl",
      availabilityStatus: "Available",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID).firestore();

  // Aviary directory: owner can create for own aviary; Bob can get by exact code; list is denied; Bob cannot overwrite Alice's code
  await assertSucceeds(
    aliceDb.collection("aviary_directory").doc("AV-ALICE1").set({
      aviaryCode: "AV-ALICE1",
      aviaryId: AVIARY_ID,
      aviaryName: "Emerald Canopy Aviary",
      ownerId: ALICE_UID,
      ownerName: "Alice",
      memberUids: [ALICE_UID],
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );
  await assertSucceeds(bobDb.collection("aviary_directory").doc("AV-ALICE1").get());
  await assertFails(bobDb.collection("aviary_directory").get());
  await assertFails(
    bobDb.collection("aviary_directory").doc("AV-ALICE1").update({
      aviaryName: "Hijacked",
      updatedAt: pastTime(1000),
    })
  );

  // Selected-aviary showcase: Bob (allowedMemberUids) can get and list Shared With Me; Carol cannot get or list
  await assertSucceeds(
    aliceDb.collection("showcases").doc(AVIARY_ID).set({
      aviaryId: AVIARY_ID,
      ownerId: ALICE_UID,
      aviaryCode: "AV-ALICE1",
      aviaryName: "Emerald Canopy Aviary",
      visibility: "Private",
      allowedAviaryIds: [BOB_AVIARY],
      allowedAviaryCodes: ["AV-BOB999"],
      allowedMemberUids: [BOB_UID],
      items: [{ id: "b_transfer", type: "Bird", title: "Sky", tag: "Showcase", note: "Female" }],
      createdBy: ALICE_UID,
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );
  await assertSucceeds(bobDb.collection("showcases").doc(AVIARY_ID).get());
  await assertSucceeds(
    bobDb.collection("showcases")
      .where("visibility", "==", "Private")
      .where("allowedMemberUids", "array-contains", BOB_UID)
      .get()
  );
  await assertFails(carolDb.collection("showcases").doc(AVIARY_ID).get());
  await assertFails(
    carolDb.collection("showcases")
      .where("visibility", "==", "Private")
      .where("allowedMemberUids", "array-contains", BOB_UID)
      .get()
  );

  // Cross-aviary transfer: Alice requests transfer to Bob's aviary; Carol cannot read; Bob accepts; Alice reconciles sourceSynced
  await assertSucceeds(
    aliceDb.collection("bird_transfers").doc("tr_1").set({
      sourceAviaryId: AVIARY_ID,
      sourceAviaryCode: "AV-ALICE1",
      sourceAviaryName: "Emerald Canopy Aviary",
      sourceMemberUids: [ALICE_UID],
      fromUid: ALICE_UID,
      fromName: "Alice",
      targetAviaryId: BOB_AVIARY,
      targetAviaryCode: "AV-BOB999",
      targetAviaryName: "Bob Crest Aviary",
      targetMemberUids: [BOB_UID],
      birdId: "b_transfer",
      birdTitle: "Sky",
      speciesName: "Zebra Finch",
      gender: "Female",
      birdSnapshot: { birdCode: "TR-01", name: "Sky", speciesId: "sp_zebra", speciesName: "Zebra Finch", gender: "Female" },
      note: "Breeding swap",
      status: "Pending",
      sourceSynced: false,
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );
  await assertFails(carolDb.collection("bird_transfers").doc("tr_1").get());
  await assertFails(
    carolDb.collection("bird_transfers").doc("tr_1").update({
      status: "Accepted",
      respondedBy: CAROL_UID,
      acceptedBirdId: "fake",
      updatedAt: pastTime(1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("bird_transfers").doc("tr_1").update({
      status: "Accepted",
      respondedBy: BOB_UID,
      acceptedBirdId: "bob_bird_new",
      updatedAt: pastTime(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("bird_transfers").doc("tr_1").update({
      sourceSynced: true,
      updatedAt: pastTime(500),
    })
  );
});

test("Firebase UIDs containing punctuation can provision an aviary and update user preferences", async () => {
  const UID = "user.with:provider+punctuation";
  const db = testEnv.authenticatedContext(UID).firestore();
  const ts = pastTime(10000);

  await assertSucceeds(
    db.collection("aviaries").doc("punctuation_aviary").set({
      ownerId: UID,
      memberUids: [UID],
      name: "Punctuation Aviary",
      currencyCode: "USD",
      useMetricUnits: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.collection("users").doc(UID).set({
      userId: UID,
      displayName: "Punctuation User",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.collection("users").doc(UID).update({
      experienceMode: "Simple",
      themeMode: "Black",
      modeSelected: true,
      updatedAt: pastTime(5000),
    })
  );
});

test("User profile registration & mode selection: succeeds for fresh registration and legacy profiles missing fields", async () => {
  const FRESH_UID = "fresh_owner_1";
  const LEGACY_UID = "legacy_user_1";
  const ts = pastTime(10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    // Simulate a legacy profile missing userId, createdAt, preferredCurrency, and useMetricUnits
    await db.collection("users").doc(LEGACY_UID).set({
      displayName: "ZABIULLA KHAN",
      updatedAt: ts,
    });
  });

  // 1. Legacy profile repairs missing fields and updates experienceMode + modeSelected
  const legacyDb = testEnv.authenticatedContext(LEGACY_UID).firestore();
  await assertSucceeds(
    legacyDb.collection("users").doc(LEGACY_UID).update({
      userId: LEGACY_UID,
      preferredCurrency: "USD",
      useMetricUnits: true,
      experienceMode: "Simple",
      modeSelected: true,
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );

  // Reject changing userId or unallowlisted fields on legacy profile update
  await assertFails(
    legacyDb.collection("users").doc(LEGACY_UID).update({
      userId: BOB_UID,
      updatedAt: pastTime(400),
    })
  );

  // Legacy profile with blank themeMode/experienceMode repairs cleanly
  const LEGACY_BLANK_UID = "legacy_blank_1";
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(LEGACY_BLANK_UID).set({
      userId: LEGACY_BLANK_UID,
      displayName: "Blank Mode User",
      preferredCurrency: "USD",
      useMetricUnits: true,
      themeMode: "",
      experienceMode: "",
      createdAt: ts,
      updatedAt: ts,
    });
  });
  const legacyBlankDb = testEnv.authenticatedContext(LEGACY_BLANK_UID).firestore();
  await assertSucceeds(
    legacyBlankDb.collection("users").doc(LEGACY_BLANK_UID).update({
      themeMode: "White",
      experienceMode: "Simple",
      modeSelected: true,
      updatedAt: pastTime(500),
    })
  );

  // 2. Fresh user registration: create default aviary, directory, owner member, 29 species in safe chunks, profile, then select mode
  const freshDb = testEnv.authenticatedContext(FRESH_UID, { email: "newowner@example.com" }).firestore();
  const FRESH_AVIARY = "av_fresh_1";
  await assertSucceeds(
    freshDb.collection("aviaries").doc(FRESH_AVIARY).set({
      ownerId: FRESH_UID,
      memberUids: [FRESH_UID],
      name: "New Aviary",
      contactEmail: "newowner@example.com",
      currencyCode: "USD",
      useMetricUnits: true,
      aviaryCode: "AV-FRSH01",
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );
  await assertSucceeds(
    freshDb.collection("aviary_directory").doc("AV-FRSH01").set({
      aviaryCode: "AV-FRSH01",
      aviaryId: FRESH_AVIARY,
      aviaryName: "New Aviary",
      ownerId: FRESH_UID,
      ownerName: "New Owner",
      memberUids: [FRESH_UID],
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );
  await assertSucceeds(
    freshDb.collection("aviaries").doc(FRESH_AVIARY).collection("members").doc(FRESH_UID).set({
      aviaryId: FRESH_AVIARY,
      userId: FRESH_UID,
      memberUids: [FRESH_UID],
      displayName: "New Owner",
      email: "newowner@example.com",
      role: "Owner",
      createdBy: FRESH_UID,
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );
  for (let start = 0; start < 29; start += 4) {
    const batch = freshDb.batch();
    for (let i = start; i < Math.min(start + 4, 29); i++) {
      batch.set(
        freshDb.collection("aviaries").doc(FRESH_AVIARY).collection("species").doc(`sp_seed_${i}`),
        {
          aviaryId: FRESH_AVIARY,
          memberUids: [FRESH_UID],
          name: `Species ${i}`,
          incubationDays: 14,
          typicalClutchMin: 4,
          typicalClutchMax: 6,
          category: "Finches & Softbills",
          animalClass: "Bird",
          predefined: true,
          createdBy: FRESH_UID,
          createdAt: pastTime(2000),
          updatedAt: pastTime(2000),
        }
      );
    }
    await assertSucceeds(batch.commit());
  }
  await assertSucceeds(
    freshDb.collection("users").doc(FRESH_UID).set({
      userId: FRESH_UID,
      displayName: "New Owner",
      email: "newowner@example.com",
      activeAviaryId: FRESH_AVIARY,
      preferredCurrency: "USD",
      useMetricUnits: true,
      experienceMode: "Advanced",
      modeSelected: false,
      createdAt: pastTime(2000),
      updatedAt: pastTime(2000),
    })
  );
  await assertSucceeds(
    freshDb.collection("users").doc(FRESH_UID).update({
      experienceMode: "Simple",
      modeSelected: true,
      updatedAt: pastTime(1000),
    })
  );
});

test("Staff invites: owner creates/resets credentials, staff lists by email & claims aviary membership without privilege escalation", async () => {
  await seedAviaryWithMembers([ALICE_UID]);
  const ts = pastTime(10000);
  const AVIARY_CODE = "AV-ALICE1";
  const INVITE_ID = "AV-ALICE1_1234567890abcdef";
  const SALT = "a1b2c3d4e5f60718";
  const HASH = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("aviaries").doc(AVIARY_ID).update({
      aviaryCode: AVIARY_CODE,
      updatedAt: ts,
    });
    await db.collection("aviary_directory").doc(AVIARY_CODE).set({
      aviaryCode: AVIARY_CODE,
      aviaryId: AVIARY_ID,
      aviaryName: "Emerald Canopy Aviary",
      ownerId: ALICE_UID,
      ownerName: "Alice",
      memberUids: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const staffDb = testEnv.authenticatedContext(STAFF_UID, { email: "Sam@Example.com" }).firestore();

  // Owner creates pending staff invite with email & salted password hash
  await assertSucceeds(
    aliceDb.collection("staff_invites").doc(INVITE_ID).set({
      aviaryId: AVIARY_ID,
      aviaryCode: AVIARY_CODE,
      aviaryName: "Emerald Canopy Aviary",
      ownerId: ALICE_UID,
      managerUids: [ALICE_UID],
      displayName: "Sam Keeper",
      email: "Sam@Example.com",
      emailLower: "sam@example.com",
      salt: SALT,
      passwordHash: HASH,
      role: "Staff",
      canManageBirds: true,
      canManageBreeding: true,
      canManageHealth: true,
      canManageFinance: false,
      canManageTeam: false,
      status: "Pending",
      createdBy: ALICE_UID,
      createdAt: pastTime(4000),
      updatedAt: pastTime(4000),
    })
  );

  // Owner can list via managerUids and reset password
  await assertSucceeds(
    aliceDb.collection("staff_invites").where("managerUids", "array-contains", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collection("staff_invites").doc(INVITE_ID).update({
      salt: "ffeeddccbbaa9988",
      passwordHash: "fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210",
      updatedAt: pastTime(3000),
    })
  );

  // Outsider Bob cannot create, list, reset password, or delete Alice's invites
  await assertFails(
    bobDb.collection("staff_invites").where("emailLower", "==", "sam@example.com").get()
  );
  await assertFails(
    bobDb.collection("staff_invites").doc(INVITE_ID).update({
      salt: "0000111122223333",
      passwordHash: HASH,
      updatedAt: pastTime(2500),
    })
  );
  await assertFails(bobDb.collection("staff_invites").doc(INVITE_ID).delete());

  // Staff lists invite using matching token email (case-insensitive via lower())
  await assertSucceeds(
    staffDb.collection("staff_invites").where("emailLower", "==", "sam@example.com").get()
  );

  // Staff cannot escalate role while claiming the invite
  await assertFails(
    staffDb.collection("staff_invites").doc(INVITE_ID).update({
      status: "Active",
      claimedByUid: STAFF_UID,
      claimedByEmail: "Sam@Example.com",
      role: "Admin",
      updatedAt: pastTime(2000),
    })
  );

  // Staff claims invite legitimately
  await assertSucceeds(
    staffDb.collection("staff_invites").doc(INVITE_ID).update({
      status: "Active",
      claimedByUid: STAFF_UID,
      claimedByEmail: "Sam@Example.com",
      updatedAt: pastTime(2000),
    })
  );

  // Staff cannot escalate role to Admin when creating their member doc
  await assertFails(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("members").doc(STAFF_UID).set({
      aviaryId: AVIARY_ID,
      userId: STAFF_UID,
      memberUids: [ALICE_UID, STAFF_UID],
      displayName: "Sam Keeper",
      email: "Sam@Example.com",
      role: "Admin",
      canManageBirds: true,
      canManageBreeding: true,
      canManageHealth: true,
      canManageFinance: true,
      canManageTeam: true,
      inviteId: INVITE_ID,
      createdBy: STAFF_UID,
      createdAt: pastTime(1500),
      updatedAt: pastTime(1500),
    })
  );

  // Staff creates own member doc matching claimed invite, then adds self to aviary & directory
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("members").doc(STAFF_UID).set({
      aviaryId: AVIARY_ID,
      userId: STAFF_UID,
      memberUids: [ALICE_UID, STAFF_UID],
      displayName: "Sam Keeper",
      email: "Sam@Example.com",
      role: "Staff",
      canManageBirds: true,
      canManageBreeding: true,
      canManageHealth: true,
      canManageFinance: false,
      canManageTeam: false,
      inviteId: INVITE_ID,
      createdBy: STAFF_UID,
      createdAt: pastTime(1500),
      updatedAt: pastTime(1500),
    })
  );

  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).update({
      memberUids: [ALICE_UID, STAFF_UID],
      updatedAt: pastTime(1000),
    })
  );

  await assertSucceeds(
    staffDb.collection("aviary_directory").doc(AVIARY_CODE).update({
      memberUids: [ALICE_UID, STAFF_UID],
      updatedAt: pastTime(1000),
    })
  );

  // Staff can now read birds scoped by their membership, and owner can revoke the invite
  await assertSucceeds(
    staffDb.collection("aviaries").doc(AVIARY_ID).collection("birds")
      .where("memberUids", "array-contains", STAFF_UID).get()
  );
  await assertSucceeds(aliceDb.collection("staff_invites").doc(INVITE_ID).delete());
});

test("Legacy user profile repair: empty userId, missing modeSelected, oversized dashboardWidgets, and null createdAt untouched", async () => {
  const LEGACY_UID = "legacy_user_zabi";
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(LEGACY_UID).set({
      userId: "",
      displayName: "ZABIULLA KHAN",
      email: "zabi@example.com",
      phoneNumber: null,
      dashboardWidgets: Array.from({ length: 25 }, (_, i) => `W_${i}`),
      createdAt: null,
      updatedAt: null,
    });
  });

  const legacyDb = testEnv.authenticatedContext(LEGACY_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Repair update without touching createdAt succeeds
  await assertSucceeds(
    legacyDb.collection("users").doc(LEGACY_UID).update({
      userId: LEGACY_UID,
      preferredCurrency: "USD",
      useMetricUnits: true,
      modeSelected: true,
      experienceMode: "Simple",
      dashboardWidgets: ["KPI_OVERVIEW", "ATTENTION_ALERTS"],
      updatedAt: pastTime(1000),
    })
  );

  // Outsider still denied
  await assertFails(
    bobDb.collection("users").doc(LEGACY_UID).update({
      experienceMode: "Advanced",
      updatedAt: pastTime(500),
    })
  );
});

test("Brand-new Email/Password signup onboarding: aviary, directory, owner member, species, profile, and mode update", async () => {
  const NEW_UID = "new_email_user_123";
  const NEW_AVIARY_ID = "new_aviary_abc123";
  const NEW_CODE = "AV-NEW998";
  const newDb = testEnv.authenticatedContext(NEW_UID, { email: "newbreeder@example.com" }).firestore();
  const ts = pastTime(5000);

  // 1. Check profile & aviaries before provisioning
  await assertSucceeds(newDb.collection("users").doc(NEW_UID).get());
  await assertSucceeds(
    newDb.collection("aviaries").where("memberUids", "array-contains", NEW_UID).get()
  );

  // 2. Create aviary
  await assertSucceeds(
    newDb.collection("aviaries").doc(NEW_AVIARY_ID).set({
      ownerId: NEW_UID,
      memberUids: [NEW_UID],
      name: "New Aviary",
      contactPhone: "+91 9876543210",
      contactEmail: "newbreeder@example.com",
      currencyCode: "USD",
      useMetricUnits: true,
      aviaryCode: NEW_CODE,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 3. Create aviary_directory entry
  await assertSucceeds(
    newDb.collection("aviary_directory").doc(NEW_CODE).set({
      aviaryCode: NEW_CODE,
      aviaryId: NEW_AVIARY_ID,
      aviaryName: "New Aviary",
      ownerId: NEW_UID,
      ownerName: "New Breeder",
      memberUids: [NEW_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 4. Create owner member record
  await assertSucceeds(
    newDb.collection("aviaries").doc(NEW_AVIARY_ID).collection("members").doc(NEW_UID).set({
      aviaryId: NEW_AVIARY_ID,
      userId: NEW_UID,
      memberUids: [NEW_UID],
      displayName: "New Breeder",
      email: "newbreeder@example.com",
      role: "Owner",
      canManageBirds: true,
      canManageBreeding: true,
      canManageHealth: true,
      canManageFinance: true,
      canManageTeam: true,
      createdBy: NEW_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 5. Seed species
  await assertSucceeds(
    newDb.collection("aviaries").doc(NEW_AVIARY_ID).collection("species").doc("sp_budgie").set({
      aviaryId: NEW_AVIARY_ID,
      memberUids: [NEW_UID],
      name: "Budgerigar",
      incubationDays: 18,
      typicalClutchMin: 4,
      typicalClutchMax: 6,
      breedingMaturityMonths: 10,
      mutations: [],
      varieties: [],
      category: "Parrots & Parakeets",
      animalClass: "Bird",
      predefined: true,
      createdBy: NEW_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 6. Create new user profile with modeSelected=false
  await assertSucceeds(
    newDb.collection("users").doc(NEW_UID).set({
      userId: NEW_UID,
      displayName: "New Breeder",
      email: "newbreeder@example.com",
      activeAviaryId: NEW_AVIARY_ID,
      preferredCurrency: "USD",
      useMetricUnits: true,
      dashboardWidgets: ["KPI_OVERVIEW", "ATTENTION_ALERTS"],
      notificationsEnabled: true,
      themeMode: "White",
      phoneNumber: "+91 9876543210",
      memberSince: "DEC 2026",
      preferredLanguage: "English",
      emailVerified: false,
      experienceMode: "Advanced",
      modeSelected: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 7. Complete ModeSelectionScreen -> Advanced mode
  await assertSucceeds(
    newDb.collection("users").doc(NEW_UID).update({
      experienceMode: "Advanced",
      modeSelected: true,
      updatedAt: pastTime(1000),
    })
  );
});

test("User profile themeMode partial update succeeds on legacy doc and Chick/Egg extended fields work", async () => {
  const LEGACY_THEME_UID = "legacy_theme_user";
  const ts = pastTime(10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(LEGACY_THEME_UID).set({
      userId: LEGACY_THEME_UID,
      displayName: "ZABIULLA KHAN",
      preferredCurrency: "INR",
      useMetricUnits: true,
      createdAt: null,
      updatedAt: ts,
    });
  });

  const userDb = testEnv.authenticatedContext(LEGACY_THEME_UID).firestore();
  for (const mode of ["Sunset", "Black", "White", "Auto"]) {
    await assertSucceeds(
      userDb.collection("users").doc(LEGACY_THEME_UID).update({
        themeMode: mode,
        updatedAt: pastTime(500),
      })
    );
  }
  await assertFails(
    userDb.collection("users").doc(LEGACY_THEME_UID).update({
      themeMode: "OrangeMode",
      updatedAt: pastTime(400),
    })
  );

  // Egg statusHistory + seasonLabel and Chick full details/documents/publicCode/delete
  await seedAviaryWithMembers([ALICE_UID]);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("eggs").doc("egg_ext_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      eggNumber: "Egg 1",
      clutchId: "clutch_2026_1",
      pairId: "pair_1",
      speciesId: "sp_zebra",
      layingDate: "2026-11-01",
      weightGrams: 1.2,
      incubationMode: "Natural",
      candlingResult: "Fertile",
      turningLogs: [],
      status: "Hatched",
      statusHistory: [{ date: "2026-11-01", status: "Laid" }, { date: "2026-11-14", status: "Hatched" }],
      seasonLabel: "2026",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("chicks").doc("chick_detail_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      chickCode: "CHICK 2",
      eggId: "egg_ext_1",
      clutchId: "clutch_2026_1",
      pairId: "pair_1",
      fatherId: "male_1",
      motherId: "female_1",
      fatherName: "BCBBBF (3b)",
      motherName: "BCBB (2B)",
      speciesId: "sp_zebra",
      speciesName: "Zebra Finch",
      hatchDate: "2026-11-14",
      gender: "Unknown",
      ringNumber: "AV-26-02",
      mutation: "BCBB",
      splitFor: "Fawn",
      acquiredFrom: "Home Bred",
      birthWeightGrams: 0.0,
      currentWeightGrams: 0.0,
      growthLogs: [],
      photoPaths: [],
      dnaReportLabel: "DNA_Lab.pdf",
      dnaReportPath: "docs/dna_1.pdf",
      documentPaths: ["Pedigree.pdf|docs/ped_1.pdf"],
      publicCode: "AVM-2GKK-SPJ2",
      publicPageEnabled: true,
      status: "Newly Hatched",
      notes: "Active and healthy",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("chicks").doc("chick_detail_1").update({
      mutation: "BCBB Pastel",
      splitFor: "Florida Fancy",
      acquiredFrom: "Home Nursery",
      publicPageEnabled: false,
      dnaReportLabel: "Updated_DNA.pdf",
      dnaReportPath: "docs/dna_2.pdf",
      documentPaths: ["Pedigree.pdf|docs/ped_1.pdf", "Checkup.pdf|docs/chk_1.pdf"],
      updatedAt: pastTime(300),
    })
  );

  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("chicks").doc("chick_detail_1").delete()
  );
});

test("Bird: supports splitFor, DNA report, documents, publicCode, publicPageEnabled, and expanded statuses", async () => {
  await seedAviaryWithMembers([ALICE_UID]);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastTime(2000);

  // Create bird with all new advanced fields
  await assertSucceeds(
    aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_adv_1").set({
      aviaryId: AVIARY_ID,
      memberUids: [ALICE_UID],
      birdCode: "DS-BCBBBF-3B",
      name: "DS BCBBBF (3B)",
      speciesId: "sp_zebra",
      speciesName: "Zebra Finch",
      birthDate: "2026-01-02",
      estimatedAgeMonths: 11,
      gender: "Female",
      ringNumber: "RING-2026-3B",
      cageLabel: "Breeding Cage 12",
      mutation: "Black Cheek Black Breast Black Face Dominant Silver DF",
      splitFor: "CFW, Fawn",
      availabilityStatus: "Available",
      purchasePrice: 0.0,
      purchaseDate: "2026-01-02",
      purchaseSource: "Home Bred",
      photoPaths: ["photos/bird_1.jpg"],
      fatherId: null,
      fatherName: "",
      motherId: null,
      motherName: "",
      notes: "Healthy and active female",
      customFields: {},
      dnaReportLabel: "DNA_Certificate.pdf",
      dnaReportPath: "documents/dna_cert.pdf",
      documentPaths: ["Pedigree.pdf|documents/ped_doc.pdf"],
      publicCode: "AVM-P48S-H2DF",
      publicPageEnabled: true,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Update status to Gifted, Lost, and Others
  for (const st of ["Gifted", "Lost", "Others", "Paired", "Deceased"]) {
    await assertSucceeds(
      aliceDb.collection("aviaries").doc(AVIARY_ID).collection("birds").doc("bird_adv_1").update({
        availabilityStatus: st,
        updatedAt: pastTime(500),
      })
    );
  }
});

test("User profile: legacy doc with extra unknown fields and non-timestamp createdAt allows sanitized overwrite and mode/theme switch", async () => {
  const LEGACY_EXTRA_UID = "legacy_extra_fields_user";
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(LEGACY_EXTRA_UID).set({
      userId: LEGACY_EXTRA_UID,
      displayName: "Legacy User",
      legacyRole: "Owner",
      legacyNote: "from-v1",
      createdAt: "2024-01-01T00:00:00Z",
      updatedAt: null,
    });
  });

  const userDb = testEnv.authenticatedContext(LEGACY_EXTRA_UID).firestore();
  const ts = pastTime(500);

  // Full sanitized overwrite removes legacy unknown fields and switches to Simple + Sunset
  await assertSucceeds(
    userDb.collection("users").doc(LEGACY_EXTRA_UID).set({
      userId: LEGACY_EXTRA_UID,
      displayName: "Legacy User",
      email: "",
      photoUrl: "",
      activeAviaryId: "",
      preferredCurrency: "USD",
      useMetricUnits: true,
      dashboardWidgets: ["KPI_OVERVIEW"],
      notificationsEnabled: true,
      themeMode: "Sunset",
      phoneNumber: "",
      bio: "",
      memberSince: "DEC 2026",
      preferredLanguage: "English",
      emailVerified: true,
      experienceMode: "Simple",
      modeSelected: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Ghost fields still rejected
  await assertFails(
    userDb.collection("users").doc(LEGACY_EXTRA_UID).update({
      isAdmin: true,
      updatedAt: pastTime(200),
    })
  );
});

