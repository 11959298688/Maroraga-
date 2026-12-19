"""MAHORAGA creative editor, local-only. No automatic actions or network support."""
from __future__ import annotations
import argparse
import math
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import warnings

IMAGE_SIZES = {"square": (1080, 1080), "vertical": (1080, 1920), "landscape": (1920, 1080)}
VIDEO_SIZES = {"360p": (360, 640), "720p": (720, 1280), "1080p": (1080, 1920)}
MAX_INPUT = 1024 * 1024 * 1024

class EditorError(Exception):
    pass

def _paths(source, destination, formats, extension):
    src, dst = Path(source).resolve(), Path(destination).absolute()
    if not src.is_file() or src.suffix.lower() not in formats or src.stat().st_size > MAX_INPUT:
        raise EditorError("Entrada local inválida ou acima de 1 GiB.")
    if dst.suffix.lower() != extension or not dst.parent.is_dir() or dst.exists() or dst.is_symlink():
        raise EditorError("Escolha um novo arquivo de saída com extensão correta.")
    return src, dst

def _publish(temp, destination):
    # Hard link does not overwrite an existing path, including in a race.
    try:
        os.link(temp, destination)
    except OSError:
        raise EditorError("Não foi possível salvar sem sobrescrever. Use um volume local compatível.") from None

def make_short(source, destination, *, start=0.0, duration=30.0, size="720p", fit="pad"):
    """Trim an owned MP4 and fit a vertical canvas. No model, downloads or publishing."""
    src, dst = _paths(source, destination, {".mp4", ".mov"}, ".mp4")
    if not all(isinstance(v, (int, float)) and not isinstance(v, bool) and math.isfinite(v)
               for v in (start, duration)) or not 0 <= start <= 86400 or not 0 < duration <= 180:
        raise EditorError("Intervalo inválido: início 0–86400 s, duração até 180 s.")
    if size not in VIDEO_SIZES or fit not in {"pad", "crop"}:
        raise EditorError("Formato vertical inválido.")
    ffmpeg = shutil.which("ffmpeg")
    ffprobe = shutil.which("ffprobe")
    if not ffmpeg or not ffprobe:
        raise EditorError("FFmpeg e ffprobe não instalados; instale a partir da fonte oficial.")
    width, height = VIDEO_SIZES[size]
    mode = "decrease" if fit == "pad" else "increase"
    tail = (f"pad={width}:{height}:(ow-iw)/2:(oh-ih)/2:black" if fit == "pad"
            else f"crop={width}:{height}")
    filt = f"scale={width}:{height}:force_original_aspect_ratio={mode}:force_divisible_by=2,{tail},setsar=1"
    with tempfile.TemporaryDirectory(prefix=".mahoraga-", dir=dst.parent) as directory:
        temp = Path(directory) / "result.mp4"
        args = [ffmpeg, "-nostdin", "-hide_banner", "-loglevel", "error", "-n",
                "-protocol_whitelist", "file", "-f", "mov", "-enable_drefs", "0",
                "-ss", str(start), "-i", str(src), "-t", str(duration),
                "-map", "0:v:0", "-map", "0:a:0?", "-vf", filt,
                "-c:v", "libx264", "-preset", "veryfast", "-pix_fmt", "yuv420p",
                "-c:a", "aac", "-movflags", "+faststart", "-map_metadata", "-1",
                "-map_chapters", "-1", str(temp)]
        try:
            subprocess.run(args, check=True, stdin=subprocess.DEVNULL,
                           stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=600)
        except (OSError, subprocess.SubprocessError):
            raise EditorError("Falha ou timeout ao editar vídeo. Verifique formato e FFmpeg.") from None
        if not temp.is_file() or temp.stat().st_size == 0:
            raise EditorError("Saída de vídeo vazia.")
        try:
            probe = subprocess.run([ffprobe, "-v", "error", "-protocol_whitelist", "file",
                                    "-f", "mov", "-enable_drefs", "0", "-show_entries",
                                    "format=duration:stream=codec_type,width,height", "-of", "json", str(temp)],
                                   check=True, capture_output=True, timeout=30)
            info = json.loads(probe.stdout)
            if float(info["format"]["duration"]) <= 0 or not any(
                    v.get("codec_type") == "video" and v.get("width") == width and v.get("height") == height
                    for v in info["streams"]):
                raise ValueError()
        except (OSError, subprocess.SubprocessError, ValueError, KeyError, TypeError):
            raise EditorError("Saída sem vídeo válido. Revise o intervalo.") from None
        _publish(temp, dst)
    return dst

