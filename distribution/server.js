// LifeRushLauncher static game-package distribution endpoint.
// Uses only Node.js built-ins. Put only files you are authorized to redistribute
// in PACKAGE_FILE. Place behind an HTTPS reverse proxy in production.
const http = require("http");
const fs = require("fs");
const path = require("path");
const crypto = require("crypto");

const port = Number(process.env.PORT || 8080);
const packageFile = path.resolve(process.env.PACKAGE_FILE || "./game-package.zip");
const baseUrl = (process.env.PUBLIC_HTTPS_BASE_URL || "").replace(/\/$/, "");
const version = process.env.PACKAGE_VERSION || "1";

function json(res, status, value) {
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Cache-Control": "no-store",
    "X-Content-Type-Options": "nosniff"
  });
  res.end(JSON.stringify(value));
}

function packageInfo() {
  if (process.env.ALLOW_REDISTRIBUTION !== "YES") {
    throw new Error("Redistribution permission has not been explicitly confirmed");
  }
  if (!baseUrl.startsWith("https://")) throw new Error("PUBLIC_HTTPS_BASE_URL must use HTTPS");
  const stat = fs.statSync(packageFile);
  if (!stat.isFile() || stat.size <= 0) throw new Error("Package file is missing or empty");
  const hash = crypto.createHash("sha256");
  const data = fs.readFileSync(packageFile);
  return { size: stat.size, sha256: hash.update(data).digest("hex") };
}

const server = http.createServer((req, res) => {
  if (req.method !== "GET") return json(res, 405, { error: "method_not_allowed" });
  if (req.url === "/health") {
    try {
      const info = packageInfo();
      return json(res, 200, { status: "ready", version, size: info.size });
    } catch (e) {
      return json(res, 503, { status: "not_configured", reason: e.message });
    }
  }
  if (req.url === "/manifest.json") {
    try {
      const info = packageInfo();
      return json(res, 200, {
        version,
        url: baseUrl + "/game-package.zip",
        size: info.size,
        sha256: info.sha256
      });
    } catch (e) {
      return json(res, 503, { error: "package_not_configured", reason: e.message });
    }
  }
  if (req.url === "/game-package.zip") {
    try {
      packageInfo();
      res.writeHead(200, {
        "Content-Type": "application/zip",
        "Content-Length": fs.statSync(packageFile).size,
        "Cache-Control": "public, max-age=300",
        "X-Content-Type-Options": "nosniff"
      });
      return fs.createReadStream(packageFile).pipe(res);
    } catch (e) {
      return json(res, 503, { error: "package_not_configured", reason: e.message });
    }
  }
  return json(res, 404, { error: "not_found" });
});

server.listen(port, "0.0.0.0", () => {
  process.stdout.write("LifeRush package server listening on " + port + "\n");
});
