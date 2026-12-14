"use strict";
const express = require("express");
const sql = require("mssql");
const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const path = require("path");
const fs = require("fs");
const crypto = require("crypto");
require("dotenv").config();

const app = express();
app.disable("x-powered-by");
app.use(express.json({ limit: "64kb" }));
const PORT = Number(process.env.PORT || 5088);
const HOST = process.env.HOST || "127.0.0.1"; // Local development; ADB reverse tcp:5088 tcp:5088
const SECRET = process.env.JWT_SECRET;
const dbConfig = {
  user: process.env.DB_USER, password: process.env.DB_PASSWORD,
  server: process.env.DB_SERVER || "127.0.0.1", database: process.env.DB_NAME || "ThuVienLaSach",
  port: Number(process.env.DB_PORT || 1433),
  options: { encrypt: true, trustServerCertificate: true },
  pool: { max: 10, min: 0, idleTimeoutMillis: 30000 }
};
let pool;
const imageCandidates = [process.env.IMG_DIR, path.resolve(__dirname, "..", "IMG"), path.resolve(__dirname, "..", "..", "IMG")].filter(Boolean);
const imageDirectory = imageCandidates.find(p => fs.existsSync(p)) || imageCandidates[1];
app.use("/img", express.static(imageDirectory, { dotfiles: "deny", maxAge: "1d", fallthrough: true }));

const asyncRoute = fn => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);
const fail = (status, message) => Object.assign(new Error(message), { status });
const asText = (v, max = 300) => typeof v === "string" ? v.trim().slice(0, max + 1) : "";
const isInt = (n, min, max) => Number.isInteger(n) && n >= min && n <= max;
function intParam(v) { const n = Number(v); if (!Number.isSafeInteger(n) || n <= 0) throw fail(400, "Mã không hợp lệ"); return n; }
function requireText(v, max, label) { const s = asText(v, max); if (!s || s.length > max) throw fail(400, `${label} không hợp lệ`); return s; }
function cleanEmail(v) { return requireText(v, 254, "Email").toLowerCase(); }
function userPublic(row) {
  return { userId: row.UserId, fullName: row.FullName, email: row.Email,
    phone: row.Phone || "", role: row.Role, address: row.Address || "", loyaltyPoints: row.LoyaltyPoints || 0 };
}
// Bind JWTs to the current credential without putting the hash itself in the JWT.
function credentialTag(user) {
  return crypto.createHmac("sha256", SECRET).update(user.UserId).update("\0").update(user.PasswordHash).digest("hex");
}
function signedToken(user) {
  return jwt.sign({ sub: user.UserId, role: user.Role, cv: credentialTag(user) }, SECRET, { expiresIn: "3d", issuer: "thu-vien-la-sach" });
}
function checkedPassword(value) {
  if (typeof value !== "string" || value.length < 8 || Buffer.byteLength(value, "utf8") > 72)
    throw fail(400, "Mật khẩu phải có ít nhất 8 ký tự, tối đa 72 byte UTF-8");
  return value;
}
async function currentUser(userId) {
  const r = await pool.request().input("id", sql.VarChar(8), userId).query(`
    SELECT u.UserId, u.FullName, u.Email, u.Phone, u.Role, u.IsActive, u.PasswordHash,
           cp.Address, cp.LoyaltyPoints
    FROM Users u LEFT JOIN CustomerProfiles cp ON u.UserId=cp.UserId
    WHERE u.UserId=@id`);
  return r.recordset[0];
}
const requireAuth = asyncRoute(async (req, res, next) => {
  const raw = req.headers.authorization || "";
  if (!raw.startsWith("Bearer ")) throw fail(401, "Bạn cần đăng nhập");
  let claims;
  try { claims = jwt.verify(raw.slice(7), SECRET, { issuer: "thu-vien-la-sach" }); }
  catch (_) { throw fail(401, "Phiên đăng nhập đã hết hạn"); }
  const user = await currentUser(claims.sub);
  if (!user || !user.IsActive || user.Role !== claims.role) throw fail(401, "Tài khoản không còn hợp lệ");
  if (claims.cv !== credentialTag(user)) throw fail(401, "Phiên đăng nhập không còn hợp lệ. Vui lòng đăng nhập lại");
  req.user = user;
  next();
});
const only = (...roles) => (req, _res, next) => roles.includes(req.user?.Role) ? next() : next(fail(403, "Không đủ quyền thực hiện"));
const customer = [requireAuth, only("CUSTOMER")];
const staff = [requireAuth, only("EMPLOYEE", "ADMIN")];
function notification(request, userId, title, content, orderId = null) {
  if (userId == null) return Promise.resolve(); // Walk-in guests have no notification account.
  return request.input("nUser", sql.VarChar(8), userId).input("nTitle", sql.NVarChar(200), title)
    .input("nContent", sql.NVarChar(1000), content).input("nOrder", sql.Int, orderId)
    .query("INSERT INTO Notifications(UserId,Title,Content,OrderId) VALUES(@nUser,@nTitle,@nContent,@nOrder)");
}
function bookQuery(where = "b.IsActive=1") {
  return `SELECT b.BookId,b.CategoryId,b.Title,b.Author,b.Publisher,b.PublicationYear,b.ISBN,
    b.Description,b.CoverUrl,b.RentalPricePerDay,b.DepositAmount,b.TotalQuantity,b.AvailableQuantity,
    c.CategoryName,COALESCE((SELECT AVG(CAST(r.Rating AS FLOAT)) FROM Reviews r WHERE r.BookId=b.BookId),0) AS AverageRating
    FROM Books b INNER JOIN Categories c ON c.CategoryId=b.CategoryId WHERE ${where}`;
}
app.get("/", (_req, res) => res.json({ success: true, message: "Thư viện Lá Sách API", version: "2.0" }));
app.get("/api/test-db", asyncRoute(async (_req, res) => {
  const r = await pool.request().query("SELECT DB_NAME() AS DatabaseName,COUNT(*) AS TotalBooks FROM Books");
  res.json({ success: true, data: r.recordset[0] });
}));
app.get("/api/categories", asyncRoute(async (_req, res) => {
  const r = await pool.request().query("SELECT CategoryId,CategoryName,Description FROM Categories ORDER BY CategoryId");
  res.json({ success: true, categories: r.recordset });
}));
app.get("/api/books", asyncRoute(async (req, res) => {
  const request = pool.request();
  let where = "b.IsActive=1";
  const search = asText(req.query.q, 100);
  if (search) { request.input("q", sql.NVarChar(105), `%${search}%`); where += " AND (b.Title LIKE @q OR b.Author LIKE @q OR c.CategoryName LIKE @q)"; }
  if (req.query.categoryId !== undefined) {
    request.input("categoryId", sql.Int, intParam(req.query.categoryId));
    where += " AND b.CategoryId=@categoryId";
  }
  const r = await request.query(bookQuery(where) + " ORDER BY b.BookId");
  res.json({ success: true, total: r.recordset.length, books: r.recordset });
}));
app.get("/api/books/:id", asyncRoute(async (req, res) => {
  const id = intParam(req.params.id);
  const r = await pool.request().input("id", sql.Int, id).query(bookQuery("b.BookId=@id AND b.IsActive=1"));
  if (!r.recordset.length) throw fail(404, "Không tìm thấy sách");
  const photos = await pool.request().input("id", sql.Int, id).query("SELECT ImageUrl,DisplayOrder FROM BookImages WHERE BookId=@id ORDER BY DisplayOrder");
  const reviews = await pool.request().input("id", sql.Int, id).query("SELECT TOP (50) r.ReviewId,r.Rating,r.Comment,r.CreatedAt,u.FullName FROM Reviews r JOIN Users u ON u.UserId=r.CustomerId WHERE r.BookId=@id ORDER BY r.CreatedAt DESC");
  res.json({ success: true, book: r.recordset[0], images: photos.recordset, reviews: reviews.recordset });
}));
app.get("/api/recommendations", asyncRoute(async (_req, res) => {
  const r = await pool.request().query(bookQuery("b.IsActive=1") + " ORDER BY (SELECT COUNT(*) FROM RentalOrderItems i WHERE i.BookId=b.BookId) DESC, b.BookId DESC");
  res.json({ success: true, books: r.recordset.slice(0, 10) });
}));

