"""3.1: a picture whose side is no multiple of 16 robs every block of the game of its far pictures. Run last."""
import glob
from PIL import Image
A='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/'
for q in glob.glob(A+'item/**/*.png',recursive=True)+glob.glob(A+'block/**/*.png',recursive=True):
    im=Image.open(q);w,h=im.size;a=min(w&-w,h&-h)
    if a<16:im.resize((w*16//a,h*16//a),0).save(q);print(q[len(A):],w,'->',w*16//a)
