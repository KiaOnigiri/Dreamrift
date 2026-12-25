# What the mod says by itself: in the chat, over the hotbar, in toasts and in its commands (1.1.0). It is said the way the game says such things: what has happened, what is
# needed, how much of it; no more than that. Whoever writes a new message writes it here. One line each: key | English | Russian. What stands in the book stays the book's.
_APART = ('hotel', 'bed', 'waking', 'deep')                                              # the chapters beside the way say theirs in files of their own, by the same rule
_SAID = '''
altar.not_midnight | The candles can only be lit at midnight | Свечи можно зажечь только в полночь
anchor.adrift | This anchor has no owner | У этого якоря нет владельца
anchor.nest | An anchor can't be set here | Здесь нельзя установить якорь
anchor.not_plane | An anchor can't be set here | Здесь нельзя установить якорь
anchor.not_yours | Anchor of %s | Якорь игрока %s
anchor.whose | Anchor of %s | Якорь игрока %s
and | %s and %s | %s и %s
bottle.no_stream | There is no stream nearby | Рядом нет потока
bottle.not_plane | A letter can't be sent from here | Отсюда письмо не отправить
collar.already | %s already has a collar | %s: ошейник уже надет
collar.wild | It must be tamed first | Сначала нужно приручить
companion.calf_tired | The whale calf is resting | Китёнок отдыхает
companion.scattered | Companion scattered: %s | Спутник рассеян: %s
compass.no_posts | No known wayposts | Нет известных вешек
compass.post | Compass target: %s | Цель компаса: %s
compass.rifts | Compass target: nearest rift | Цель компаса: ближайший разлом
dream_fading | This dream is about to end | Сон скоро закончится
eater.not_hungry | The seed can't be used yet | Семя пока нельзя использовать
enter.key | This dream needs a key | Для этого сна нужен ключ
enter.no_dream | You can't enter now | Сейчас войти нельзя
enter.no_headboard | Dreams are not available | Сны недоступны
enter.not_lucid | You can't enter this dream yet | Вы пока не можете войти в этот сон
enter.sealed | The rift is sealed | Разлом закрыт
enter.weary | You can't fall asleep | Вы не можете уснуть
fastener.already | This place is already fastened | Это место уже закреплено
fastener.no_place | There is nothing to fasten here | Здесь нечего закреплять
fastener.not_own | That can't be used here | Здесь это использовать нельзя
figure.mine.fought | Your memory of %s: a fight | Ваше воспоминание об игроке %s: бой
figure.mine.shared | Your memory of %s: a shared dream | Ваше воспоминание об игроке %s: общий сон
figure.mine.traded | Your memory of %s: a trade | Ваше воспоминание об игроке %s: обмен
figure.mine.wrote | Your memory of %s: a letter | Ваше воспоминание об игроке %s: письмо
figure.other.fought | %2$s's memory of %1$s: a fight | %2$s: воспоминание об игроке %1$s (бой)
figure.other.shared | %2$s's memory of %1$s: a shared dream | %2$s: воспоминание об игроке %1$s (общий сон)
figure.other.traded | %2$s's memory of %1$s: a trade | %2$s: воспоминание об игроке %1$s (обмен)
figure.other.wrote | %2$s's memory of %1$s: a letter | %2$s: воспоминание об игроке %1$s (письмо)
figure.you.fought | %s's memory of you: a fight | %s: воспоминание о вас (бой)
figure.you.shared | %s's memory of you: a shared dream | %s: воспоминание о вас (общий сон)
figure.you.traded | %s's memory of you: a trade | %s: воспоминание о вас (обмен)
figure.you.wrote | %s's memory of you: a letter | %s: воспоминание о вас (письмо)
fire.alone | There is nobody else by the lighthouse | У маяка больше никого нет
fire.hands | Your hands must be empty | Руки должны быть свободны
first.keep_done | Already used in this sleep | Уже использовано в этом сне
first.keep_home | That can't be used here | Здесь это использовать нельзя
first.says.1 | So the story is still being read. | Значит, историю ещё читают.
first.says.2 | I went too far up the streams. There is no way back from here. | Я зашёл слишком далеко вверх по потокам. Обратной дороги отсюда нет.
first.says.3 | Is my body still breathing? Then it dreams without me. | Моё тело ещё дышит? Тогда оно видит сон без меня.
first.says.4 | Only a Weaver can bring me back. | Вернуть меня может только Ткач.
first.says.5 | Do they still light candles by my bed? | У моего изголовья ещё жгут свечи?
first.says.6 | Go back while the bridge is standing. | Возвращайся, пока стоит мост.
first.stand_blank | The stand is empty | Пюпитр пуст
first.stand_short | Pages: %s/%s | Страниц: %s/%s
forge.light_sleep | Someone is near your body | Рядом с вашим телом кто-то есть
garden.elsewhere | A garden bed can't be placed here | Здесь нельзя поставить грядку
garden.far | A garden bed can't be placed here | Здесь нельзя поставить грядку
garden.many | Garden beds in one dream: %s at most | Грядок в одном сне: не больше %s
gaze.asleep | This player is asleep | Этот игрок спит
gaze.guarded | This land is protected | Эта территория защищена
gaze.key | This player's key is required | Нужен ключ этого игрока
gaze.no_thread | The thread is not tied to anyone | Нить ни к кому не привязана
gaze.nothing | There is nothing below you | Под вами ничего нет
gaze.rest | Available again in %s s | Будет доступно через %s с
gaze.taut | The target is too far away | Цель слишком далеко
gift.none | This gift is not available | Этот дар недоступен
globe.empty | There is nothing to save here | Здесь нечего сохранять
hint.none | No more hints | Подсказок больше нет
key.is | Key to the dream of %s | Ключ от сна игрока %s
key.no_dream | You have no dream yet | У вас ещё нет сна
lighthouse.cost | Dreams required: %s | Нужно грёз: %s
loom.guardians_full | Guardians in one dream: %s at most | Стражей в одном сне: не больше %s
loom.isles_full | Woven islands: %s at most | Тканых островов: не больше %s
loom.loom_far | Too far from the bed | Слишком далеко от кровати
loom.loom_one | There is a loom in this dream already | В этом сне уже есть станок
loom.own_dream | That can't be used here | Здесь это использовать нельзя
lost_trader.nothing | He has none of your lost items | У него нет ваших потерянных вещей
mail.unknown | %s was not found, or their mailbox is full | Получатель %s не найден или его ящик полон
maze.again | You have already received the reward here | Награда здесь уже получена
memory.faint | No such place was found nearby | Такого места поблизости не найдено
memory.need | Memory shards of one kind required: %s | Нужно осколков памяти одного вида: %s
mirror.plane | That can't be used here | Здесь это использовать нельзя
monocle.not_plane | There are no rifts here | Здесь нет разломов
monocle.nothing | No rifts in this direction | В этом направлении разломов нет
monocle.rift | Rift: %1$s. Distance: %2$s | Разлом: %1$s. Расстояние: %2$s
needle.nightmare | Can't be used during a nightmare | Нельзя использовать во время кошмара
needle.no_dreams | Dreams required: %s | Нужно грёз: %s
needle.not_edge | That can't be used here | Здесь это использовать нельзя
needle.not_own | That can't be used here | Здесь это использовать нельзя
nest.ask_island | Give up the island of the place at %s, %s (%s)? It will be removed from your dream for good. Use the bowl again to confirm | Отдать остров места %s, %s (%s)? Он будет удалён из вашего сна навсегда. Для подтверждения используйте чашу ещё раз
nest.feeding | The Nest is taken | Гнездо занято
nest.island_home | This island can't be given | Этот остров отдать нельзя
nest.maw_shut | The way is shut | Проход закрыт
nest.vial_short | Dreams in the vial: %s/%s | Грёз в фиале: %s/%s
only_in_dream | Works only in a dream | Работает только во сне
page_nothing | You already know this | Вы это уже знаете
pillow.already | You are already asleep | Вы уже спите
pillow.no_headboard | Dreams are not available | Сны недоступны
pillow.not_standing | You have to stand on solid ground | Нужно стоять на твёрдой поверхности
pillow.weary | You can't fall asleep | Вы не можете уснуть
plane.no_building | You can't build here | Здесь нельзя строить
rapids.chest_empty | The chest is locked | Сундук закрыт
rapids.clock | %s | %s
rapids.done.1 | Rapids completed: %s. Bronze | Пороги пройдены: %s. Бронза
rapids.done.2 | Rapids completed: %s. Silver | Пороги пройдены: %s. Серебро
rapids.done.3 | Rapids completed: %s. Gold | Пороги пройдены: %s. Золото
reading.read | There is nothing new for you here | Здесь больше нет ничего нового
riddle.again | You have already received the reward here | Награда здесь уже получена
rift.of | Dream of %s | Сон: %s
rift.spindle | The rift does not let you in | Разлом вас не пропускает
rod.no_stream | There is no stream here | Здесь нет потока
rod.not_plane | There is no stream here | Здесь нет потока
ruin.notes_full | No more notes can be left here | Здесь больше нельзя оставлять записки
ruin.of | Ruin of the dream of %s | Руина сна игрока %s
ruin.off | While you are away your dream will not become a ruin on the plane | Во время вашего отсутствия ваш сон не станет руиной на плане снов
ruin.on | If you are away for a long time your dream may become a ruin on the plane | При долгом отсутствии ваш сон может стать руиной на плане снов
seal.locked | The door is sealed | Дверь запечатана
seed.already | There is a seed here already | Здесь уже есть семя
seed.awake | Works only in a dream | Работает только во сне
seed.captain_has | There is a seed here already | Здесь уже есть семя
seed.creature | That can't be used here | Здесь это использовать нельзя
seed.night_light | No effect: a night light is near | Не действует: рядом ночник
seed.no_rules | You have not learned any rules yet | Вы ещё не изучили ни одного правила
seed.rule | Rule of the seed: %s | Правило семени: %s
seed.rule_none | Rule of the seed: random | Правило семени: случайное
seed.their_already | There is a seed here already | Здесь уже есть семя
seed.their_light | No effect: a night light is near | Не действует: рядом ночник
shard.gone | This memory no longer belongs to anyone | Это воспоминание больше никому не принадлежит
shard.guarded | This land is protected | Эта территория защищена
shard.one | No more tonight | Этой ночью больше нельзя
shard.rule | Shards can't be taken on this server | На этом сервере осколки забирать нельзя
shoal.empty | There is nothing here | Здесь ничего нет
spindle.already | You are already asleep | Вы уже спите
spindle.awake | The target is not asleep | Цель не спит
spindle.loud | The target can hear you | Цель вас слышит
spindle.no_headboard | Dreams are not available | Сны недоступны
spindle.player | You can't enter this dream yet | Вы пока не можете войти в этот сон
spindle.weary | You can't fall asleep | Вы не можете уснуть
spool.no_edge | There is no edge in front of you | Перед вами нет края
table.need | Scraps of one kind required: %s | Нужно обрывков одного вида: %s
table.no_book | There is no book on the table | На столе нет книги
thread.nowhere | There is nothing here to tie the thread to | Здесь нить не к чему привязать
thread.wild | The thread can't be tied to this creature | К этому существу нить не привязать
together.agreed | Shared dream with %s | Общий сон с игроком %s
together.asked | %s offers a shared dream | %s предлагает общий сон
together.offered | Shared dream offered: %s | Предложен общий сон: %s
too_deep | You can't wake up yet | Проснуться пока нельзя
trial.already | You already have a trial for your next sleep | На следующий сон уже назначено испытание
trial.awake_only | Can only be drunk while awake | Можно выпить только наяву
trial.flask_empty | The flask is empty | Флакон пуст
trial.flask_full | This flask is already full | Этот флакон уже заполнен
trial.gone | This trial no longer exists | Этого испытания больше не существует
trial.locked | The chest is locked | Ларец заперт
trial.no_rules | none | нет
trial.not_yours | This trial belongs to another player | Это испытание другого игрока
trial.on_isle | The chest can't be placed here | Здесь нельзя поставить ларец
trial.one | There is already a trial chest in your dream | В вашем сне уже есть ларец испытания
trial.passed | Trial completed: %s | Испытание пройдено: %s
trial.rule_laid | Rules: %s | Правила: %s
trial.rule_twice | This rule has already been added | Это правило уже добавлено
trial.rule_unsolved | You have not solved this rule | Вы ещё не разгадали это правило
trial.rules_cleared | Rules removed | Правила удалены
trial.rules_full | Rules in one trial: %s at most | Правил в одном испытании: не больше %s
trial.rules_none | The trial has no rules | У испытания нет правил
trial.seed_blank | The seed has no rule | У семени нет правила
trial.state_open | Rules: %s | Правила: %s
trial.state_proven | Completed by its author. Rules: %s | Пройдено автором. Правила: %s
trial.state_unproven | Not completed by its author. Rules: %s | Ещё не пройдено автором. Правила: %s
trial.unproven | The author has not completed this trial yet | Автор ещё не прошёл это испытание
trial.weaver | You can't use this yet | Вы пока не можете это использовать
trophy.already | This trophy is already in your dream | Такой трофей уже есть в вашем сне
twin.in_dream | The chest can't be placed here | Здесь нельзя поставить ларец
twin.refused | This item can't be put into the twin chest | Этот предмет нельзя положить в двойной ларец
twin.rule | This chest belongs to another player | Этот ларец принадлежит другому игроку
twin.sealed | The chest is sealed by a dream catcher | Ларец закрыт ловцом снов
twin.second | You already have a twin chest placed | Ваш двойной ларец уже установлен
uninvited.says.bundle | That is not yours. Not mine either. | Это не твоё. И не моё.
uninvited.says.idle.1 | How did you get here? | Как ты сюда попал?
uninvited.says.idle.2 | I only took one. You have plenty of them. | Я взял только одно. У тебя их много.
uninvited.says.idle.3 | I have no memories of my own left. | Своих воспоминаний у меня не осталось.
uninvited.says.idle.4 | Don't wake me up. | Не буди меня.
uninvited.says.seeded | Take that away. | Убери это.
uninvited.says.taken_back | Take it. I will come again anyway. | Забирай. Я всё равно приду ещё.
uninvited.seeded_already | There is already a seed here | Здесь уже есть семя
vial | Dreams in the vial: %s/%s | Грёз в фиале: %s/%s
watched.by | %s is looking through your eyes | %s смотрит вашими глазами
waypost.not_plane | A waypost can't be set here | Здесь нельзя установить вешку
well.silent | Nothing found nearby | Поблизости ничего не найдено
well.whisper | Nearest dream place: %s | Ближайшее место снов: %s
whale.called_already | The whale will not come again tonight | Этой ночью кит больше не придёт
whale.far | It can't be reached from here | Отсюда не дотянуться
whale.nowhere | There is no far bank in this direction | В этом направлении нет другого берега
whereabouts | %s, %s blocks away | %s, расстояние: %s
'''
_ELSE = '''
omen.dreamrift.abode | Nearest abode: %s | Ближайшая обитель: %s
omen.dreamrift.crypt | Nearest Black Crypt: %s | Ближайшая Чёрная усыпальница: %s
omen.dreamrift.mine | Nearest mineshaft: %s | Ближайшая шахта: %s
omen.dreamrift.nothing | Nothing found nearby | Поблизости ничего не найдено
omen.dreamrift.place | Nearest dream place: %s | Ближайшее место снов: %s
omen.dreamrift.raid | You have Bad Omen | На вас дурное знамение
omen.dreamrift.ship | Nearest shipwreck: %s | Ближайшее затонувшее судно: %s
omen.dreamrift.temple | Nearest temple: %s | Ближайший храм: %s
omen.dreamrift.trader | Wandering trader: %s | Странствующий торговец: %s
omen.dreamrift.village | Nearest village: %s | Ближайшая деревня: %s
fear.dreamrift.chase.hint | It speeds up when you run | Оно ускоряется, когда вы бежите
fear.dreamrift.darkness.hint | A light goes out when you look away from it | Огонь гаснет, если от него отвернуться
fear.dreamrift.doors.hint | The exit is the door you came in by | Выход там, где вы вошли
fear.dreamrift.double.hint | It repeats everything you do | Оно повторяет все ваши действия
fear.dreamrift.falling.hint | Falling does no harm here | Падение здесь не опасно
fear.dreamrift.familiar.hint | The false one has no shadow | У подделки нет тени
fear.dreamrift.lateness.hint | The faster you go, the further away it gets | Чем быстрее вы идёте, тем дальше цель
fear.dreamrift.mire.hint | It holds whoever moves | Оно держит того, кто двигается
fear.dreamrift.silence.hint | It comes to your steps, but a bell drives it away | Оно идёт на звук шагов, но колокол его прогоняет
gift.dreamrift.calm.hint | Your hunger is satisfied | Голод утолён
gift.dreamrift.fearless.hint | Less damage until noon | Меньше урона до полудня
gift.dreamrift.gratitude.hint | A discount from the villager you healed and a present by the bed | Скидка у вылеченного жителя и подарок у кровати
gift.dreamrift.inspiration.hint | 25%% more experience until noon | На 25%% больше опыта до полудня
gift.dreamrift.rested.hint | Faster digging and attacks until noon | Быстрее копание и удары до полудня
command.dreamrift.invasion.off | Invasions are now disabled. The Great Nightmare has been removed | Нашествия отключены. Большой кошмар убран
command.dreamrift.invasion.on | Invasions are now enabled | Нашествия включены
command.dreamrift.mode.is | Access to players' dreams: %s | Доступ к снам игроков: %s
command.dreamrift.mode.set | Access to players' dreams is now set to: %s | Доступ к снам игроков изменён: %s
command.dreamrift.numbers.count | Settings: %s, changed: %s. File: config/dreamrift-numbers.json, descriptions: dreamrift-numbers.txt | Настроек: %s, изменено: %s. Файл: config/dreamrift-numbers.json, описания: dreamrift-numbers.txt
command.dreamrift.numbers.line | %s = %s (default %s) | %s = %s (по умолчанию %s)
command.dreamrift.numbers.reloaded | Settings reloaded: %s, changed: %s. Sent to the players online | Настройки перезагружены: %s, изменено: %s. Отправлены игрокам в сети
command.dreamrift.seepage.off | Seepage of dreams is now disabled | Просачивание снов отключено
command.dreamrift.seepage.on | Seepage of dreams is now enabled | Просачивание снов включено
advancement.dreamrift.all_fears.desc | Solve nightmares of all nine rules | Разгадайте кошмары со всеми девятью правилами
advancement.dreamrift.root.desc | Explore the world of dreams | Исследуйте мир снов
advancement.dreamrift.whole_book.desc | Open every chapter of the Dream Book and read all twelve pages of the old story | Откройте все главы «Сонника» и прочитайте все двенадцать страниц старой истории
screen.dreamrift.book.intro | Chapters open as you play. Point at **???** to see what opens a chapter. | Главы открываются по ходу игры. Наведите на **???**, чтобы узнать, что откроет главу.
screen.dreamrift.book.locked | Chapter locked | Глава закрыта
screen.dreamrift.book.mark | Add a bookmark | Добавить закладку
screen.dreamrift.book.marks_full | No free bookmarks: eight at most | Свободных закладок нет: не больше восьми
screen.dreamrift.book.search | Search | Поиск
screen.dreamrift.book.sky | Stars are given for deeds. A star of a constellation costs its number: the first one star, the fifth five. They are lit in order.\\n\\nStars available: **%s**.\\n\\nWhat gives stars and what they do: [[constellations]]. | Звёзды дают за дела. Звезда созвездия стоит столько, какой у неё номер: первая одну, пятая пять. Зажигать их нужно по порядку.\\n\\nДоступно звёзд: **%s**.\\n\\nЗа что дают звёзды и что они делают: [[constellations]].
screen.dreamrift.book.unmark | Remove the bookmark | Убрать закладку
screen.dreamrift.constellations.hint | Stars available: %s. Select the next star | Доступно звёзд: %s. Выберите следующую звезду
screen.dreamrift.letter.hint | The finder will see your name under the letter | Нашедший увидит под письмом ваше имя
screen.dreamrift.note | Text of the note | Текст записки
screen.dreamrift.star.cost | Cost: %s | Цена: %s
screen.dreamrift.star.later | Light the previous stars first | Сначала зажгите предыдущие
screen.dreamrift.star.lit | Lit | Зажжена
screen.dreamrift.waypost | Name of the waypost | Название вешки
hud.dreamrift.wake_hint | Bed or [%s]: wake up | Кровать или [%s]: проснуться
hud.dreamrift.watched_by | %s is looking through your eyes | %s смотрит вашими глазами
hud.dreamrift.window | Your room | Ваша комната
death.attack.dreamrift.woven_guardian | %1$s was slain by a Woven Guardian | %1$s убит тканым стражем
star.dreamrift.guardian.1.text | More damage in your own dream | Больше урона в своём сне
star.dreamrift.guardian.2.text | Intruders in your dream are visible through walls at once | Посторонние в вашем сне сразу видны сквозь стены
star.dreamrift.guardian.3.text | Falling or dying on the plane costs half of the dreams, not all | При падении или смерти на плане теряется половина грёз, а не все
star.dreamrift.guardian.4.text | Wandering nightmares notice you from half the distance | Блуждающие кошмары замечают вас с вдвое меньшего расстояния
star.dreamrift.guardian.5.text | Weariness passes twice as fast | Разбитость проходит вдвое быстрее
star.dreamrift.interpreter.1.text | Lodes give 20%% more dreams | Залежи дают на 20%% больше грёз
star.dreamrift.interpreter.2.text | The vial holds 96 dreams instead of 64 | Фиал вмещает 96 грёз вместо 64
star.dreamrift.interpreter.3.text | The interpreter's table needs two scraps instead of three | Столу толкователя нужно два обрывка вместо трёх
star.dreamrift.interpreter.4.text | Fish on a stream bite twice as fast | На потоке клюёт вдвое быстрее
star.dreamrift.interpreter.5.text | Nearby onirite is visible through dreamstone | Онирит поблизости виден сквозь дрёмокамень
star.dreamrift.wanderer.1.text | Flight in your own dream lasts twice as long | Полёт в своём сне длится вдвое дольше
star.dreamrift.wanderer.2.text | Streams do not carry you back | Потоки не сносят вас назад
star.dreamrift.wanderer.3.text | The spool weaves a bridge of up to 32 blocks | Катушка ткёт мост до 32 блоков
star.dreamrift.wanderer.4.text | Higher and longer jumps on the plane | Выше и дальше прыжки на плане
star.dreamrift.wanderer.5.text | Once per sleep: sneak and touch a stream with an empty hand to call a whale | Раз за сон: присядьте и коснитесь потока пустой рукой, чтобы позвать кита
forge.dreamrift.status.0 | Put in an item, a crystal and a catalyst | Положите предмет, кристалл и катализатор
forge.dreamrift.status.1 | This item can't be used here | Этот предмет не подходит
forge.dreamrift.status.2 | A socket can be opened | Можно открыть гнездо
forge.dreamrift.status.3 | Sockets are opened in order | Гнёзда открываются по порядку
forge.dreamrift.status.4 | Ready. Sleep a full sleep nearby | Готово. Проспите рядом полный сон
forge.dreamrift.status.5 | No free socket | Нет свободного гнезда
forge.dreamrift.status.6 | These items can't be combined | Эти предметы не сочетаются
forge.dreamrift.status.7 | The item already has this property | У предмета уже есть это свойство
forge.dreamrift.status.8 | The last property can be removed. The crystal is returned raw | Последнее свойство можно снять. Кристалл вернётся сырым
forge.dreamrift.status.9 | Ready. Waiting for %s to sleep | Готово. Ожидается сон игрока %s
forge.dreamrift.spent | Used. Restored by a full sleep | Использовано. Восстановится после полного сна
forge.dreamrift.deed | Socket %s: %s | Гнездо %s: %s
forge.dreamrift.deed.blocked | hits blocked at night %s/%s | отбито ударов ночью %s/%s
forge.dreamrift.deed.boss | defeat the Night Terror or the Eater of Dreams with this item | победить Ночного кошмара или Пожирателя снов с этим предметом
forge.dreamrift.deed.caught | catches %s/%s | поймано %s/%s
forge.dreamrift.deed.kills | Sleepless killed %s/%s | убито Бессонных %s/%s
forge.dreamrift.deed.long | sleep a long night in it and wake up by yourself | проспать в нём долгую ночь и проснуться самому
forge.dreamrift.deed.mined | blocks mined on the plane %s/%s | добыто блоков на плане %s/%s
forge.dreamrift.deed.sleeps | full sleeps with this item %s/%s | полных снов с этим предметом %s/%s
station.dreamrift.full | Take the finished item | Заберите готовый предмет
forge.dreamrift.property.air_step.does | A second jump in mid-air, once every 20 seconds | Второй прыжок в воздухе, раз в 20 секунд
forge.dreamrift.property.bat_sense.does | In full darkness shows mobs within 8 blocks | В полной темноте показывает мобов в 8 блоках
forge.dreamrift.property.body_anchor.does | Sleepwalking does not move your body | Лунатизм не перемещает ваше тело
forge.dreamrift.property.calm.does | Drowsiness and Bad Dream pass twice as fast | Сонливость и Дурной сон проходят вдвое быстрее
forge.dreamrift.property.cat_ward.does | Phantoms do not attack | Фантомы не нападают
forge.dreamrift.property.cloud_sole.does | A third less fall damage | Урон от падения на треть меньше
forge.dreamrift.property.dream_harvest.does | Mobs killed at night sometimes drop dream pollen | Мобы, убитые ночью, иногда оставляют пыльцу грёз
forge.dreamrift.property.fear.does | A hit makes a mob flee for 4 seconds, once every 30 seconds. No effect on bosses | Удар обращает моба в бегство на 4 секунды, раз в 30 секунд. Не действует на боссов
forge.dreamrift.property.fish_breath.does | Twice as much air under water | Запас воздуха под водой вдвое больше
forge.dreamrift.property.fox_run.does | 10%% more speed at night | Скорость ночью на 10%% больше
forge.dreamrift.property.golem_weight.does | Half the knockback | Отбрасывание вдвое слабее
forge.dreamrift.property.hunter.does | 25%% more damage to the remembered kind of mob | Урон по запомненному виду мобов на 25%% больше
forge.dreamrift.property.light_sleep.does | Wakes you when a player comes within 6 blocks of your body | Будит вас, если к телу на 6 блоков подошёл другой игрок
forge.dreamrift.property.loyalty.does | After your death it stays in your dream. Collect it there | После смерти остаётся в вашем сне. Заберите предмет оттуда
forge.dreamrift.property.lulling.does | Every fifth hit applies Drowsiness | Каждый пятый удар накладывает Сонливость
forge.dreamrift.property.moon_catch.does | At night sometimes catches a scrap of a fish's dream | Ночью иногда вылавливает обрывок сна рыбы
forge.dreamrift.property.moon_gaze.does | Night vision at night under the open sky | Ночное зрение ночью под открытым небом
forge.dreamrift.property.moon_lode.does | At night every tenth ore drops twice as much | Ночью каждая десятая руда даёт двойную добычу
forge.dreamrift.property.quiet_hand.does | Mining does not wake sleepers and is not heard by sculk | Добыча блоков не будит спящих и не слышна скалку
forge.dreamrift.property.sand_hide.does | Melee attackers get Drowsiness, once every 20 seconds | Атакующий вблизи получает Сонливость, раз в 20 секунд
forge.dreamrift.property.sleep_mending.does | Restores 10%% of durability every sleep | Восстанавливает 10%% прочности за каждый сон
forge.dreamrift.property.sleep_not_death.does | A fatal hit puts you to sleep with one heart. Restored by a full sleep | Смертельный удар усыпляет вас с одним сердцем. Восстанавливается после полного сна
forge.dreamrift.property.sleepy_string.does | Every fifth arrow puts its target to sleep | Каждая пятая стрела усыпляет цель
forge.dreamrift.property.soft_step.does | At night your steps do not wake sleepers or set off alarm clocks | Ночью шаги не будят спящих и не включают будильник
forge.dreamrift.property.spider_tread.does | Cobwebs do not slow you down | Паутина не замедляет
forge.dreamrift.property.third_eye.does | At night shows sleepers within 16 blocks through walls | Ночью показывает спящих в 16 блоках сквозь стены
forge.dreamrift.property.waking_dash.does | No damage for 3 seconds after being woken by a hit | 3 секунды без урона после пробуждения от удара
forge.dreamrift.property.ward.does | You can't be put to sleep while the shield is raised | Пока щит поднят, усыпить вас нельзя
sonnik.dreamrift.rank.0 | No rank yet | Ступени пока нет
sonnik.dreamrift.stats | Full sleeps: %s · dreams: %s | Полных снов: %s · грёз: %s
sonnik.dreamrift.rapids.note | Best time: %s. Runs: %s | Лучшее время: %s. Заплывов: %s
sonnik.dreamrift.lighthouse.note | Lighthouses lit: %s | Зажжено маяков: %s
sonnik.dreamrift.lost_trader.note | Your items at the trader: %s | Ваших вещей у торговца: %s
sonnik.dreamrift.reading_room.note | Reading rooms read: %s | Прочитано читален: %s
sonnik.dreamrift.migration.note | Harvested from the gardens: %s | Собрано в садах: %s
sonnik.dreamrift.forgotten_dreams.note | Ruins visited: %s | Посещено руин: %s
sonnik.dreamrift.riddles.note | Riddles solved: %s | Решено загадок: %s
sonnik.dreamrift.alien_memory.note | Knots untied: %s | Распущено узлов: %s
sonnik.dreamrift.first_island.note | Visits: %s | Посещений: %s
sonnik.dreamrift.constellations.note | Stars received: %s. Lit: %s | Получено звёзд: %s. Зажжено: %s
sonnik.dreamrift.companions.note | Companion: %s | Спутник: %s
sonnik.dreamrift.uninvited.note | Visits: %s. Driven off: %s. Memories stolen now: %s | Визитов: %s. Прогнан: %s. Украдено воспоминаний сейчас: %s
sonnik.dreamrift.dream_of_you.note | Encounters with your own figure: %s | Встреч со своей фигурой: %s
sonnik.dreamrift.invasion.note | Great Nightmares defeated with you: %s. Unsolved nightmares on the server: %s/%s | Побеждено Больших кошмаров с вашим участием: %s. Неразгаданных кошмаров на сервере: %s/%s
sonnik.dreamrift.invasion.note_abroad | The Great Nightmare is on the plane now. Defeated with you: %s | Большой кошмар сейчас на плане снов. Побеждено с вашим участием: %s
sonnik.dreamrift.bottles.note | Letters sent: %s. Bottles opened: %s. Times your letters were read: %s | Отправлено писем: %s. Открыто бутылок: %s. Прочтений ваших писем: %s
sonnik.dreamrift.double.note | Races won against the double: %s | Побед над двойником: %s
sonnik.dreamrift.inner_dream.note | Dreams within dreams visited: %s | Посещено снов во сне: %s
sonnik.dreamrift.offerings.note | Offerings accepted: %s/3 | Принято подношений: %s/3
sonnik.dreamrift.offerings.note_open | The passage is open | Проход открыт
sonnik.dreamrift.eater.note | Victories: %s | Побед: %s
sonnik.dreamrift.anchor.note | Anchor: %s, %s. Sleeps begun at it: %s | Якорь: %s, %s. Снов начато у якоря: %s
sonnik.dreamrift.source.note | Your depth: %s. Record of the server: %s | Ваша глубина: %s. Рекорд сервера: %s
sonnik.dreamrift.source.note_none | Nobody on this server has entered the Source yet | На этом сервере в Исток ещё никто не входил
sonnik.dreamrift.loom.note | Woven islands: %s/%s | Тканых островов: %s/%s
sonnik.dreamrift.traps.note | Triggered: snares %s · loops %s · false floors %s | Сработало: силки %s · петли %s · зыбкий пол %s
sonnik.dreamrift.guardians.note | Intruders caught: %s · hits dealt: %s | Поймано посторонних: %s · нанесено ударов: %s
sonnik.dreamrift.trials.note | You have completed your own trial. Attempts: %s · best times: %s · trials of others completed: %s | Своё испытание пройдено. Попыток: %s · лучшее время: %s · пройдено чужих испытаний: %s
sonnik.dreamrift.trials.note_unproven | You have not completed your own trial yet. Attempts: %s · best times: %s · trials of others completed: %s | Своё испытание ещё не пройдено. Попыток: %s · лучшее время: %s · пройдено чужих испытаний: %s
sonnik.dreamrift.trials.note_none | You have no trial of your own. Trials of others completed: %s | Своего испытания нет. Пройдено чужих испытаний: %s
station.dreamrift.spinning_wheel.blocked | Requires a sleeper within 8 blocks | Нужен спящий в 8 блоках от прялки
station.dreamrift.spinning_wheel.spent | Requires a sleeper within 8 blocks | Нужен спящий в 8 блоках от прялки
station.dreamrift.dream_still.blocked | Works only at night | Работает только ночью
station.dreamrift.dream_still.spent | One essence per night at most | Не больше одной эссенции за ночь
station.dreamrift.workbench.blocked | Works only in a dream and on the plane | Работает только во сне и на плане снов
station.dreamrift.workbench.spent | Works only in a dream and on the plane | Работает только во сне и на плане снов
station.dreamrift.loom.blocked | Works only in a dream | Работает только во сне
station.dreamrift.loom.spent | Works only in a dream | Работает только во сне
viewer.dreamrift.still | Cost: %s dreams from a vial | Расход грёз из фиала: %s
viewer.dreamrift.forge.vial | Cost: %s dreams from a vial | Расход грёз из фиала: %s
viewer.dreamrift.needle | Scraps of different kinds of creature: %s, one or several at a time | Обрывки снов разных существ: %s, по одному или по несколько сразу
viewer.dreamrift.moon_notch | Cost: %s dreams from a vial. The vial is kept | Расход грёз из фиала: %s. Фиал не расходуется
item.dreamrift.dream_flask.of | Trial by %s | Испытание игрока %s
item.dreamrift.dream_flask.of_sandman | Trial by the Sandman | Испытание Песочника
item.dreamrift.dream_flask.proof | Test flask | Пробный флакон
item.dreamrift.dream_globe.full | Contains a dream | Содержит сон
item.dreamrift.eater.level | Eater item, level %s | Вещь Пожирателя, уровень %s
item.dreamrift.midnight.level | Midnight item, level %s | Вещь полуночи, уровень %s
item.dreamrift.moon_compass.to.1 | Target: nearest rift | Цель: ближайший разлом
item.dreamrift.moon_compass.to.2 | Target: the owner of the thread | Цель: владелец привязанной нити
item.dreamrift.moon_compass.to.3 | Target: %s | Цель: %s
item.dreamrift.nightmare_seed.rule | Rule: %s | Правило: %s
item.dreamrift.setting.of | Oniric setting: stays with %s in dreams | Онирическая оправа: остаётся у игрока %s во сне
item.dreamrift.unfinished_needle.count | Scraps: %s/%s | Обрывков: %s/%s
item.dreamrift.memory_shard.camp.says | Camp of the Uninvited: | Стоянка Незваного:
item.dreamrift.memory_shard.kills.says | Last kills of %s: | Последние убийства игрока %s:
item.dreamrift.memory_shard.bed.says | Bed of %s: | Кровать игрока %s:
item.dreamrift.memory_shard.chest.says | Chest of %s: | Сундук игрока %s:
item.dreamrift.memory_shard.death.says | Last death of %s: | Последняя смерть игрока %s:
item.dreamrift.memory_shard.empty |   empty |   пусто
item.dreamrift.memory_shard.place.says | Memory (%s): | Память (%s):
item.dreamrift.memory_shard.place.fold | %s shards of one kind make a map on the interpreter's table | %s осколка одного вида дают карту на столе толкователя
'''
# The words that say what opens a chapter stand under the deeds of the game as well, and are said as it says them.
_DO = (('Возьми в руки ', 'Получите '), (' или возьми в руки ', ' или получите '), (' или возьми его в руки', ' или получите его'), ('Возьми на плане в руку ', 'Возьмите в руку на плане снов '), ('Воспользуйся ключом', 'Используйте ключ'),
       ('воспользуйся ею', 'используйте её'), ('Протяни грёзу', 'Дайте грёзу'), ('Поройся на отмели', 'Обыщите отмель'), ('Послушай в читальне', 'Прочитайте книги в читальне'), ('Заговори', 'Поговорите'), ('Ступи на', 'Встаньте на'), ('Окажись', 'Окажитесь'),
       ('Увидь', 'Увидьте'), ('ты построил', 'вы построили'), ('построил днём', 'построили днём'), ('не разгадал', 'не разгадали'), ('пойдёт за тобой', 'пойдёт за вами'), ('через чужой', 'через чужой'), ('Прочти', 'Прочитайте'), ('прочти', 'прочитайте'))