// No public endpoint can create EMPLOYEE / ADMIN accounts.
const attempts = new Map();
app.post("/api/auth/login", asyncRoute(async (req, res) => {
  const email = cleanEmail(req.body?.email);
  const password = String(req.body?.password || "");
  if (!password || password.length > 200) throw fail(400, "Mật khẩu không hợp lệ");
  const ip = req.socket.remoteAddress || "local";
  const entry = attempts.get(ip) || { count: 0, until: Date.now() + 10 * 60 * 1000 };
  if (Date.now() > entry.until) { entry.count = 0; entry.until = Date.now() + 10 * 60 * 1000; }
  if (entry.count >= 15) throw fail(429, "Quá nhiều lần thử. Vui lòng thử lại sau 10 phút");
  const r = await pool.request().input("email", sql.NVarChar(254), email).query("SELECT UserId,PasswordHash FROM Users WHERE Email=@email AND IsActive=1");
  const row = r.recordset[0];
  const verified = row ? await bcrypt.compare(password, row.PasswordHash) : false;
  if (!verified) {
    entry.count++; attempts.set(ip, entry);
    throw fail(401, "Email hoặc mật khẩu không đúng");
  }
  attempts.delete(ip);
  const user = await currentUser(row.UserId);
  if (!user || !user.IsActive || user.PasswordHash !== row.PasswordHash) throw fail(401, "Tài khoản đã thay đổi. Vui lòng đăng nhập lại");
  res.json({ success: true, token: signedToken(user), user: userPublic(user) });
}));
app.post("/api/auth/register", asyncRoute(async (req, res) => {
  const fullName = requireText(req.body?.fullName, 100, "Họ tên");
  const email = cleanEmail(req.body?.email);
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) throw fail(400, "Email không hợp lệ");
  const password = String(req.body?.password || "");
  if (password.length < 8 || password.length > 72) throw fail(400, "Mật khẩu phải dài từ 8 đến 72 ký tự");
  const phone = asText(req.body?.phone, 15);
  if (phone && !/^\d{10,11}$/.test(phone)) throw fail(400, "Số điện thoại phải có 10 hoặc 11 chữ số");
  const address = asText(req.body?.address, 300);
  const hash = await bcrypt.hash(password, 12);
  const result = await pool.request()
    .input("FullName", sql.NVarChar(100), fullName).input("Email", sql.NVarChar(254), email)
    .input("PasswordHash", sql.NVarChar(255), hash).input("Phone", sql.VarChar(15), phone || null)
    .input("Address", sql.NVarChar(300), address || null)
    .output("UserId", sql.VarChar(8))
    .execute("DangKyKhachHang");
  const user = await currentUser(result.output.UserId);
  res.status(201).json({ success: true, token: signedToken(user), user: userPublic(user) });
}));
app.get("/api/me", requireAuth, (req, res) => res.json({ success: true, user: userPublic(req.user) }));
app.put("/api/me", requireAuth, asyncRoute(async (req, res) => {
  const fullName = requireText(req.body?.fullName, 100, "Họ tên");
  const phone = asText(req.body?.phone, 15);
  if (phone && !/^\d{10,11}$/.test(phone)) throw fail(400, "Số điện thoại không hợp lệ");
  const address = asText(req.body?.address, 300);
  await pool.request().input("id", sql.VarChar(8), req.user.UserId)
    .input("name", sql.NVarChar(100), fullName).input("phone", sql.VarChar(15), phone || null)
    .query("UPDATE Users SET FullName=@name,Phone=@phone WHERE UserId=@id");
  if (req.user.Role === "CUSTOMER") await pool.request()
    .input("id", sql.VarChar(8), req.user.UserId).input("address", sql.NVarChar(300), address || null)
    .query("UPDATE CustomerProfiles SET Address=@address WHERE UserId=@id");
  res.json({ success: true, user: userPublic(await currentUser(req.user.UserId)) });
}));
app.put("/api/me/password", requireAuth, asyncRoute(async (req, res) => {
  const oldPassword = String(req.body?.oldPassword || "");
  const newPassword = checkedPassword(req.body?.newPassword);
  if (!await bcrypt.compare(oldPassword, req.user.PasswordHash)) throw fail(400, "Mật khẩu cũ không đúng");
  const changed = await pool.request().input("id", sql.VarChar(8), req.user.UserId)
    .input("hash", sql.NVarChar(255), await bcrypt.hash(newPassword, 12))
    .input("previous", sql.NVarChar(255), req.user.PasswordHash)
    .query("UPDATE Users SET PasswordHash=@hash WHERE UserId=@id AND IsActive=1 AND PasswordHash COLLATE Latin1_General_BIN2=@previous");
  if (changed.rowsAffected[0] !== 1) throw fail(409, "Tài khoản đã thay đổi. Vui lòng đăng nhập lại");
  res.json({ success: true, message: "Đã đổi mật khẩu" });
}));

