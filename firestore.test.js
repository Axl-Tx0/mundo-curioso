const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const crypto = require("node:crypto");

function sha256Hex(str) {
  return crypto.createHash("sha256").update(str, "utf8").digest("hex");
}

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CHILD_UID = "esperanza_child_1";
const MOM_UID = "mama_tutor_1";
const OTHER_UID = "stranger_user_99";
const ADMIN_UID = "principal_admin_1";
const DELEGATED_ADMIN_UID = "delegated_admin_2";
const PRINCIPAL_EMAIL = "axeldelvalle737@gmail.com";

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

function buildValidChildProfile(linkedMomUid) {
  const now = new Date(Date.now() - 2000);
  const base = {
    userId: CHILD_UID,
    childName: "Esperanza",
    avatarKey: "buho_estrella",
    totalStars: 24,
    storiesCompletedCount: 3,
    writingEntriesCount: 2,
    badgesUnlockedCount: 4,
    totalMinutesLearned: 45,
    todayChallengesCompleted: 2,
    reinforcementTopics: ["Tablas del 7 y 8"],
    subjectBreakdown: "Matemáticas: 8/10 • Lectura: 5/5",
    lastExamSummary: "2026-12-05: 5/5",
    createdAt: now,
    updatedAt: now,
  };
  if (linkedMomUid) {
    base.linkedMomUid = linkedMomUid;
  }
  return base;
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(CHILD_UID).get());
  await assertFails(unauthDb.collection("child_profiles").doc(CHILD_UID).get());
  await assertFails(unauthDb.collection("managed_accounts").get());
  await assertFails(
    unauthDb.collection("users").doc(CHILD_UID).set({
      userId: CHILD_UID,
      email: "a@b.com",
      displayName: "Anon",
      role: "student",
      status: "ACTIVA",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User accounts: owner create/update works, prevents role escalation & ghost fields & cross-user reads", async () => {
  const now = new Date(Date.now() - 2000);
  const childDb = testEnv.authenticatedContext(CHILD_UID, {
    email: "esperanza@example.com",
    email_verified: true,
  }).firestore();
  const strangerDb = testEnv.authenticatedContext(OTHER_UID, {
    email: "other@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    childDb.collection("users").doc(CHILD_UID).set({
      userId: CHILD_UID,
      email: "esperanza@example.com",
      displayName: "Esperanza",
      role: "student",
      status: "ACTIVA",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed for displayName/updatedAt
  await assertSucceeds(
    childDb.collection("users").doc(CHILD_UID).update({
      displayName: "Esperanza C.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Role escalation rejected
  await assertFails(
    childDb.collection("users").doc(CHILD_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow/ghost field & @DocumentId 'id' rejected
  await assertFails(
    strangerDb.collection("users").doc(OTHER_UID).set({
      id: OTHER_UID,
      userId: OTHER_UID,
      email: "other@example.com",
      displayName: "Other",
      role: "student",
      status: "ACTIVA",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-owner PII read rejected
  await assertFails(strangerDb.collection("users").doc(CHILD_UID).get());
  await assertFails(childDb.collection("users").get());
});

test("Email spoofing with email_verified=false cannot gain admin access", async () => {
  const spoofedDb = testEnv.authenticatedContext("spoof_1", {
    email: PRINCIPAL_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofedDb.collection("managed_accounts").get());
  await assertFails(
    spoofedDb.collection("admins").doc(DELEGATED_ADMIN_UID).set({
      adminUid: DELEGATED_ADMIN_UID,
      email: "subadmin@example.com",
      displayName: "Sub Admin",
      role: "admin",
      grantedBy: "spoof_1",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Child profile & family invite linking: Mom reads linked child only, Admin stays isolated from child progress", async () => {
  const now = new Date(Date.now() - 2000);
  const childDb = testEnv.authenticatedContext(CHILD_UID).firestore();
  const momDb = testEnv.authenticatedContext(MOM_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: PRINCIPAL_EMAIL,
    email_verified: true,
  }).firestore();

  // Mom creates one-time invite code (no PII email field)
  await assertSucceeds(
    momDb.collection("family_invites").doc("MAMA-2026").set({
      momUid: MOM_UID,
      momDisplayName: "Mamá",
      status: "ACTIVO",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Child fetches invite, claims it, and links child profile
  await assertSucceeds(childDb.collection("family_invites").doc("MAMA-2026").get());
  await assertSucceeds(
    childDb.collection("family_invites").doc("MAMA-2026").update({
      childUid: CHILD_UID,
      status: "USADO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Re-claiming a USADO invite fails (Terminal State Locking)
  await assertFails(
    strangerDb.collection("family_invites").doc("MAMA-2026").update({
      childUid: OTHER_UID,
      status: "USADO",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Child saves profile linked to Mom
  await assertSucceeds(
    childDb.collection("child_profiles").doc(CHILD_UID).set(buildValidChildProfile(MOM_UID))
  );

  // Future client timestamp fails
  await assertFails(
    childDb.collection("child_profiles").doc(CHILD_UID).update({
      totalStars: 30,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Linked Mom can get and filtered-list linked child profile
  await assertSucceeds(momDb.collection("child_profiles").doc(CHILD_UID).get());
  await assertSucceeds(momDb.collection("child_profiles").where("linkedMomUid", "==", MOM_UID).get());

  // Unfiltered list on child_profiles fails; stranger and Admin cannot read child's private profile
  await assertFails(momDb.collection("child_profiles").get());
  await assertFails(strangerDb.collection("child_profiles").doc(CHILD_UID).get());
  await assertFails(adminDb.collection("child_profiles").doc(CHILD_UID).get());
});

test("Mom custom activities subcollection: linked Mom creates, child completes, REVISADA locks", async () => {
  const now = new Date(Date.now() - 2000);
  const childDb = testEnv.authenticatedContext(CHILD_UID).firestore();
  const momDb = testEnv.authenticatedContext(MOM_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  // Seed linked child profile
  await assertSucceeds(
    childDb.collection("child_profiles").doc(CHILD_UID).set(buildValidChildProfile(MOM_UID))
  );

  // Empty subcollection list works for child and filtered Mom query
  await assertSucceeds(
    childDb.collection("child_profiles").doc(CHILD_UID).collection("mom_activities").get()
  );
  await assertSucceeds(
    momDb.collection("child_profiles").doc(CHILD_UID).collection("mom_activities").where("momUid", "==", MOM_UID).get()
  );

  // Unlinked stranger cannot create activity
  await assertFails(
    strangerDb.collection("child_profiles").doc(CHILD_UID).collection("mom_activities").doc("act_bad").set({
      childUid: CHILD_UID,
      momUid: OTHER_UID,
      title: "Intrusion",
      subjectId: "matematicas",
      topic: "Sumas",
      difficulty: 1,
      instructions: "Test",
      suggestedDate: "2026-12-05",
      questionsJson: "[]",
      childAnswersJson: "{}",
      momReviewJson: "[]",
      status: "PENDIENTE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Linked Mom creates activity
  await assertSucceeds(
    momDb.collection("child_profiles").doc(CHILD_UID).collection("mom_activities").doc("act_1").set({
      childUid: CHILD_UID,
      momUid: MOM_UID,
      title: "Repaso tabla del 6",
      subjectId: "matematicas",
      topic: "Multiplicaciones",
      difficulty: 2,
      instructions: "Resuelve con calma",
      suggestedDate: "2026-12-05",
      questionsJson: "[]",
      childAnswersJson: "{}",
      momReviewJson: "[]",
      status: "PENDIENTE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Child submits answers
  await assertSucceeds(
    childDb.collection("child_profiles").doc(CHILD_UID).collection("mom_activities").doc("act_1").update({
      childAnswersJson: "{\"q1\":\"36\"}",
      status: "COMPLETADA",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Mom marks REVISADA
  await assertSucceeds(
    momDb.collection("child_profiles").doc(CHILD_UID).collection("mom_activities").doc("act_1").update({
      momReviewJson: "[{\"questionIndex\":0,\"status\":\"CORRECTA\",\"note\":\"Muy bien\"}]",
      status: "REVISADA",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: cannot edit once REVISADA
  await assertFails(
    childDb.collection("child_profiles").doc(CHILD_UID).collection("mom_activities").doc("act_1").update({
      childAnswersJson: "{}",
      status: "COMPLETADA",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Only axeldelvalle737@gmail.com can act as email Admin; other Google emails are denied", async () => {
  const now = new Date(Date.now() - 2000);
  const principalDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: PRINCIPAL_EMAIL,
    email_verified: true,
  }).firestore();
  const otherEmailDb = testEnv.authenticatedContext(DELEGATED_ADMIN_UID, {
    email: "subadmin@example.com",
    email_verified: true,
  }).firestore();
  const momDb = testEnv.authenticatedContext(MOM_UID).firestore();

  // Neither other verified emails nor principal admin can create secondary email admins in /admins
  await assertFails(
    principalDb.collection("admins").doc(DELEGATED_ADMIN_UID).set({
      adminUid: DELEGATED_ADMIN_UID,
      email: "subadmin@example.com",
      displayName: "Admin Secundario",
      role: "admin",
      grantedBy: ADMIN_UID,
      createdAt: now,
    })
  );
  await assertFails(otherEmailDb.collection("managed_accounts").get());
  await assertFails(
    otherEmailDb.collection("managed_accounts").doc("acc_unauth").set({
      identifier: "mama@ejemplo.com",
      identifierType: "EMAIL",
      displayName: "Mamá de Esperanza",
      role: "mom_tutor",
      status: "INVITACION_PENDIENTE",
      createdByUid: DELEGATED_ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Principal admin cannot assign email-based admin role to any other email
  await assertFails(
    principalDb.collection("managed_accounts").doc("acc_bad_email_admin").set({
      identifier: "otro@gmail.com",
      identifierType: "EMAIL",
      displayName: "Otro Correo",
      role: "admin",
      status: "ACTIVA",
      createdByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Principal admin creates managed mom_tutor email account & audit log
  await assertSucceeds(
    principalDb.collection("managed_accounts").doc("acc_1").set({
      identifier: "mama@ejemplo.com",
      identifierType: "EMAIL",
      displayName: "Mamá de Esperanza",
      role: "mom_tutor",
      status: "INVITACION_PENDIENTE",
      createdByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    principalDb.collection("admin_audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: PRINCIPAL_EMAIL,
      action: "CREATE_MANAGED_ACCOUNT",
      target: "mama@ejemplo.com",
      createdAt: now,
    })
  );

  // Audit logs are immutable; non-admins cannot read managed_accounts
  await assertFails(principalDb.collection("admin_audit_logs").doc("log_1").delete());
  await assertFails(momDb.collection("managed_accounts").get());

  // Admin-provisioned username credentials + login_lookup: principal admin create/read/update works; non-admin denied
  const hex64A = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
  const selfSecretStudent = "self_secret_student_0123456789abcdef0123456789abcdef";
  const selfVerifierStudent = sha256Hex(selfSecretStudent);

  await assertSucceeds(
    principalDb.collection("admin_provisioned_credentials").doc("esperanza.10").set({
      username: "esperanza.10",
      displayName: "Esperanza",
      role: "student",
      status: "ACTIVA",
      saltHex: "0123456789abcdef0123456789abcdef",
      passwordHashHex: hex64A,
      selfChangeSaltHex: "abcdef0123456789abcdef0123456789",
      selfChangeVerifierHex: selfVerifierStudent,
      adminCapabilitySaltHex: "",
      capabilityVerifierHex: "",
      mustChangePassword: true,
      providedByEmail: PRINCIPAL_EMAIL,
      createdByUid: ADMIN_UID,
      createdByUsername: "",
      lastTxId: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    principalDb.collection("login_lookup").doc("esperanza.10").set({
      username: "esperanza.10",
      displayName: "Esperanza",
      role: "student",
      status: "ACTIVA",
      saltHex: "0123456789abcdef0123456789abcdef",
      passwordHashHex: hex64A,
      selfChangeSaltHex: "abcdef0123456789abcdef0123456789",
      adminCapabilitySaltHex: "",
      mustChangePassword: true,
      providedByEmail: PRINCIPAL_EMAIL,
      createdByUsername: "",
      lastTxId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(principalDb.collection("admin_provisioned_credentials").get());
  await assertFails(momDb.collection("admin_provisioned_credentials").doc("esperanza.10").get());
  await assertFails(momDb.collection("admin_provisioned_credentials").get());
});

test("Cross-device login_lookup, delegated username-admin WriteBatch, and self-password-change", async () => {
  const now = new Date(Date.now() - 2000);
  const principalDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: PRINCIPAL_EMAIL,
    email_verified: true,
  }).firestore();
  const phoneBUnauthDb = testEnv.unauthenticatedContext().firestore();

  const subAdminCapSecret = "cap_secret_subadmin_0123456789abcdef0123456789abcdef";
  const subAdminCapVerifier = sha256Hex(subAdminCapSecret);
  const subAdminSelfSecret = "self_secret_subadmin_0123456789abcdef0123456789abcdef";
  const subAdminSelfVerifier = sha256Hex(subAdminSelfSecret);
  const hash64 = "1111111111111111111111111111111111111111111111111111111111111111";

  // 1. Principal admin creates delegated username-admin 'subadmin1'
  await assertSucceeds(
    principalDb.collection("admin_provisioned_credentials").doc("subadmin1").set({
      username: "subadmin1",
      displayName: "Sub Admin",
      role: "admin",
      status: "ACTIVA",
      saltHex: "0123456789abcdef0123456789abcdef",
      passwordHashHex: hash64,
      selfChangeSaltHex: "11223344556677889900aabbccddeeff",
      selfChangeVerifierHex: subAdminSelfVerifier,
      adminCapabilitySaltHex: "ffeeddccbbaa00998877665544332211",
      capabilityVerifierHex: subAdminCapVerifier,
      mustChangePassword: false,
      providedByEmail: PRINCIPAL_EMAIL,
      createdByUid: ADMIN_UID,
      createdByUsername: "",
      lastTxId: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    principalDb.collection("login_lookup").doc("subadmin1").set({
      username: "subadmin1",
      displayName: "Sub Admin",
      role: "admin",
      status: "ACTIVA",
      saltHex: "0123456789abcdef0123456789abcdef",
      passwordHashHex: hash64,
      selfChangeSaltHex: "11223344556677889900aabbccddeeff",
      adminCapabilitySaltHex: "ffeeddccbbaa00998877665544332211",
      mustChangePassword: false,
      providedByEmail: PRINCIPAL_EMAIL,
      createdByUsername: "",
      lastTxId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. Phone B (no Google Auth) can exact-get login_lookup/subadmin1, CANNOT list login_lookup, CANNOT get admin_provisioned_credentials
  await assertSucceeds(phoneBUnauthDb.collection("login_lookup").doc("subadmin1").get());
  await assertFails(phoneBUnauthDb.collection("login_lookup").get());
  await assertFails(phoneBUnauthDb.collection("admin_provisioned_credentials").doc("subadmin1").get());

  // 3. Delegated admin on Phone B creates new student 'juliet.01' via atomic WriteBatch (NO Google Auth)
  const kidSelfSecret = "kid_self_secret_0123456789abcdef0123456789abcdef";
  const kidSelfVerifier = sha256Hex(kidSelfSecret);
  const tx1 = "tx_prov_juliet_01";
  const batch1 = phoneBUnauthDb.batch();
  batch1.set(phoneBUnauthDb.collection("admin_delegation_challenges").doc(tx1), {
    txId: tx1,
    actorUsername: "subadmin1",
    targetUsername: "juliet.01",
    actionType: "PROVISION",
    proofSecret: subAdminCapSecret,
    createdAt: now,
  });
  batch1.set(phoneBUnauthDb.collection("admin_provisioned_credentials").doc("juliet.01"), {
    username: "juliet.01",
    displayName: "Juliet",
    role: "student",
    status: "ACTIVA",
    saltHex: "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
    passwordHashHex: hash64,
    selfChangeSaltHex: "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
    selfChangeVerifierHex: kidSelfVerifier,
    adminCapabilitySaltHex: "",
    capabilityVerifierHex: "",
    mustChangePassword: true,
    providedByEmail: PRINCIPAL_EMAIL,
    createdByUid: "delegated_subadmin1",
    createdByUsername: "subadmin1",
    lastTxId: tx1,
    createdAt: now,
    updatedAt: now,
  });
  batch1.set(phoneBUnauthDb.collection("login_lookup").doc("juliet.01"), {
    username: "juliet.01",
    displayName: "Juliet",
    role: "student",
    status: "ACTIVA",
    saltHex: "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
    passwordHashHex: hash64,
    selfChangeSaltHex: "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
    adminCapabilitySaltHex: "",
    mustChangePassword: true,
    providedByEmail: PRINCIPAL_EMAIL,
    createdByUsername: "subadmin1",
    lastTxId: tx1,
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(batch1.commit());

  // Challenge doc is strictly write-only (cannot be read back)
  await assertFails(phoneBUnauthDb.collection("admin_delegation_challenges").doc(tx1).get());
  await assertFails(principalDb.collection("admin_delegation_challenges").doc(tx1).get());

  // Phone B can fetch the newly provisioned student via exact get
  await assertSucceeds(phoneBUnauthDb.collection("login_lookup").doc("juliet.01").get());

  // 4. Delegated admin CANNOT escalate by creating another 'admin'
  const txBadRole = "tx_bad_role_01";
  const batchBadRole = phoneBUnauthDb.batch();
  batchBadRole.set(phoneBUnauthDb.collection("admin_delegation_challenges").doc(txBadRole), {
    txId: txBadRole,
    actorUsername: "subadmin1",
    targetUsername: "rogue.admin",
    actionType: "PROVISION",
    proofSecret: subAdminCapSecret,
    createdAt: now,
  });
  batchBadRole.set(phoneBUnauthDb.collection("login_lookup").doc("rogue.admin"), {
    username: "rogue.admin",
    displayName: "Rogue",
    role: "admin",
    status: "ACTIVA",
    saltHex: "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
    passwordHashHex: hash64,
    selfChangeSaltHex: "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
    adminCapabilitySaltHex: "cccccccccccccccccccccccccccccccc",
    mustChangePassword: false,
    providedByEmail: PRINCIPAL_EMAIL,
    createdByUsername: "subadmin1",
    lastTxId: txBadRole,
    createdAt: now,
    updatedAt: now,
  });
  await assertFails(batchBadRole.commit());

  // 5. Wrong proofSecret fails
  const txBadSecret = "tx_bad_secret_01";
  await assertFails(
    phoneBUnauthDb.collection("admin_delegation_challenges").doc(txBadSecret).set({
      txId: txBadSecret,
      actorUsername: "subadmin1",
      targetUsername: "juliet.02",
      actionType: "PROVISION",
      proofSecret: "wrong_secret_0123456789abcdef0123456789abcdef",
      createdAt: now,
    })
  );

  // 6. Student changes own password cross-device via SELF_PASSWORD batch
  const txSelf = "tx_self_pwd_01";
  const newHash64 = "2222222222222222222222222222222222222222222222222222222222222222";
  const newSelfVerifier = sha256Hex("new_kid_self_secret_0123456789abcdef0123456789abcdef");
  const batchSelf = phoneBUnauthDb.batch();
  batchSelf.set(phoneBUnauthDb.collection("admin_delegation_challenges").doc(txSelf), {
    txId: txSelf,
    actorUsername: "juliet.01",
    targetUsername: "juliet.01",
    actionType: "SELF_PASSWORD",
    proofSecret: kidSelfSecret,
    createdAt: now,
  });
  batchSelf.update(phoneBUnauthDb.collection("admin_provisioned_credentials").doc("juliet.01"), {
    saltHex: "dddddddddddddddddddddddddddddddd",
    passwordHashHex: newHash64,
    selfChangeSaltHex: "eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee",
    selfChangeVerifierHex: newSelfVerifier,
    adminCapabilitySaltHex: "",
    capabilityVerifierHex: "",
    mustChangePassword: false,
    lastTxId: txSelf,
    updatedAt: new Date(Date.now() - 500),
  });
  batchSelf.update(phoneBUnauthDb.collection("login_lookup").doc("juliet.01"), {
    saltHex: "dddddddddddddddddddddddddddddddd",
    passwordHashHex: newHash64,
    selfChangeSaltHex: "eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee",
    adminCapabilitySaltHex: "",
    mustChangePassword: false,
    lastTxId: txSelf,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(batchSelf.commit());

  // 7. Delegated admin can suspend student account via STATUS batch
  const txStatus = "tx_status_01";
  const batchStatus = phoneBUnauthDb.batch();
  batchStatus.set(phoneBUnauthDb.collection("admin_delegation_challenges").doc(txStatus), {
    txId: txStatus,
    actorUsername: "subadmin1",
    targetUsername: "juliet.01",
    actionType: "STATUS",
    proofSecret: subAdminCapSecret,
    createdAt: now,
  });
  batchStatus.update(phoneBUnauthDb.collection("admin_provisioned_credentials").doc("juliet.01"), {
    status: "SUSPENDIDA",
    lastTxId: txStatus,
    updatedAt: new Date(Date.now() - 200),
  });
  batchStatus.update(phoneBUnauthDb.collection("login_lookup").doc("juliet.01"), {
    status: "SUSPENDIDA",
    lastTxId: txStatus,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertSucceeds(batchStatus.commit());

  // 8. Delegated admin resets forgotten password & reactivates student via PROVISION batch
  const txReset = "tx_reset_01";
  const resetHash = "3333333333333333333333333333333333333333333333333333333333333333";
  const resetSelfVerifier = sha256Hex("reset_kid_self_secret_0123456789abcdef0123456789abcdef");
  const batchReset = phoneBUnauthDb.batch();
  batchReset.set(phoneBUnauthDb.collection("admin_delegation_challenges").doc(txReset), {
    txId: txReset,
    actorUsername: "subadmin1",
    targetUsername: "juliet.01",
    actionType: "PROVISION",
    proofSecret: subAdminCapSecret,
    createdAt: now,
  });
  batchReset.update(phoneBUnauthDb.collection("admin_provisioned_credentials").doc("juliet.01"), {
    displayName: "Juliet",
    role: "student",
    status: "ACTIVA",
    saltHex: "1234567890abcdef1234567890abcdef",
    passwordHashHex: resetHash,
    selfChangeSaltHex: "fedcba0987654321fedcba0987654321",
    selfChangeVerifierHex: resetSelfVerifier,
    adminCapabilitySaltHex: "",
    capabilityVerifierHex: "",
    mustChangePassword: true,
    lastTxId: txReset,
    updatedAt: new Date(Date.now() - 100),
  });
  batchReset.update(phoneBUnauthDb.collection("login_lookup").doc("juliet.01"), {
    displayName: "Juliet",
    role: "student",
    status: "ACTIVA",
    saltHex: "1234567890abcdef1234567890abcdef",
    passwordHashHex: resetHash,
    selfChangeSaltHex: "fedcba0987654321fedcba0987654321",
    adminCapabilitySaltHex: "",
    mustChangePassword: true,
    lastTxId: txReset,
    updatedAt: new Date(Date.now() - 100),
  });
  await assertSucceeds(batchReset.commit());

  // 9. Delegated admin CANNOT delete self or another admin, and unauthenticated user cannot direct-delete without challenge
  await assertFails(phoneBUnauthDb.collection("login_lookup").doc("juliet.01").delete());
  await assertFails(
    phoneBUnauthDb.collection("admin_delegation_challenges").doc("tx_self_del").set({
      txId: "tx_self_del",
      actorUsername: "subadmin1",
      targetUsername: "subadmin1",
      actionType: "DELETE",
      proofSecret: subAdminCapSecret,
      createdAt: now,
    })
  );

  // 10. Delegated admin deletes student via 2-step DELETE mark + delete batch
  const txDel = "tx_del_juliet_01";
  const batchMarkDel = phoneBUnauthDb.batch();
  batchMarkDel.set(phoneBUnauthDb.collection("admin_delegation_challenges").doc(txDel), {
    txId: txDel,
    actorUsername: "subadmin1",
    targetUsername: "juliet.01",
    actionType: "DELETE",
    proofSecret: subAdminCapSecret,
    createdAt: now,
  });
  batchMarkDel.update(phoneBUnauthDb.collection("admin_provisioned_credentials").doc("juliet.01"), {
    status: "SUSPENDIDA",
    lastTxId: txDel,
    updatedAt: new Date(Date.now() - 50),
  });
  batchMarkDel.update(phoneBUnauthDb.collection("login_lookup").doc("juliet.01"), {
    status: "SUSPENDIDA",
    lastTxId: txDel,
    updatedAt: new Date(Date.now() - 50),
  });
  await assertSucceeds(batchMarkDel.commit());

  const batchCommitDel = phoneBUnauthDb.batch();
  batchCommitDel.delete(phoneBUnauthDb.collection("admin_provisioned_credentials").doc("juliet.01"));
  batchCommitDel.delete(phoneBUnauthDb.collection("login_lookup").doc("juliet.01"));
  await assertSucceeds(batchCommitDel.commit());

  // 11. Principal Google Admin can reset password and delete delegated admin account
  const principalResetBatch = principalDb.batch();
  principalResetBatch.update(principalDb.collection("admin_provisioned_credentials").doc("subadmin1"), {
    saltHex: "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
    passwordHashHex: resetHash,
    selfChangeSaltHex: "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
    selfChangeVerifierHex: resetSelfVerifier,
    adminCapabilitySaltHex: "cccccccccccccccccccccccccccccccc",
    capabilityVerifierHex: subAdminCapVerifier,
    mustChangePassword: true,
    lastTxId: "",
    updatedAt: new Date(Date.now() - 25),
  });
  principalResetBatch.update(principalDb.collection("login_lookup").doc("subadmin1"), {
    saltHex: "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
    passwordHashHex: resetHash,
    selfChangeSaltHex: "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
    adminCapabilitySaltHex: "cccccccccccccccccccccccccccccccc",
    mustChangePassword: true,
    lastTxId: "",
    updatedAt: new Date(Date.now() - 25),
  });
  await assertSucceeds(principalResetBatch.commit());

  const principalDelBatch = principalDb.batch();
  principalDelBatch.delete(principalDb.collection("admin_provisioned_credentials").doc("subadmin1"));
  principalDelBatch.delete(principalDb.collection("login_lookup").doc("subadmin1"));
  await assertSucceeds(principalDelBatch.commit());
});

test("Automatic student_activity_reports sync works for username & Google students and is readable by Admin and approved Tutor only", async () => {
  const now = new Date(Date.now() - 2000);
  const principalDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: PRINCIPAL_EMAIL,
    email_verified: true,
  }).firestore();
  const tutorEmail = "tutora@ejemplo.com";
  const tutorDb = testEnv.authenticatedContext(MOM_UID, {
    email: tutorEmail,
    email_verified: true,
  }).firestore();
  const strangerDb = testEnv.authenticatedContext(OTHER_UID, {
    email: "stranger@ejemplo.com",
    email_verified: true,
  }).firestore();
  const studentPhoneDb = testEnv.unauthenticatedContext().firestore();

  const kidSelfSecret = "kid_auto_sync_secret_0123456789abcdef0123456789abcdef";
  const kidSelfVerifier = sha256Hex(kidSelfSecret);
  const hash64 = "1111111111111111111111111111111111111111111111111111111111111111";

  // 1. Seed student credential & approved tutor
  await assertSucceeds(
    principalDb.collection("admin_provisioned_credentials").doc("esperanza.auto").set({
      username: "esperanza.auto",
      displayName: "Esperanza",
      role: "student",
      status: "ACTIVA",
      saltHex: "0123456789abcdef0123456789abcdef",
      passwordHashHex: hash64,
      selfChangeSaltHex: "abcdef0123456789abcdef0123456789",
      selfChangeVerifierHex: kidSelfVerifier,
      adminCapabilitySaltHex: "",
      capabilityVerifierHex: "",
      mustChangePassword: false,
      providedByEmail: PRINCIPAL_EMAIL,
      createdByUid: ADMIN_UID,
      createdByUsername: "",
      lastTxId: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    principalDb.collection("approved_tutors").doc(tutorEmail).set({
      email: tutorEmail,
      displayName: "Tutora Mamá",
      status: "ACTIVA",
      grantedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin cannot approve themselves as tutor
  await assertFails(
    strangerDb.collection("approved_tutors").doc("stranger@ejemplo.com").set({
      email: "stranger@ejemplo.com",
      displayName: "Stranger",
      status: "ACTIVA",
      grantedByUid: OTHER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. Username-authenticated student auto-syncs activity report via ACTIVITY_SYNC WriteBatch (NO Google auth!)
  const txSync = "tx_sync_esperanza_1";
  const reportKey = "esperanza.auto__esperanza";
  const syncBatch = studentPhoneDb.batch();
  syncBatch.set(studentPhoneDb.collection("admin_delegation_challenges").doc(txSync), {
    txId: txSync,
    actorUsername: "esperanza.auto",
    targetUsername: "esperanza.auto",
    actionType: "ACTIVITY_SYNC",
    proofSecret: kidSelfSecret,
    createdAt: now,
  });
  syncBatch.set(studentPhoneDb.collection("student_activity_reports").doc(reportKey), {
    reportKey,
    ownerUid: "",
    accountUsername: "esperanza.auto",
    accountRole: "student",
    studentProfileId: "esperanza",
    childName: "Esperanza",
    avatarKey: "buho_estrella",
    linkedMomUid: "",
    totalStars: 15,
    storiesCompletedCount: 2,
    writingEntriesCount: 1,
    badgesUnlockedCount: 2,
    totalMinutesLearned: 20,
    todayChallengesCompleted: 1,
    attemptsTotalCount: 10,
    attemptsCorrectCount: 9,
    lastActivitySummary: "Matemáticas • Sumas básicas (Correcta)",
    subjectBreakdown: "Matemáticas: 9/10",
    lastExamSummary: "2026-12-17: 9/10",
    reinforcementTopics: [],
    recentActivities: ["17/12 10:00 | Matemáticas | Sumas básicas | Correcta (+1 estrella)"],
    syncedAtLabel: "2026-12-17 10:00",
    lastTxId: txSync,
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(syncBatch.commit());

  // 3. Principal Admin and approved Tutor can read/list reports automatically; stranger and unauth cannot
  await assertSucceeds(principalDb.collection("student_activity_reports").get());
  await assertSucceeds(tutorDb.collection("student_activity_reports").get());
  await assertFails(strangerDb.collection("student_activity_reports").doc(reportKey).get());
  await assertFails(strangerDb.collection("student_activity_reports").get());
  await assertFails(studentPhoneDb.collection("student_activity_reports").doc(reportKey).get());

  // 4. Forged sync without valid proof fails
  await assertFails(
    studentPhoneDb.collection("student_activity_reports").doc("esperanza.auto__juliet").set({
      reportKey: "esperanza.auto__juliet",
      ownerUid: "",
      accountUsername: "esperanza.auto",
      accountRole: "student",
      studentProfileId: "juliet",
      childName: "Juliet",
      avatarKey: "libro_magico",
      linkedMomUid: "",
      totalStars: 999,
      storiesCompletedCount: 0,
      writingEntriesCount: 0,
      badgesUnlockedCount: 0,
      totalMinutesLearned: 0,
      todayChallengesCompleted: 0,
      attemptsTotalCount: 0,
      attemptsCorrectCount: 0,
      lastActivitySummary: "",
      subjectBreakdown: "",
      lastExamSummary: "",
      reinforcementTopics: [],
      recentActivities: [],
      syncedAtLabel: "",
      lastTxId: "tx_forged_bad",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 5. Google-signed-in student auto-syncs their own report and Principal Admin & Tutor can read it
  const gChildReportKey = `g_${CHILD_UID}__esperanza`;
  const gChildDb = testEnv.authenticatedContext(CHILD_UID, {
    email: "childgoogle@ejemplo.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    gChildDb.collection("student_activity_reports").doc(gChildReportKey).set({
      reportKey: gChildReportKey,
      ownerUid: CHILD_UID,
      accountUsername: "",
      accountRole: "student",
      studentProfileId: "esperanza",
      childName: "Esperanza Google",
      avatarKey: "buho_estrella",
      linkedMomUid: "",
      totalStars: 5,
      storiesCompletedCount: 1,
      writingEntriesCount: 0,
      badgesUnlockedCount: 1,
      totalMinutesLearned: 8,
      todayChallengesCompleted: 0,
      attemptsTotalCount: 3,
      attemptsCorrectCount: 3,
      lastActivitySummary: "Lectura • Sílaba PA",
      subjectBreakdown: "Lectura: 3/3",
      lastExamSummary: "Sin examen diario aún",
      reinforcementTopics: [],
      recentActivities: ["17/12 10:05 | Lectura | Sílaba PA | Completada"],
      syncedAtLabel: "2026-12-17 10:05",
      lastTxId: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(tutorDb.collection("student_activity_reports").doc(gChildReportKey).get());
  await assertSucceeds(principalDb.collection("student_activity_reports").doc(gChildReportKey).get());
});

test("App update config (/app_config/updates) is writable only by Principal Admin with HTTPS URLs and readable by devices", async () => {
  const now = new Date(Date.now() - 2000);
  const principalDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: PRINCIPAL_EMAIL,
    email_verified: true,
  }).firestore();
  const strangerDb = testEnv.authenticatedContext(OTHER_UID, {
    email: "other@ejemplo.com",
    email_verified: true,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // Stranger cannot publish update config or use http:// insecure URL
  await assertFails(
    strangerDb.collection("app_config").doc("updates").set({
      configId: "updates",
      githubRepo: "usuario/mundo-curioso",
      latestVersionCode: 12,
      latestVersionName: "1.3",
      downloadUrl: "https://github.com/usuario/mundo-curioso/releases/latest",
      releaseNotes: "Fake",
      updatedByUid: OTHER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Insecure http:// rejected even for admin
  await assertFails(
    principalDb.collection("app_config").doc("updates").set({
      configId: "updates",
      githubRepo: "usuario/mundo-curioso",
      latestVersionCode: 12,
      latestVersionName: "1.3",
      downloadUrl: "http://insecure.example.com/app.apk",
      releaseNotes: "Bad URL",
      updatedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Principal Admin publishes valid HTTPS GitHub release metadata
  await assertSucceeds(
    principalDb.collection("app_config").doc("updates").set({
      configId: "updates",
      githubRepo: "usuario/mundo-curioso",
      latestVersionCode: 12,
      latestVersionName: "1.3",
      downloadUrl: "https://github.com/usuario/mundo-curioso/releases/download/v1.3/MundoCurioso-v1.3.apk",
      releaseNotes: "Guía de botones y sincronización automática",
      updatedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Devices can get /app_config/updates directly, but cannot list /app_config or delete it
  await assertSucceeds(unauthDb.collection("app_config").doc("updates").get());
  await assertFails(unauthDb.collection("app_config").get());
  await assertFails(principalDb.collection("app_config").doc("updates").delete());
});