_VERB = {a: a + 'те' for a in 'Встань Усни Проспи Дойди Найди Посмотри Предложи Поставь Войди Разгадай посади Убей Вынеси Призови Победи Выйди Загляни пройди начни Получи Зажги возьми Поверни сорви Вставь Положи проспи Используй Прими Повесь Привяжи Опусти Заработай загляни Подойди открой сложи прими поставь получи Открой подойди войди спроси победи усни дотянись шагни посмотри найди получи'.split()}
_VERB.update({'Проснись': 'Проснитесь', 'Коснись': 'Коснитесь', 'Спустись': 'Спуститесь', 'Дождись': 'Дождитесь', 'стань': 'станьте', 'дотянись': 'дотянитесь', 'Застань': 'Застаньте', 'Дострой': 'Достройте', 'Досмотри': 'Досмотрите', 'твой': 'ваш', 'твоём': 'вашем', 'твою': 'вашу', 'твоего': 'вашего', 'твоей': 'вашей'})
_TAKE = ((r'^Take (.*?) in your hands', r'Obtain \1'), (r', or take one in your hands', ', or obtain one'), (r', or take (.*?) in your hands', r', or obtain \1'), (r'^Take in your hands ', 'Obtain '), (r'\bCome (close|right up|within)', r'Go \1'))

