import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.APP_PORT || process.env.DEFAULT_APP_PORT || 3000);
const HOST = '0.0.0.0';

const WEB_DIR = path.join(__dirname, 'web');
const DRAWABLE_DIR = path.join(__dirname, 'app', 'src', 'main', 'res', 'drawable');
const FONT_DIR = path.join(__dirname, 'app', 'src', 'main', 'res', 'font');

const APK_CANDIDATES = [
  path.join(__dirname, '.build-outputs', 'app-debug.apk'),
  path.join(__dirname, 'app', 'build', 'outputs', 'apk', 'debug', 'app-debug.apk')
];

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.mjs': 'application/javascript; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.png': 'image/png',
  '.svg': 'image/svg+xml',
  '.ttf': 'font/ttf',
  '.ico': 'image/x-icon',
  '.apk': 'application/vnd.android.package-archive'
};

function findBuiltApk() {
  for (const candidate of APK_CANDIDATES) {
    if (fs.existsSync(candidate)) {
      const stat = fs.statSync(candidate);
      if (stat.isFile() && stat.size > 0) {
        return { filePath: candidate, size: stat.size };
      }
    }
  }
  return null;
}

function sendFile(res, filePath, extraHeaders = {}) {
  const ext = path.extname(filePath).toLowerCase();
  const contentType = MIME_TYPES[ext] || 'application/octet-stream';
  try {
    const stat = fs.statSync(filePath);
    res.writeHead(200, {
      'Content-Type': contentType,
      'Content-Length': stat.size,
      'Cache-Control': ext === '.html' ? 'no-cache' : 'public, max-age=300',
      ...extraHeaders
    });
    fs.createReadStream(filePath).pipe(res);
  } catch {
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('Not found');
  }
}

function resolveSafePath(baseDir, relativeSubpath) {
  const normalized = path.normalize(relativeSubpath).replace(/^(\.\.[/\\])+/, '');
  const resolved = path.resolve(baseDir, normalized);
  if (!resolved.startsWith(path.resolve(baseDir))) {
    return null;
  }
  return resolved;
}

const server = http.createServer((req, res) => {
  const url = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
  const pathname = decodeURIComponent(url.pathname);

  if (pathname === '/api/health') {
    const apk = findBuiltApk();
    const payload = JSON.stringify({
      ok: true,
      app: 'نمو بلس',
      apkReady: Boolean(apk),
      apkSizeBytes: apk ? apk.size : 0
    });
    res.writeHead(200, {
      'Content-Type': 'application/json; charset=utf-8',
      'Cache-Control': 'no-cache'
    });
    res.end(payload);
    return;
  }

  if (pathname === '/download/nomo-plus-debug.apk') {
    const apk = findBuiltApk();
    if (!apk) {
      res.writeHead(404, { 'Content-Type': 'application/json; charset=utf-8' });
      res.end(JSON.stringify({ error: 'APK file not built yet' }));
      return;
    }
    sendFile(res, apk.filePath, {
      'Content-Disposition': 'attachment; filename="nomo-plus-debug.apk"',
      'Cache-Control': 'no-cache'
    });
    return;
  }

  if (pathname.startsWith('/assets/drawable/')) {
    const rel = pathname.slice('/assets/drawable/'.length);
    const safe = resolveSafePath(DRAWABLE_DIR, rel);
    if (safe && fs.existsSync(safe)) {
      sendFile(res, safe);
      return;
    }
  }

  if (pathname.startsWith('/assets/font/')) {
    const rel = pathname.slice('/assets/font/'.length);
    const safe = resolveSafePath(FONT_DIR, rel);
    if (safe && fs.existsSync(safe)) {
      sendFile(res, safe);
      return;
    }
  }

  if (pathname.startsWith('/web/')) {
    const rel = pathname.slice('/web/'.length);
    const safe = resolveSafePath(WEB_DIR, rel);
    if (safe && fs.existsSync(safe)) {
      sendFile(res, safe);
      return;
    }
  }

  if (pathname === '/favicon.ico') {
    res.writeHead(204);
    res.end();
    return;
  }

  // SPA fallback to web/index.html
  sendFile(res, path.join(WEB_DIR, 'index.html'));
});

server.listen(PORT, HOST, () => {
  console.log(`Nomo Plus dev server listening on http://${HOST}:${PORT}`);
});
