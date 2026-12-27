from pathlib import Path
from PIL import Image
files=list(Path('run/screenshots').glob('vortex-screen-*.png'))
assert len(files)==2,files
for path in files:
    image=Image.open(path).convert("RGB")
    assert image.width>=320 and image.height>=200 and len(set(image.getdata()))>24, path
    print("Validated",path,image.size)