_HEARD = '''
ambient.crypt.far | Eerie noise | Жуткий шум
ambient.edge | Edge of the dream hums | Край сна гудит
ambient.heart | Heart beats | Сердце бьётся
ambient.memory_shard | Shard of Memory rings | Осколок воспоминания звенит
ambient.nest.far | Eerie noise | Жуткий шум
ambient.nightmare.far | Eerie noise | Жуткий шум
ambient.plane.far | Distant noise | Отдалённый шум
ambient.rift_ragged | Rift of a nightmare pulses | Разлом кошмара пульсирует
block.alarm_clock.ring | Alarm Clock rings | Будильник звонит
block.alarm_clock.tick | Alarm Clock ticks | Будильник тикает
block.belly_seam.tears | Seam tears | Шов рвётся
block.crypt_seal.open | Seal breaks | Печать ломается
block.dream_anchor.pull | Anchor pulls its owner | Якорь притягивает владельца
block.dream_anchor.set | Anchor placed | Якорь установлен
block.dream_catcher.tremble | Dream Catcher trembles | Ловец снов дрожит
block.dream_loom.set | Loom placed | Ткацкий станок установлен
block.dream_loom.work | Loom works | Ткацкий станок работает
block.dream_loop.turns | Loop triggers | Петля срабатывает
block.dream_mail.drop | Letter sent | Письмо отправлено
block.dream_mobile.ring | Dream Mobile rings | Подвеска снов звенит
block.dream_snare.snaps | Snare triggers | Силок срабатывает
block.dream_still.bubble | Dream Still bubbles | Перегонный куб бурлит
block.dreamer_workbench.work | Dreamer's Workbench used | Верстак сновидца использован
block.false_floor.gives | False Floor collapses | Зыбкий пол проваливается
block.headboard.hum | Headboard hums | Изголовье гудит
block.light.dies | Light goes out | Свет гаснет
block.lighthouse.light | Lighthouse lit | Маяк зажжён
block.lost_heap.rummage | Heap searched | Груда обыскана
block.mirror_water.look | Mirror water rings | Зеркальная вода звенит
block.moon_basin.fill | Moon Basin fills | Лунная купель наполняется
block.music_box.play | Music Box plays | Музыкальная шкатулка играет
block.music_box.wind | Music Box wound up | Музыкальная шкатулка заведена
block.nest.crumbles | Path collapses | Путь разрушается
block.night_candle.light | Candle lit | Свеча зажжена
block.night_candle.snuff | Candle goes out | Свеча гаснет
block.offering_bowl.maw_opens | Maw opens | Пасть открывается
block.offering_bowl.taken | Offering accepted | Подношение принято
block.oniric_forge.done | Oniric Forge finishes | Онирическая кузня закончила работу
block.oniric_forge.notch | Notch applied | Насечка нанесена
block.oniric_forge.remove | Property removed | Свойство снято
block.oniric_forge.work | Oniric Forge works | Онирическая кузня работает
block.plane_cache.open | Cache opens | Тайник открывается
block.sleep_hourglass.turn | Hourglass turns over | Песочные часы переворачиваются
block.spinning_wheel.spin | Spinning Wheel spins | Прялка крутится
block.station.done | Processing finished | Обработка завершена
block.twin_chest.close | Twin Chest closes | Двойной ларец закрывается
block.twin_chest.open | Twin Chest opens | Двойной ларец открывается
block.waypost.set | Waypost placed | Путевая вешка установлена
block.whispering_shelf.whisper | Bookshelf whispers | Книжная полка шепчет
block.wind_chimes.ring | Wind Chimes ring | Ветряные колокольчики звенят
dream.clock_strike | Clock strikes | Часы бьют
dream.collect | Dream collected | Грёза собрана
dream.edge_tear | Edge of the dream tears | Край сна рвётся
dream.far | Distant noise | Отдалённый шум
dream.garden_grow | Plant grows | Растение растёт
dream.inner_enter | Gravity flips | Гравитация переворачивается
dream.inner_leave | Gravity returns to normal | Гравитация возвращается в норму
dream.nightmare_solved | Nightmare solved | Кошмар разгадан
dream.order_done | Order completed | Заказ выполнен
dream.page_found | Page found | Страница найдена
dream.rapids_finish | Rapids completed | Пороги пройдены
dream.rapids_start | Rapids begin | Пороги начинаются
dream.rift_pass | Rift used | Разлом использован
dream.shard_take | Shard of Memory taken | Осколок воспоминания взят
dream.source.deeper | Water flows | Вода течёт
dream.source.veil | The Source pushes back | Исток отталкивает
dream.star_earned | Star received | Звезда получена
dream.star_lit | Star lit | Звезда зажжена
dream.story_whole | Story completed | История собрана
dream.stranger | Player enters the dream | Игрок входит в сон
dream.thread_tie | Thread tied | Нить привязана
dream.wake_shock | Someone wakes up suddenly | Кто-то резко просыпается
dream.wake_up | Someone wakes up | Кто-то просыпается
dream.weaver | Loom works | Ткацкий станок работает
entity.cloud_sheep.shear | Shears click | Щелчок ножниц
entity.companion.bound | Creature tamed | Существо приручено
entity.companion.calf_catch | Whale calf catches player | Китёнок ловит игрока
entity.companion.collar | Collar put on | Ошейник надет
entity.companion.fed | Creature eats | Существо ест
entity.companion.nightmareling | Nightmareling chitters | Кошмарик стрекочет
entity.companion.scatter | Companion disperses | Спутник рассеивается
entity.crypt_guard.alert | Guard takes notice | Страж насторожился
entity.crypt_guard.ambient | Guard mutters | Страж бормочет
entity.crypt_guard.death | Guard dies | Страж погибает
entity.crypt_guard.hurt | Guard hurts | Страж ранен
entity.crypt_guard.swing | Guard attacks | Страж атакует
entity.double.lost | Double wins | Двойник побеждает
entity.double.runs | Double starts running | Двойник начинает бег
entity.double.won | Double loses | Двойник проигрывает
entity.dream_eater.ambient | Eater of Dreams rumbles | Пожиратель снов урчит
entity.dream_eater.bites | Eater of Dreams bites | Пожиратель снов кусает
entity.dream_eater.bursts | Eater of Dreams torn open | Пожиратель снов разорван изнутри
entity.dream_eater.dies | Eater of Dreams dies | Пожиратель снов погибает
entity.dream_eater.hurt | Eater of Dreams hurts | Пожиратель снов ранен
entity.dream_eater.inhales | Eater of Dreams inhales | Пожиратель снов втягивает воздух
entity.dream_eater.roars | Eater of Dreams roars | Пожиратель снов ревёт
entity.dream_eater.sips | Eater of Dreams heals | Пожиратель снов лечится
entity.dream_eater.sleeps | Eater of Dreams sleeps | Пожиратель снов спит
entity.dream_eater.step | Eater of Dreams steps | Шаги Пожирателя снов
entity.dream_eater.stunned | Eater of Dreams stunned | Пожиратель снов оглушён
entity.dream_eater.swallows | Eater of Dreams swallows | Пожиратель снов глотает
entity.dream_firefly.ambient | Firefly rings | Светляк звенит
entity.dream_firefly.death | Firefly dies | Светляк погибает
entity.dream_firefly.hurt | Firefly hurts | Светляк ранен
entity.dream_moth.death | Moth dies | Мотыль погибает
entity.dream_moth.flutter | Moth flutters | Мотыль порхает
entity.dream_moth.hurt | Moth hurts | Мотыль ранен
entity.dream_raft.creak | Raft creaks | Плот скрипит
entity.dream_raft.dip | Rowing | Вёсла гребут
entity.drowser.death | Drowser dies | Дремотник погибает
entity.drowser.hurt | Drowser hurts | Дремотник ранен
entity.figure.touch | Figure touched | Прикосновение к фигуре
entity.first_dreamer.breath | First Dreamer breathes | Первый сновидец дышит
entity.first_dreamer.gift | First Dreamer gives an item | Первый сновидец отдаёт предмет
entity.first_dreamer.speak | First Dreamer talks | Первый сновидец говорит
entity.great_nightmare.ambient | Great Nightmare growls | Большой кошмар рычит
entity.great_nightmare.hurt | Great Nightmare hurts | Большой кошмар ранен
entity.great_nightmare.roar | Great Nightmare roars | Большой кошмар ревёт
entity.great_nightmare.step | Great Nightmare steps | Шаги Большого кошмара
entity.lost_dream.ambient | Lost Dream calls | Заблудший сон зовёт
entity.lost_dream.follow | Lost Dream follows | Заблудший сон следует за игроком
entity.lost_dream.home | Lost Dream returned | Заблудший сон возвращён
entity.lost_trader.no | Trader of the Lost disagrees | Торговец потерянным недоволен
entity.lost_trader.yes | Trader of the Lost agrees | Торговец потерянным доволен
entity.lost_trader.ambient | Trader of the Lost mumbles | Торговец потерянным бормочет
entity.night_terror.calls | Night Terror calls | Ночной кошмар зовёт
entity.night_terror.death | Night Terror dies | Ночной кошмар погибает
entity.night_terror.feeds | Night Terror absorbs light | Ночной кошмар поглощает свет
entity.night_terror.hurt | Night Terror hurts | Ночной кошмар ранен
entity.night_terror.stunned | Night Terror stunned | Ночной кошмар оглушён
entity.night_terror.summon | Night Terror appears | Ночной кошмар появляется
entity.night_terror.veil | Attack has no effect | Удар не нанёс урона
entity.nightmare.death | Nightmare retreats | Кошмар отступает
entity.nightmare.fade | Nightmare weakens | Кошмар слабеет
entity.nightmare.hurt | Nightmare hurts | Кошмар ранен
entity.nightmare.lunge | Nightmare lunges | Кошмар бросается
entity.nightmare.strike | Nightmare attacks | Кошмар атакует
entity.passerby.ambient | Passer-by mumbles | Прохожий бормочет
entity.passerby.melt | Passer-by disappears | Прохожий исчезает
entity.sandman.ambient | Sand trickles | Песок сыплется
entity.sandman.hurt | Sandman hurts | Песочник ранен
entity.sandman.leave | Sandman disappears | Песочник исчезает
entity.sandman.no | Sandman disagrees | Песочник недоволен
entity.sandman.yes | Sandman agrees | Песочник доволен
entity.shade.death | Shade dies | Тень погибает
entity.shade.hurt | Shade hurts | Тень ранена
entity.sky_whale.breath | Sky Whale breathes | Небесный кит дышит
entity.sky_whale.garden | Crop harvested | Урожай собран
entity.sky_whale.song | Sky Whale sings | Небесный кит поёт
entity.sleepless.death | Sleepless dies | Бессонный погибает
entity.sleepless.hurt | Sleepless hurts | Бессонный ранен
entity.sleepwalker.ambient | Sleepwalking Keeper mumbles | Спящий страж бормочет
entity.sleepwalker.death | Sleepwalking Keeper dies | Спящий страж погибает
entity.sleepwalker.hurt | Sleepwalking Keeper hurts | Спящий страж ранен
entity.terror_shadow.ambient | Shadow whispers | Тень шепчет
entity.uninvited.flee | The Uninvited runs away | Незваный убегает
entity.uninvited.hurt | The Uninvited hurts | Незваный ранен
entity.uninvited.reach | The Uninvited reaches out | Незваный тянет руку
entity.uninvited.speak | The Uninvited mumbles | Незваный бормочет
entity.wandering_nightmare.death | Nightmare dies | Кошмар погибает
entity.wandering_nightmare.hurt | Nightmare hurts | Кошмар ранен
entity.woven_guardian.ambient | Woven Guardian creaks | Тканый страж скрипит
entity.woven_guardian.falls | Woven Guardian dies | Тканый страж погибает
entity.woven_guardian.hurt | Woven Guardian hurts | Тканый страж ранен
entity.woven_guardian.strikes | Woven Guardian attacks | Тканый страж атакует
entity.woven_guardian.wakes | Woven Guardian wakes up | Тканый страж просыпается
forge.air_step | Player jumps in mid-air | Прыжок в воздухе
forge.fear | Mob frightened | Моб напуган
forge.moon_lode | Ore yields more | Руда даёт больше добычи
forge.sleep_not_death | Death prevented | Смерть предотвращена
forge.waking_dash | Player dashes | Рывок
item.dream_globe.capture | Dream captured | Сон сохранён
item.dream_vial.drink | Vial empties | Фиал опустошён
item.dream_vial.fill | Vial fills | Фиал наполнен
item.dream_vial.pour | Vial empties | Фиал опустошён
item.dreamer_chalk.draw | Chalk draws | Мел скрипит
item.dreamer_rod.bite | Bobber rings | Поплавок звенит
item.dreamer_rod.cast | Bobber thrown | Поплавок закинут
item.dreamer_rod.catch | Bobber retrieved | Поплавок вытащен
item.hand_bell.ring | Hand Bell rings | Колокольчик звенит
item.interpreter_monocle.look | Monocle clicks | Щелчок монокля
item.letter_bottle.cast | Bottle sent | Бутылка отправлена
item.letter_bottle.open | Bottle opened | Бутылка открыта
item.letter_bottle.write | Letter written | Письмо написано
item.lullaby_flute.play | Lullaby Flute plays | Колыбельная флейта играет
item.memory_fastener.set | Memory fastened | Воспоминание закреплено
item.moon_lantern.reveal | Hidden object appears | Скрытое появляется
item.moon_spool.weave | Bridge woven | Мост соткан
item.moth_net.catch | Moth caught | Мотыль пойман
item.moth_net.swing | Net swings | Взмах сачка
item.nightmare_seed.plant | Seed planted | Семя посажено
item.nightmare_seed.rule | Rule chosen | Правило выбрано
item.sleepy_sand.burst | Sand scatters | Песок рассыпается
item.sleepy_sand.throw | Sand thrown | Песок брошен
item.sonnik.close | Dream book closes | Сонник закрывается
item.sonnik.open | Dream book opens | Сонник открывается
item.sonnik.page | Page rustles | Страница шуршит
item.weaver_mantle.catches | Mantle stops a fall | Мантия останавливает падение
item.woven_island.woven | Island added | Остров добавлен
music.lullaby_broken | Lullaby falters | Колыбельная прерывается
music.plane_bells | Bells play | Колокольчики играют
plane.fair_rise | Fair appears | Ярмарка появляется
plane.first_bridge | Bridge woven | Мост соткан
plane.invasion_begins | Invasion begins | Нашествие начинается
plane.invasion_ends | Invasion ends | Нашествие закончилось
plane.maze_enter | Voices murmur | Голоса бормочут
plane.maze_heart | Knot untied | Узел развязан
plane.maze_shift | Maze changes | Лабиринт перестраивается
plane.maze_stir | Seams move | Швы двигаются
plane.maze_whisper | Voices whisper | Голоса шепчут
plane.night_turn | Event of the night begins | Событие ночи начинается
plane.riddle_solved | Riddle solved | Загадка решена
plane.riddle_step | Door rings | Дверь звенит
plane.riddle_wrong | Door falls silent | Дверь затихает
plane.ruin_enter | Ruin hums | Руина гудит
plane.star_fall | Star falls | Звезда падает
plane.veil_turn | Island pushes back | Остров отталкивает
'''
_HINT = '''
backwater | Reach a quiet backwater | Дойдите до тихой заводи
bedside | Obtain a bed leash, a night light or wind chimes | Получите прикроватную привязь, ночник или ветряные колокольчики
big_properties | Add a big property to an item in the oniric forge | Добавьте предмету большое свойство в онирической кузне
bottles | Obtain a bottle for a letter or find one on a stream | Получите бутылку для письма или найдите её на потоке
building | Reach the Lucid rank | Получите ступень «Осознанный»
crypt_omen | Receive an omen of the Black Crypt. Requires the Lucid rank | Получите знамение о Чёрной усыпальнице. Нужна ступень «Осознанный»
diary | Fall asleep after an eventful day: a long fall, rare ore, another dimension | Усните после дня с важным событием: падение с высоты, редкая руда, другое измерение
double | Return to the plane the night after a long walk on it | Вернитесь на план снов на следующую ночь после долгой прогулки по нему
dream_storm | Fall asleep in a thunderstorm or be on the plane on a night of storm | Усните в грозу или окажитесь на плане снов в ночь бури
eater | Reach the arena at the end of a Nest | Дойдите до арены в конце Гнезда
eater_trail | Examine a bitten rift in the middle reaches or further up | Осмотрите надкушенный разлом в среднем течении или выше
echoes | Find the echo of a player who is awake on the plane | Найдите на плане снов отголосок игрока, который не спит
essence | Obtain an essence of a dream or a dream still | Получите эссенцию сна или перегонный куб грёз
essence_properties | Add a property of an essence to an item in the oniric forge | Добавьте предмету свойство эссенции в онирической кузне
fastener | Obtain a memory fastener | Получите закреп воспоминания
gathering | Be on the plane on a night of gathering | Окажитесь на плане снов в ночь сбора
guests | Have a guest in your dream | Примите гостя в своём сне
guide | Touch a lost dream | Коснитесь заблудшего сна
hourglass | Obtain an hourglass of sleep | Получите песочные часы сна
invasion | Be there during an invasion of nightmares | Застаньте нашествие кошмаров
lantern | Obtain a moth lantern | Получите мотыльковый фонарь
long_night | Sleep longer than a normal night lasts | Проспите дольше обычной ночи
lost_trader | Look at the goods of the trader of lost things | Посмотрите товары торговца потерянным
mirror_lake | Look into a mirror lake | Посмотрите в зеркальное озеро
mobile | Obtain a dream mobile | Получите подвеску снов
nest | Reach a Nest | Дойдите до Гнезда
offerings | Use the bowl at the entrance of a Nest | Используйте чашу у входа в Гнездо
place_dreams | Complete the dream of a structure | Пройдите сон постройки до конца
plane | Go past the edge of your dream | Выйдите за край своего сна
raft | Obtain a raft | Получите плот из сонного дерева
reading_room | Use a bookshelf in a reading room | Используйте книжную полку в читальне
setting | Put an item into an oniric setting on a smithing table | Вставьте предмет в онирическую оправу на кузнечном столе
small_properties | Add a small property to an item in the oniric forge | Добавьте предмету малое свойство в онирической кузне
source | Reach the Source, 6000 blocks from the middle of the plane | Дойдите до Истока: 6000 блоков от середины плана снов
streams | Go past the edge of your dream | Выйдите за край своего сна
terror | Summon the Night Terror | Призовите Ночного кошмара
traps | Obtain a snare, a loop or a false floor | Получите силок, петлю или зыбкий пол
walker | Go past the edge of your dream | Выйдите за край своего сна
watch_mirror | Hang a watching mirror | Повесьте дозорное зеркало
watched | Have another player look through your eyes | Дождитесь, когда другой игрок посмотрит вашими глазами
waypost | Obtain a waypost | Получите путевую вешку
'''
def _said():
    import re as _r
    hole = lambda s: sorted(_r.findall(r'%(?:\d+\$)?s|%%', s))
    count = lambda s: len(_r.findall(r'%s', s)) or len(set(_r.findall(r'%(\d+)\$s', s)))
    for block, before in ((_SAID, f'message.{M}.'), (_ELSE, '')):
        for line in block.strip('\n').split('\n'):
            key, en, ru = line.split(' | ')
            key = before + key.strip()
            if key not in EN: sys.exit('said: no such message ' + key)
            if len(hole(en)) != len(hole(ru)) or count(en) > max(count(EN[key]), max([int(x) for x in _r.findall(r'%(\d+)\$s', EN[key])] or [0])): sys.exit('said: the holes differ: ' + key)
            t(key, en.replace('\\n', '\n'), ru.replace('\\n', '\n'))
    for k in [k for k in RU if _r.match(rf'book\.{M}\.[a-z_0-9]+\.hint$', k)]:
        ru, en = RU[k], EN[k]
        for a, b in _DO: ru = ru.replace(a, b)
        ru = _r.sub(r'[А-Яа-яё]+', lambda m: _VERB.get(m[0], m[0]), ru)
        for a, b in _TAKE: en = _r.sub(a, b, en)
        t(k, en, ru)
    for line in _HINT.strip('\n').split('\n'):
        key, en, ru = line.split(' | ')
        if f'book.{M}.{key}.hint' not in EN: sys.exit('said: no such chapter ' + key)
        t(f'book.{M}.{key}.hint', en, ru)
    for line in _HEARD.strip('\n').split('\n'):
        key, en, ru = line.split(' | ')
        if f'subtitles.{M}.{key}' not in EN: sys.exit('said: no such subtitle ' + key)
        t(f'subtitles.{M}.{key}', en, ru)
    left = [k for k in EN if k.startswith(f'message.{M}.') and k.split('.')[2] not in _APART and k[len(f'message.{M}.'):] not in {l.split(' | ')[0].strip() for l in _SAID.strip('\n').split('\n')}]
    if left: sys.exit('said: messages not said here: ' + ', '.join(left[:9]))
