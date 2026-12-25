# The words of the chapter of false awakenings, English and Russian. Run from gen_data.py after the words of the mod itself. What the game says by itself is said as the game says
# such things: what has happened, what is needed, how much of it; the names of things are the names they have in the game (RULES.md, «Сообщения игры»; lang14.py of the mod).
t(f'screen.{M}.book.apart', 'Side chapters', 'Побочные главы')
t('itemGroup.dreamrift.waking', 'Dreamrift: False Awakening', 'Разлом снов: Ложное пробуждение')
t('item.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('entity.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('item.dreamrift.waking_face', 'Second Face', 'Второе лицо')
t('entity.dreamrift.waking_face', 'Second Face', 'Второе лицо')
t('entity.dreamrift.waking_double', 'Double', 'Двойник')
t('command.dreamrift.waking.on', 'False awakenings are now enabled', 'Ложные пробуждения включены')
t('command.dreamrift.waking.off', 'False awakenings are now disabled', 'Ложные пробуждения отключены')
t('key.dreamrift.lucid', 'Lucid moment', 'Осознанный миг')
for k, en, ru in [
        ('waking.stitch', 'Thread twangs', 'Нить звенит'), ('waking.seams', 'Cloth tears', 'Ткань рвётся'), ('waking.rooster', 'Rooster crows', 'Петух кричит'),
        ('waking.check', 'Check learned', 'Проверка выучена'), ('waking.lucid', 'Dream freezes', 'Сон замирает'), ('waking.lucid_end', 'Dream resumes', 'Сон продолжается'),
        ('item.waking_coin.toss', 'Coin tossed', 'Монета подброшена'), ('item.waking_coin.fall', 'Coin falls', 'Монета падает'),
        ('item.waking_coin.edge', 'Coin spins on its edge', 'Монета крутится на ребре'), ('item.waking_coin.pillow', 'Coin clinks', 'Монета звякает'),
        ('waking.wary', 'Double takes notice', 'Двойник настораживается'), ('waking.seen', 'Double notices you', 'Двойник замечает вас'), ('waking.held', 'Door is held shut', 'Дверь не открывается'),
        ('waking.apart', 'Double vanishes', 'Двойник исчезает'), ('waking.hall', 'Halls hum', 'Залы гудят'), ('waking.hall_far', 'Distant noise', 'Отдалённый шум'), ('item.waking_face.throw', 'Mask flies', 'Маска летит'), ('item.waking_face.stand', 'Double appears', 'Двойник появляется')]:
    t(f'subtitles.{M}.{k}', en, ru)
