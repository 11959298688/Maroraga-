#!/usr/bin/env python3
"""Mahoraga desktop bridge, exclusively localhost; no cloud, no persistent secrets."""
import argparse
import getpass
import json
import mimetypes
import sys
import threading
import webbrowser
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

ROOT = Path(__file__).resolve().parent
sys.path.insert(0, str(ROOT.parent / "tools"))
import local_engine

WEB = ROOT / "web"
HOST = "127.0.0.1"
PORT = 8765
ASSETS = {"/": "index.html", "/index.html": "index.html", "/app.js": "app.js", "/beta.js": "beta.js", "/workspace.js": "workspace.js",
          "/style.css": "style.css", "/manifest.webmanifest": "manifest.webmanifest",
          "/sw.js": "sw.js", "/icon-192.png": "icon-192.png", "/icon-512.png": "icon-512.png"}
BODY_LIMIT = 32 * 1024

class LocalServer(ThreadingHTTPServer):
    daemon_threads = True
    def __init__(self, token="", port=PORT, infer=local_engine.reply):
        super().__init__((HOST, port), Handler)
        self.token = token
        self.infer = infer
        self.slot = threading.Lock()
        self.origin = f"http://{HOST}:{self.server_port}"

class Handler(BaseHTTPRequestHandler):
    def log_message(self, *_):
        pass  # never log query strings, prompts, tokens or referers

    def send_bytes(self, status, content, mime):
        self.send_response(status)
        self.send_header("Content-Type", mime)
        self.send_header("Content-Length", str(len(content)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("Referrer-Policy", "no-referrer")
        self.send_header("X-Frame-Options", "DENY")
        self.send_header("Content-Security-Policy",
                         "default-src 'self'; script-src 'self'; style-src 'self'; "
                         "img-src 'self'; connect-src 'self'; object-src 'none'; "
                         "frame-ancestors 'none'; base-uri 'none'; form-action 'none'")
        self.end_headers()
        try:
            self.wfile.write(content)
        except (BrokenPipeError, ConnectionResetError):
            pass

    def json_response(self, status, obj):
        self.send_bytes(status, json.dumps(obj, ensure_ascii=False).encode("utf-8"), "application/json; charset=utf-8")

    def host_ok(self):
        return self.headers.get("Host") == f"{HOST}:{self.server.server_port}"

    def do_GET(self):
        if not self.host_ok():
            return self.json_response(403, {"error": "Host inválido."})
        if self.path == "/api/status":
            return self.json_response(200, {"protocol": "mahoraga-local-v1", "configured": bool(self.server.token),
                                            "model_verified": False})
        name = ASSETS.get(self.path)
        if not name:
            return self.json_response(404, {"error": "Não encontrado."})
        mime = {"manifest.webmanifest": "application/manifest+json", "app.js":"text/javascript", "beta.js":"text/javascript", "workspace.js":"text/javascript", "sw.js":"text/javascript"}.get(name)
        mime = mime or mimetypes.guess_type(name)[0] or "application/octet-stream"
        try:
            return self.send_bytes(200, (WEB / name).read_bytes(), mime)
        except OSError:
            return self.json_response(404, {"error": "Arquivo indisponível."})

    def do_POST(self):
        if not self.host_ok() or self.headers.get("Origin") != self.server.origin:
            return self.json_response(403, {"error": "Origem não autorizada."})
        if self.path != "/api/chat":
            return self.json_response(404, {"error": "Não encontrado."})
        if self.headers.get("Content-Type") != "application/json" or self.headers.get("Transfer-Encoding"):
            return self.json_response(415, {"error": "Formato não aceito."})
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if not 0 < length <= BODY_LIMIT:
                return self.json_response(413, {"error": "Pedido acima do limite ou vazio."})
            self.connection.settimeout(10)
            data = json.loads(self.rfile.read(length))
            if not isinstance(data, dict) or set(data) != {"text", "context", "approved"}:
                raise ValueError()
            text, context, approved = data["text"], data["context"], data["approved"]
            if not isinstance(text, str) or not isinstance(context, str) or approved is not True:
                raise ValueError()
        except (ValueError, TypeError, OSError, UnicodeError, RecursionError):
            return self.json_response(400, {"error": "Pedido inválido ou não autorizado."})
        if not self.server.token:
            return self.json_response(503, {"error": "Motor local não configurado. Reinicie o programa com o token."})
        try:
            local_engine.validate(text, context, self.server.token, approved)
        except local_engine.LocalError as exc:
            return self.json_response(400, {"error": str(exc)})
        if not self.server.slot.acquire(blocking=False):
            return self.json_response(429, {"error": "Motor local ocupado."})
        try:
            answer = self.server.infer(text, self.server.token, approved=True, context=context)
            if not isinstance(answer, str) or not answer.strip() or len(answer) > 16000 or local_engine.blocked(answer):
                return self.json_response(502, {"error": "Resposta inválida ou bloqueada."})
            self.json_response(200, {"text": answer, "source": "Serviço local; modelo não atestado"})
        except local_engine.LocalError as exc:
            self.json_response(502, {"error": str(exc)})
        except Exception:
            self.json_response(502, {"error": "Falha no motor local."})
        finally:
            self.server.slot.release()

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--offline", action="store_true", help="Interface sem motor generativo")
    parser.add_argument("--no-browser", action="store_true")
    args = parser.parse_args()
    token = "" if args.offline else getpass.getpass("Token do llama-server local (Enter: modo offline): ")
    if token and not local_engine.TOKEN.fullmatch(token):
        print("Token inválido. Nenhum servidor iniciado.")
        return 1
    try:
        with LocalServer(token) as server:
            print(f"Mahoraga: {server.origin}/")
            print("Somente neste computador. Ctrl+C para encerrar.")
            if not args.no_browser:
                webbrowser.open(server.origin + "/")
            server.serve_forever()
    except KeyboardInterrupt:
        return 0
    except OSError:
        print("Não foi possível iniciar a porta local 8765.")
        return 1

if __name__ == "__main__":
    raise SystemExit(main())

