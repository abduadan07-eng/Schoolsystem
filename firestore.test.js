const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SCHOOL_ID = "amal_school_2026";
const ALICE_UID = "alice_admin_uid";
const BOB_UID = "bob_other_uid";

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

test("Unauthenticated user cannot read or write school documents", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`schools/${SCHOOL_ID}/students`).get());
  await assertFails(
    unauthDb.collection(`schools/${SCHOOL_ID}/students`).doc("001").set({
      ownerUid: ALICE_UID,
      schoolId: SCHOOL_ID,
      studentId: "001",
      fullName: "Amina Hassan",
      classId: "cls_1",
      linkingCode: "123456",
      parentUids: [],
      status: "ACTIVE",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated school owner can create, query, and update valid student & config payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.doc(`schools/${SCHOOL_ID}/config/main`).set({
      schoolId: SCHOOL_ID,
      name: "Amal School",
      motto: "Education for a Brighter Future",
      academicYear: "2025-2026",
      adminUid: ALICE_UID,
      adminPasscode: "AMAL#2026",
      teacherPasscode: "TEACH2026",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`schools/${SCHOOL_ID}/students`).doc("001").set({
      ownerUid: ALICE_UID,
      schoolId: SCHOOL_ID,
      studentId: "001",
      fullName: "Amina Hassan",
      fatherName: "Hassan Ali",
      motherName: "Halima Farah",
      parentPhone: "+252615000001",
      gender: "Female",
      classId: "cls_1",
      className: "Grade 1A",
      admissionDate: "2026-01-15",
      linkingCode: "482910",
      parentUids: [],
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`schools/${SCHOOL_ID}/students`).where("ownerUid", "==", ALICE_UID).get()
  );

  // Unfiltered list query must fail
  await assertFails(
    aliceDb.collection(`schools/${SCHOOL_ID}/students`).get()
  );
});

test("Cross-user isolation: another user cannot read or overwrite owner's student or escalate role", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.doc(`schools/${SCHOOL_ID}/config/main`).set({
      schoolId: SCHOOL_ID,
      name: "Amal School",
      academicYear: "2025-2026",
      adminUid: ALICE_UID,
      adminPasscode: "AMAL#2026",
      teacherPasscode: "TEACH2026",
      createdAt: past,
      updatedAt: past,
    });
    await db.doc(`schools/${SCHOOL_ID}/students/001`).set({
      ownerUid: ALICE_UID,
      schoolId: SCHOOL_ID,
      studentId: "001",
      fullName: "Amina Hassan",
      classId: "cls_1",
      linkingCode: "482910",
      parentUids: [],
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.doc(`schools/${SCHOOL_ID}/students/001`).get());
  await assertFails(
    bobDb.doc(`schools/${SCHOOL_ID}/students/001`).update({ fullName: "Tampered" })
  );
  // Bob cannot self-assign ADMIN role
  await assertFails(
    bobDb.doc(`schools/${SCHOOL_ID}/users/${BOB_UID}`).set({
      userId: BOB_UID,
      ownerUid: BOB_UID,
      schoolId: SCHOOL_ID,
      role: "ADMIN",
      language: "so",
      createdAt: past,
      updatedAt: past,
    })
  );
});
