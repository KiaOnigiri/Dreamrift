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
item('dream', 'Dream', 'Грёза', 'Gathered in dreams. Melts on waking unless kept in a vial.', 'Собирается во снах. Тает при пробуждении, если не убрать в фиал.')
item('dream_pollen', 'Dream Pollen', 'Пыльца грёз', 'Dreams that hold in the waking world.', 'Грёзы, которые держатся наяву.')
item('sleep_core', 'Core of Sleep', 'Сердцевина сна', 'The heart of every dreaming device.', 'Сердце всякого прибора для снов.')
item('tangled_thread', 'Tangled Thread', 'Спутанная нить', 'What is left of one who could not sleep.', 'То, что остаётся от не умевшего спать.')
item('sleepy_sand', 'Sleepy Sand', 'Сонный песок', 'Thrown: creatures fall asleep, players grow drowsy.', 'Бросок: мобы засыпают, игроки становятся сонными.')
item('dream_vial', 'Vial of Dreams', 'Фиал грёз')
item('travel_pillow', 'Travel Pillow', 'Походная подушка', 'Sleep anywhere, at any hour. Sets no spawn point.', 'Уснуть где угодно и когда угодно. Точку возрождения не ставит.')
item('sonnik', 'Dream Book', 'Сонник', 'Fills itself in as you learn.', 'Заполняется сам, пока ты узнаёшь новое.')
item('sonnik_page', 'Page of the Dream Book', 'Страница «Сонника»', 'Read it to learn one thing you did not know.', 'Прочти, чтобы узнать то, чего не знал.')
item('moth_net', 'Moth Net', 'Сачок', 'Catches a dream moth alive.', 'Ловит мотыля грёз живым.')
item('caught_moth', 'Caught Dream Moth', 'Пойманный мотыль грёз', 'For a moth lantern. Use on a block to let it go.', 'Для мотылькового фонаря. Нажми на блок, чтобы отпустить.')
item('hand_bell', 'Hand Bell', 'Колокольчик', 'Wakes one sleeper within four blocks.', 'Будит одного спящего в четырёх блоках.')
item('invigorating_brew', 'Invigorating Brew', 'Бодрящий отвар', 'For three minutes nothing can put you to sleep.', 'Три минуты тебя нельзя усыпить.')
item('dream_spindle', 'Spindle of Dreams', 'Веретено снов', 'Touch a sleeper with it to lie down beside them and enter their dream.', 'Коснись им спящего, чтобы лечь рядом и войти в его сон.')
item('dream_fragment', 'Scrap of a Dream', 'Обрывок сна', 'Lies in the dream of every kind of creature. Comes through into the waking world.', 'Лежит во сне каждого вида мобов. Проходит в явь.')
t('item.dreamrift.dream_fragment.of', 'Scrap of a Dream: %s', 'Обрывок сна: %s')
item('villager_token', "Villager's Token", 'Жетон жителя', "Taken from a villager's dream. Show it to a villager for better prices.", 'Взят из сна жителя. Покажи жителю, и цены станут ниже.')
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
entry('sonnik', 'This book', 'Эта книга',
      'It writes itself. Hold a thing, do a thing, and the page about it appears. Loose pages found in old chests add what you have not met yet.',
      'Она пишет себя сама. Возьми вещь в руки, сделай дело, и страница о нём появится. Страницы из старых сундуков добавляют то, чего ты ещё не встречал.')
entry('moth', 'Dream moths', 'Мотыли грёз',
      'They come out at night to flowers and lights and are gone by morning. Run at them and they flee. Their pollen is dreams that hold in the waking world. A net takes one alive.',
      'Вылетают ночью к цветам и свету, к утру исчезают. Побежишь на них и спугнёшь. Их пыльца и есть грёзы, только те, что держатся наяву. Сачком мотыля берут живым.')
entry('lantern', 'The moth lantern', 'Мотыльковый фонарь',
      'A moth behind glass gives light. At night, with flowers within four blocks, pollen slowly gathers in the lantern. Take it out with an empty hand.',
      'Мотыль за стеклом светит. Ночью, если в четырёх блоках есть цветы, в фонаре понемногу копится пыльца. Её вынимают пустой рукой.')
entry('drowser', 'Drowsers', 'Дремотники',
      'Little clouds of sand with a light inside. At night they hang over sleepers and harm no one. Struck, one draws itself up and showers you with sleepy sand. At dawn they are gone.',
      'Облачка песка с огоньком внутри. Ночью висят над спящими и никого не трогают. Ударишь, и Дремотник вытянется и осыплет тебя сонным песком. На рассвете исчезают.')
