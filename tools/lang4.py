# The words of the fourth stage. Run from gen_data.py after lang3.py, which gives it t, item and entry.
item('nightmare_sting', 'Sting of the Night Terror', 'Жало кошмара', "Taken from the Night Terror every time it is beaten. Part of the dreamer's needle.", 'Достаётся с Ночного кошмара при каждой победе. Часть иглы сновидца.')
item('nightmare_trophy', 'Trophy of Nightmare', 'Трофей кошмара', 'What is left of a nightmare that was beaten. The forge of dreams has a use for it.', 'То, что остаётся от побеждённого кошмара. Пригодится в кузне снов.')
item('crypt_key', 'Key of the Crypt', 'Ключ от крипты', 'It lay in the dream of the guard. Opens the sealed door of the Black Crypt.', 'Лежал во сне стража. Открывает запечатанную дверь Чёрной усыпальницы.')
item('midnight_cloak', 'Cloak of Midnight', 'Плащ полуночи', 'In the dark, creatures notice you from %s times less far. Sleepers are not woken by your step.', 'В темноте мобы замечают тебя с расстояния в %s раза меньше. Спящих ты не будишь.')
item('vigil_lantern', 'Lantern of Vigil', 'Фонарь бдения', 'While it burns in your hand, no one within %s blocks can be put to sleep. Use it to light it or put it out.', 'Пока он горит в руке, в %s блоках никого нельзя усыпить. Используй, чтобы зажечь или погасить.')
t('item.dreamrift.vigil_lantern.lit', 'Burning', 'Горит')
t('item.dreamrift.vigil_lantern.out', 'Out', 'Погашен')
item('nightmare_dagger', 'Dagger of Nightmare', 'Кинжал кошмара', 'A blow on a sleeper gives it a bad dream. In a dream that is not your own it strikes %s harder.', 'Удар по спящему насылает дурной сон. В чужом сне бьёт на %s сильнее.')
t('item.dreamrift.midnight.level', 'A thing of midnight, level %s', 'Вещь полуночи, уровень %s')
item('terror_trophy', 'Head of the Night Terror', 'Голова Ночного кошмара', 'A statue for a shelf. Held up and used in the air, it goes into your own dream and stands there for good.', 'Статуя на полку. Если использовать её, держа в руке, она уйдёт в твой сон и останется там навсегда.')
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

entry('sandman', 'The Sandman', 'Странствующий Песочник',
      'Now and then he comes into the waking world for a night. He takes dream pollen for sleepy sand and for pages, and has one night candle to sell. Strike him, and he throws his sand and is gone. At dawn he is gone anyway.',
      'Изредка он приходит в явь на одну ночь. Берёт пыльцу грёз за сонный песок и за страницы, и у него есть одна ночная свеча на продажу. Ударишь его, он бросит песок и исчезнет. На рассвете он исчезает и так.')
entry('candles', 'Three night candles', 'Три ночные свечи',
      'One lies in the chest of the abode of sleepwalkers. One the Sandman sells. One burns in the dream of a villager, and only the Lucid see it there; a villager has one such candle, no more.',
      'Одна лежит в сундуке Обители лунатиков. Одну продаёт Песочник. Одна горит во сне жителя, и видит её там только Осознанный; у жителя такая свеча одна.')
entry('crypt_omen', 'The omen of the crypt', 'Вещий сон об усыпальнице',
      'Only the Lucid are shown where the Black Crypt lies: an omen names the side and the distance from the bed. No map shows it. Omens come more often to one the crypt still calls, and always to one who lies down on a moon glade.',
      'Только Осознанному показывают, где лежит Чёрная усыпальница: знамение называет сторону и расстояние от постели. Ни на одной карте её нет. К тому, кого усыпальница ещё зовёт, знамения приходят чаще, а к уснувшему на лунной поляне всегда.')
entry('crypt', 'The Black Crypt', 'Чёрная усыпальница',
      'A black house over a stair. No light carried into it lasts: torches fall from the walls, and with every room the dark is thicker. At the bottom a guard stands before a sealed door. It cannot be killed. Put it to sleep and enter its dream with the spindle: the key lies there.',
      'Чёрный дом над лестницей. Принесённый свет в ней не держится: факелы падают со стен, и с каждой комнатой темнота гуще. Внизу перед запечатанной дверью стоит страж. Убить его нельзя. Усыпи его и войди в его сон с веретеном: ключ лежит там.')
entry('altar', 'The black altar', 'Чёрный алтарь',
      'Three night candles are set on it. Lit at midnight, they call the Night Terror. The candles burn away in the calling, whoever wins.',
      'На него ставят три ночные свечи. Зажжённые в полночь, они призывают Ночной кошмар. Свечи сгорают при призыве, чем бы ни кончился бой.')
entry('terror', 'The Night Terror', 'Ночной кошмар',
      'It puts out the braziers of its hall, and in the dark nothing wounds it: light them again with fire. Whoever stands in the dark it puts to sleep. The sleeper wakes in its nightmare, where its shadow stands: while the shadow is being wounded the body in the waking world can be hurt whatever the light, and when the shadow falls the body is struck down for a while. Alone you go from layer to layer; two can divide them. Everyone who fought takes their own spoils, and it is stronger for each of them.',
      'Он гасит жаровни своего зала, и в темноте его не ранить: зажги их снова огнём. Того, кто стоит в темноте, он усыпляет. Уснувший приходит в себя в его кошмаре, где стоит его тень: пока тень ранят, тело в яви уязвимо при любом свете, а когда тень падает, тело на время повержено. В одиночку слои чередуют, вдвоём их делят. Каждый, кто бился, берёт свою добычу, и с каждым бойцом он сильнее.')
entry('midnight', 'Things of midnight', 'Вещи полуночи',
      'The sting drops every time. The cloak, the lantern and the dagger each drop by their own throw; one you already have comes as a trophy of nightmare instead. Their level is the number of your victories, up to three, and all of them grow together.',
      'Жало падает каждый раз. Плащ, фонарь и кинжал бросаются каждый отдельно; вещь, которая у тебя уже есть, приходит трофеем кошмара. Их уровень равен числу твоих побед, до трёх, и растут они все разом.')

for key, en, ru in [
    ('block.crypt_seal.open', 'Seal breaks', 'Печать ломается'), ('block.light.dies', 'Light dies', 'Свет гаснет'),
    ('entity.night_terror.summon', 'Something wakes under the altar', 'Под алтарём что-то просыпается'), ('entity.night_terror.ambient', 'Night Terror breathes', 'Ночной кошмар дышит'),
    ('entity.night_terror.hurt', 'Night Terror shrieks', 'Ночной кошмар кричит'), ('entity.night_terror.death', 'Night Terror dies', 'Ночной кошмар гибнет'),
    ('entity.night_terror.lull', 'Night Terror sings', 'Ночной кошмар поёт'), ('entity.night_terror.veil', 'Blow passes through the dark', 'Удар уходит в темноту'),
    ('entity.crypt_guard.alert', 'Guard turns', 'Страж оборачивается'), ('entity.sandman.ambient', 'Sand sifts', 'Сыплется песок'), ('entity.sandman.leave', 'Sandman is gone', 'Песочник исчезает')]:
    t(f'subtitles.{M}.{key}', en, ru)
