"""The faces the dream book is set in: Liberation Serif for its words and Kurale for its titles and initials, drawn dot by dot at the size they have on the
page (two dots to a pixel of the screen's own grid) and written as TrueType files whose outlines are those dots, so that the game shows them as they are.

    python3 tools/book_font.py <folder with LiberationSerif-{Regular,Bold,Italic}.ttf and kurale-{latin,cyrillic}.ttf>

Writes src/main/resources/assets/dreamrift/font/book*.ttf and their .json. (freetype-py, fontTools.) Both faces are under the SIL Open Font License 1.1, and so is
what is made of them here: see font/OFL.txt."""
import json, os, sys
import freetype
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen

DOT = 64                                                    # units of the outlines to a dot
SRC = sys.argv[1]
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'font')
LETTERS = ''.join(map(chr, range(0x20, 0x7F))) + ''.join(map(chr, range(0xA0, 0x180))) + ''.join(map(chr, range(0x400, 0x460))) + 'ҐґҒғҚқҢңҮүҰұҺһӘәӨө' + '–—‘’‚“”„†‡•…‰‹›€№™−×'
CAPS = ''.join(c for c in LETTERS if c.isalpha() and c.upper() == c and c.lower() != c) + '0123456789'


def dots(faces, px, hint):
    """What every letter looks like at so many dots: {letter: (rows of columns that are inked, left, top, advance)}."""
    how = freetype.FT_LOAD_TARGET_MONO | freetype.FT_LOAD_RENDER | (0 if hint else freetype.FT_LOAD_FORCE_AUTOHINT)
    fs = [freetype.Face(os.path.join(SRC, f)) for f in faces]
    for f in fs:
        f.set_char_size(int(px * 64), 0, 72, 72)

    def one(ch):
        for f in fs:
            if f.get_char_index(ch):
                f.load_char(ch, how)
                g = f.glyph
                b = g.bitmap
                rows = [[x for x in range(b.width) if b.buffer[y * b.pitch + x // 8] >> (7 - x % 8) & 1] for y in range(b.rows)]
                return rows, g.bitmap_left, g.bitmap_top, int(round(g.advance.x / 64))
        return None
    return one


def face(name, family, faces, px, up, down, letters=LETTERS, hint=True, wider=0, mend=None):
    one = dots(faces, px, hint)
    glyphs, widths, cmap = {'.notdef': TTGlyphPen(None).glyph()}, {'.notdef': (px // 2 * DOT, 0)}, {}
    for ch in letters:
        g = one(ch)
        if g is None:
            continue
        rows, left, top, wide = mend(ch, g) if mend else g
        pen = TTGlyphPen(None)
        for y, row in enumerate(rows):
            run = []
            for x in row + [None]:
                if run and (x is None or x != run[-1] + 1):
                    x0, x1, y1 = (left + run[0]) * DOT, (left + run[-1] + 1) * DOT, (top - y) * DOT
                    pen.moveTo((x0, y1 - DOT)), pen.lineTo((x0, y1)), pen.lineTo((x1, y1)), pen.lineTo((x1, y1 - DOT)), pen.closePath()
                    run = []
                if x is not None:
                    run.append(x)
        n = f'uni{ord(ch):04X}'
        glyphs[n] = pen.glyph()
        widths[n] = ((wide + wider) * DOT, 0)                 # (the game adds the left bearing to what the outline has of it already)
        cmap[ord(ch)] = n
    fb = FontBuilder(px * DOT, isTTF=True)
    fb.setupGlyphOrder(list(glyphs))
    fb.setupCharacterMap(cmap)
    fb.setupGlyf(glyphs)
    fb.setupHorizontalMetrics(widths)
    fb.setupHorizontalHeader(ascent=up * DOT, descent=-down * DOT)
    fb.setupNameTable({'familyName': family, 'styleName': 'Regular', 'uniqueFontIdentifier': family, 'fullName': family, 'psName': family.replace(' ', ''), 'version': 'Version 1.0',
                       'licenseDescription': 'SIL Open Font License 1.1', 'licenseInfoURL': 'https://openfontlicense.org'})
    fb.setupOS2(sTypoAscender=up * DOT, sTypoDescender=-down * DOT, usWinAscent=up * DOT, usWinDescent=down * DOT)
    fb.setupPost()
    fb.font['head'].created = fb.font['head'].modified = 0
    fb.font.recalcTimestamp = False
    os.makedirs(OUT, exist_ok=True)
    fb.save(os.path.join(OUT, name + '.ttf'))
    # the height the game is told is that from the top of the line to its foot; the first line stands where the game's own letters stand (their foot seven below)
    json.dump({'providers': [{'type': 'ttf', 'file': f'dreamrift:{name}.ttf', 'shift': [0.0, 0.0], 'size': (up + down) / 2.0, 'oversample': 2.0},
                             {'type': 'reference', 'id': 'minecraft:include/space'}, {'type': 'reference', 'id': 'minecraft:include/unifont'}]},
              open(os.path.join(OUT, name + '.json'), 'w'), indent=2)
    print(name, len(cmap), 'letters', os.path.getsize(os.path.join(OUT, name + '.ttf')), 'bytes')


KURALE = ('kurale-cyrillic.ttf', 'kurale-latin.ttf')
face('book', 'Dreamrift Book', ('LiberationSerif-Regular.ttf',), 14, 14, 4)
face('book_bold', 'Dreamrift Book Bold', ('LiberationSerif-Bold.ttf',), 14, 14, 4)
face('book_italic', 'Dreamrift Book Italic', ('LiberationSerif-Italic.ttf',), 14, 14, 4)
face('book_title', 'Dreamrift Title', KURALE, 22, 18, 6, hint=False)
face('book_initial', 'Dreamrift Initial', KURALE, 36, 28, 8, letters=CAPS, hint=False)