def edit_image(source, destination, *, layout="square", fit="pad", brightness=1.0, contrast=1.0):
    """Resize/fit and adjust the brightness and contrast of a local image."""
    src, dst = _paths(source, destination, {".png", ".jpg", ".jpeg", ".webp"}, ".png")
    if layout not in IMAGE_SIZES or fit not in {"pad", "crop"}:
        raise EditorError("Formato de imagem inválido.")
    if not all(isinstance(v, (int, float)) and not isinstance(v, bool) and math.isfinite(v)
               and 0.25 <= v <= 2.0 for v in (brightness, contrast)):
        raise EditorError("Brilho e contraste devem estar entre 0,25 e 2.")
    try:
        from PIL import Image, ImageEnhance, ImageOps
    except ImportError:
        raise EditorError("Pillow não instalado.") from None
    with tempfile.TemporaryDirectory(prefix=".mahoraga-", dir=dst.parent) as directory:
        temp = Path(directory) / "result.png"
        try:
            with warnings.catch_warnings():
                warnings.simplefilter("error", Image.DecompressionBombWarning)
                with Image.open(src, formats=["PNG", "JPEG", "WEBP"]) as loaded:
                    if loaded.width * loaded.height > 30_000_000 or getattr(loaded, "n_frames", 1) != 1:
                        raise EditorError("Imagem muito grande ou animada.")
                    image = ImageOps.exif_transpose(loaded).convert("RGB")
                    image = ImageEnhance.Brightness(image).enhance(brightness)
                    image = ImageEnhance.Contrast(image).enhance(contrast)
                    if fit == "crop":
                        image = ImageOps.fit(image, IMAGE_SIZES[layout], Image.Resampling.LANCZOS)
                    else:
                        image = ImageOps.pad(image, IMAGE_SIZES[layout], Image.Resampling.LANCZOS, color="black")
                    # Rebuild from pixels so embedded metadata is never copied.
                    clean = Image.new("RGB", image.size)
                    clean.paste(image)
                    clean.save(temp, format="PNG")
        except EditorError:
            raise
        except (OSError, ValueError, Image.DecompressionBombError, Image.DecompressionBombWarning):
            raise EditorError("Imagem inválida ou acima do limite.") from None
        _publish(temp, dst)
    return dst

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="action", required=True)
    video = sub.add_parser("short")
    video.add_argument("source")
    video.add_argument("destination")
    video.add_argument("--start", type=float, default=0)
    video.add_argument("--duration", type=float, default=30)
    video.add_argument("--size", choices=VIDEO_SIZES, default="720p")
    video.add_argument("--fit", choices=("pad", "crop"), default="pad")
    photo = sub.add_parser("image")
    photo.add_argument("source")
    photo.add_argument("destination")
    photo.add_argument("--layout", choices=IMAGE_SIZES, default="square")
    photo.add_argument("--fit", choices=("pad", "crop"), default="pad")
    photo.add_argument("--brightness", type=float, default=1)
    photo.add_argument("--contrast", type=float, default=1)
    args = parser.parse_args()
    values = vars(args)
    action = values.pop("action")
    try:
        output = make_short(**values) if action == "short" else edit_image(**values)
        print("Arquivo local criado:", output)
    except EditorError as error:
        parser.exit(1, f"Erro: {error}\n")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
