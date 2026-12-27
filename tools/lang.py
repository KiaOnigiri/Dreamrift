# The words of the mod, in both languages. Run through gen_data.py, which checks that the two have the same keys.
M = 'dreamrift'
EN, RU = {}, {}
def t(key, en, ru):
    EN[key] = en
    RU[key] = ru

t('itemGroup.dreamrift.main', 'Dreamrift', 'Разлом снов')
t('key.categories.dreamrift', 'Dreamrift', 'Разлом снов')
t('key.dreamrift.wake', 'Wake up', 'Проснуться')

# items
def item(name, en, ru, hint_en=None, hint_ru=None):
    t(f'item.{M}.{name}', en, ru)
    if hint_en:
        t(f'item.{M}.{name}.hint', hint_en, hint_ru)
item('dream', 'Dream', 'Грёза')
item('dream_pollen', 'Dream Pollen', 'Пыльца грёз')
item('sleep_core', 'Core of Sleep', 'Сердцевина сна')
item('tangled_thread', 'Tangled Thread', 'Спутанная нить')
item('sleepy_sand', 'Sleepy Sand', 'Сонный песок')
item('dream_vial', 'Vial of Dreams', 'Фиал грёз')
item('travel_pillow', 'Travel Pillow', 'Походная подушка')
item('sonnik', 'Dream Book', 'Сонник')
item('sonnik_page', 'Page of the Dream Book', 'Страница «Сонника»')
item('moth_net', 'Moth Net', 'Сачок')
item('caught_moth', 'Caught Dream Moth', 'Пойманный мотыль грёз')
item('hand_bell', 'Hand Bell', 'Колокольчик')
item('invigorating_brew', 'Invigorating Brew', 'Бодрящий отвар')
item('dream_spindle', 'Spindle of Dreams', 'Веретено снов')
item('dream_fragment', 'Scrap of a Dream', 'Обрывок сна')
t('item.dreamrift.dream_fragment.of', 'Scrap of a Dream: %s', 'Обрывок сна: %s')
item('villager_token', "Villager's Token", 'Жетон жителя')
item('dream_moth_spawn_egg', 'Dream Moth Spawn Egg', 'Яйцо призыва мотыля грёз')
item('drowser_spawn_egg', 'Drowser Spawn Egg', 'Яйцо призыва Дремотника')
item('sleepless_spawn_egg', 'Sleepless Spawn Egg', 'Яйцо призыва Бессонного')

for name, en, ru in [('dreamer_headboard', "Dreamer's Headboard", 'Изголовье сновидца'), ('moth_lantern', 'Moth Lantern', 'Мотыльковый фонарь'),
                     ('sleep_hourglass', 'Hourglass of Sleep', 'Песочные часы сна'), ('alarm_clock', 'Alarm Clock', 'Будильник'), ('stone_bed', 'Stone Couch', 'Каменное ложе'),
                     ('dreamstone', 'Dreamstone', 'Дрёмокамень'), ('cloud_wool', 'Cloud Wool', 'Облачная вата'), ('dream_glaze', 'Dream Glaze', 'Сонная гладь'),
                     ('dream_lode', 'Lode of Dreams', 'Залежь грёз')]:
    t(f'block.{M}.{name}', en, ru)

for name, en, ru in [('dream_moth', 'Dream Moth', 'Мотыль грёз'), ('drowser', 'Drowser', 'Дремотник'), ('sleepless', 'Sleepless', 'Бессонный'), ('shade', 'Shade', 'Тень'),
                     ('sleeping_body', 'Sleeper', 'Спящий'), ('dream_mote', 'Dream', 'Грёза'), ('sleepy_sand', 'Sleepy Sand', 'Сонный песок')]:
    t(f'entity.{M}.{name}', en, ru)
t('entity.dreamrift.sleeping_body.named', '%s is asleep', '%s спит')

for name, en, ru in [('drowsiness', 'Drowsiness', 'Сонливость'), ('sleep', 'Sleep', 'Сон'), ('vigor', 'Vigour', 'Бодрость'), ('weariness', 'Weariness', 'Разбитость')]:
    t(f'effect.{M}.{name}', en, ru)