app.get("/api/favorites", ...customer, asyncRoute(async (req, res) => {
  const r = await pool.request().input("u", sql.VarChar(8), req.user.UserId)
    .query(bookQuery("b.IsActive=1 AND EXISTS(SELECT 1 FROM Favorites f WHERE f.BookId=b.BookId AND f.CustomerId=@u)") + " ORDER BY b.Title");
  res.json({ success: true, books: r.recordset });
}));
app.post("/api/favorites/:id", ...customer, asyncRoute(async (req, res) => {
  const id = intParam(req.params.id);
  await pool.request().input("u", sql.VarChar(8), req.user.UserId).input("b", sql.Int, id)
    .query("IF NOT EXISTS(SELECT 1 FROM Favorites WHERE CustomerId=@u AND BookId=@b) INSERT INTO Favorites(CustomerId,BookId) VALUES(@u,@b)");
  res.json({ success: true });
}));
app.delete("/api/favorites/:id", ...customer, asyncRoute(async (req, res) => {
  await pool.request().input("u", sql.VarChar(8), req.user.UserId).input("b", sql.Int, intParam(req.params.id))
    .query("DELETE FROM Favorites WHERE CustomerId=@u AND BookId=@b");
  res.json({ success: true });
}));
app.post("/api/books/:id/view", ...customer, asyncRoute(async (req, res) => {
  await pool.request().input("u", sql.VarChar(8), req.user.UserId).input("b", sql.Int, intParam(req.params.id))
    .query(`UPDATE BookViews SET ViewCount=ViewCount+1,LastViewedAt=SYSUTCDATETIME() WHERE CustomerId=@u AND BookId=@b;
      IF @@ROWCOUNT=0 INSERT INTO BookViews(CustomerId,BookId) VALUES(@u,@b)`);
  res.json({ success: true });
}));
app.get("/api/cart", ...customer, asyncRoute(async (req, res) => {
  const r = await pool.request().input("u", sql.VarChar(8), req.user.UserId).query(`
    SELECT ci.BookId,ci.Quantity,b.Title,b.Author,b.CoverUrl,b.RentalPricePerDay,b.DepositAmount,b.AvailableQuantity
    FROM CartItems ci JOIN Books b ON b.BookId=ci.BookId WHERE ci.CustomerId=@u ORDER BY ci.AddedAt DESC`);
  res.json({ success: true, items: r.recordset });
}));
app.put("/api/cart/:id", ...customer, asyncRoute(async (req, res) => {
  const id = intParam(req.params.id), qty = Number(req.body?.quantity);
  if (!isInt(qty, 1, 10)) throw fail(400, "Số lượng phải từ 1 đến 10");
  const r = await pool.request().input("b", sql.Int, id).query("SELECT AvailableQuantity FROM Books WHERE BookId=@b AND IsActive=1");
  if (!r.recordset.length || r.recordset[0].AvailableQuantity < qty) throw fail(400, "Sách không đủ số lượng");
  await pool.request().input("u", sql.VarChar(8), req.user.UserId).input("b", sql.Int, id).input("q", sql.Int, qty)
    .query(`UPDATE CartItems SET Quantity=@q WHERE CustomerId=@u AND BookId=@b;
      IF @@ROWCOUNT=0 INSERT INTO CartItems(CustomerId,BookId,Quantity) VALUES(@u,@b,@q)`);
  res.json({ success: true });
}));
app.delete("/api/cart/:id", ...customer, asyncRoute(async (req, res) => {
  await pool.request().input("u", sql.VarChar(8), req.user.UserId).input("b", sql.Int, intParam(req.params.id))
    .query("DELETE FROM CartItems WHERE CustomerId=@u AND BookId=@b");
  res.json({ success: true });
}));
app.post("/api/orders", ...customer, asyncRoute(async (req, res) => {
  const days = Number(req.body?.rentalDays);
  if (!isInt(days, 1, 30)) throw fail(400, "Số ngày thuê phải từ 1 đến 30");
  const method = asText(req.body?.paymentMethod, 20) || "AT_COUNTER";
  if (!["AT_COUNTER", "BANK_TRANSFER"].includes(method)) throw fail(400, "Phương thức thanh toán không hỗ trợ");
  const note = asText(req.body?.note, 500);
  const code = asText(req.body?.discountCode, 30).toUpperCase();
  if (note.length > 500 || code.length > 30) throw fail(400, "Nội dung quá dài");
  const tx = new sql.Transaction(pool);
  await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try {
    const cart = await new sql.Request(tx).input("u", sql.VarChar(8), req.user.UserId).query(`
      SELECT ci.BookId,ci.Quantity,b.RentalPricePerDay,b.DepositAmount,b.AvailableQuantity
      FROM CartItems ci JOIN Books b WITH (UPDLOCK,HOLDLOCK) ON ci.BookId=b.BookId
      WHERE ci.CustomerId=@u AND b.IsActive=1`);
    if (!cart.recordset.length) throw fail(400, "Giỏ hàng trống hoặc sách đã ngừng cho thuê");
    for (const b of cart.recordset) if (b.Quantity > b.AvailableQuantity) throw fail(400, `Sách mã ${b.BookId} không đủ số lượng`);
    const rent = cart.recordset.reduce((x,b) => x+b.Quantity*b.RentalPricePerDay*days,0);
    const deposit = cart.recordset.reduce((x,b) => x+b.Quantity*b.DepositAmount,0);
    let discountId = null, discount = 0;
    if (code) {
      const d = await new sql.Request(tx).input("c", sql.VarChar(30), code).query(`
        SELECT TOP 1 * FROM DiscountCodes WITH (UPDLOCK,HOLDLOCK)
        WHERE Code=@c AND IsActive=1 AND StartDate<=SYSUTCDATETIME() AND EndDate>=SYSUTCDATETIME()
          AND (UsageLimit IS NULL OR UsedCount < UsageLimit)`);
      if (!d.recordset.length) throw fail(400, "Mã giảm giá không hợp lệ hoặc đã hết hạn");
      const row = d.recordset[0]; discountId = row.DiscountId;
      discount = row.DiscountType === "PERCENT" ? Math.floor(rent*row.DiscountValue/100) : Math.min(rent,row.DiscountValue);
      await new sql.Request(tx).input("d", sql.Int, discountId).query("UPDATE DiscountCodes SET UsedCount=UsedCount+1 WHERE DiscountId=@d");
    }
    const order = await new sql.Request(tx).input("u", sql.VarChar(8), req.user.UserId)
      .input("d", sql.Int, discountId).input("days", sql.Int, days).input("rent", sql.Int, rent)
      .input("deposit", sql.Int, deposit).input("discount", sql.Int, discount)
      .input("method", sql.VarChar(20), method).input("note", sql.NVarChar(500), note || null)
      .query(`INSERT INTO RentalOrders(CustomerId,DiscountId,RentalDays,RentalTotal,DepositTotal,DiscountAmount,PaymentMethod,Note)
          OUTPUT INSERTED.OrderId VALUES(@u,@d,@days,@rent,@deposit,@discount,@method,@note)`);
    const orderId = order.recordset[0].OrderId;
    for (const b of cart.recordset) {
      await new sql.Request(tx).input("o", sql.Int, orderId).input("b", sql.Int, b.BookId)
        .input("q", sql.Int, b.Quantity).input("rent", sql.Int, b.RentalPricePerDay)
        .input("deposit", sql.Int, b.DepositAmount)
        .query("INSERT INTO RentalOrderItems(OrderId,BookId,Quantity,UnitDailyPrice,UnitDeposit) VALUES(@o,@b,@q,@rent,@deposit)");
    }
    const payMethod = method === "AT_COUNTER" ? "CASH" : "BANK_TRANSFER";
    for (const [type, amount] of [["RENT",rent-discount],["DEPOSIT",deposit]]) if (amount > 0) {
      await new sql.Request(tx).input("o", sql.Int, orderId).input("type", sql.VarChar(20), type)
        .input("method", sql.VarChar(20), payMethod).input("amount", sql.Int, amount)
        .query("INSERT INTO Payments(OrderId,PaymentType,PaymentMethod,Amount) VALUES(@o,@type,@method,@amount)");
    }
    await new sql.Request(tx).input("u", sql.VarChar(8), req.user.UserId).query("DELETE FROM CartItems WHERE CustomerId=@u");
    await notification(new sql.Request(tx), req.user.UserId, "Đã gửi yêu cầu thuê sách", `Đơn #${orderId} đang chờ nhân viên xác nhận.`, orderId);
    await tx.commit();
    res.status(201).json({ success: true, orderId, rentalTotal: rent, depositTotal: deposit, discountAmount: discount, payable: rent+deposit-discount, status: "PENDING" });
  } catch(e) { try { await tx.rollback(); } catch (_) {} throw e; }
}));
app.get("/api/orders", ...customer, asyncRoute(async (req,res) => {
  const r = await pool.request().input("u",sql.VarChar(8),req.user.UserId)
    .query("SELECT OrderId,RentalDays,RentalTotal,DepositTotal,DiscountAmount,Status,PaymentMethod,Note,CreatedAt,StartDate,DueDate,CompletedAt FROM RentalOrders WHERE CustomerId=@u ORDER BY CreatedAt DESC");
  res.json({ success: true, orders: r.recordset });
}));
app.get("/api/orders/:id", requireAuth, asyncRoute(async(req,res) => {
  const id=intParam(req.params.id);
  const r=await pool.request().input("o",sql.Int,id).query("SELECT * FROM RentalOrders WHERE OrderId=@o");
  if (!r.recordset.length) throw fail(404,"Không tìm thấy đơn");
  const order=r.recordset[0];
  if (req.user.Role==="CUSTOMER" && order.CustomerId!==req.user.UserId) throw fail(403,"Không thể xem đơn này");
  const items=await pool.request().input("o",sql.Int,id).query("SELECT i.OrderItemId,i.BookId,i.Quantity,i.UnitDailyPrice,i.UnitDeposit,b.Title,b.CoverUrl FROM RentalOrderItems i JOIN Books b ON b.BookId=i.BookId WHERE i.OrderId=@o");
  res.json({ success:true,order,items:items.recordset });
}));
app.post("/api/orders/:id/cancel", ...customer, asyncRoute(async(req,res) => {
  const tx=new sql.Transaction(pool); await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try {
    const id=intParam(req.params.id);
    const result=await new sql.Request(tx).input("o",sql.Int,id).input("u",sql.VarChar(8),req.user.UserId)
      .query("UPDATE RentalOrders SET Status='CANCELLED' OUTPUT INSERTED.DiscountId WHERE OrderId=@o AND CustomerId=@u AND Status='PENDING'");
    if (!result.recordset.length) throw fail(409,"Chỉ có thể hủy đơn đang chờ xác nhận");
    const discountId=result.recordset[0].DiscountId;
    if(discountId) await new sql.Request(tx).input("d",sql.Int,discountId).query("UPDATE DiscountCodes SET UsedCount=UsedCount-1 WHERE DiscountId=@d AND UsedCount>0");
    await notification(new sql.Request(tx),req.user.UserId,"Đã hủy đơn thuê",`Đơn #${id} đã được hủy.`,id);
    await tx.commit(); res.json({success:true});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));
app.get("/api/notifications",requireAuth,asyncRoute(async(req,res)=>{
  const r=await pool.request().input("u",sql.VarChar(8),req.user.UserId)
    .query("SELECT TOP (100) NotificationId,Title,Content,IsRead,CreatedAt,OrderId FROM Notifications WHERE UserId=@u ORDER BY CreatedAt DESC");
  res.json({success:true,notifications:r.recordset});
}));
app.post("/api/notifications/:id/read",requireAuth,asyncRoute(async(req,res)=>{
  await pool.request().input("u",sql.VarChar(8),req.user.UserId).input("n",sql.Int,intParam(req.params.id))
    .query("UPDATE Notifications SET IsRead=1 WHERE UserId=@u AND NotificationId=@n");
  res.json({success:true});
}));
app.post("/api/reviews/:id",...customer,asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id),rating=Number(req.body?.rating);
  if(!isInt(rating,1,5))throw fail(400,"Điểm đánh giá phải từ 1 đến 5");
  const comment=asText(req.body?.comment,1000);
  if(comment.length>1000)throw fail(400,"Nhận xét quá dài");
  const rental=await pool.request().input("u",sql.VarChar(8),req.user.UserId).input("b",sql.Int,id)
    .query("SELECT TOP 1 1 AS ok FROM RentalOrderItems i JOIN RentalOrders o ON o.OrderId=i.OrderId WHERE o.CustomerId=@u AND i.BookId=@b AND o.Status IN ('ACTIVE','RETURNED','OVERDUE')");
  if(!rental.recordset.length)throw fail(403,"Bạn cần thuê sách trước khi đánh giá");
  await pool.request().input("u",sql.VarChar(8),req.user.UserId).input("b",sql.Int,id)
    .input("rating",sql.Int,rating).input("comment",sql.NVarChar(1000),comment||null)
    .query(`UPDATE Reviews SET Rating=@rating,Comment=@comment,CreatedAt=SYSUTCDATETIME() WHERE CustomerId=@u AND BookId=@b;
      IF @@ROWCOUNT=0 INSERT INTO Reviews(CustomerId,BookId,Rating,Comment) VALUES(@u,@b,@rating,@comment)`);
  res.json({success:true});
}));
app.get("/api/support",...customer,asyncRoute(async(req,res)=>{
  const r=await pool.request().input("u",sql.VarChar(8),req.user.UserId)
    .query("SELECT TicketId,Subject,Content,Status,CreatedAt,ResolvedAt FROM SupportTickets WHERE CustomerId=@u ORDER BY CreatedAt DESC");
  res.json({success:true,tickets:r.recordset});
}));
app.post("/api/support",...customer,asyncRoute(async(req,res)=>{
  const subject=requireText(req.body?.subject,200,"Tiêu đề");
  const content=requireText(req.body?.content,2000,"Nội dung");
  const r=await pool.request().input("u",sql.VarChar(8),req.user.UserId).input("s",sql.NVarChar(200),subject)
    .input("c",sql.NVarChar(2000),content).query("INSERT INTO SupportTickets(CustomerId,Subject,Content) OUTPUT INSERTED.TicketId VALUES(@u,@s,@c)");
  res.status(201).json({success:true,ticketId:r.recordset[0].TicketId});
}));

