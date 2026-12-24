# STUB, replaced by the real chapter
bcat('hotel', 'music_box', 'The Thirteenth Hour', 'Тринадцатый час', 'A hotel in a dream', 'Отель во сне')
for _e in _re.findall(r'"(hotel_[a-z_0-9]+)"', open(os.path.join(_HOTEL_TOOLS, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'core', 'Sonnik.java'), encoding='utf-8').read()):
    bch(_e, 'hotel', 'music_box', 'x', 'x', title=(_e, _e))
    tx('x', 'x')
