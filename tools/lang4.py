# The words of the fourth stage. Run from gen_data.py after lang3.py, which gives it t, item and entry.
item('nightmare_sting', 'Sting of the Night Terror', 'Жало кошмара')
item('nightmare_trophy', 'Trophy of Nightmare', 'Трофей кошмара')
item('crypt_key', 'Key of the Crypt', 'Ключ от крипты')
item('midnight_cloak', 'Cloak of Midnight', 'Плащ полуночи')
item('vigil_lantern', 'Lantern of Vigil', 'Фонарь бдения')
item('nightmare_dagger', 'Dagger of Nightmare', 'Кинжал кошмара')
t('item.dreamrift.midnight.level', 'A thing of midnight, level %s', 'Вещь полуночи, уровень %s')
item('terror_trophy', 'Head of the Night Terror', 'Голова Ночного кошмара')
t('block.dreamrift.terror_trophy', 'Head of the Night Terror', 'Голова Ночного кошмара')
for name, en, ru in [('crypt_seal', 'Seal of the Crypt', 'Печать крипты'), ('vigil_brazier', 'Brazier of Vigil', 'Жаровня бдения'), ('black_altar', 'Black Altar', 'Чёрный алтарь')]:
    t(f'block.{M}.{name}', en, ru)
    t(f'item.{M}.{name}', en, ru)
for name, en, ru in [('sandman', 'Sandman', 'Песочник'), ('crypt_guard', 'Guard of the Crypt', 'Страж крипты'), ('night_terror', 'Night Terror', 'Ночной кошмар'), ('terror_shadow', 'Shadow of the Night Terror', 'Тень Ночного кошмара')]:
    t(f'entity.{M}.{name}', en, ru)
for name, en, ru in [('sandman', 'Sandman Spawn Egg', 'Яйцо призыва Песочника'), ('crypt_guard', 'Guard of the Crypt Spawn Egg', 'Яйцо призыва стража крипты'), ('night_terror', 'Night Terror Spawn Egg', 'Яйцо призыва Ночного кошмара')]:
    t(f'item.{M}.{name}_spawn_egg', en, ru)

t('message.dreamrift.seal.locked', 'Sealed. Nothing here will open it', 'Запечатано. Здесь её ничем не открыть')
t('message.dreamrift.altar.few', 'Candles on the altar: %s of three', 'Свечей на алтаре: %s из трёх')
t('message.dreamrift.altar.not_midnight', 'The candles will not take. They are lit at midnight', 'Свечи не занимаются. Их зажигают в полночь')
t('message.dreamrift.terror.comes', 'The candles burn downwards. The Night Terror wakes (level %s)', 'Пламя свечей тянется вниз. Ночной кошмар просыпается (уровень %s)')
t('message.dreamrift.terror.veiled', 'In the dark nothing wounds it. Bring back the light', 'В темноте его не ранить. Верни свет')
t('message.dreamrift.terror.lulled', 'Your eyes close', 'Глаза закрываются сами')
t('message.dreamrift.terror.nightmare', 'This is its nightmare. Its shadow stands here: while the shadow is wounded, the body in the waking world can be hurt.', 'Это его кошмар. Здесь стоит его тень: пока тень ранена, тело в яви уязвимо.')
t('message.dreamrift.terror.shadow_down', 'The shadow falls. The Night Terror is struck down: wake and strike!', 'Тень пала. Ночной кошмар повержен на время: просыпайся и бей!')
t('message.dreamrift.terror.beaten', 'The Night Terror is beaten. Your things of midnight are now of level %s', 'Ночной кошмар побеждён. Твои вещи полуночи теперь уровня %s')
t('message.dreamrift.trophy.kept', 'The trophy now stands in your dream', 'Трофей теперь стоит в твоём сне')
t('message.dreamrift.trophy.already', 'Your dream already has one', 'В твоём сне такая уже есть')
t('message.dreamrift.sandman.near', 'Somewhere near, sand is sifting', 'Где-то рядом сыплется песок')
t('message.dreamrift.guard.dream', 'The guard dreams of the door it keeps. The key is here.', 'Стражу снится дверь, которую он стережёт. Ключ здесь.')
t('message.dreamrift.candle.dream', 'A candle burns in this dream with its flame turned down.', 'В этом сне горит свеча, и пламя её смотрит вниз.')
t('omen.dreamrift.crypt', 'a black house over a stair, %s. No map shows it', 'чёрный дом над лестницей, %s. Ни на одной карте его нет')


for key, en, ru in [
    ('block.crypt_seal.open', 'Seal breaks', 'Печать ломается'), ('block.light.dies', 'Light dies', 'Свет гаснет'),
    ('entity.night_terror.summon', 'Something wakes under the altar', 'Под алтарём что-то просыпается'), ('entity.night_terror.ambient', 'Night Terror breathes', 'Ночной кошмар дышит'),
    ('entity.night_terror.hurt', 'Night Terror shrieks', 'Ночной кошмар кричит'), ('entity.night_terror.death', 'Night Terror dies', 'Ночной кошмар гибнет'),
    ('entity.night_terror.lull', 'Night Terror sings', 'Ночной кошмар поёт'), ('entity.night_terror.veil', 'Blow passes through the dark', 'Удар уходит в темноту'),
    ('entity.crypt_guard.alert', 'Guard turns', 'Страж оборачивается'), ('entity.sandman.ambient', 'Sand sifts', 'Сыплется песок'), ('entity.sandman.leave', 'Sandman is gone', 'Песочник исчезает')]:
    t(f'subtitles.{M}.{key}', en, ru)
