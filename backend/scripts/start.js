const pool = require("../config/db");
const runMigrations = require("./migrate");

runMigrations()
  .then(() => require("../server"))
  .catch(async (error) => {
    console.error("Database migrations failed; refusing to start API.", error);
    await pool.end();
    process.exitCode = 1;
  });
