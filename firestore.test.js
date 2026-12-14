const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_user_1";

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

test("Unauthenticated user: cannot read users or admissions, can read public courses/notices", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("admissions").get());
  await assertSucceeds(unauthDb.collection("courses").get());
  await assertSucceeds(unauthDb.collection("notices").get());
});

test("Student registration: can create own student profile, cannot self-assign admin role", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      fullName: "Maryam Tasnim",
      email: "maryam@example.com",
      phone: "01700000000",
      role: "student",
      isActive: true,
      createdAt: created,
    })
  );

  // Role escalation attempt must fail
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      fullName: "Fake Admin",
      email: "fake@example.com",
      role: "super_admin",
      isActive: true,
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation: user cannot read another user's profile or admission", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set({
      fullName: "Bob Student",
      email: "bob@example.com",
      role: "student",
      isActive: true,
      createdAt: created,
    });
    await db.collection("admissions").doc("adm_bob").set({
      studentName: "Bob Student",
      studentAge: 10,
      guardianName: "Bob Guardian",
      phone: "01800000000",
      courseTitle: "Noorani Qaida & Makhraj",
      batchTiming: "Morning (8:00 AM)",
      genderCategory: "Boy",
      status: "pending",
      submittedByUid: BOB_UID,
      createdAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("admissions").doc("adm_bob").get());
  await assertFails(aliceDb.collection("admissions").get());
});

test("Admissions: authenticated user can submit pending admission and query own submissions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("admissions").doc("adm_alice_1").set({
      studentName: "Maryam Tasnim",
      studentAge: 9,
      guardianName: "Md. Abdur Rahman",
      phone: "01711223344",
      courseTitle: "Hifzul Quran Track",
      batchTiming: "Morning (8:00 AM)",
      genderCategory: "Girl",
      status: "pending",
      submittedByUid: ALICE_UID,
      createdAt: created,
    })
  );

  // Scoped query matching allow list
  await assertSucceeds(
    aliceDb.collection("admissions").where("submittedByUid", "==", ALICE_UID).get()
  );

  // Cannot submit already-approved status
  await assertFails(
    aliceDb.collection("admissions").doc("adm_alice_2").set({
      studentName: "Maryam Tasnim",
      studentAge: 9,
      guardianName: "Md. Abdur Rahman",
      phone: "01711223344",
      courseTitle: "Hifzul Quran Track",
      batchTiming: "Morning (8:00 AM)",
      genderCategory: "Girl",
      status: "approved",
      submittedByUid: ALICE_UID,
      createdAt: created,
    })
  );
});

test("Admin: verified admin record can manage courses and approve admissions", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ADMIN_UID).set({
      fullName: "Academy Admin",
      email: "admin@academy.com",
      role: "admin",
      isActive: true,
      createdAt: created,
    });
    await db.collection("admissions").doc("adm_pending").set({
      studentName: "Amina",
      studentAge: 8,
      guardianName: "Karim",
      phone: "01900000000",
      courseTitle: "Noorani Qaida & Makhraj",
      batchTiming: "Afternoon (4:00 PM)",
      genderCategory: "Girl",
      status: "pending",
      submittedByUid: ALICE_UID,
      createdAt: created,
    });
  });

  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  await assertSucceeds(
    adminDb.collection("courses").doc("qaida_1").set({
      title: "Noorani Qaida & Makhraj",
      category: "Qaida",
      teacherName: "Ustadha Maryam Siddiqua",
      active: true,
    })
  );
  await assertSucceeds(
    adminDb.collection("admissions").doc("adm_pending").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Student partial update: can update fullName/phone/updatedAt, cannot modify role/isActive", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      fullName: "Maryam Tasnim",
      email: "maryam@example.com",
      phone: "01700000000",
      role: "student",
      isActive: true,
      createdAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Maryam Tasnim Akter",
      phone: "01799999999",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isActive: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Bootstrapped Super Admin requires verified email claim", async () => {
  const unverifiedSuperDb = testEnv
    .authenticatedContext("super_unverified", {
      email: "sopnopuri331@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(
    unverifiedSuperDb.collection("courses").doc("qaida_unverified").set({
      title: "Unauthorized Course",
      category: "Qaida",
      teacherName: "Test Teacher",
      active: true,
    })
  );

  const verifiedSuperDb = testEnv
    .authenticatedContext("super_verified", {
      email: "sopnopuri331@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(
    verifiedSuperDb.collection("courses").doc("qaida_verified").set({
      title: "Verified Super Admin Course",
      category: "Qaida",
      teacherName: "Ustadha Maryam Siddiqua",
      active: true,
    })
  );
});