// Staff workflow: confirm inventory inside a serializable transaction.
app.get("/api/staff/orders",...staff,asyncRoute(async(req,res)=>{
  const r=await pool.request().query("SELECT TOP (200) o.*,COALESCE(o.GuestName,u.FullName) AS CustomerName FROM RentalOrders o LEFT JOIN Users u ON u.UserId=o.CustomerId ORDER BY o.CreatedAt DESC");
  res.json({success:true,orders:r.recordset});
}));
app.post("/api/staff/orders/:id/approve",...staff,asyncRoute(async(req,res)=>{
  const tx=new sql.Transaction(pool);await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try{
    const id=intParam(req.params.id);
    const o=await new sql.Request(tx).input("o",sql.Int,id).query("SELECT OrderId,CustomerId,Status FROM RentalOrders WITH(UPDLOCK,HOLDLOCK) WHERE OrderId=@o");
    if(!o.recordset.length||o.recordset[0].Status!=="PENDING")throw fail(409,"Đơn không ở trạng thái chờ duyệt");
    const items=await new sql.Request(tx).input("o",sql.Int,id)
      .query("SELECT i.BookId,i.Quantity,b.AvailableQuantity,b.IsActive FROM RentalOrderItems i JOIN Books b WITH(UPDLOCK,HOLDLOCK) ON b.BookId=i.BookId WHERE i.OrderId=@o ORDER BY i.BookId");
    for(const b of items.recordset)if(!b.IsActive||b.AvailableQuantity<b.Quantity)throw fail(409,`Sách ${b.BookId} không đủ số lượng`);
    for(const b of items.recordset)await new sql.Request(tx).input("id",sql.Int,b.BookId).input("q",sql.Int,b.Quantity)
      .query("UPDATE Books SET AvailableQuantity=AvailableQuantity-@q WHERE BookId=@id");
    await new sql.Request(tx).input("o",sql.Int,id).input("emp",sql.VarChar(8),req.user.Role==="EMPLOYEE"?req.user.UserId:null)
      .query("UPDATE RentalOrders SET Status='APPROVED',ApprovedBy=@emp,ApprovedAt=SYSUTCDATETIME() WHERE OrderId=@o");
    await notification(new sql.Request(tx),o.recordset[0].CustomerId,"Đơn thuê đã được duyệt",`Đơn #${id} đã được duyệt. Vui lòng liên hệ thư viện để nhận sách.`,id);
    await tx.commit();res.json({success:true,status:"APPROVED"});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));
app.post("/api/staff/orders/:id/reject",...staff,asyncRoute(async(req,res)=>{
  const tx=new sql.Transaction(pool);await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try{
    const id=intParam(req.params.id);
    const r=await new sql.Request(tx).input("o",sql.Int,id)
      .query("UPDATE RentalOrders SET Status='REJECTED' OUTPUT INSERTED.CustomerId,INSERTED.DiscountId WHERE OrderId=@o AND Status='PENDING'");
    if(!r.recordset.length)throw fail(409,"Chỉ từ chối được đơn đang chờ duyệt");
    const d=r.recordset[0].DiscountId;
    if(d)await new sql.Request(tx).input("d",sql.Int,d).query("UPDATE DiscountCodes SET UsedCount=UsedCount-1 WHERE DiscountId=@d AND UsedCount>0");
    await notification(new sql.Request(tx),r.recordset[0].CustomerId,"Đơn thuê bị từ chối",`Đơn #${id} chưa được chấp nhận. ${asText(req.body?.reason,300)}`,id);
    await tx.commit();res.json({success:true,status:"REJECTED"});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));
app.post("/api/staff/orders/:id/activate",...staff,asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id);
  const r=await pool.request().input("o",sql.Int,id).query(`UPDATE RentalOrders
    SET Status='ACTIVE',StartDate=SYSUTCDATETIME(),DueDate=DATEADD(DAY,RentalDays,SYSUTCDATETIME())
    OUTPUT INSERTED.CustomerId WHERE OrderId=@o AND Status='APPROVED'`);
  if(!r.recordset.length)throw fail(409,"Đơn chưa được duyệt hoặc đã nhận sách");
  await notification(pool.request(),r.recordset[0].CustomerId,"Đã bàn giao sách",`Đơn #${id} đã bắt đầu tính ngày thuê.`,id);
  res.json({success:true,status:"ACTIVE"});
}));
app.post("/api/staff/orders/:id/return",requireAuth,only("EMPLOYEE"),asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id);
  const tx=new sql.Transaction(pool);await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try{
    const o=await new sql.Request(tx).input("id",sql.Int,id)
      .query("SELECT Status,CustomerId FROM RentalOrders WITH(UPDLOCK,HOLDLOCK) WHERE OrderId=@id");
    if(!o.recordset.length||!["ACTIVE","OVERDUE"].includes(o.recordset[0].Status))throw fail(409,"Đơn chưa được bàn giao hoặc đã trả xong");
    const items=await new sql.Request(tx).input("id",sql.Int,id).query(`SELECT i.OrderItemId,i.BookId,i.Quantity,ISNULL((SELECT SUM(r.ReturnedQuantity) FROM ReturnRecords r WHERE r.OrderItemId=i.OrderItemId),0) AS Returned
      FROM RentalOrderItems i WHERE i.OrderId=@id ORDER BY i.OrderItemId`);
    for(const item of items.recordset){
      const remaining=item.Quantity-item.Returned;
      if(remaining<=0)continue;
      await new sql.Request(tx).input("item",sql.Int,item.OrderItemId).input("u",sql.VarChar(8),req.user.UserId)
        .input("q",sql.Int,remaining).query("INSERT INTO ReturnRecords(OrderItemId,EmployeeId,ReturnedQuantity,BookCondition) VALUES(@item,@u,@q,'GOOD')");
      await new sql.Request(tx).input("id",sql.Int,item.BookId).input("q",sql.Int,remaining)
        .query("UPDATE Books SET AvailableQuantity=AvailableQuantity+@q WHERE BookId=@id");
    }
    await new sql.Request(tx).input("id",sql.Int,id)
      .query("UPDATE RentalOrders SET Status='RETURNED',CompletedAt=SYSUTCDATETIME() WHERE OrderId=@id");
    await notification(new sql.Request(tx),o.recordset[0].CustomerId,"Trả sách thành công",`Đơn #${id} đã hoàn thành.`,id);
    await tx.commit();res.json({success:true,status:"RETURNED"});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));
