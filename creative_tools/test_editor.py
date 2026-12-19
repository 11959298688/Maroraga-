import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

from editor import make_short, edit_image, EditorError

class CreativeTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
    def tearDown(self):
        self.tmp.cleanup()
    def fixture_video(self):
        src = self.root / "fixture.mp4"
        subprocess.run(["ffmpeg", "-nostdin", "-v", "error", "-f", "lavfi", "-i",
                        "color=c=blue:s=320x180:r=24:d=2", "-c:v", "libx264",
                        "-pix_fmt", "yuv420p", str(src)], check=True, timeout=30)
        return src
    def fixture_image(self):
        from PIL import Image
        src = self.root / "fixture.png"
        Image.new("RGB", (320, 180), (24, 52, 90)).save(src)
        return src
    @unittest.skipUnless(shutil.which("ffmpeg") and shutil.which("ffprobe"), "FFmpeg/ffprobe not installed")
    def test_real_vertical_video_trim_and_preserve_source(self):
        src = self.fixture_video()
        before = src.read_bytes()
        for fit in ("pad", "crop"):
            dst = self.root / (fit+".mp4")
            make_short(src, dst, start=0.2, duration=1, size="360p", fit=fit)
            raw = subprocess.check_output(["ffprobe", "-v", "error", "-show_streams",
                                           "-show_format", "-of", "json", str(dst)])
            result = json.loads(raw)
            stream = result["streams"][0]
            self.assertEqual((stream["width"],stream["height"]), (360,640))
            self.assertAlmostEqual(float(result["format"]["duration"]),1.0,delta=0.1)
        self.assertEqual(src.read_bytes(),before)
    @unittest.skipUnless(shutil.which("ffmpeg") and shutil.which("ffprobe"), "FFmpeg/ffprobe not installed")
    def test_start_past_end_does_not_publish(self):
        src = self.fixture_video()
        dst = self.root / "empty.mp4"
        with self.assertRaises(EditorError):
            make_short(src,dst,start=10,duration=1,size="360p")
        self.assertFalse(dst.exists())
    def test_real_image_layout_and_metadata(self):
        from PIL import Image
        src = self.fixture_image()
        before = src.read_bytes()
        dst = self.root / "vertical.png"
        edit_image(src, dst, layout="vertical", fit="pad", brightness=1.2, contrast=1.1)
        with Image.open(dst) as image:
            self.assertEqual(image.size, (1080, 1920))
            self.assertNotIn("exif", image.info)
            self.assertEqual(image.getpixel((0,0)),(0,0,0))
        self.assertEqual(src.read_bytes(),before)
    def test_no_overwrite_or_wrong_extension(self):
        src = self.fixture_image()
        out = self.root / "existing.png"
        out.write_bytes(b"preserve")
        with self.assertRaises(EditorError):
            edit_image(src,out)
        self.assertEqual(out.read_bytes(),b"preserve")
        with self.assertRaises(EditorError):
            edit_image(src,self.root/"out.jpg")
    def test_reject_invalid_values(self):
        src = self.fixture_image()
        with self.assertRaises(EditorError):
            edit_image(src,self.root/"bad.png",brightness=float("nan"))
        video = self.root/"invalid.mp4"
        video.write_bytes(b"fixture")
        with self.assertRaises(EditorError):
            make_short(video,self.root/"bad.mp4",duration=181)
        with self.assertRaises(EditorError):
            make_short(video,self.root/"bad.mp4",fit="arbitrary_shell_input")
    def test_reject_remote_urls_and_missing_inputs(self):
        with self.assertRaises(EditorError):
            make_short("https://example.invalid/clip.mp4",self.root/"out.mp4")
        with self.assertRaises(EditorError):
            edit_image(self.root/"missing.png",self.root/"out.png")
    def test_invalid_media_does_not_create_output(self):
        src = self.root / "fake.png"
        src.write_bytes(b"not image")
        dst = self.root/"no.png"
        with self.assertRaises(EditorError):
            edit_image(src,dst)
        self.assertFalse(dst.exists())

if __name__ == "__main__":
    unittest.main()
