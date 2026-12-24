# The words of the chapter of false awakenings, English and Russian. Run from gen_data.py after the words of the mod itself.
t('itemGroup.dreamrift.waking', 'Dreamrift: False Awakening', 'Разлом снов: Ложное пробуждение')
t('item.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('entity.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('key.dreamrift.lucid', 'Lucid moment', 'Осознанный миг')
for k, en, ru in [
        ('waking.stitch', 'A thread is plucked', 'Звенит нить'), ('waking.seams', 'Cloth comes apart', 'Расходится ткань'), ('waking.rooster', 'Rooster crows', 'Кричит петух'),
        ('waking.check', 'Something is not right', 'Что-то не так'), ('waking.lucid', 'The dream stands still', 'Сон замирает'), ('waking.lucid_end', 'The dream moves on', 'Сон идёт дальше'),
        ('item.waking_coin.toss', 'Coin is tossed', 'Монета подброшена'), ('item.waking_coin.fall', 'Coin falls', 'Монета падает'),
        ('item.waking_coin.edge', 'Coin spins on its edge', 'Монета крутится на ребре'), ('item.waking_coin.pillow', 'Coin clinks under cloth', 'Монета звякает под тканью')]:
    t(f'subtitles.{M}.{k}', en, ru)
