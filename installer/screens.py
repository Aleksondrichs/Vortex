"""Capture the two UI test frames in the isolated CI virtual display."""
import subprocess
from PIL import ImageGrab
with subprocess.Popen(["gradle","--no-daemon","runClient"],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True) as game:
    for line in game.stdout:
        print(line,end="",flush=True)
        for frame in ("49","69"):
            if "VORTEX_CAPTURE_"+frame in line:
                ImageGrab.grab(xdisplay=None).save("vortex-screen-"+frame+".png")
    raise SystemExit(game.wait())