app.post("/api/admin/users",requireAuth,only("ADMIN"),asyncRoute(async(req,res)=>{
  const role=asText(req.body?.role,20);
  if(!["EMPLOYEE","ADMIN"].includes(role))throw fail(400,"Vai trò không hợp lệ");
  const name=requireText(req.body?.fullName,100,"Họ tên");const email=cleanEmail(req.body?.email);
  const pw=String(req.body?.password||"");
  if(pw.length<8||pw.length>72)throw fail(400,"Mật khẩu phải từ 8 đến 72 ký tự");
  const r=await pool.request().input("FullName",sql.NVarChar(100),name).input("Email",sql.NVarChar(254),email)
    .input("PasswordHash",sql.NVarChar(255),await bcrypt.hash(pw,12)).input("Role",sql.VarChar(20),role)
    .input("Position",sql.NVarChar(100),asText(req.body?.position,100)||null)
    .output("UserId",sql.VarChar(8)).execute("TaoTaiKhoan");
  res.status(201).json({success:true,userId:r.output.UserId});
}));
app.post("/api/admin/books",requireAuth,only("ADMIN"),asyncRoute(async(req,res)=>{
  const title=requireText(req.body?.title,200,"Tên sách"),author=requireText(req.body?.author,150,"Tác giả");
  const cat=Number(req.body?.categoryId),price=Number(req.body?.rentalPricePerDay),deposit=Number(req.body?.depositAmount||0),qty=Number(req.body?.totalQuantity);
  if(!isInt(cat,1,100000)||!isInt(price,1,10000000)||!isInt(deposit,0,100000000)||!isInt(qty,0,100000))throw fail(400,"Dữ liệu sách không hợp lệ");
  const cover=asText(req.body?.coverUrl,500);
  if(asText(req.body?.description,2000).length>2000||cover.length>500)throw fail(400,"Mô tả hoặc đường dẫn ảnh quá dài");
  if(cover && !/^\/img\/[\w.-]+\.(jpe?g|png|webp)$/i.test(cover))throw fail(400,"Ảnh phải nằm trong thư mục /img");
  if(cover&&!fs.existsSync(path.join(imageDirectory,path.basename(cover))))throw fail(400,"Ảnh chưa có trong thư mục IMG");
  const category=await pool.request().input("cat",sql.Int,cat).query("SELECT CategoryId FROM Categories WHERE CategoryId=@cat");
  if(!category.recordset.length)throw fail(400,"Danh mục không tồn tại");
  const r=await pool.request().input("cat",sql.Int,cat).input("title",sql.NVarChar(200),title).input("author",sql.NVarChar(150),author)
    .input("description",sql.NVarChar(2000),asText(req.body?.description,2000)||null)
    .input("cover",sql.NVarChar(500),cover||null).input("price",sql.Int,price).input("deposit",sql.Int,deposit).input("qty",sql.Int,qty)
    .query("INSERT INTO Books(CategoryId,Title,Author,Description,CoverUrl,RentalPricePerDay,DepositAmount,TotalQuantity,AvailableQuantity) OUTPUT INSERTED.BookId VALUES(@cat,@title,@author,@description,@cover,@price,@deposit,@qty,@qty)");
  res.status(201).json({success:true,bookId:r.recordset[0].BookId});
}));
app.patch("/api/admin/books/:id",requireAuth,only("ADMIN"),asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id);
  const title=requireText(req.body?.title,200,"Tên sách");
  const author=requireText(req.body?.author,150,"Tác giả");
  const price=Number(req.body?.rentalPricePerDay),deposit=Number(req.body?.depositAmount);
  if(!isInt(price,1,10000000)||!isInt(deposit,0,100000000))throw fail(400,"Giá không hợp lệ");
  const r=await pool.request().input("id",sql.Int,id).input("title",sql.NVarChar(200),title)
    .input("author",sql.NVarChar(150),author).input("price",sql.Int,price).input("deposit",sql.Int,deposit)
    .query("UPDATE Books SET Title=@title,Author=@author,RentalPricePerDay=@price,DepositAmount=@deposit WHERE BookId=@id");
  res.json({success:true,updated:r.rowsAffected[0]===1});
}));


// Manual payments: records are marked paid only by staff after actual offline verification.
app.get("/api/staff/payments",...staff,asyncRoute(async(_req,res)=>{
  const r=await pool.request().query("SELECT TOP (200) p.PaymentId,p.OrderId,p.PaymentType,p.PaymentMethod,p.Amount,p.Status,p.CreatedAt,COALESCE(o.GuestName,u.FullName) AS FullName FROM Payments p JOIN RentalOrders o ON o.OrderId=p.OrderId LEFT JOIN Users u ON u.UserId=o.CustomerId ORDER BY p.CreatedAt DESC");
  res.json({success:true,payments:r.recordset});
}));
app.post("/api/staff/payments/:id/confirm",...staff,asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id);
  const r=await pool.request().input("id",sql.Int,id).input("u",sql.VarChar(8),req.user.Role==="EMPLOYEE"?req.user.UserId:null)
    .query("UPDATE Payments SET Status='PAID',ProcessedBy=@u,PaidAt=SYSUTCDATETIME() OUTPUT INSERTED.OrderId WHERE PaymentId=@id AND Status='PENDING'");
  if(!r.recordset.length)throw fail(409,"Thanh toán không ở trạng thái chờ xác nhận");
  res.json({success:true,orderId:r.recordset[0].OrderId});
}));
app.get("/api/staff/tickets",...staff,asyncRoute(async(_req,res)=>{
  const r=await pool.request().query("SELECT TOP (200) t.*,u.FullName AS CustomerName FROM SupportTickets t JOIN Users u ON u.UserId=t.CustomerId ORDER BY t.CreatedAt DESC");
  res.json({success:true,tickets:r.recordset});
}));
app.post("/api/staff/tickets/:id/resolve",...staff,asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id);
  const r=await pool.request().input("id",sql.Int,id).input("u",sql.VarChar(8),req.user.Role==="EMPLOYEE"?req.user.UserId:null)
    .query("UPDATE SupportTickets SET Status='RESOLVED',EmployeeId=@u,ResolvedAt=SYSUTCDATETIME() OUTPUT INSERTED.CustomerId WHERE TicketId=@id AND Status IN('OPEN','IN_PROGRESS')");
  if(!r.recordset.length)throw fail(409,"Yêu cầu không tồn tại hoặc đã xử lý");
  await notification(pool.request(),r.recordset[0].CustomerId,"Yêu cầu hỗ trợ đã xử lý",`Yêu cầu hỗ trợ #${id} đã được tiếp nhận và đánh dấu hoàn thành.`);
  res.json({success:true});
}));
app.get("/api/admin/summary",requireAuth,only("ADMIN"),asyncRoute(async(_req,res)=>{
  const r=await pool.request().query(`SELECT
    (SELECT COUNT(*) FROM Users WHERE Role='CUSTOMER') AS Customers,
    (SELECT COUNT(*) FROM Books WHERE IsActive=1) AS Books,
    (SELECT COUNT(*) FROM RentalOrders WHERE Status='PENDING') AS PendingOrders,
    (SELECT COUNT(*) FROM RentalOrders) AS Orders,
    (SELECT COUNT(*) FROM SupportTickets WHERE Status='OPEN') AS OpenTickets`);
  res.json({success:true,summary:r.recordset[0]});
}));

