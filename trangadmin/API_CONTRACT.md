# API contract for the Lá Sách admin app

The Android app talks to a REST API. It must not connect to SQL Server directly or ship database credentials.

## Development address

`app/src/main/res/values/strings.xml` sets `api_base_url` to `http://10.0.2.2:8080/api/` for the Android emulator. Change it to the reachable API host for a device or deployment. Production must use HTTPS.

## Login

`POST /auth/login`

Request:

```json
{"email":"admin@example.com","password":"..."}
```

Response:

```json
{
  "accessToken":"...",
  "user":{"id":"AD000001","fullName":"Admin","email":"admin@example.com","role":"ADMIN"}
}
```

The app only accepts the `ADMIN` role. The API must verify the password hash and active account in `Users`; never return `PasswordHash`.

## Admin resources

Authenticated requests use `Authorization: Bearer <accessToken>`.

| Method | Route | SQL source |
| --- | --- | --- |
| GET / POST | `/admin/books` | `Books` joined to `Categories` |
| GET / PUT / DELETE | `/admin/books/{bookId}` | `Books`; validate quantity and rental price constraints |
| GET / POST | `/admin/employees` | `Users` + `EmployeeProfiles` |
| GET / PUT / DELETE | `/admin/employees/{userId}` | `Users` + `EmployeeProfiles` |
| GET / POST | `/admin/customers` | `Users` + `CustomerProfiles` |
| GET / PUT / DELETE | `/admin/customers/{userId}` | `Users` + `CustomerProfiles` |
| GET | `/admin/dashboard` | counts from books, profiles, orders and payments |
| GET | `/admin/reports/revenue?from=YYYY-MM-DD&to=YYYY-MM-DD` | paid `Payments` grouped by `PaidAt` |

New employee/customer accounts should call the SQL procedures `TaoTaiKhoan` or `DangKyKhachHang` from the backend. The backend hashes passwords before calling these procedures, restricts employee creation to admins, and uses a transaction for updates across `Users` and profile tables. Revenue is the sum of successful `Payments.Amount`, not order deposits or unpaid rental totals.

## Current implementation boundary

The Android login client and shared authenticated HTTP methods are implemented in `AdminApiClient.kt`. CRUD screens currently run against in-memory sample data so the UI can be reviewed before an API server exists. The provided SQL files contain no API server, admin credentials, rental orders or payment rows; real persistence, dashboard totals and revenue require the routes above and a configured SQL-backed backend.
