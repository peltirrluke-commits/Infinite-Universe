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

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

function validUserUniverse(uid) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    displayName: "Dr. Alice",
    bigBangTriggered: false,
    universeSeed: 482913,
    thematicLens: "balanced",
    customInterests: "quantum physics, exoplanets",
    discoveryCount: 0,
    uniqueCount: 0,
    unlockedCorners: [],
    recentElementNames: [],
    dominantTags: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validElementPayload(name = "Hydrogen") {
  return {
    name,
    symbolOrFormula: "H",
    emoji: "⚛️",
    scaleTier: "atom",
    lore: "The lightest element forged in the cooling aftermath of the Big Bang.",
    tags: ["primordial", "fusion"],
    recipeFormula: "Proton + Electron",
    reactionDirection: "ascend",
    starter: true,
    discoveredAt: pastDate(2000),
  };
}

function validRecipePayload() {
  const ts = pastDate(2000);
  return {
    condition: "stellar_heat",
    ingredientNames: ["Proton", "Electron"],
    primarySlug: "hydrogen",
    primaryName: "Hydrogen",
    primaryEmoji: "⚛️",
    byproductSlugs: ["photon"],
    byproductNames: ["Photon"],
    chainSteps: ["Proton + Electron", "Hydrogen (1H)"],
    reactionDirection: "ascend",
    reactionExplanation: "Electron capture around a proton releases a binding photon.",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validGlobalElementPayload(uid) {
  const ts = pastDate(2000);
  return {
    name: "Oganesson",
    symbolOrFormula: "Og",
    emoji: "☢️",
    scaleTier: "atom",
    discoveryCount: 1,
    firstDiscovererUid: uid,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserUniverse(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("elements")
      .doc("hydrogen")
      .get()
  );
  await assertFails(
    unauthDb.collection("globalElements").doc("hydrogen").get()
  );
  await assertFails(unauthDb.collection("globalElements").get());
});

test("UserUniverse: owner create, partial updates, and immutable seed/userId guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserUniverse(ALICE_UID))
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ thematicLens: "sci_fi", updatedAt: pastDate(500) })
  );

  // Valid Cosmic Lens partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      thematicLens: "astrophysics",
      customInterests: "black holes, chemistry",
      updatedAt: pastDate(500),
    })
  );

  // Valid Big Bang / progression partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bigBangTriggered: true,
      discoveryCount: 5,
      uniqueCount: 1,
      unlockedCorners: ["water"],
      recentElementNames: ["Proton", "Hydrogen"],
      dominantTags: ["primordial", "fusion"],
      updatedAt: pastDate(200),
    })
  );

  // Reject immutable universeSeed tampering and future timestamps
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      universeSeed: 1,
      thematicLens: "sci_fi",
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      thematicLens: "sci_fi",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("User elements & recipes: owner CRUD, list queries, mutate updates, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const aliceElements = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("elements");
  const aliceRecipes = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("recipes");

  await assertSucceeds(
    aliceElements.doc("hydrogen").set(validElementPayload("Hydrogen"))
  );
  await assertSucceeds(
    aliceElements.doc("ocean_world").set({
      ...validElementPayload("Ocean World"),
      scaleTier: "planet",
    })
  );
  await assertSucceeds(
    aliceElements.doc("empathy").set({
      ...validElementPayload("Empathy"),
      scaleTier: "consciousness",
    })
  );
  await assertSucceeds(
    aliceElements.doc("hydro_dome_colony").set({
      ...validElementPayload("Hydro-Dome Colony"),
      scaleTier: "civilization",
    })
  );
  await assertSucceeds(aliceElements.get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("elements").get());

  // Reject @DocumentId ghost 'id' field on element create
  await assertFails(
    aliceElements.doc("helium").set({
      id: "helium",
      ...validElementPayload("Helium"),
    })
  );

  // Recipes create + Mutate Variant update
  await assertSucceeds(
    aliceRecipes.doc("electron__proton__stellar_heat").set(validRecipePayload())
  );
  await assertSucceeds(
    aliceRecipes.doc("carbon__hydrogen__nitrogen__oxygen__water").set({
      ...validRecipePayload(),
      ingredientNames: ["Carbon", "Hydrogen", "Nitrogen", "Oxygen", "Water"],
      primarySlug: "human",
      primaryName: "Human",
    })
  );
  await assertFails(
    aliceRecipes.doc("too_many_reactants").set({
      ...validRecipePayload(),
      ingredientNames: ["A", "B", "C", "D", "E", "F"],
    })
  );
  await assertSucceeds(aliceRecipes.get());
  await assertSucceeds(
    aliceRecipes.doc("electron__proton__stellar_heat").update({
      primarySlug: "deuterium",
      primaryName: "Deuterium",
      primaryEmoji: "⚛️",
      byproductSlugs: [],
      byproductNames: [],
      chainSteps: ["Proton + Electron", "Neutron", "Deuterium"],
      reactionDirection: "emerge",
      reactionExplanation: "Mutated fusion pathway.",
      updatedAt: pastDate(300),
    })
  );

  // Reject mutating immutable condition or ingredientNames on recipe update
  await assertFails(
    aliceRecipes.doc("electron__proton__stellar_heat").update({
      condition: "cryo",
      primaryName: "Hacked",
      updatedAt: pastDate(200),
    })
  );

  // Room-specific catalyst IDs succeed while unknown condition IDs fail
  await assertSucceeds(
    aliceRecipes.doc("carbide_sapient__iron__civ_scarcity__civilization__primordial_terra__civilization").set({
      ...validRecipePayload(),
      condition: "civ_scarcity",
      ingredientNames: ["Carbide Sapient", "Iron"],
      primarySlug: "dreadnought",
      primaryName: "Dreadnought",
    })
  );
  await assertSucceeds(
    aliceRecipes.doc("iron__planet__solar_tidal_lock__cosmos__solar_system").set({
      ...validRecipePayload(),
      condition: "solar_tidal_lock",
      ingredientNames: ["Iron", "Planet"],
      primarySlug: "eyeball_world",
      primaryName: "Eyeball World",
    })
  );
  await assertSucceeds(
    aliceRecipes.doc("caveman_grunts__paperwork__words_sarcasm__consciousness__concepts").set({
      ...validRecipePayload(),
      condition: "words_sarcasm",
      ingredientNames: ["Caveman Grunts", "Paperwork"],
      primarySlug: "efficiency_memo",
      primaryName: "Efficiency Memo",
    })
  );
  await assertFails(
    aliceRecipes.doc("invalid_catalyst_test").set({
      ...validRecipePayload(),
      condition: "invalid:colon_catalyst",
    })
  );
});

