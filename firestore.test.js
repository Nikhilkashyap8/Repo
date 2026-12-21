const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_nk_1";
const OWNER_EMAIL = "dicetechnology6@gmail.com";
const CUSTOMER_UID = "customer_123";
const CUSTOMER_EMAIL = "buyer@example.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv
    .authenticatedContext(OWNER_UID, {
      email: OWNER_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function spoofedOwnerDb() {
  return testEnv
    .authenticatedContext("spoof_uid", {
      email: OWNER_EMAIL,
      email_verified: false,
    })
    .firestore();
}

function customerDb() {
  return testEnv
    .authenticatedContext(CUSTOMER_UID, {
      email: CUSTOMER_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function validProduct(now = new Date(Date.now() - 2000)) {
  return {
    title: "iPhone 13 128GB Midnight",
    category: "Smartphones",
    description: "Grade A+ refurbished smartphone with 32-point quality check.",
    price: 34999,
    mrp: 59900,
    stockCount: 5,
    inStock: true,
    condition: "Refurbished - Superb",
    warranty: "6 Months Store Warranty",
    rating: 4.5,
    ratingCount: 128,
    imageUrls: ["drawable:img_prod_smartphone"],
    freeDelivery: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validOrder(now = new Date(Date.now() - 2000)) {
  return {
    orderNumber: "NK-261220-1234",
    customerName: "Rahul Sharma",
    phone: "9876543210",
    pincode: "110001",
    address: "42 Connaught Place Block B",
    cityState: "New Delhi, Delhi",
    paymentMode: "COD",
    items: [
      {
        productId: "prod_1",
        title: "iPhone 13 128GB Midnight",
        price: 34999,
        quantity: 1,
        imageUrl: "drawable:img_prod_smartphone",
      },
    ],
    subtotal: 34999,
    codCharge: 49,
    deliveryFee: 0,
    totalAmount: 35048,
    status: "Pending",
    createdAt: now,
    updatedAt: now,
  };
}

function validSettings(now = new Date(Date.now() - 2000)) {
  return {
    codCharge: 49,
    freeCodAbove: 1999,
    deliveryFee: 40,
    freeDeliveryAbove: 499,
    announcementText: "Cash on Delivery Available Across India • 6-Month Warranty on Refurbished Phones",
    whatsappNumber: "919876543210",
    storeName: "NK Communication",
    updatedAt: now,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Public customers can read products & global settings, cannot write them", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("products").doc("prod_1").set(validProduct());
    await ctx.firestore().collection("store_settings").doc("global").set(validSettings());
  });

  const anon = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(anon.collection("products").get());
  await assertSucceeds(anon.collection("products").doc("prod_1").get());
  await assertSucceeds(anon.collection("store_settings").doc("global").get());

  // Denied writes for unauthenticated & regular customers
  await assertFails(anon.collection("products").doc("prod_2").set(validProduct()));
  await assertFails(anon.collection("products").doc("prod_1").update({ price: 1, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(anon.collection("products").doc("prod_1").delete());
  await assertFails(customerDb().collection("products").doc("prod_1").update({ price: 10, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(customerDb().collection("store_settings").doc("global").update({ codCharge: 0, updatedAt: new Date(Date.now() - 500) }));
});

test("Email spoofing attack (unverified owner email) is strictly rejected", async () => {
  await assertFails(spoofedOwnerDb().collection("products").doc("prod_spoof").set(validProduct()));
  await assertFails(spoofedOwnerDb().collection("store_settings").doc("global").set(validSettings()));
  await assertFails(spoofedOwnerDb().collection("orders").get());
});

test("Verified owner can CRUD products & update store settings; invalid payloads rejected", async () => {
  const db = ownerDb();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(db.collection("products").doc("prod_1").set(validProduct(created)));
  await assertSucceeds(
    db.collection("products").doc("prod_1").update({
      price: 33499,
      inStock: false,
      stockCount: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & @DocumentId 'id' inside payload
  await assertFails(
    db.collection("products").doc("prod_bad").set({
      ...validProduct(created),
      id: "prod_bad",
    })
  );
  // Reject price > mrp
  await assertFails(
    db.collection("products").doc("prod_bad2").set({
      ...validProduct(created),
      price: 70000,
      mrp: 50000,
    })
  );
  // Reject immutable createdAt mutation
  await assertFails(
    db.collection("products").doc("prod_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Settings create/update
  await assertSucceeds(db.collection("store_settings").doc("global").set(validSettings(created)));
  await assertSucceeds(
    db.collection("store_settings").doc("global").update({
      codCharge: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(db.collection("products").doc("prod_1").delete());
});

test("Customer orders: public can create valid Pending order, ONLY owner can read/list/update/delete", async () => {
  const anon = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(anon.collection("orders").doc("ord_1").set(validOrder(created)));

  // Reject tampered status on create
  await assertFails(anon.collection("orders").doc("ord_2").set({ ...validOrder(created), status: "Delivered" }));
  // Reject invalid phone number
  await assertFails(anon.collection("orders").doc("ord_3").set({ ...validOrder(created), phone: "12345" }));
  // Reject mismatched totalAmount
  await assertFails(anon.collection("orders").doc("ord_4").set({ ...validOrder(created), totalAmount: 100 }));
  // Reject future timestamp
  await assertFails(anon.collection("orders").doc("ord_5").set(validOrder(new Date(Date.now() + 60000))));

  // Public & regular signed-in users CANNOT read/list/update/delete orders (PII protection)
  await assertFails(anon.collection("orders").get());
  await assertFails(anon.collection("orders").doc("ord_1").get());
  await assertFails(customerDb().collection("orders").get());
  await assertFails(customerDb().collection("orders").doc("ord_1").update({ status: "Cancelled", updatedAt: new Date(Date.now() - 500) }));

  // Verified owner can read, list, update status, and delete
  const db = ownerDb();
  await assertSucceeds(db.collection("orders").get());
  await assertSucceeds(db.collection("orders").doc("ord_1").get());
  await assertSucceeds(
    db.collection("orders").doc("ord_1").update({
      status: "Confirmed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Owner cannot mutate order price/items via status update
  await assertFails(
    db.collection("orders").doc("ord_1").update({
      totalAmount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(db.collection("orders").doc("ord_1").delete());
});
