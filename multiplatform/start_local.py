"""CORE053: start an explicitly installed, hash-checked model on loopback."""
import argparse
import http.client
import json
import os
from pathlib import Path
import secrets
import socket
import subprocess
import tempfile
import time
import webbrowser

from server import LocalServer
import local_engine

ROOT = Path(__file__).resolve().parent.parent
MODEL_FILE = "qwen2.5-3b-instruct-q4_k_m.gguf"
MODEL_SHA = "626b4a6678b86442240e33df819e00132d3ba7dddfe1cdc4fbb18e0a9615c62d"
DEFAULT_RUNTIME = Path("C:/MahoragaAI") if os.name == "nt" else ROOT

def command(exe, model, key_file, gpu_layers=99, context_size=4096):
    return [str(exe), "-m", str(model), "--alias", "mahoraga",
            "--host", "127.0.0.1", "--port", "8080", "--api-key-file", str(key_file),
            "-c", str(context_size), "-ngl", str(gpu_layers), "-t", "6", "-np", "1", "--no-webui"]

def port_free(port):
    with socket.socket() as sock:
        if os.name == "nt":
            sock.setsockopt(socket.SOL_SOCKET, socket.SO_EXCLUSIVEADDRUSE, 1)
        try:
            sock.bind(("127.0.0.1", port))
            return True
        except OSError:
            return False

def healthy():
    conn = http.client.HTTPConnection("127.0.0.1", 8080, timeout=1)
    try:
        conn.request("GET", "/health")
        response = conn.getresponse()
        return response.status == 200 and json.loads(response.read(4097)).get("status") == "ok"
    except (OSError, http.client.HTTPException, ValueError, AttributeError):
        return False
    finally:
        conn.close()

def wait_ready(process, seconds=180):
    deadline = time.monotonic() + seconds
    while time.monotonic() < deadline:
        if process.poll() is not None:
            raise RuntimeError("llama-server encerrou antes de carregar. Confira CUDA/DLLs, driver e memoria; tente --gpu-layers 20 --context-size 2048.")
        if healthy() and process.poll() is None:
            return
        time.sleep(0.5)
    raise RuntimeError("Tempo de carregamento excedido. Confira memoria e compatibilidade.")

def stop(process):
    if process.poll() is None:
        process.terminate()
        try:
            process.wait(timeout=8)
        except subprocess.TimeoutExpired:
            process.kill()
            process.wait()

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--no-browser", action="store_true")
    parser.add_argument("--runtime-dir", type=Path, default=DEFAULT_RUNTIME)
    parser.add_argument("--gpu-layers", type=int, choices=range(100), default=99)
    parser.add_argument("--context-size", type=int, choices=(2048, 4096), default=4096)
    parser.add_argument("--token-file", type=Path, help="Optional existing local token; otherwise generated per session.")
    args = parser.parse_args()
    runtime = args.runtime_dir.resolve()
    exe = runtime / "llama" / "llama-server.exe"
    model = runtime / "models" / MODEL_FILE
    if not exe.is_file() or not model.is_file():
        print("Arquivos faltando. Consulte CORE053.md.")
        print("Executavel:", exe)
        print("Modelo:", model)
        return 1
    try:
        print("Verificando SHA-256 do GGUF (pode demorar)...", flush=True)
        local_engine.verify_model(model, MODEL_SHA)
        if not port_free(8080) or not port_free(8765):
            print("Porta 8080 ou 8765 ocupada. Feche a outra instancia; nada foi encerrado.")
            return 1
        # The explicit launcher action starts locally installed binaries; no download.
        # Never pass the token in CLI arguments. Reuse a local token only when requested.
        token = args.token_file.read_text(encoding="ascii").strip() if args.token_file else secrets.token_urlsafe(32)
        if not local_engine.TOKEN.fullmatch(token):
            raise local_engine.LocalError("Token local invalido.")
        with tempfile.TemporaryDirectory(prefix="mahoraga-") as tmp:
            key_file = Path(tmp) / "api-key.txt"
            key_file.write_text(token + "\n", encoding="ascii")
            env = {k:v for k,v in os.environ.items() if not k.upper().startswith("LLAMA_")}
            with LocalServer(token) as server:
                process = subprocess.Popen(command(exe, model, key_file, args.gpu_layers, args.context_size), cwd=exe.parent,
                                           env=env, stdin=subprocess.DEVNULL,
                                           stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
                try:
                    print(f"Carregando Qwen2.5-3B (GPU layers: {args.gpu_layers}, contexto: {args.context_size}). Aguarde...", flush=True)
                    wait_ready(process)
                    # Server read the token at startup; keep no disk copy during chat.
                    key_file.unlink()
                    print("Motor carregado. A primeira inferencia ainda precisa ser testada.")
                    print(server.origin + "/ (Ctrl+C para encerrar)")
                    if not args.no_browser:
                        webbrowser.open(server.origin + "/")
                    server.serve_forever()
                finally:
                    stop(process)
    except KeyboardInterrupt:
        return 0
    except (OSError, RuntimeError, UnicodeError, local_engine.LocalError) as exc:
        print("Falha ao iniciar:", exc)
        return 1
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
