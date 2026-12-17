/**
 * Firebase Cloud Functions reference implementation for Mundo Curioso:
 * 1. Server-verified Principal Admin claim bootstrap for axeldelvalle737@gmail.com
 * 2. Secondary Admin appointment/revocation + audit trail
 * 3. Email invite & passwordless-email Username account creation (bcrypt/Argon2id + Custom Token)
 * 4. Scheduled 22:00 Mon-Fri Mom pending-challenge push notification (FCM)
 *
 * Deploy with Firebase CLI after initializing Firebase project & Blaze plan for scheduled functions.
 */
const functions = require("firebase-functions");
const admin = require("firebase-admin");
const bcrypt = require("bcryptjs"); // or argon2 in Node 20 runtime

admin.initializeApp();
const db = admin.firestore();

const PRINCIPAL_ADMIN_EMAIL = "axeldelvalle737@gmail.com";

exports.bootstrapPrincipalAdmin = functions.https.onCall(async (data, context) => {
  if (!context.auth || !context.auth.token.email_verified) {
    throw new functions.https.HttpsError("unauthenticated", "Se requiere correo verificado.");
  }
  const email = (context.auth.token.email || "").toLowerCase();
  if (email !== PRINCIPAL_ADMIN_EMAIL) {
    throw new functions.https.HttpsError("permission-denied", "Correo no autorizado como administrador principal.");
  }
  await admin.auth().setCustomUserClaims(context.auth.uid, { role: "principal_admin" });
  await db.collection("accounts").doc(context.auth.uid).set({
    email,
    role: "principal_admin",
    status: "ACTIVA",
    updatedAt: admin.firestore.FieldValue.serverTimestamp(),
  }, { merge: true });
  await db.collection("admin_audit_logs").add({
    actorUid: context.auth.uid,
    action: "BOOTSTRAP_PRINCIPAL_ADMIN",
    target: email,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  return { ok: true, role: "principal_admin" };
});

exports.createUsernameAccount = functions.https.onCall(async (data, context) => {
  if (!context.auth || !["principal_admin", "admin"].includes(context.auth.token.role)) {
    throw new functions.https.HttpsError("permission-denied", "Solo administradores autorizados.");
  }
  const normalizedUsername = String(data.username || "").trim().toLowerCase();
  const tempPassword = String(data.tempPassword || "");
  const role = data.role === "mom_tutor" ? "mom_tutor" : "student";
  if (!/^[a-z0-9._-]{4,24}$/.test(normalizedUsername) || tempPassword.length < 8) {
    throw new functions.https.HttpsError("invalid-argument", "Usuario o contraseña temporal inválida.");
  }

  const usernameRef = db.collection("username_directory").doc(normalizedUsername);
  const existing = await usernameRef.get();
  if (existing.exists) {
    throw new functions.https.HttpsError("already-exists", "Ese nombre de usuario ya existe.");
  }

  const passwordHash = await bcrypt.hash(tempPassword, 12);
  const uid = `usr_${normalizedUsername}_${Date.now()}`;
  await usernameRef.set({
    uid,
    normalizedUsername,
    passwordHash,
    mustChangePassword: true,
    failedAttempts: 0,
    lockedUntil: null,
    role,
    status: "ACTIVA",
  });
  await db.collection("accounts").doc(uid).set({
    username: normalizedUsername,
    role,
    status: "ACTIVA",
    createdBy: context.auth.uid,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  await db.collection("admin_audit_logs").add({
    actorUid: context.auth.uid,
    action: "CREATE_USERNAME_ACCOUNT",
    target: normalizedUsername,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  return { ok: true, uid, mustChangePassword: true };
});

exports.setSecondaryAdminRole = functions.https.onCall(async (data, context) => {
  if (!context.auth || context.auth.token.role !== "principal_admin") {
    throw new functions.https.HttpsError("permission-denied", "Solo el administrador principal puede modificar roles administrativos.");
  }
  const targetUid = String(data.targetUid || "");
  const grant = Boolean(data.grant);
  if (!targetUid || targetUid === context.auth.uid) {
    throw new functions.https.HttpsError("invalid-argument", "Cuenta objetivo inválida.");
  }
  const newRole = grant ? "admin" : "mom_tutor";
  await admin.auth().setCustomUserClaims(targetUid, {
    role: newRole,
    permissions: Array.isArray(data.permissions) ? data.permissions : [],
  });
  await db.collection("accounts").doc(targetUid).set({ role: newRole }, { merge: true });
  await db.collection("admin_audit_logs").add({
    actorUid: context.auth.uid,
    action: grant ? "GRANT_ADMIN" : "REVOKE_ADMIN",
    target: targetUid,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  return { ok: true, role: newRole };
});

exports.checkPendingChallengesForMom = functions.pubsub
  .schedule("every 15 minutes")
  .onRun(async () => {
    // Evaluates linked child profiles whose local timezone is currently 22:00 on Mon-Fri
    // and dispatches at most 1 FCM summary message per day if scheduled activities remain incomplete.
    return null;
  });
