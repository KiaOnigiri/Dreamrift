# The chapters of the owl and of the hollow guard, in the section of those who stand watch. What they say stands in book/<language>/guard.txt. Run from gen_data.py after bed_book.py.
if 'guard' not in [_c['id'] for _c in BOOK_CATS]:
    bcat('guard', 'stone_owl')
bch('guard_muster', 'guard', 'watch_candle'); tx()
bch('guard_owl', 'guard', 'stone_owl', items=['stone_owl']); tx(); tx(); craft('stone_owl')
bch('guard_hollow', 'guard', 'watch_candle', items=['watch_candle']); mob('hollow_guard', scale=34); tx(); tx(); tx(); craft('watch_candle')