entry('sand', 'Sleepy sand', 'Сонный песок',
      'Thrown, it bursts into a cloud. Creatures in it fall asleep and wake from any hurt. A player grows drowsy; a second handful puts a drowsy player to sleep.',
      'Брошенный, рассыпается облаком. Мобы в нём засыпают и просыпаются от любого удара. Игрок становится сонным, а сонного вторая горсть укладывает спать.')
entry('core', 'The core of sleep', 'Сердцевина сна',
      'Every device for dreams is built around one. Drowsers sometimes leave it behind. One always lies in the chest of a sleeping shrine.',
      'Вокруг неё собран каждый прибор для снов. Иногда остаётся после Дремотника. В сундуке усыпальни лежит всегда.')
entry('headboard', "The dreamer's headboard", 'Изголовье сновидца',
      'Stand it within two blocks of a bed. Whoever sleeps in that bed goes into their own dream. By day it is a carved board; at night light runs along the carving.',
      'Ставится в двух блоках от кровати. Кто уснёт в этой кровати, попадёт в собственный сон. Днём это резная доска, ночью по резьбе бежит свет.')
entry('first_dream', 'Your dream', 'Твой сон',
      'In the middle is the room you fell asleep in. Around it float the places you live in most. The bed there, or the wake key, brings you back. Fall off and you wake too.',
      'В середине комната, где ты уснул. Вокруг парят места, где ты бываешь чаще всего. Кровать во сне или клавиша пробуждения возвращают назад. Упадёшь с края и тоже проснёшься.')
entry('dreams', 'Dreams', 'Грёзы',
      'Motes of warm light in the air of a dream, and lodes in its ground. Walk into a mote to take it. Dreams melt when you wake. Only a vial carries them out.',
      'Крупицы тёплого света в воздухе сна и залежи в его земле. В крупицу достаточно войти. Грёзы тают при пробуждении. Вынести их можно только в фиале.')
entry('vial', 'The vial of dreams', 'Фиал грёз',
      'The vial goes into the dream with you. Use it there and it draws in the dreams you hold, sixty-four at most. Awake, use it to pour them out; they will keep.',
      'Фиал уходит в сон вместе с тобой. Нажми им во сне, и он втянет грёзы из рук, не больше шестидесяти четырёх. Наяву им же выливают грёзы обратно, и они уже не растают.')
entry('body', 'The body', 'Тело',
      'While you dream, your body lies where you fell asleep, and everything you carried stays on it. Any blow to it wakes you at once and you take that blow.',
      'Пока ты во сне, тело лежит там, где ты уснул, и всё твоё остаётся на нём. Любой удар по телу сразу будит, и этот удар достаётся тебе.')
entry('time', 'Time', 'Время',
      'A minute in a dream is a minute awake. The moon in the dream sky is the clock: where it stands shows how long is left until dawn. A full sleep lasts five minutes or more.',
      'Минута во сне равна минуте наяву. Луна в небе сна и есть часы: её место показывает, сколько осталось до рассвета. Полный сон длится от пяти минут.')
entry('long_night', 'The long night', 'Долгая ночь',
      'While everyone sleeps, dawn waits; the first to wake brings the morning. But a night held back notices who holds it. Each bead in the ring round the moon is one of the Sleepless by your body.',
      'Пока спят все, рассвет ждёт, и утро приносит первый проснувшийся. Но ночь, которую держат, замечает того, кто её держит. Каждая бусина в кольце вокруг луны — один Бессонный у твоего тела.')
entry('sleepless', 'The Sleepless', 'Бессонные',
      'From afar a traveller with a lantern. Close by, the lantern is its eyes. It walks dark forests and swamps at night, wakes every sleeper near it and goes to them. Daylight has no place for it.',
      'Издали путник с фонарём. Вблизи видно, что фонарь — это его глаза. Ночью ходит по тёмным лесам и болотам, будит всех спящих рядом и идёт к ним. Днём ему нет места.')
entry('edge', 'The edge of the dream', 'Край сна',
      'A dream has an edge. It gives like a skin and throws you back. They say something lies beyond it, but not for one who has only just learnt to sleep.',
      'У сна есть край. Он подаётся, как кожа, и отбрасывает назад. Говорят, за ним что-то есть, но не для того, кто едва научился спать.')
entry('diary', 'The diary of the day', 'Дневник дня',
      'What happened to you by day comes into the night. A fall leaves a pit with dreams at the bottom. Rare ore glitters in the ground. Another world hangs overhead. Each comes once.',
      'То, что случилось днём, приходит в ночь. Падение оставляет пропасть с грёзами на дне. Редкая руда блестит в земле. Чужой мир висит над головой. Всё это приходит один раз.')
