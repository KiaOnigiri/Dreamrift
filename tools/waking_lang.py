# The words of the chapter of false awakenings, English and Russian. Run from gen_data.py after the words of the mod itself.
t(f'screen.{M}.book.apart', 'Beside the way', 'В стороне от пути')
t('itemGroup.dreamrift.waking', 'Dreamrift: False Awakening', 'Разлом снов: Ложное пробуждение')
t('item.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('entity.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('item.dreamrift.waking_face', 'Second Face', 'Второе лицо')
t('entity.dreamrift.waking_face', 'Second Face', 'Второе лицо')
t('entity.dreamrift.waking_double', 'The Double', 'Двойник')
t('command.dreamrift.waking.on', 'False awakenings are on: whoever has beaten the Night Terror finds a coin on the pillow', 'Ложные пробуждения включены: кто победил Ночной кошмар, найдёт на подушке монету')
t('command.dreamrift.waking.off', 'False awakenings are off: no coin, no double, nothing taken and nothing given', 'Ложные пробуждения выключены: нет ни монеты, ни Двойника, ни помех, ни наград')
t('key.dreamrift.lucid', 'Lucid moment', 'Осознанный миг')
for k, en, ru in [
        ('waking.stitch', 'A thread is plucked', 'Звенит нить'), ('waking.seams', 'Cloth comes apart', 'Расходится ткань'), ('waking.rooster', 'Rooster crows', 'Кричит петух'),
        ('waking.check', 'Something is not right', 'Что-то не так'), ('waking.lucid', 'The dream stands still', 'Сон замирает'), ('waking.lucid_end', 'The dream moves on', 'Сон идёт дальше'),
        ('item.waking_coin.toss', 'Coin is tossed', 'Монета подброшена'), ('item.waking_coin.fall', 'Coin falls', 'Монета падает'),
        ('item.waking_coin.edge', 'Coin spins on its edge', 'Монета крутится на ребре'), ('item.waking_coin.pillow', 'Coin clinks under cloth', 'Монета звякает под тканью'),
        ('waking.wary', 'A thread is drawn tight', 'Натягивается нить'), ('waking.seen', 'Somebody catches their breath', 'Кто-то ахнул'), ('waking.held', 'Door does not give', 'Дверь не поддаётся'),
        ('waking.hall', 'The halls are quiet', 'В залах тихо'), ('item.waking_face.throw', 'Mask flies', 'Летит маска'), ('item.waking_face.stand', 'Somebody stands there', 'Кто-то встаёт на место')]:
    t(f'subtitles.{M}.{k}', en, ru)