# The game's own things go by the game's own names. The Russian game calls the villager a крестьянин, the Warden a хранитель, the End Энд; so does the mod, the book too.
_GAME = [
    (r'[Жж]ител(ь|я|ю|ем|е|и|ей|ям|ями|ях)\b', dict(zip('ь я ю ем е и ей ям ями ях'.split(), 'крестьянин крестьянина крестьянину крестьянином крестьянине крестьяне крестьян крестьянам крестьянами крестьянах'.split()))),
    (r'[Вв]арден(|а|у|ом|е|ы|ов)\b', dict(zip(['', 'а', 'у', 'ом', 'е', 'ы', 'ов'], 'хранитель хранителя хранителю хранителем хранителе хранители хранителей'.split()))),
    (r'[Нн]абег(|а|у|ом|е|и|ов)\b', dict(zip(['', 'а', 'у', 'ом', 'е', 'и', 'ов'], 'рейд рейда рейду рейдом рейде рейды рейдов'.split()))),
    (r'[Вв]ожак(|а|у|ом|е|и|ов)\b', dict(zip(['', 'а', 'у', 'ом', 'е', 'и', 'ов'], 'главарь главаря главарю главарём главаре главари главарей'.split()))),
]
_NAMED = [('Город Края', 'Город Энда'), ('города Края', 'города Энда'), ('полёт над Краем', 'полёт над Эндом'), ('Незер, Край, море', 'Незер, Энд, море'), ('Иссушитель', 'визер'),
          ('Оседающее зелье', 'Туманное зелье'), ('приготовленный паучий глаз', 'маринованный паучий глаз'), ('рассадник мобов', 'рассадник монстров'), ('в пузырьке', 'в бутылочке'),
          ('до трёх пузырьков', 'до трёх бутылочек'), ('стеклянным пузырьком', 'бутылочкой'), ('васильки и лук.', 'синие васильки и лук-батун.'),
          ('Жители плана', 'Обитатели плана'), ('глубокой тьмы, и на нём крикун', 'тёмных подземелий, и на нём крикун'), ('подписанную книгу', 'завершённую книгу'),
          ('Подписанная книга', 'Завершённая книга'), ('подписанная книга', 'завершённая книга')]