entry('shade', 'Shades', 'Тени',
      'What killed you by day walks your dream at night: its outline, a size too large and without light. Kill it and it gives up dreams.',
      'То, что убило тебя днём, ночью ходит по твоему сну: его очертание, чуть крупнее настоящего и без света. Убьёшь тень, и она отдаст грёзы.')
entry('pillow', 'The travel pillow', 'Походная подушка',
      'For one who already dreams: sleep on any firm ground, by day or night. The body lies in the open. No bed, so nothing in the dream to wake by but the key.',
      'Для того, кто уже видит сны: уснуть на любой твёрдой земле, днём или ночью. Тело лежит под открытым небом. Кровати нет, поэтому будит только клавиша.')
entry('hourglass', 'The hourglass of sleep', 'Песочные часы сна',
      'Stand it within three blocks of the bed and turn it before lying down: a third of the night, half, or all. When the sand is out you wake by yourself, and that brings no Sleepless.',
      'Ставятся в трёх блоках от кровати и переворачиваются перед сном: треть ночи, половина или вся. Песок вышел, и ты проснулся сам, не дожидаясь Бессонных.')
entry('alarm', 'The alarm clock', 'Будильник',
      'Wakes every sleeper within sixteen blocks on a redstone signal, or when a stranger comes within four blocks of a sleeping body.',
      'Будит всех спящих в шестнадцати блоках по сигналу редстоуна или когда к спящему телу на четыре блока подходит чужой.')
entry('bell', 'The hand bell', 'Колокольчик',
      'Its ring wakes the nearest sleeper within four blocks: a body, a creature, a villager. Nobody else is troubled.',
      'Его звон будит ближайшего спящего в четырёх блоках: тело, моба, жителя. Остальных не тревожит.')
entry('brew', 'The invigorating brew', 'Бодрящий отвар',
      'Sugar and cocoa in a bottle. For three minutes neither sand nor anything else puts you to sleep. When it wears off, drowsiness rolls over you for ten seconds.',
      'Сахар и какао в пузырьке. Три минуты тебя не возьмёт ни песок, ни что другое. Когда отвар кончается, на десять секунд накатывает сонливость.')
entry('shrine', 'Sleeping shrines', 'Усыпальни',
      'Small ruins with a stone couch, a light that has not gone out, and flowers around. No one guards them. People slept here once in order to dream.',
      'Небольшие руины с каменным ложем, негаснущим огнём и цветами вокруг. Их никто не стережёт. Когда-то здесь спали, чтобы видеть сны.')

entry('creature_sleep', 'Creatures sleep', 'Сон мобов',
      'Animals sleep at night. The undead sleep by day where it is dark. A sleeper does not see or hunt, and wakes from a blow or from someone running close by.',
      'Животные спят ночью. Нежить спит днём там, где темно. Спящий не видит и не охотится, а просыпается от удара или от того, кто пробежит рядом.')
entry('spindle', 'The spindle of dreams', 'Веретено снов',
      'Touch a sleeping creature with it and you lie down beside it and step into its dream. Your body stays there on the ground. When the creature wakes, the dream goes out.',
      'Коснись им спящего моба, и ты ляжешь рядом и шагнёшь в его сон. Тело останется лежать на земле. Когда моб проснётся, сон погаснет.')
entry('mob_dreams', 'Dreams of creatures', 'Сны мобов',
      'A cow dreams of a meadow, a bat of a cave, a villager of the market. The hunted dream of what hunts them: such dreams are dark and shades walk in them, but there are more dreams to gather.',
      'Корове снится луг, летучей мыши пещера, жителю рынок. Тем, на кого охотятся, снится охотник: такие сны темны, в них бродят тени, зато грёз там больше.')
entry('fragments', 'Scraps of dreams', 'Обрывки снов',
      'In the dream of each kind of creature lies a scrap of that dream: always the first time, one time in four after. It comes through into the waking world. Many things are made from scraps of many kinds.',
      'Во сне каждого вида мобов лежит обрывок этого сна: в первый раз всегда, потом один раз из четырёх. Он проходит в явь. Из обрывков разных видов делают многое.')
entry('token', "A villager's token", 'Жетон жителя',
      'A villager stands in its own dream behind a stall. Spoken to, it gives a token, once a dream. Shown to a villager awake, the token brings prices down.',
      'Житель стоит в собственном сне за прилавком. Заговори с ним, и он даст жетон, один за сон. Покажи жетон жителю наяву, и цены станут ниже.')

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
