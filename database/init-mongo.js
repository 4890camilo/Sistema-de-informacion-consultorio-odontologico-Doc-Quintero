const dbName = db.getName() === "test" ? "docquintero" : db.getName();
db = db.getSiblingDB(dbName);

print(">>> Inicializando base de datos: " + dbName);

db.createCollection("users");
db.users.createIndex({ "email": 1 }, { unique: true });
db.users.createIndex({ "active": 1 });

db.users.updateOne(
  { email: "admin@docquintero.com" },
  {
    $setOnInsert: {
      nombre: "Administrador Sistema",
      email: "admin@docquintero.com",
      password: "$2a$10$YwTaSN9eUSQ.74DQDsc0henjwTSo82vpMftN01XZQlgXUi4VatBom",
      roles: ["ADMINISTRADOR"],
      active: true,
      createdAt: new Date(),
      updatedAt: new Date()
    }
  },
  { upsert: true }
);

db.createCollection("pacientes");
db.pacientes.createIndex({ "identificationNumber": 1 }, { unique: true });
db.pacientes.createIndex({ "active": 1 });
db.pacientes.createIndex({ "firstName": "text", "lastName": "text", "identificationNumber": "text" });

db.createCollection("citas");
db.citas.createIndex({ "pacienteId": 1 });
db.citas.createIndex({ "odontologoId": 1 });
db.citas.createIndex({ "fechaHora": 1 });
db.citas.createIndex({ "estado": 1 });

db.createCollection("historias_clinicas");
db.historias_clinicas.createIndex({ "pacienteId": 1 }, { unique: true });

print(">>> Inicialización y definición de índices completada con éxito.");
