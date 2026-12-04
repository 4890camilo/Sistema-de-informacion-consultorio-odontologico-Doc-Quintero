const dbName = db.getName() === "test" ? "docquintero" : db.getName();
db = db.getSiblingDB(dbName);

print(">>> Inicializando base de datos: " + dbName);

db.createCollection("users");
db.users.createIndex({ email: 1 }, { unique: true });
db.users.createIndex({ is_active: 1 });

db.users.updateOne(
  { email: "admin@docquintero.com" },
  {
    $setOnInsert: {
      full_name: "Administrador Sistema",
      email: "admin@docquintero.com",
      password_hash: "$2a$10$YwTaSN9eUSQ.74DQDsc0henjwTSo82vpMftN01XZQlgXUi4VatBom",
      role: "ADMINISTRADOR",
      is_active: true,
      created_at: new Date(),
      updated_at: new Date()
    }
  },
  { upsert: true }
);

db.createCollection("patients");
db.patients.createIndex({ document_number: 1 }, { unique: true });
db.patients.createIndex({ full_name_search: 1 });
db.patients.createIndex({ is_active: 1 });

db.createCollection("appointments");
db.appointments.createIndex({ patient_id: 1 });
db.appointments.createIndex({ dentist_id: 1, start_at: 1 });
db.appointments.createIndex({ status: 1 });

db.createCollection("clinical_records");
db.clinical_records.createIndex({ patient_id: 1 }, { unique: true });

db.createCollection("clinical_evolutions");
db.clinical_evolutions.createIndex({ clinical_record_id: 1, performed_at: 1 });

print(">>> Inicialización y definición de índices completada con éxito.");