// Admin integration: shared database, protected by active ADMIN authentication.
const adminOnly = [requireAuth, only("ADMIN")];
app.get("/api/admin/workspace", ...adminOnly, asyncRoute(async (_req,res) => {
  const [books,categories,people,summary,revenue] = await Promise.all([
    pool.request().query(bookQuery("b.IsActive=1")+" ORDER BY b.BookId"),
    pool.request().query("SELECT CategoryId,CategoryName FROM Categories ORDER BY CategoryId"),
    pool.request().query(`SELECT u.UserId,u.FullName,u.Email,u.Phone,u.Role,u.IsActive,
      CASE WHEN u.Role='EMPLOYEE' THEN ep.Position ELSE cp.Address END AS Detail
      FROM Users u LEFT JOIN EmployeeProfiles ep ON ep.UserId=u.UserId
      LEFT JOIN CustomerProfiles cp ON cp.UserId=u.UserId
      WHERE u.Role IN ('CUSTOMER','EMPLOYEE') ORDER BY u.UserId`),
    pool.request().query(`SELECT COUNT(*) AS Orders,
      COALESCE(SUM(CASE WHEN Status='PENDING' THEN 1 ELSE 0 END),0) AS PendingOrders FROM RentalOrders`),
    pool.request().query(`DECLARE @now DATE=CONVERT(DATE,DATEADD(HOUR,7,SYSUTCDATETIME()));
      DECLARE @month DATE=DATEFROMPARTS(YEAR(@now),MONTH(@now),1);
      DECLARE @year DATE=DATEFROMPARTS(YEAR(@now),1,1);
      SELECT v.Period, COALESCE(SUM(CONVERT(BIGINT,p.Amount)),0) AS Revenue, COUNT(p.PaymentId) AS PaidCount
      FROM (VALUES (0,@month,DATEADD(MONTH,1,@month)),
                   (1,DATEADD(MONTH,-1,@month),@month),
                   (2,@year,DATEADD(YEAR,1,@year))) v(Period,StartDate,EndDate)
      LEFT JOIN Payments p ON p.Status='PAID' AND p.PaymentType IN ('RENT','FINE')
        AND p.PaidAt>=DATEADD(HOUR,-7,CONVERT(DATETIME2,v.StartDate))
        AND p.PaidAt<DATEADD(HOUR,-7,CONVERT(DATETIME2,v.EndDate))
      GROUP BY v.Period ORDER BY v.Period`)
  ]);
  res.json({success:true,books:books.recordset,categories:categories.recordset,
    people:people.recordset,summary:summary.recordset[0],revenue:revenue.recordset});
}));
// Audit counter rentals. Filter before TOP so older orders for a selected employee remain searchable.
app.get('/api/admin/counter-orders',...adminOnly,asyncRoute(async(req,res)=>{
  const employeeId=asText(req.query.employeeId,8).toUpperCase();
  if(employeeId && !/^NV[0-9]{6}$/.test(employeeId)) throw fail(400,'Mã nhân viên không hợp lệ');
  const q=await pool.request().input('emp',sql.VarChar(8),employeeId||null).query(`SELECT TOP (200) o.OrderId,o.CustomerId,o.GuestName,o.GuestPhone,o.CreatedBy,o.CreatedAt,o.Status,o.RentalTotal,o.DepositTotal,
    COALESCE(o.GuestName,c.FullName) AS CustomerName,COALESCE(o.GuestPhone,c.Phone) AS CustomerPhone,e.FullName AS EmployeeName
    FROM RentalOrders o LEFT JOIN Users c ON c.UserId=o.CustomerId LEFT JOIN Users e ON e.UserId=o.CreatedBy
    WHERE o.OrderSource='COUNTER' AND (@emp IS NULL OR o.CreatedBy=@emp) ORDER BY o.CreatedAt DESC,o.OrderId DESC`);
  res.json({success:true,orders:q.recordset});
}));
// Full edit for the admin screen; retain the existing PATCH route for other clients.
app.put("/api/admin/books/:id", ...adminOnly, asyncRoute(async (req,res) => {
  const id=intParam(req.params.id), b=req.body||{};
  const title=requireText(b.title,200,"Tên sách"),author=requireText(b.author,150,"Tác giả");
  const cat=Number(b.categoryId),price=Number(b.rentalPricePerDay),deposit=Number(b.depositAmount),qty=Number(b.totalQuantity);
  if(!isInt(cat,1,100000)||!isInt(price,1,10000000)||!isInt(deposit,0,100000000)||!isInt(qty,0,100000))throw fail(400,"Giá, danh mục hoặc số lượng không hợp lệ");
  const cover=asText(b.coverUrl,500),description=asText(b.description,2000);
  if(description.length>2000||cover.length>500||(cover&&!/^\/img\/[\w.-]+\.(jpe?g|png|webp)$/i.test(cover)))throw fail(400,"Mô tả hoặc đường dẫn ảnh không hợp lệ");
  if(cover&&!fs.existsSync(path.join(imageDirectory,path.basename(cover))))throw fail(400,"Ảnh chưa có trong thư mục IMG");
  const r=await pool.request().input("id",sql.Int,id).input("cat",sql.Int,cat)
    .input("title",sql.NVarChar(200),title).input("author",sql.NVarChar(150),author)
    .input("price",sql.Int,price).input("deposit",sql.Int,deposit).input("qty",sql.Int,qty)
    .input("cover",sql.NVarChar(500),cover||null).input("description",sql.NVarChar(2000),description||null)
    .query(`UPDATE Books SET CategoryId=@cat,Title=@title,Author=@author,RentalPricePerDay=@price,
      DepositAmount=@deposit,AvailableQuantity=@qty-(TotalQuantity-AvailableQuantity),TotalQuantity=@qty,
      CoverUrl=@cover,Description=@description WHERE BookId=@id AND IsActive=1
      AND @qty>=TotalQuantity-AvailableQuantity AND EXISTS(SELECT 1 FROM Categories WHERE CategoryId=@cat)`);
  if(r.rowsAffected[0]!==1)throw fail(409,"Sách/danh mục không tồn tại hoặc số lượng mới nhỏ hơn số đang được thuê/giữ");
  res.json({success:true});
}));
app.delete("/api/admin/books/:id", ...adminOnly, asyncRoute(async (req,res) => {
  const id=intParam(req.params.id);
  const r=await pool.request().input("id",sql.Int,id).query(`UPDATE Books SET IsActive=0
    WHERE BookId=@id AND IsActive=1 AND TotalQuantity=AvailableQuantity
    AND NOT EXISTS(SELECT 1 FROM RentalOrderItems i JOIN RentalOrders o ON o.OrderId=i.OrderId
      WHERE i.BookId=@id AND o.Status IN ('PENDING','APPROVED','ACTIVE','OVERDUE'))`);
  if(r.rowsAffected[0]!==1)throw fail(409,"Không thể ẩn sách: không tồn tại hoặc còn đơn thuê chưa kết thúc");
  res.json({success:true});
}));
function adminPerson(body,creating){
  const b=body||{},role=b.role;
  if(!["CUSTOMER","EMPLOYEE"].includes(role))throw fail(400,"Vai trò không hợp lệ");
  const fullName=requireText(b.fullName,100,"Họ tên"),email=cleanEmail(b.email),phone=asText(b.phone,15),detail=asText(b.detail,role==="EMPLOYEE"?100:300);
  if(!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email))throw fail(400,"Email không hợp lệ");
  if(phone&&!/^\d{10,11}$/.test(phone))throw fail(400,"Số điện thoại không hợp lệ");
  if(detail.length>(role==="EMPLOYEE"?100:300))throw fail(400,"Thông tin quá dài");
  const password=creating?String(b.password||""):"";
  if(creating&&(password.length<8||Buffer.byteLength(password,"utf8")>72))throw fail(400,"Mật khẩu từ 8 ký tự, tối đa 72 byte UTF-8");
  return {role,fullName,email,phone,detail,password};
}
app.post("/api/admin/people", ...adminOnly, asyncRoute(async(req,res)=>{
  const p=adminPerson(req.body,true);
  const r=await pool.request().input("FullName",sql.NVarChar(100),p.fullName).input("Email",sql.NVarChar(254),p.email)
    .input("PasswordHash",sql.NVarChar(255),await bcrypt.hash(p.password,12)).input("Role",sql.VarChar(20),p.role)
    .input("Phone",sql.VarChar(15),p.phone||null).input("Address",sql.NVarChar(300),p.role==="CUSTOMER"?p.detail||null:null)
    .input("Position",sql.NVarChar(100),p.role==="EMPLOYEE"?p.detail||"Nhân viên":null)
    .output("UserId",sql.VarChar(8)).execute("TaoTaiKhoan");
  res.status(201).json({success:true,userId:r.output.UserId});
}));
app.put("/api/admin/people/:id", ...adminOnly, asyncRoute(async(req,res)=>{
  const id=req.params.id,p=adminPerson(req.body,false);
  if(!/^(KH|NV)\d{6}$/.test(id))throw fail(400,"Mã tài khoản không hợp lệ");
  const tx=new sql.Transaction(pool);await tx.begin();
  try{
    const r=await new sql.Request(tx).input("id",sql.VarChar(8),id).input("role",sql.VarChar(20),p.role)
      .input("name",sql.NVarChar(100),p.fullName).input("email",sql.NVarChar(254),p.email).input("phone",sql.VarChar(15),p.phone||null)
      .query("UPDATE Users SET FullName=@name,Email=@email,Phone=@phone WHERE UserId=@id AND Role=@role");
    if(r.rowsAffected[0]!==1)throw fail(404,"Không tìm thấy tài khoản");
    const profile=await new sql.Request(tx).input("id",sql.VarChar(8),id).input("detail",sql.NVarChar(p.role==="EMPLOYEE"?100:300),p.role==="EMPLOYEE"?p.detail||"Nhân viên":p.detail||null)
      .query(p.role==="EMPLOYEE"?"UPDATE EmployeeProfiles SET Position=@detail WHERE UserId=@id":"UPDATE CustomerProfiles SET Address=@detail WHERE UserId=@id");
    if(profile.rowsAffected[0]!==1)throw fail(409,"Thiếu hồ sơ tài khoản");
    await tx.commit();res.json({success:true});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));
// Account management: only CUSTOMER / EMPLOYEE, never another ADMIN.
function managedUserId(value) {
  if (!/^(KH|NV)\d{6}$/.test(value)) throw fail(400, "Mã tài khoản không hợp lệ");
  return value;
}
async function setPersonActive(id, active) {
  const result = await pool.request().input("id",sql.VarChar(8),id)
    .input("active",sql.Bit,active).query(`UPDATE Users SET IsActive=@active
      WHERE UserId=@id AND Role IN ('CUSTOMER','EMPLOYEE')
      AND (@active=1 OR NOT EXISTS(SELECT 1 FROM RentalOrders WHERE CustomerId=@id AND Status IN ('PENDING','APPROVED','ACTIVE','OVERDUE')))`);
  if (result.rowsAffected[0] !== 1) throw fail(409,"Tài khoản không tồn tại hoặc còn đơn thuê chưa kết thúc");
}
app.put("/api/admin/people/:id/status", ...adminOnly, asyncRoute(async(req,res)=>{
  const id = managedUserId(req.params.id);
  if (typeof req.body?.isActive !== "boolean") throw fail(400,"Trạng thái không hợp lệ");
  await setPersonActive(id, req.body.isActive);
  res.json({success:true,message:req.body.isActive ? "Đã mở khóa tài khoản" : "Đã khóa tài khoản"});
}));
// Keep the previous DELETE endpoint as a soft-lock alias for existing clients.
app.delete("/api/admin/people/:id", ...adminOnly, asyncRoute(async(req,res)=>{
  await setPersonActive(managedUserId(req.params.id), false);
  res.json({success:true});
}));
app.put("/api/admin/people/:id/password", ...adminOnly, asyncRoute(async(req,res)=>{
  const id = managedUserId(req.params.id);
  const password = checkedPassword(req.body?.newPassword);
  const hash = await bcrypt.hash(password,12);
  const result = await pool.request().input("id",sql.VarChar(8),id)
    .input("hash",sql.NVarChar(255),hash)
    .query("UPDATE Users SET PasswordHash=@hash WHERE UserId=@id AND Role IN ('CUSTOMER','EMPLOYEE')");
  if (result.rowsAffected[0] !== 1) throw fail(404,"Không tìm thấy tài khoản");
  res.json({success:true,message:"Đã đặt lại mật khẩu. Các phiên đăng nhập cũ không còn hợp lệ"});
}));

// Employee app integration. The same database and credentials are used by all apps.
const employeeOnly = [requireAuth, only("EMPLOYEE")];
app.get('/api/staff/workspace', ...employeeOnly, asyncRoute(async(req,res)=>{
  const orders=(await pool.request().query(`SELECT TOP (200) o.*,COALESCE(o.GuestName,u.FullName) AS CustomerName,COALESCE(o.GuestPhone,u.Phone) AS CustomerPhone,cp.Address,creator.FullName AS CreatedByName,
    CASE WHEN o.DueDate IS NULL THEN 0 ELSE CASE WHEN DATEDIFF(DAY,DATEADD(HOUR,7,o.DueDate),DATEADD(HOUR,7,COALESCE(o.CompletedAt,SYSUTCDATETIME())))>0 THEN DATEDIFF(DAY,DATEADD(HOUR,7,o.DueDate),DATEADD(HOUR,7,COALESCE(o.CompletedAt,SYSUTCDATETIME()))) ELSE 0 END END AS OverdueDays,
    ISNULL((SELECT SUM(p.Amount) FROM Payments p WHERE p.OrderId=o.OrderId AND p.PaymentType='DEPOSIT' AND p.Status='PAID'),0) AS PaidDeposit,
    ISNULL((SELECT SUM(p.Amount) FROM Payments p WHERE p.OrderId=o.OrderId AND p.PaymentType IN ('RENT','DEPOSIT') AND p.Status='PAID'),0) AS PaidAmount
    FROM RentalOrders o LEFT JOIN Users u ON u.UserId=o.CustomerId LEFT JOIN CustomerProfiles cp ON cp.UserId=o.CustomerId LEFT JOIN Users creator ON creator.UserId=o.CreatedBy
    ORDER BY CASE WHEN o.Status IN ('PENDING','APPROVED','ACTIVE','OVERDUE') THEN 0 ELSE 1 END,o.CreatedAt DESC,o.OrderId DESC`)).recordset;
  const items=(await pool.request().query(`SELECT i.*,b.Title,b.Author,b.ISBN,b.AvailableQuantity FROM RentalOrderItems i JOIN Books b ON b.BookId=i.BookId
    JOIN (SELECT TOP (200) OrderId FROM RentalOrders ORDER BY CASE WHEN Status IN ('PENDING','APPROVED','ACTIVE','OVERDUE') THEN 0 ELSE 1 END,CreatedAt DESC,OrderId DESC) o ON o.OrderId=i.OrderId`)).recordset;
  const customers=(await pool.request().query(`SELECT u.UserId,u.FullName,u.Email,u.Phone,u.IsActive,
    (SELECT COUNT(*) FROM RentalOrders o WHERE o.CustomerId=u.UserId) AS TotalHistory,
    ISNULL((SELECT SUM(i.Quantity) FROM RentalOrders o JOIN RentalOrderItems i ON i.OrderId=o.OrderId WHERE o.CustomerId=u.UserId AND o.Status IN ('ACTIVE','OVERDUE')),0) AS ActiveBooks
    FROM Users u JOIN CustomerProfiles c ON c.UserId=u.UserId WHERE u.Role='CUSTOMER' ORDER BY u.FullName`)).recordset;
  const books=(await pool.request().query(bookQuery()+" ORDER BY b.BookId")).recordset;
  const payments=(await pool.request().query(`SELECT TOP (500) p.PaymentId,p.OrderId,p.PaymentType,p.Amount,p.Status,p.PaidAt,COALESCE(o.GuestName,u.FullName) AS CustomerName,o.Status AS OrderStatus,
    ISNULL((SELECT SUM(i.Quantity) FROM RentalOrderItems i WHERE i.OrderId=o.OrderId),0) AS BookCount
    FROM Payments p JOIN RentalOrders o ON o.OrderId=p.OrderId LEFT JOIN Users u ON u.UserId=o.CustomerId WHERE p.Status IN ('PAID','REFUNDED') ORDER BY p.PaidAt DESC,p.PaymentId DESC`)).recordset;
  res.json({success:true,orders,items,customers,books,payments});
}));
app.post('/api/staff/counter-orders', ...employeeOnly, asyncRoute(async(req,res)=>{
  const kind=req.body?.customerType ?? 'MEMBER';
  if(!['MEMBER','GUEST'].includes(kind)) throw fail(400,'Loại khách thuê không hợp lệ');
  const customerId=kind==='MEMBER'?requireText(req.body?.customerId,8,'Mã khách hàng').toUpperCase():null;
  const guestName=kind==='GUEST'?requireText(req.body?.guestName,100,'Họ tên khách thuê'):null;
  const guestPhone=kind==='GUEST'?requireText(req.body?.guestPhone,15,'Số điện thoại khách thuê'):null;
  if(kind==='GUEST' && (!/^\+?[0-9]{8,15}$/.test(guestPhone) || guestPhone.length>15 || req.body?.customerId)) throw fail(400,'Thông tin khách vãng lai không hợp lệ');
  const days=Number(req.body?.rentalDays), ids=req.body?.bookIds, method=req.body?.method;
  if(!isInt(days,1,30)||!Array.isArray(ids)||ids.length<1||ids.length>30||!['CASH','BANK_TRANSFER'].includes(method)) throw fail(400,'Thông tin thuê không hợp lệ');
  const bookIds=[...new Set(ids.map(intParam))].sort((a,b)=>a-b);
  if(bookIds.length!==ids.length) throw fail(400,'Mỗi sách chỉ chọn một lần');
  const expected=Number(req.body?.expectedTotal);
  const tx=new sql.Transaction(pool); await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try {
    if(customerId!==null){
      const c=await new sql.Request(tx).input('c',sql.VarChar(8),customerId).query("SELECT u.UserId FROM Users u JOIN CustomerProfiles cp ON cp.UserId=u.UserId WHERE u.UserId=@c AND u.IsActive=1 AND u.Role='CUSTOMER'");
      if(!c.recordset.length)throw fail(400,'Khách hàng không tồn tại hoặc đã khóa');
    }
    const books=[];
    for(const id of bookIds){
      const r=await new sql.Request(tx).input('b',sql.Int,id).query('SELECT BookId,RentalPricePerDay,DepositAmount,AvailableQuantity FROM Books WITH(UPDLOCK,HOLDLOCK) WHERE BookId=@b AND IsActive=1');
      if(!r.recordset.length||r.recordset[0].AvailableQuantity<1)throw fail(409,'Sách không còn đủ số lượng'); books.push(r.recordset[0]);
    }
    const rent=books.reduce((a,b)=>a+b.RentalPricePerDay*days,0), deposit=books.reduce((a,b)=>a+b.DepositAmount,0);
    if(expected!==rent+deposit)throw fail(409,'Giá sách đã thay đổi. Vui lòng tải lại dữ liệu');
    const o=await new sql.Request(tx).input('c',sql.VarChar(8),customerId).input('u',sql.VarChar(8),req.user.UserId).input('d',sql.Int,days).input('r',sql.Int,rent).input('p',sql.Int,deposit).input('m',sql.VarChar(20),method==='CASH'?'AT_COUNTER':'BANK_TRANSFER').input('gn',sql.NVarChar(100),guestName).input('gp',sql.VarChar(15),guestPhone).query(`INSERT INTO RentalOrders(CustomerId,ApprovedBy,CreatedBy,OrderSource,GuestName,GuestPhone,RentalDays,RentalTotal,DepositTotal,Status,PaymentMethod,ApprovedAt,StartDate,DueDate,Note)
      OUTPUT INSERTED.OrderId VALUES(@c,@u,@u,'COUNTER',@gn,@gp,@d,@r,@p,'ACTIVE',@m,SYSUTCDATETIME(),SYSUTCDATETIME(),DATEADD(DAY,@d,SYSUTCDATETIME()),N'Thuê tại quầy')`);
    const id=o.recordset[0].OrderId;
    for(const b of books){await new sql.Request(tx).input('o',sql.Int,id).input('b',sql.Int,b.BookId).input('r',sql.Int,b.RentalPricePerDay).input('p',sql.Int,b.DepositAmount).query('INSERT INTO RentalOrderItems(OrderId,BookId,Quantity,UnitDailyPrice,UnitDeposit) VALUES(@o,@b,1,@r,@p)');
      await new sql.Request(tx).input('b',sql.Int,b.BookId).query('UPDATE Books SET AvailableQuantity=AvailableQuantity-1 WHERE BookId=@b');}
    for(const [type,amount] of [['RENT',rent],['DEPOSIT',deposit]])if(amount>0) await staffPayment(tx,id,req.user.UserId,type,amount,method);
    await notification(new sql.Request(tx),customerId,'Đã thuê sách tại quầy',`Đơn #${id} đã bắt đầu tính ngày thuê.`,id);
    await tx.commit();res.status(201).json({success:true,orderId:id,createdBy:req.user.UserId});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));
async function staffPayment(tx,id,user,type,amount,method='CASH') {
  return new sql.Request(tx).input('o',sql.Int,id).input('u',sql.VarChar(8),user).input('t',sql.VarChar(20),type).input('m',sql.VarChar(20),method).input('a',sql.Int,amount).query("INSERT INTO Payments(OrderId,ProcessedBy,PaymentType,PaymentMethod,Amount,Status,PaidAt) VALUES(@o,@u,@t,@m,@a,'PAID',SYSUTCDATETIME())");
}
// Confirm actual receipt of payment and physical handover in one transaction.
app.post('/api/staff/orders/:id/handover-paid',...employeeOnly,asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id); if(req.body?.confirmed!==true)throw fail(400,'Cần xác nhận đã thu tiền và giao sách');
  const tx=new sql.Transaction(pool);await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try{
    const r=await new sql.Request(tx).input('o',sql.Int,id).query("SELECT CustomerId,Status,RentalTotal,DepositTotal,DiscountAmount FROM RentalOrders WITH(UPDLOCK,HOLDLOCK) WHERE OrderId=@o");
    if(r.recordset[0]?.Status!=='APPROVED')throw fail(409,'Đơn chưa sẵn sàng giao');
    const o=r.recordset[0];
    const pay=(await new sql.Request(tx).input('o',sql.Int,id).query("SELECT Amount,PaymentType,Status FROM Payments WITH(UPDLOCK,HOLDLOCK) WHERE OrderId=@o AND PaymentType IN ('RENT','DEPOSIT')")).recordset;
    const due=pay.filter(p=>p.Status==='PENDING').reduce((sum,p)=>sum+p.Amount,0);
    const total=pay.filter(p=>['PAID','PENDING'].includes(p.Status)).reduce((sum,p)=>sum+p.Amount,0);
    if(total!==o.RentalTotal+o.DepositTotal-o.DiscountAmount||due!==Number(req.body?.expectedDue))throw fail(409,'Số tiền thanh toán thay đổi hoặc không khớp. Tải lại đơn');
    await new sql.Request(tx).input('o',sql.Int,id).input('u',sql.VarChar(8),req.user.UserId).query("UPDATE Payments SET Status='PAID',ProcessedBy=@u,PaidAt=SYSUTCDATETIME() WHERE OrderId=@o AND Status='PENDING' AND PaymentType IN ('RENT','DEPOSIT')");
    await new sql.Request(tx).input('o',sql.Int,id).query("UPDATE RentalOrders SET Status='ACTIVE',StartDate=SYSUTCDATETIME(),DueDate=DATEADD(DAY,RentalDays,SYSUTCDATETIME()) WHERE OrderId=@o");
    await notification(new sql.Request(tx),r.recordset[0].CustomerId,'Đã bàn giao sách',`Đơn #${id} đã bắt đầu tính ngày thuê.`,id);
    await tx.commit();res.json({success:true});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));
// All remaining books of an order are returned together. Fees apply once per order.
app.post('/api/staff/orders/:id/settle-return',...employeeOnly,asyncRoute(async(req,res)=>{
  const id=intParam(req.params.id), condition=Number(req.body?.condition), note=asText(req.body?.note,500);
  if(!isInt(condition,0,2)||note.length>500)throw fail(400,'Tình trạng sách không hợp lệ');
  const tx=new sql.Transaction(pool);await tx.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);
  try{
    const r=await new sql.Request(tx).input('o',sql.Int,id).query(`SELECT CustomerId,Status,CASE WHEN DATEDIFF(DAY,DATEADD(HOUR,7,DueDate),DATEADD(HOUR,7,SYSUTCDATETIME()))>0 THEN DATEDIFF(DAY,DATEADD(HOUR,7,DueDate),DATEADD(HOUR,7,SYSUTCDATETIME())) ELSE 0 END AS LateDays,
      ISNULL((SELECT SUM(Amount) FROM Payments WHERE OrderId=@o AND PaymentType='DEPOSIT' AND Status='PAID'),0) AS PaidDeposit FROM RentalOrders WITH(UPDLOCK,HOLDLOCK) WHERE OrderId=@o`);
    const o=r.recordset[0];if(!o||!['ACTIVE','OVERDUE'].includes(o.Status))throw fail(409,'Đơn không ở trạng thái đang thuê');
    const late=o.LateDays*5000, damage=[0,15000,20000][condition], fine=late+damage, refund=Math.max(0,o.PaidDeposit-fine), extra=Math.max(0,fine-o.PaidDeposit);
    if(Number(req.body?.expectedFine)!==fine||Number(req.body?.expectedRefund)!==refund)throw fail(409,'Phí đã thay đổi. Hãy tải lại và xác nhận');
    const items=(await new sql.Request(tx).input('o',sql.Int,id).query(`SELECT i.OrderItemId,i.BookId,i.Quantity-ISNULL((SELECT SUM(ReturnedQuantity) FROM ReturnRecords WHERE OrderItemId=i.OrderItemId),0) AS Remaining FROM RentalOrderItems i WHERE i.OrderId=@o ORDER BY i.OrderItemId`)).recordset.filter(x=>x.Remaining>0);
    if(!items.length)throw fail(409,'Không có sách cần trả');
    for(const [idx,i] of items.entries()){
      await new sql.Request(tx).input('i',sql.Int,i.OrderItemId).input('u',sql.VarChar(8),req.user.UserId).input('q',sql.Int,i.Remaining).input('c',sql.VarChar(20),condition===0?'GOOD':'DAMAGED').input('l',sql.Int,idx===0?late:0).input('d',sql.Int,idx===0?damage:0).input('n',sql.NVarChar(500),note||null).query('INSERT INTO ReturnRecords(OrderItemId,EmployeeId,ReturnedQuantity,BookCondition,LateFee,DamageFee,Note) VALUES(@i,@u,@q,@c,@l,@d,@n)');
      // Damaged books are not made available until inspected by the library.
      if(condition===0)await new sql.Request(tx).input('b',sql.Int,i.BookId).input('q',sql.Int,i.Remaining).query('UPDATE Books SET AvailableQuantity=AvailableQuantity+@q WHERE BookId=@b');
    }
    if(fine>0)await staffPayment(tx,id,req.user.UserId,'FINE',fine);
    if(refund>0)await staffPayment(tx,id,req.user.UserId,'DEPOSIT_REFUND',refund);
    await new sql.Request(tx).input('o',sql.Int,id).query("UPDATE RentalOrders SET Status='RETURNED',CompletedAt=SYSUTCDATETIME() WHERE OrderId=@o");
    await notification(new sql.Request(tx),o.CustomerId,'Trả sách thành công',`Đơn #${id}: phí ${fine} đ, hoàn cọc ${refund} đ, thu thêm ${extra} đ.`,id);
    await tx.commit();res.json({success:true,fine,refund,extra});
  }catch(e){try{await tx.rollback()}catch(_){}throw e;}
}));

app.use((err,req,res,_next)=>{
  const code=err.status || (err.number===2627||err.number===2601?409:500);
  if(code>=500)console.error(`[${req.method} ${req.path}]`,err);
  const message=code===500?"Lỗi máy chủ. Vui lòng thử lại.":code===409 && !err.status?"Dữ liệu đã tồn tại (email hoặc mã trùng).":err.message;
  res.status(code).json({success:false,message});
});
async function startServer(){
  if(!SECRET||SECRET.length<32)throw Error("Thiếu JWT_SECRET (tối thiểu 32 ký tự) trong backend/.env");
  if(!dbConfig.user||!dbConfig.password)throw Error("Thiếu DB_USER hoặc DB_PASSWORD trong backend/.env");
  pool=await sql.connect(dbConfig);
  app.listen(PORT,HOST,()=>console.log(`Thư viện Lá Sách API: http://${HOST}:${PORT} | IMG: ${imageDirectory}`));
}
if(require.main===module)startServer().catch(e=>{console.error("Không thể khởi động:",e.message);process.exit(1)});
module.exports={app,startServer};