t('tooltip.dreamrift.vial', 'Dreams: %s / %s', 'Грёз: %s / %s')
t('message.dreamrift.vial', 'In the vial: %s of %s', 'В фиале: %s из %s')
t('message.dreamrift.melted', 'Dreams melted on waking: %s', 'Грёз растаяло при пробуждении: %s')
t('message.dreamrift.too_deep', 'Too deep to wake yet', 'Сон ещё слишком глубок, чтобы проснуться')
t('message.dreamrift.ender_chest', 'An End chest won\'t open in a dream', 'Сундук Края во сне не открывается')
t('message.dreamrift.put_to_sleep', 'You have been put to sleep', 'Тебя усыпили')
t('message.dreamrift.page_nothing', 'There is nothing here you do not know', 'Здесь нет ничего, чего бы ты не знал')
t('message.dreamrift.sonnik_new', 'Dream Book, new entry: %s', '«Сонник», новая запись: %s')
t('message.dreamrift.pillow.already', 'You are asleep already', 'Ты уже спишь')
t('message.dreamrift.pillow.no_headboard', "You see no dreams yet. Sleep by a dreamer's headboard first.", 'Ты пока не видишь снов. Сначала усни у изголовья сновидца.')
t('message.dreamrift.pillow.weary', 'You are too weary to sleep', 'Ты слишком разбит, чтобы уснуть')
t('message.dreamrift.pillow.not_standing', 'Lie down on firm ground', 'Ложиться нужно на твёрдую землю')
t('message.dreamrift.hourglass.0', 'The hourglass is not turned: sleep as long as you like', 'Часы не перевёрнуты: спи сколько захочешь')
t('message.dreamrift.hourglass.1', 'Sand for a third of the night', 'Песка на треть ночи')
t('message.dreamrift.hourglass.2', 'Sand for half the night', 'Песка на половину ночи')
t('message.dreamrift.hourglass.3', 'Sand for the whole night', 'Песка на всю ночь')
t('message.dreamrift.dream_fading', 'The dreamer is waking: this dream is going out', 'Хозяин сна просыпается: сон гаснет')
t('message.dreamrift.spindle.already', 'You are asleep already', 'Ты уже спишь')
t('message.dreamrift.spindle.no_headboard', "You see no dreams yet. Sleep by a dreamer's headboard first.", 'Ты пока не видишь снов. Сначала усни у изголовья сновидца.')
t('message.dreamrift.spindle.weary', 'You are too weary to sleep', 'Ты слишком разбит, чтобы уснуть')
t('message.dreamrift.spindle.player', 'The dream of another player is closed to a Sleeper', 'Сон другого игрока закрыт для Спящего')
t('message.dreamrift.spindle.awake', 'It is not asleep', 'Оно не спит')
t('hud.dreamrift.wake_hint', 'The bed or [%s]: wake up', 'Кровать или [%s]: проснуться')

for i, (en, ru) in enumerate([('You do not dream yet', 'Ты пока не видишь снов'), ('Sleeper', 'Спящий'), ('Lucid', 'Осознанный'), ('Walker', 'Ходок'), ('Weaver', 'Ткач')]):
    t(f'sonnik.dreamrift.rank.{i}', en, ru)
t('sonnik.dreamrift.stats', 'Full sleeps: %s · dreams: %s', 'Полных снов: %s · грёз: %s')
t('sonnik.dreamrift.empty', 'The pages are empty. They fill in as you meet what they are about.', 'Страницы пусты. Они заполняются, когда встречаешь то, о чём они.')

def entry(key, title_en, title_ru, text_en, text_ru):
    t(f'sonnik.dreamrift.{key}.title', title_en, title_ru)
    t(f'sonnik.dreamrift.{key}.text', text_en, text_ru)


for key, en, ru in [
    ('entity.dream_moth.flutter', 'Moth flutters', 'Мотыль трепещет'), ('entity.dream_moth.hurt', 'Moth hurts', 'Мотылю больно'),
    ('entity.drowser.ambient', 'Drowser sighs', 'Дремотник вздыхает'), ('entity.drowser.hurt', 'Drowser hurts', 'Дремотнику больно'), ('entity.drowser.sand', 'Drowser throws sand', 'Дремотник бросает песок'),
    ('entity.sleepless.ambient', 'Sleepless mutters', 'Бессонный бормочет'), ('entity.sleepless.hurt', 'Sleepless hurts', 'Бессонному больно'),
    ('entity.sleepless.death', 'Sleepless falls', 'Бессонный падает'), ('entity.sleepless.wake', 'Sleepless wakes the sleepers', 'Бессонный будит спящих'),
    ('dream.fall_asleep', 'Someone falls asleep', 'Кто-то засыпает'), ('dream.wake_up', 'Someone wakes', 'Кто-то просыпается'), ('dream.wake_shock', 'Someone wakes with a start', 'Кто-то просыпается рывком'),
    ('dream.collect', 'Dream gathered', 'Грёза собрана'), ('item.dream_vial.fill', 'Vial fills', 'Фиал наполняется'), ('item.dream_vial.pour', 'Vial pours', 'Фиал выливается'),
    ('item.sleepy_sand.throw', 'Sand thrown', 'Бросок песка'), ('item.sleepy_sand.burst', 'Sand bursts', 'Песок рассыпается'),
    ('item.hand_bell.ring', 'Bell rings', 'Звенит колокольчик'), ('item.moth_net.swing', 'Net swings', 'Взмах сачка'), ('item.moth_net.catch', 'Moth caught', 'Мотыль пойман'),
    ('item.sonnik.page', 'Page turns', 'Шелест страницы'), ('block.headboard.hum', 'Headboard hums', 'Изголовье гудит'),
    ('block.alarm_clock.ring', 'Alarm clock rings', 'Звонит будильник'), ('block.sleep_hourglass.turn', 'Hourglass turns', 'Часы переворачиваются'),
    ('music.lullaby', 'Lullaby', 'Колыбельная'), ('music.lullaby_broken', 'Lullaby falters', 'Колыбельная сбивается'),
    ('ambient.dream', 'A dream hums', 'Сон гудит'), ('ambient.edge', 'The edge of the dream gives', 'Край сна подаётся'),
    ('entity.shade.ambient', 'Shade breathes', 'Тень дышит'), ('entity.shade.hurt', 'Shade hurts', 'Тени больно'), ('entity.shade.death', 'Shade scatters', 'Тень рассеивается')]:
    t(f'subtitles.{M}.{key}', en, ru)
