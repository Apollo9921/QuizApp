import {onCall, HttpsError} from "firebase-functions/v2/https";
import * as admin from "firebase-admin";
import {
  generateRegistrationOptions,
  verifyRegistrationResponse,
  generateAuthenticationOptions,
  verifyAuthenticationResponse,
} from "@simplewebauthn/server";

if (!admin.apps.length) {
  admin.initializeApp();
}

const db = admin.firestore();

const RP_ID = "apollo9921.github.io";
const RP_NAME = "QuizApp";

const ANDROID_ORIGINS = [
  "android:apk-key-hash:KwRfWbVLqxyPjnDU-MxKx017YW37z78euLJqkyrqqxc",
];

const CHALLENGE_TTL_MS = 5 * 60 * 1000; // 5 minutos

/**
 * 1. Gera o challenge para criar a credencial de restauro (após o utilizador fazer login)
 */
export const getRestoreRegistrationChallenge = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "O utilizador tem de estar autenticado.");
  }

  const uid = request.auth.uid;
  const email = request.auth.token.email || uid;

  const options = await generateRegistrationOptions({
    rpName: RP_NAME,
    rpID: RP_ID,
    userName: email,
    userID: new TextEncoder().encode(uid),
    attestationType: "none",
    authenticatorSelection: {
      residentKey: "required",
      userVerification: "discouraged",
    },
  });

  await db.collection("restoreChallenges").doc(uid).set({
    challenge: options.challenge,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  return {optionsJson: JSON.stringify(options)};
});

/**
 * 2. Recebe a resposta do Android e guarda a chave pública no Firestore
 */
export const registerRestoreCredential = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "O utilizador tem de estar autenticado.");
  }

  const uid = request.auth.uid;
  const {registrationResponseJson} = request.data;

  if (!registrationResponseJson) {
    throw new HttpsError("invalid-argument", "registrationResponseJson em falta.");
  }

  const challengeDoc = await db.collection("restoreChallenges").doc(uid).get();
  const challengeData = challengeDoc.data();
  const expectedChallenge = challengeData?.challenge;
  const createdAt = challengeData?.createdAt?.toDate();

  if (!expectedChallenge || !createdAt || Date.now() - createdAt.getTime() > CHALLENGE_TTL_MS) {
    await challengeDoc.ref.delete().catch(() => null);
    throw new HttpsError("failed-precondition", "Challenge expirado ou inexistente.");
  }

  try {
    const verification = await verifyRegistrationResponse({
      response: JSON.parse(registrationResponseJson),
      expectedChallenge,
      expectedOrigin: ANDROID_ORIGINS,
      expectedRPID: RP_ID,
      requireUserVerification: false,
    });

    if (!verification.verified || !verification.registrationInfo) {
      throw new HttpsError("permission-denied", "Falha na verificação da credencial.");
    }

    const {credential} = verification.registrationInfo;

    await db.collection("restoreCredentials").doc(credential.id).set({
      uid,
      credentialId: credential.id,
      publicKey: Buffer.from(credential.publicKey).toString("base64url"),
      counter: credential.counter,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    await challengeDoc.ref.delete();

    return {success: true};
  } catch (error) {
    if (error instanceof HttpsError) throw error;
    console.error("Erro ao registar credencial de restauro:", error);
    throw new HttpsError("internal", "Erro ao registar credencial de restauro.");
  }
});

/**
 * 3. Gera o challenge de autenticação no arranque de um novo dispositivo (sem login ativo)
 */
export const getRestoreAuthChallenge = onCall(async (request) => {
  const {sessionId} = request.data;

  if (!sessionId) {
    throw new HttpsError("invalid-argument", "sessionId é obrigatório.");
  }

  const options = await generateAuthenticationOptions({
    rpID: RP_ID,
    userVerification: "discouraged",
  });

  await db.collection("restoreAuthChallenges").doc(sessionId).set({
    challenge: options.challenge,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  return {optionsJson: JSON.stringify(options)};
});

/**
 * 4. Valida a assinatura do novo dispositivo e gera o Firebase Custom Token
 */
export const verifyRestoreCredential = onCall(async (request) => {
  const {sessionId, authenticationResponseJson} = request.data;

  if (!sessionId || !authenticationResponseJson) {
    throw new HttpsError("invalid-argument", "Dados de autenticação incompletos.");
  }

  const challengeDoc = await db.collection("restoreAuthChallenges").doc(sessionId).get();
  const challengeData = challengeDoc.data();
  const expectedChallenge = challengeData?.challenge;
  const createdAt = challengeData?.createdAt?.toDate();

  if (!expectedChallenge || !createdAt || Date.now() - createdAt.getTime() > CHALLENGE_TTL_MS) {
    await challengeDoc.ref.delete().catch(() => null);
    throw new HttpsError("failed-precondition", "Challenge de autenticação expirado ou inexistente.");
  }

  const authResponse = JSON.parse(authenticationResponseJson);
  const credentialId = authResponse.id;

  const credDoc = await db.collection("restoreCredentials").doc(credentialId).get();
  const credData = credDoc.data();

  if (!credData) {
    throw new HttpsError("not-found", "Credencial de restauro não encontrada.");
  }

  try {
    const verification = await verifyAuthenticationResponse({
      response: authResponse,
      expectedChallenge,
      expectedOrigin: ANDROID_ORIGINS,
      expectedRPID: RP_ID,
      requireUserVerification: false,
      credential: {
        id: credData.credentialId,
        publicKey: new Uint8Array(Buffer.from(credData.publicKey, "base64url")),
        counter: credData.counter || 0,
      },
    });

    if (!verification.verified) {
      throw new HttpsError("permission-denied", "Assinatura inválida.");
    }

    await credDoc.ref.update({
      counter: verification.authenticationInfo.newCounter,
      lastRestoredAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    await challengeDoc.ref.delete();

    const customToken = await admin.auth().createCustomToken(credData.uid);

    return {customToken};
  } catch (error) {
    if (error instanceof HttpsError) throw error;
    console.error("Erro ao validar credencial de restauro:", error);
    throw new HttpsError("internal", "Erro ao validar credencial de restauro.");
  }
});

/**
 * 5. Remove as credenciais de restauro do utilizador no Firestore ao fazer Logout
 */
export const deleteRestoreCredentials = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "O utilizador tem de estar autenticado.");
  }

  const uid = request.auth.uid;
  const snapshot = await db
    .collection("restoreCredentials")
    .where("uid", "==", uid)
    .get();

  if (snapshot.empty) {
    return {success: true};
  }

  const batch = db.batch();
  snapshot.docs.forEach((doc) => batch.delete(doc.ref));
  await batch.commit();

  return {success: true};
});