test("GlobalElementStat: first discoverer create, +1 increment only, tamper & unfiltered list blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Alice discovers Oganesson first (discoveryCount == 1)
  await assertSucceeds(
    aliceDb
      .collection("globalElements")
      .doc("oganesson")
      .set(validGlobalElementPayload(ALICE_UID))
  );

  // Bob cannot claim first discoverer or jump count by +5
  await assertFails(
    bobDb
      .collection("globalElements")
      .doc("flerovium")
      .set({
        ...validGlobalElementPayload(ALICE_UID),
        name: "Flerovium",
      })
  );
  await assertFails(
    bobDb.collection("globalElements").doc("oganesson").update({
      discoveryCount: 6,
      updatedAt: pastDate(300),
    })
  );

  // Bob can read single global element and increment count by +1
  await assertSucceeds(bobDb.collection("globalElements").doc("oganesson").get());
  await assertSucceeds(
    bobDb.collection("globalElements").doc("oganesson").update({
      discoveryCount: 2,
      updatedAt: pastDate(300),
    })
  );

  // Bob cannot overwrite firstDiscovererUid or delete
  await assertFails(
    bobDb.collection("globalElements").doc("oganesson").update({
      discoveryCount: 3,
      firstDiscovererUid: BOB_UID,
      updatedAt: pastDate(200),
    })
  );
  await assertFails(aliceDb.collection("globalElements").doc("oganesson").delete());

  // Filtered firstDiscovererUid query succeeds; unfiltered list fails
  await assertSucceeds(
    aliceDb
      .collection("globalElements")
      .where("firstDiscovererUid", "==", ALICE_UID)
      .get()
  );
  await assertFails(aliceDb.collection("globalElements").get());
});

test("GlobalRecipeStat: create with count 1, +1 increment, immutable guard, delete denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(2000);

  const validRecipeStat = {
    primarySlug: "bipedal_fish",
    primaryName: "Bipedal Fish",
    ingredientNames: ["Fish", "Feet", "Shoes"],
    roomId: "main",
    craftCount: 1,
    firstDiscovererUid: ALICE_UID,
    firstDiscovererName: "Dr. Alice",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(
    aliceDb.collection("globalRecipes").doc("feet__fish__shoes__ambient").set(validRecipeStat)
  );
  await assertSucceeds(
    bobDb.collection("globalRecipes").doc("feet__fish__shoes__ambient").get()
  );
  await assertSucceeds(
    bobDb.collection("globalRecipes").doc("feet__fish__shoes__ambient").update({
      craftCount: 2,
      updatedAt: pastDate(300),
    })
  );
  await assertFails(
    bobDb.collection("globalRecipes").doc("feet__fish__shoes__ambient").update({
      craftCount: 5,
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    aliceDb.collection("globalRecipes").doc("feet__fish__shoes__ambient").delete()
  );
});
