import tempfile
import unittest
from pathlib import Path
from unittest.mock import Mock, patch
import subprocess
import start_local

class LauncherTest(unittest.TestCase):
    def test_baseline_flags(self):
        self.assertEqual(start_local.MODEL_FILE, "qwen2.5-3b-instruct-q4_k_m.gguf")
        self.assertEqual(start_local.MODEL_SHA, "626b4a6678b86442240e33df819e00132d3ba7dddfe1cdc4fbb18e0a9615c62d")
        args = start_local.command(Path("llama-server.exe"), Path("model.gguf"), Path("key.txt"))
        for flag, value in [("--host", "127.0.0.1"), ("--port", "8080"), ("--alias", "mahoraga"), ("-ngl", "99"), ("-np", "1"), ("-t", "6"), ("-c", "4096"), ("--api-key-file", "key.txt")]:
            self.assertEqual(args[args.index(flag)+1], value)
        self.assertNotIn("--api-key", args)
        self.assertIn("--no-webui", args)
    def test_cpu_override(self):
        args = start_local.command("exe", "model", "key", 0, 2048)
        self.assertEqual(args[args.index("-ngl")+1], "0")
        self.assertEqual(args[args.index("-c")+1], "2048")
    @patch("start_local.healthy", return_value=True)
    def test_wait_ready(self, health):
        process = Mock()
        process.poll.return_value = None
        start_local.wait_ready(process)
        health.assert_called_once()
    @patch("start_local.healthy", return_value=True)
    def test_exited_process_never_ready(self, health):
        process = Mock()
        process.poll.return_value = 1
        with self.assertRaises(RuntimeError):
            start_local.wait_ready(process)
        health.assert_not_called()
    def test_stop_escalates_only_owned_process(self):
        process = Mock()
        process.poll.return_value = None
        process.wait.side_effect = [subprocess.TimeoutExpired("fixture", 8), 0]
        start_local.stop(process)
        process.terminate.assert_called_once()
        process.kill.assert_called_once()
    def test_missing_files_no_launch(self):
        with tempfile.TemporaryDirectory() as tmp, patch("sys.argv", ["start_local", "--runtime-dir", tmp]), patch("start_local.subprocess.Popen") as launch:
            self.assertEqual(start_local.main(), 1)
            launch.assert_not_called()
    def test_launcher_runs_bridge_and_cleans_up(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root/"llama").mkdir(); (root/"models").mkdir()
            (root/"llama"/"llama-server.exe").write_bytes(b"fixture")
            (root/"models"/start_local.MODEL_FILE).write_bytes(b"GGUFfixture")
            process = Mock()
            process.poll.return_value = None
            server = Mock()
            server.origin = "http://127.0.0.1:8765"
            manager = Mock()
            manager.__enter__ = Mock(return_value=server)
            manager.__exit__ = Mock(return_value=False)
            with patch("sys.argv", ["start_local", "--runtime-dir", tmp]), patch("start_local.local_engine.verify_model"), patch("start_local.port_free", return_value=True), patch("start_local.LocalServer", return_value=manager) as bridge, patch("start_local.subprocess.Popen", return_value=process) as launch, patch("start_local.wait_ready") as ready, patch("start_local.webbrowser.open") as browser:
                self.assertEqual(start_local.main(), 0)
                token = bridge.call_args.args[0]
                self.assertTrue(start_local.local_engine.TOKEN.fullmatch(token))
                args = launch.call_args.args[0]
                self.assertNotIn(token, args)
                key_file = Path(args[args.index("--api-key-file")+1])
                self.assertFalse(key_file.exists())
                ready.assert_called_once_with(process)
                browser.assert_called_once_with(server.origin + "/")
                server.serve_forever.assert_called_once()
                process.terminate.assert_called_once()

    def test_invalid_model_no_launch(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root/"llama").mkdir(); (root/"models").mkdir()
            (root/"llama"/"llama-server.exe").write_bytes(b"fixture")
            (root/"models"/start_local.MODEL_FILE).write_bytes(b"GGUFfixture")
            with patch("sys.argv", ["start_local", "--runtime-dir", tmp]), patch("start_local.subprocess.Popen") as launch:
                self.assertEqual(start_local.main(), 1)
                launch.assert_not_called()

if __name__ == "__main__":
    unittest.main()
