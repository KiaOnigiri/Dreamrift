"""The pictures of two guards that have hardly a body: the pin that keeps a shadow where it is, and the teller of tales. Run from paint.py, or by itself: python3 tools/guard_shade_tex.py [name ...]"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from guard_night_tex import art

INK = {'B': '0b0816', 'C': '1a1330', 'v': 'c9b2ff', 'V': '6d4fc0', 'W': '3b2a78', 'K': '100c20', 'k': '4a3690', 'L': '1c1536', 's': 'e2e6f0', 'g': '8f96ab', 'G': '565c74'}


def shadow_pin():
    """A long pin with a black head, and through it a scrap of somebody's shadow."""
    img = art("""
................
...........CCC..
..........CWVvC.
..........CBWVC.
..........CBBWC.
..........sCCC..
.........sG.....
........sG......
.......sG.......
..kk..sGk..k....
.kKKkkgKKkkKk...
.kKLKgGKKKKKLk..
..kKgKKLKKKKk...
.kKgKLKKKkKKKk..
..kkkKKkkkkkk...
.....kk.........
""", INK)
    save(img, 'item/shadow_pin.png')
    # and as it sticks in the floor: a needle and a head
    save(art("""
.g.....WWWKKK...
sgGg...WvVKKK...
sgGg...WVKKKK...
sgGgWWWWWWWWWWWW
sgGgKKKKvVKKKKKK
sgGgKKKKVKKKKKKK
sgGg............
sgGg............
sgGg............
................
................
................
................
................
................
................
""", INK), 'entity/guard/shadow_pin.png')
    return img


# ------------------------------------------------------------------ the teller of tales
def storybook():
    """The book on it, laid out as the game's own book is: boards of night, a band of gold, pages with lines on them. 64 by 32."""
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    def rect(x, y, w, h, c):
        for j in range(h):
            for i in range(w):
                img.putpixel((x + i, y + j), rgb(c))
    night, deep, lit, gold, dim = '3a2a68', '281c4c', '52408a', 'd8b05c', '9a7636'
    for x in (0, 6, 16, 22):
        # the two boards, each from without and from within: an edge that has the light, one that has not, corners of gold
        # (the game draws a book head down: what is above here is below there)
        rect(x, 0, 6, 10, night); rect(x, 9, 6, 1, lit); rect(x, 0, 6, 1, deep)
        for i, j in ((1, 2), (4, 3), (2, 7), (4, 6), (1, 5)):
            img.putpixel((x + i, j), rgb(lit if j % 2 else deep))
        for i, j in ((x, 0), (x + 5, 0), (x, 9), (x + 5, 9)):
            img.putpixel((i, j), rgb(gold))
    # a moon, on whichever side one sees it from
    for i, j in ((2, 3), (3, 3), (1, 4), (1, 5), (2, 6), (3, 6)):
        for x in (0, 6, 16, 22):
            img.putpixel((x + (i if x in (0, 16) else 5 - i), j), rgb('f7dc8a' if i == 1 else gold))
    rect(12, 0, 4, 10, deep)
    for j in (2, 7):
        rect(12, j, 4, 1, dim)
    page, edge, line, fold = 'efe3c6', 'd3c19a', '8a7494', 'dccba6'
    for x in (0, 12):
        rect(x, 10, 12, 9, edge); rect(x + 1, 11, 5, 8, page); rect(x + 7, 11, 5, 8, page)
        for j in range(12, 18, 2):
            for k, n in ((1, (4, 3, 4)[j // 2 % 3]), (7, (3, 4, 3)[j // 2 % 3])):
                rect(x + k + (0 if k == 7 else 1), j, n, 1, line)
        rect(x + 1, 11, 1, 8, fold)
    rect(24, 10, 10, 8, page)
    for x in (24, 29):
        for j in range(11, 17, 2):
            rect(x + 1, j, (3, 4, 2)[j // 2 % 3], 1, line)
    save(img, 'entity/guard/storybook.png')
    return img


def storyteller():
    import storyteller_tex
    storyteller_tex.paint()
    return storybook()


ALL = {'shadow_pin': shadow_pin, 'storyteller': storyteller}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL:
        ALL[n]()
        print('painted', n)