def _game():
    import re as _r
    for k, v in RU.items():
        for a, b in _NAMED: v = v.replace(a, b)
        for p, forms in _GAME:
            def said(m):
                w = forms[m[1]]
                start = m.start() == 0 or _r.search(r'(^|[.!?:]\s+|\n|\*\*|«)$', m.string[:m.start()]) and m[0][0].isupper()
                return w[0].upper() + w[1:] if m[0][0].isupper() and start else w
            v = _r.sub(p, said, v)
        RU[k] = v
# the pages of the old story are read in the book, not in the chat
for _k in [k for k in EN if k.startswith(f'story.{M}.') or k == f'sonnik.{M}.empty']: del EN[_k], RU[_k]
# What was said once and is not said any more (1.2.1): the player finds out by themselves, or reads of it in the dream book. The older lists still have these lines.
import re
_NOT_SAID = '''altar.few bottle.cast bottle.own bottle.reads bottle.reads_old bottle.was_read built.done candle.dream collar.on collar.replaced companion.back companion.bound companion.bound_second companion.calf_caught companion.calf_grows companion.fed companion.fed_tonight companion.hint companion.knows companion.shorn companion.wild double.lost double.other double.runs double.waits double.won eater.beaten eater.seed eater.sips eater.swallowed eater.wakes fire.arrived fire.brought fire.gone.keeper fire.gone.left fire.gone.out fire.keep fire.taken first.bridge first.bridge_stands first.gift first.keep first.veil forge.done forge.opened.1 forge.opened.2 forge.opened.3 forge.saved gift.choose gift.taken globe.taken great.egg great.guardian great.warden guard.dream headboard.washed hint hourglass.0 hourglass.1 hourglass.2 hourglass.3 inner.enter inner.fell invasion.abroad invasion.begins invasion.ends invasion.near invasion.share invasion.share_essence key.made lighthouse.burning lighthouse.lit lost_dream.follows lost_dream.gone lost_dream.home mail.came mail.how mail.sent mantle.caught mantle.caught_more maze.enter maze.firm maze.heart melted memory.lies mirror.gone mirror.hung mirror.waking monocle.look.fading monocle.look.quiet monocle.look.ragged monocle.look.sealed moon_water.cured morning.guest morning.robbed morning.seed morning.taken morning.taken_what morning.uninvited_rung morning.uninvited_seed_failed morning.uninvited_seized morning.uninvited_turned nest.bitten nest.inside nest.kept nest.maw_open nest.no_island nest.opens nest.took_dreams nest.took_island nest.took_onirite nest.wants_dreams nest.wants_island nest.wants_onirite nest.way_out night.dream_storm night.full_moon night.gathering night.migration night.new_moon night.starfall nightmare.driven nightmare.one_down nightmare.solved omen onirite.reinforced onirite.ripe order.all order.fish order.fragment order.guide order.hunt order.lighthouse order.paid order.pair order.standing order.standing_top order.step order.title page.found paralysis parrot place.memory place.portal place.traps place.treasure place.vein plane.first potion_learnt put_to_sleep raid.omen raid.weak rank.lucid rank.weaver rapids.beaten rapids.best rapids.chest rapids.gate rapids.go rapids.lost rapids.no_best rapids.paid rapids.record reading.full riddle.dial riddle.solved riddle.step riddle.wrong rift.back rift.deeper rift.empty rift.fading rift.inside rift.own rift.quiet rift.ragged rift.sealed rift.shallower rift.thrown rod.nothing ruin.back ruin.back.guests ruin.back.notes ruin.nameless ruin.own ruin.scrap sandman.near sonnik_new source.deeper source.shore source.turned_back source.veil star star.atlas star.boss star.eater star.fragments star.great star.lighthouse star.lit star.nightmare star.orders star.source star.zone storm.sewn storm.sewn_creatures story.calmed story.fears story.finds story.found story.seeks story.told story.whole terror.beaten terror.comes terror.lulled terror.nightmare terror.shadow_down terror.veiled thread.tied together.joined trophy.kept uninvited.bundle uninvited.caught uninvited.caught_with uninvited.returned uninvited.seeded uninvited.taken_back uninvited.woken waypost.known waypost.set whale.called whale.carried whale.leaving wind.east wind.north wind.north_east wind.north_west wind.south wind.south_east wind.south_west wind.west anchor.home anchor.moved anchor.pulled anchor.raised anchor.set enter.stranger fastener.done fastener.out loom.floor_has loom.guardian_seized loom.isle_woven loom.loop_has loom.looped loom.raised loom.set loom.snare_has loom.snared loom.unravelled needle.failed needle.working seed.captain seed.left seed.planted shard.missing shard.taken trial.begun trial.begun_sandman trial.board.dream trial.board.mark trial.board.none trial.board.sandman trial.board.title trial.board.unrun trial.board.yours trial.drunk trial.filled trial.lost trial.passed_by trial.proof trial.proven trial.rule_answered'''.split()
for _k in _NOT_SAID:
    EN.pop(f'message.{M}.{_k}', None), RU.pop(f'message.{M}.{_k}', None)
