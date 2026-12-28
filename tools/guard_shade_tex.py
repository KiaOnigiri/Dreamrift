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
def stand(lit=False, book=False):
    """A small table with a cushion for a book, tilted towards whoever sits before it, and a candle behind that. book: as one has it in one's pocket, with a book on it."""
    from deep_prop import Prop
    from deep_props import BRASS, LIGHT, _Late
    wood = _Late('3a3163', '5a4d8e', '7567ac', '8a7cbe', 'a599d2', 'c0b6e4', n=9, round=0.3, contrast=0.8, grain=(2.2, 0.10), rise=0.10, shade=0.30, rim=0.06)       # (of the tree of sleep, as its planks are)
    cloth = _Late('3c1220', '5a1b2e', '7a283b', '98384a', 'b44c5c', 'c8626c', n=9, round=0.5, contrast=0.8, grain=(1.7, 0.20), rise=0.10, shade=0.30, rim=0.04)
    wax = _Late('b09a78', 'd2be98', 'e8d9b8', 'f6ecd4', 'fffaf0', n=7, round=0.6, grain=(2.0, 0.05), rise=0.10, shade=0.20, lift=0.10)
    flame = LIGHT.but(ramp=('d9782a', 'f0a03a', 'fbbe52', 'ffd97a', 'ffeeb0'), lift=0.0)
    ash = _Late('1a1420', '342838', '56464e', n=5, grain=None, shade=0.0)
    paper = _Late('a8906a', 'd3c19a', 'efe3c6', 'fff8e6', n=6, round=0.2, contrast=0.6, grain=(1.5, 0.10), rise=0.0, shade=0.15, lift=0.10)
    night = _Late('1c1238', '281c4c', '3a2a68', '52408a', '6c589f', n=7, round=0.3, contrast=0.8, grain=(2.5, 0.08), rise=0.0, shade=0.20, rim=0.08)
    p = Prop('storyteller_tells' if lit else 'storyteller_book' if book else 'storyteller', size=64, of='')
    p.box('foot', (3, 0, 3), (13, 2, 13), wood).box('foot2', (5, 2, 5), (11, 3, 11), wood)
    p.box('post', (6, 3, 6), (10, 10, 10), wood)
    p.box('top', (1, 10, 1), (15, 12, 15), wood)
    p.box('rest', (4, 12, 8), (12, 14, 11), wood)
    p.box('cushion', (2, 12, 3), (14, 14, 13), cloth, turn=('x', -22.5, (8, 12, 3)))
    p.box('dish', (6, 12, 12), (10, 13, 15), BRASS)
    p.box('candle', (7, 13, 12.5), (9, 18, 14.5), wax)
    p.box('wick', (7.5, 18, 13), (8.5, 19, 14), flame if lit else ash, shade=not lit)
    if book:
        t = ('x', -22.5, (8, 12, 3))
        p.box('leaves', (5, 14.5, 4), (10, 15.5, 12), paper, turn=t)
        p.box('board', (5, 14, 3), (11, 14.5, 13), night, turn=t).box('board2', (5, 15.5, 3), (11, 16, 13), night, turn=t)
        p.box('spine', (10, 14.5, 3), (11, 15.5, 13), night, turn=t)
        p.mark('board2', 'u', 0, 0, 'g....g\n......\n..gg..\n.g....\n.g....\n.g....\n..gg..\n......\n......\ng....g', {'g': (216, 176, 92, 255)})
    hem = {'g': (214, 176, 96, 255)}
    for s_ in 'nswe':
        w = 12 if s_ in 'ns' else 10
        p.mark('cushion', s_, 0, 0, 'g' + '.' * (w - 2) + 'g', hem)
    return p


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
        rect(x, 0, 6, 10, night); rect(x, 0, 6, 1, lit); rect(x, 9, 6, 1, deep)
        for i, j in ((x, 0), (x + 5, 0), (x, 9), (x + 5, 9)):
            img.putpixel((i, j), rgb(gold))
    # on the front a moon
    for i, j in ((2, 3), (3, 3), (1, 4), (1, 5), (2, 6), (3, 6)):
        for x in (0, 22):
            img.putpixel((x + 1 + i - 1, j), rgb(gold))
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
    for p in (stand(), stand(lit=True), stand(book=True)):
        save(p.paint(), 'block/%s.png' % p.name)
    return storybook()


ALL = {'shadow_pin': shadow_pin, 'storyteller': storyteller}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL:
        ALL[n]()
        print('painted', n)
