// Bootstrap account. Use an SQL login that can EXEC TaoTaiKhoan.
// Requires temporary environment variables ADMIN_NAME, ADMIN_EMAIL, ADMIN_PASSWORD.
// Do not commit actual passwords or use a hard-coded sample password.
require('dotenv').config();
const sql = require('mssql');
const bcrypt = require('bcryptjs');
(async () => {
  const { ADMIN_NAME, ADMIN_EMAIL, ADMIN_PASSWORD, DB_USER, DB_PASSWORD, DB_SERVER, DB_NAME, DB_PORT } = process.env;
  if (!ADMIN_NAME || !ADMIN_EMAIL || !ADMIN_PASSWORD || ADMIN_PASSWORD.length < 8) throw Error('Set ADMIN_NAME / ADMIN_EMAIL / ADMIN_PASSWORD (>=8 characters) temporarily');
  const config = { user: DB_USER, password: DB_PASSWORD, server: DB_SERVER||'127.0.0.1',
    database: DB_NAME||'ThuVienLaSach', port: Number(DB_PORT||1433),
    options: { encrypt:true, trustServerCertificate:true } };
  const pool = await sql.connect(config);
  try {
    const result = await pool.request()
      .input('FullName',sql.NVarChar(100),ADMIN_NAME.trim())
      .input('Email',sql.NVarChar(254),ADMIN_EMAIL.trim().toLowerCase())
      .input('PasswordHash',sql.NVarChar(255),await bcrypt.hash(ADMIN_PASSWORD,12))
      .input('Role',sql.VarChar(20),'ADMIN')
      .output('UserId',sql.VarChar(8)).execute('TaoTaiKhoan');
    console.log('Admin created:',result.output.UserId);
  } finally { await pool.close(); }
})().catch(e=>{ console.error(e.message);process.exitCode=1; });