for _k in [k for k in EN if re.match(r'(diary\.dreamrift\.\w+$|place\.dreamrift\.\w+\.(scene\d|reward)$)', k)]:
    EN.pop(_k), RU.pop(_k, None)
_said()
_game()
# What is read off a sheet of paper, a board or a post instead of the chat, and what the book writes down of the last night.
_SHEETS = '''
sheet.dreamrift.orders.title | Orders for tonight | Заказы на эту ночь
sheet.dreamrift.orders.fish | Bring a sleepy fish | Принести сонную рыбу
sheet.dreamrift.orders.fragment | Bring a scrap of a dream: %s | Принести обрывок сна: %s
sheet.dreamrift.orders.guide | Lead a stray dream to its rift | Отвести заблудший сон к его разлому
sheet.dreamrift.orders.hunt | Kill a wandering nightmare | Убить блуждающий кошмар
sheet.dreamrift.orders.lighthouse | Light a lighthouse | Зажечь маяк
sheet.dreamrift.orders.pair | For two: carry the fire from a lit lighthouse to an unlit one | Для двоих: перенести огонь от зажжённого маяка к незажжённому
sheet.dreamrift.orders.standing | Standing: level %s. Orders until the next one: %s | Репутация: уровень %s. Заказов до следующего: %s
sheet.dreamrift.orders.standing_top | Standing: the highest level | Репутация: высший уровень
sheet.dreamrift.rapids.title | Rapids | Пороги
sheet.dreamrift.rapids.length | Length: %s | Длина: %s
sheet.dreamrift.rapids.gold | Gold: %s | Золото: %s
sheet.dreamrift.rapids.silver | Silver: %s | Серебро: %s
sheet.dreamrift.rapids.best | Your best time: %s | Ваше лучшее время: %s
sheet.dreamrift.trials.title | Trials | Испытания
sheet.dreamrift.trials.dream | %s. Rules: %s | %s. Правила: %s
sheet.dreamrift.trials.mark | %s. %s, %s | %s. %s, %s
sheet.dreamrift.trials.none | There are no trials in this world yet | В этом мире ещё нет испытаний
sheet.dreamrift.trials.sandman | The Sandman's trials completed: %s/%s. Best time: %s, %s | Пройдено испытаний Песочника: %s/%s. Лучшее время: %s, %s
sheet.dreamrift.trials.unrun | Not completed yet | Ещё не пройдено
sheet.dreamrift.trials.yours | Completed by you: %s. Your best time: %s | Пройдено вами: %s. Ваше лучшее время: %s
sheet.dreamrift.gifts.title | A gift of the morning, one of these: | Утренний дар, один из этих:
sonnik.dreamrift.guests.note | Last night: %s | Прошлой ночью: %s
sonnik.dreamrift.guests.night.guest | a stranger was in your dream | в твоём сне был посторонний
sonnik.dreamrift.guests.night.seed | a seed of nightmare was left in it | в нём оставили семя кошмара
sonnik.dreamrift.guests.night.taken | a memory is gone | пропало воспоминание
sonnik.dreamrift.guests.night.taken_what | a memory is gone (%s) | пропало воспоминание (%s)
sonnik.dreamrift.guests.night.uninvited_rung | a rag guardian drove a stranger out | тряпичный страж выгнал постороннего
sonnik.dreamrift.guests.night.uninvited_seized | a woven guardian caught a stranger | тканый страж поймал постороннего
sonnik.dreamrift.guests.night.uninvited_turned | a dream catcher kept a stranger out | ловец снов не пустил постороннего
sonnik.dreamrift.guests.night.uninvited_seed_failed | a seed left by your bed did not take | семя, оставленное у твоей кровати, не прижилось
item.dreamrift.portal_memory | Memory of a Stronghold | Память о крепости
'''
for _l in _SHEETS.strip().split('\n'):
    _k, _en, _ru = _l.split(' | ')
    EN[_k], RU[_k] = _en, _ru
