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

test("Unauthenticated user: cannot read or write user profile or attendance", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const pastTime = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("attendance").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Budi",
      createdAt: pastTime,
      updatedAt: pastTime,
    })
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .doc("2026-12-03")
      .set({
        userId: ALICE_UID,
        dateKey: "2026-12-03",
        dateFormatted: "Kamis, 3 Desember 2026",
        timeFormatted: "08:00:00",
        monthKey: "2026-12",
        timestampMillis: 1796284800000,
        createdAt: pastTime,
      })
  );
});

test("Authenticated owner: valid UserProfile create & partial update succeed; invalid mutations fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Karyawan",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update (displayName + updatedAt)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Budi Santoso",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject oversized displayName (> 30 chars)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Nama Yang Sangat Panjang Sekali Melebihi Batas Tiga Puluh Karakter",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Budi",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner: valid AttendanceRecord create, query, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 2000);
  const recordRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("attendance")
    .doc("2026-12-03");

  // Valid create mirroring Kotlin AttendanceRepository payload (no `id` field)
  await assertSucceeds(
    recordRef.set({
      userId: ALICE_UID,
      dateKey: "2026-12-03",
      dateFormatted: "Kamis, 3 Desember 2026",
      timeFormatted: "08:15:30",
      monthKey: "2026-12",
      timestampMillis: 1796285730000,
      createdAt: created,
    })
  );

  // Valid owner query
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .orderBy("timestampMillis", "desc")
      .get()
  );

  // Reject updates on attendance records (immutable check-in log; cancel deletes instead)
  await assertFails(
    recordRef.update({
      timeFormatted: "07:00:00",
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .doc("2026-12-04")
      .set({
        userId: ALICE_UID,
        dateKey: "2026-12-04",
        dateFormatted: "Jumat, 4 Desember 2026",
        timeFormatted: "08:00:00",
        monthKey: "2026-12",
        timestampMillis: 1796371200000,
        createdAt: new Date(Date.now() + 60000),
      })
  );

  // Reject @DocumentId `id` field injection
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .doc("2026-12-05")
      .set({
        id: "2026-12-05",
        userId: ALICE_UID,
        dateKey: "2026-12-05",
        dateFormatted: "Sabtu, 5 Desember 2026",
        timeFormatted: "08:00:00",
        monthKey: "2026-12",
        timestampMillis: 1796457600000,
        createdAt: created,
      })
  );

  // Reject mismatched dateKey vs document ID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .doc("2026-12-06")
      .set({
        userId: ALICE_UID,
        dateKey: "2026-12-07",
        dateFormatted: "Minggu, 6 Desember 2026",
        timeFormatted: "08:00:00",
        monthKey: "2026-12",
        timestampMillis: 1796544000000,
        createdAt: created,
      })
  );

  // Valid delete (cancel today's check-in or clear history)
  await assertSucceeds(recordRef.delete());
});

test("Cross-user isolation: Alice cannot read, list, create, or delete Bob's profile or attendance", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const past = new Date(Date.now() - 10000);
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      createdAt: past,
      updatedAt: past,
    });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("attendance")
      .doc("2026-12-03")
      .set({
        userId: BOB_UID,
        dateKey: "2026-12-03",
        dateFormatted: "Kamis, 3 Desember 2026",
        timeFormatted: "08:30:00",
        monthKey: "2026-12",
        timestampMillis: 1796286600000,
        createdAt: past,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("attendance").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("attendance")
      .doc("2026-12-03")
      .delete()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("attendance")
      .doc("2026-12-04")
      .set({
        userId: ALICE_UID,
        dateKey: "2026-12-04",
        dateFormatted: "Jumat, 4 Desember 2026",
        timeFormatted: "08:00:00",
        monthKey: "2026-12",
        timestampMillis: 1796371200000,
        createdAt: new Date(Date.now() - 1000),
      })
  );
});
