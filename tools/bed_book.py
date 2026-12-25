# «Under the bed»: the section of the dream book about the child's room. Its pictures are drawn in wax, by a hand that is five years old
# (bed_draw.py), and under each stands what that hand would say. The rest is said as the whole book says it: what a thing does, where it
# comes from, how much of it. Every number was read off the code. Run from gen_data.py after the other book_*.py, before book_finish().
bcat('bed', 'bed_flashlight', 'Under the bed', 'Под кроватью',
     'If you crawl under your bed in a dream, you come out on the other side no taller than a toy, in the room where you were small. Here is all about it: how the night goes, who gets up in the dark, what toys can do, how to draw, how to build, and what of it you carry home.\n\nNone of it is needed for anything else in this book, and none of it begins by itself: each time you go in, you crawl in.',
     'Если во сне забраться под свою кровать, выйдешь с другой стороны ростом с игрушку, в комнате, где ты был маленьким. Здесь всё о ней: как проходит ночь, кто встаёт в темноте, что умеют игрушки, как рисовать, из чего строить и что можно унести домой.\n\nДля остального в этой книге ничего отсюда не нужно, и само ничего не начинается: каждый раз ты пролезаешь туда сам.')
BOOK_CATS[-1]['apart'] = True


def draw(name, high, en, ru):
    """A page with a drawing on it, and what the one who drew it says of it."""
    _cur[0]['pages'].append({'t': 'draw', 'img': f'{M}:textures/gui/bed/{name}.png', 'h': high, 'k': _key(en, ru)})


def _ch(cid, icon, en, ru, hint_en, hint_ru, items=()):
    t(f'sonnik.{M}.{cid}.title', en, ru)
    bch(cid, 'bed', icon, hint_en, hint_ru, None, items)


_IN = ('Crawl under the bed in your dream', 'Пролезьте под кровать в своём сне')
_DARK = ('Wind up the music box in the room under the bed or wait there until it gets dark', 'Заведите шкатулку в комнате под кроватью или дождитесь там темноты')

# ================================================================ the room and its night
_ch('bed_light', mc('red_bed'), 'Light under the bed', 'Свет под кроватью', *_IN)
draw('light', 76, 'There is light under my bed. And music. I looked, and there was a whole room.', 'Под моей кроватью свет. И музыка. Я заглянул, а там целая комната.')
tx('''## How to get in
After you have solved your first nightmare ([[fears]]), light comes from under the bed of your own dream, and a music box plays there. In a nightmare there is no light.

Stand close to the bed, look at it and **crouch**. Half a second later the edge of the blanket comes down over your eyes, and it goes up again on the other side: now the bed is as high as a house.

What you gathered in the dream waits by the bed. The room has pockets of its own: whatever lay in them when you went out is there when you come back.

If you share a dream with somebody, they can crawl in after you. There is room for four.

An operator can turn the whole chapter off: **/dreamrift bed off**.''',
   '''## Как попасть
Когда разгадан первый кошмар ([[fears]]), из-под кровати в твоём собственном сне идёт свет и играет шкатулка. В кошмаре света нет.

Встань вплотную к кровати, посмотри на неё и **присядь**. Через полсекунды кромка одеяла закроет глаза, а потом поднимется уже с другой стороны: теперь кровать высотой с дом.

Всё, что ты собрал во сне, подождёт у кровати. В комнате у тебя свои карманы: что в них лежало, когда ты уходил, то и найдёшь, когда вернёшься.

Если с тобой в одном сне есть кто-то ещё, он может пролезть следом. Места хватит на четверых.

Оператор отключает главу целиком: **/dreamrift bed off**.''')
tx('''## How to get out
**The crack in the skirting board**, by the wall under the lamp that looks like a moon. Go into it and you are by the bed of your dream again. You can come back in the same sleep: the night waits where you left it.

**Morning** wakes you by itself.

If the child wakes and cries, everybody is carried out of the room and out of the dream.

One sleep holds one night: once it has ended, there is no light under the bed until you fall asleep again.''',
   '''## Как выйти
**Щель в плинтусе**, у стены под лампой, похожей на луну. Зайди в неё и снова окажешься у кровати своего сна. В этом же сне можно вернуться: ночь подождёт там, где ты её оставил.

**Утро** будит само.

Если ребёнок проснулся и заплакал, всех выносит и из комнаты, и из сна.

В один сон помещается одна ночь: когда она кончилась, света под кроватью не будет, пока не уснёшь снова.''')

_ch('bed_room', 'bed_spool_table', 'The room', 'Детская', *_IN)
draw('room', 80, 'This is my room. That dot is you.', 'Это моя комната. Вон та точка это ты.')
tx('''## How large it is
One block is two centimetres. The room is 200 blocks by 250, and the ceiling is 130 up. The one who sleeps in the great bed has your face: it is you, long ago.

The room is one and is always yours. What you built, set down and left lying stays till the next night. The room itself cannot be broken, only what was set up in it.

## By the wall, where you come out
The **crack** that leads out, the **shoe box** ([[bed_shoebox]]), the **music box** ([[bed_child]]), the **pincushion** where toys are mended ([[bed_mending]]), and over them a **night light** like a moon. In the dark it is the one light nobody has to light.

By the night light hangs a **drawing**, a new one every evening: what the child is afraid of tonight.''',
   '''## Какая она
Один блок это два сантиметра. Комната 200 на 250 блоков, до потолка 130. У того, кто спит в большой кровати, твоё лицо: это ты сам, только давно.

Комната одна и всегда твоя. Всё, что ты построил, расставил и оставил лежать, останется до следующей ночи. Саму комнату сломать нельзя, только то, что поставили в ней вы.

## У стены, где ты вылез
Там **щель**, которая ведёт обратно, **коробка из-под обуви** ([[bed_shoebox]]), **шкатулка** ([[bed_child]]), **игольница**, на которой чинят игрушки ([[bed_mending]]), а над ними **ночник** в виде луны. В темноте это единственный свет, который не нужно зажигать.

Рядом с ночником висит **рисунок**, каждый вечер новый: то, чего ребёнок боится этой ночью.''')
tx('''## Where to go
The **carpet**, a forest of wool ([[bed_carpet]]). The **strip of light** from the door, and in it the camp of the tin soldiers ([[bed_captain]]). The **toy town** with its railway ([[bed_town]]). The **desk** by the window ([[bed_desk]]).

**Up onto the bed** you climb by the stitches of the blanket, where one corner of it has slipped to the floor.

**Up onto the bookshelf** you climb by the red ribbon that hangs out of a book.

**Later** more comes open: the **doll's house** on the fourth night ([[bed_doll_house]]), the **wardrobe** on the fifth ([[bed_wardrobe]]), and on the seventh the dark **under the bed** itself ([[bed_below]]). Until then, however far you go in under it, you come out where you went in.''',
   '''## Куда идти
**Ковёр**, лес из шерсти ([[bed_carpet]]). **Полоса света** от двери, в ней стоит лагерь оловянных солдатиков ([[bed_captain]]). **Игрушечный город** с железной дорогой ([[bed_town]]). **Стол** у окна ([[bed_desk]]).

**На кровать** залезают по стежкам одеяла: один его угол сполз до самого пола.

**На книжную полку** залезают по красной ленте, которая свисает из книги.

**Потом** откроется остальное: на четвёртую ночь **кукольный дом** ([[bed_doll_house]]), на пятую **шкаф** ([[bed_wardrobe]]), а на седьмую сама темнота **под кроватью** ([[bed_below]]). До тех пор, сколько туда ни иди, выйдешь там же, где вошёл.''')
tx('''## What here is yours
**On the shelf** stand figurines of your pets, up to five: those that were near your bed when you fell asleep.

**On the carpet**, in the round glade in the middle, stands a model of the room or house you sleep in. It is only a model: nothing of it comes off, and nothing in it opens but doors. If you sleep in the open, a house of toy cubes stands there.

**In the window** is the moon of the waking world, with the face it has tonight. When it is full, more light comes in through the window in the dark.''',
   '''## Что здесь твоё
**На полке** стоят фигурки твоих питомцев, до пяти: тех, кто был недалеко от кровати, когда ты уснул.

**На ковре**, на круглой поляне посередине, стоит макет комнаты или дома, где ты спишь. Это только макет: его не разобрать, и ничего, кроме дверей, в нём не открывается. А если ты спишь под открытым небом, там стоит домик из кубиков.

**В окне** луна из яви, в той самой фазе, что сегодня. В полнолуние в темноте через окно падает больше света.''')

_ch('bed_night', mc('clock'), 'How the night goes', 'Как проходит ночь', *_IN)
draw('night', 72, 'First the light from the corridor, then it is gone. Then you have to hold out.', 'Сначала свет из коридора, потом его нет. Потом надо продержаться.')
tx('''## Evening, four minutes
The door to the corridor stands ajar, and a strip of light lies across the whole room. In it everything is only a thing. Look for things, mend, build. The strip grows narrower, and half a minute before its end the door creaks.

The clock in the square of the toy town shows how the night goes: at eight the evening begins, at ten the light goes out, at seven it is morning.

If you have nothing left to do, lie down in a **matchbox bed** ([[bed_fort]]): when everybody in the room has lain down, the evening goes by at once. It cannot be done in the last twenty seconds.''',
   '''## Вечер, четыре минуты
Дверь в коридор приоткрыта, через всю комнату лежит полоса света. На свету всё остаётся просто вещами. Ищи, чини, строй. Полоса сужается, а за полминуты до конца дверь скрипнет.

Часы на площади игрушечного города показывают, как идёт ночь: в восемь начинается вечер, в десять гаснет свет, в семь наступает утро.

Если дел больше нет, ляг в **кровать из коробка** ([[bed_fort]]): когда легли все, кто есть в комнате, вечер проходит разом. В последние двадцать секунд уже не получится.''')
tx('''## The light goes out, five minutes
Only the night light shines, and what you have lit. What lay about in the evening gets up, one after another, the later the more of it, and goes to the bed. Your business is that the child sleeps till morning ([[bed_child]]).

Now and then a car goes by in the street. While its lights go over the ceiling, three and a half seconds, everything that got up is a thing again.

## Morning
The window turns grey, and all that was dreadful lies there as things. Ten seconds later you wake. A night watched through till morning **counts**, for everybody who was in the room when it came.''',
   '''## Свет погас, пять минут
Горит только ночник и то, что зажёг ты. Всё, что вечером лежало по углам, встаёт, одно за другим, чем позже, тем больше, и идёт к кровати. Твоё дело, чтобы ребёнок проспал до утра ([[bed_child]]).

Иногда по улице проезжает машина. Пока свет её фар идёт по потолку, три с половиной секунды, всё, что встало, снова просто вещи.

## Утро
Окно сереет, и всё страшное лежит вещами. Через десять секунд ты проснёшься. Ночь, пережитая до утра, **засчитана** каждому, кто в этот момент был в комнате.''')
tx('''## The nights
**First.** The carpet, a flashlight, a blanket. The child is afraid of dust ([[bed_dust]]); one snake of socks is about too ([[bed_sock_snake]]).

**Second.** The toy town is awake: the captain gives orders, the train runs, and broken soldiers walk in the dark ([[bed_broken]]).

**Third.** Crayons lie on the desk, and an album. On the wall over the pillow moves a shadow ([[bed_branch]]).

**Fourth.** The doll's house is open, and its mistress looks for her eye ([[bed_doll]]).

**Fifth.** The wardrobe is open: moths, and somebody who scratches ([[bed_wardrobe]]).

**Sixth.** The clothes on the chair get up, and a hand reaches out from under the bed ([[bed_sitter]], [[bed_hand]]).

**Seventh.** He who lives under the bed comes out ([[bed_bogey]]).

After that every night has something of all of them, but he does not come again. A night that was not watched through is not lost: the next one is the same night again.

With company there are more of them: with each further person, by two fifths.''',
   '''## Ночи
**Первая.** Ковёр, фонарик, одеяло. Ребёнок боится пыльников ([[bed_dust]]); где-то ползает и один носочник ([[bed_sock_snake]]).

**Вторая.** Проснулся игрушечный город: капитан даёт приказы, ходит поезд, а в темноте бродят сломанные солдатики ([[bed_broken]]).

**Третья.** На столе лежат мелки и альбом. По стене над подушкой ползёт тень ([[bed_branch]]).

**Четвёртая.** Открыт кукольный дом, и хозяйка ищет в нём свой глаз ([[bed_doll]]).

**Пятая.** Открыт шкаф: моль и кто-то, кто скребётся ([[bed_wardrobe]]).

**Шестая.** Одежда на стуле встаёт, а из-под кровати тянется рука ([[bed_sitter]], [[bed_hand]]).

**Седьмая.** Выходит тот, кто живёт под кроватью ([[bed_bogey]]).

Потом каждую ночь бывает понемногу всего, но он больше не приходит. Ночь, которую не удалось пережить, повторится.

В компании чудовищ больше: с каждым человеком на две пятых.''')

_ch('bed_child', 'bed_garland', "The child's fear", 'Страх ребёнка', *_DARK)
draw('child', 76, 'When I am asleep, nothing is allowed to be loud.', 'Когда я сплю, шуметь нельзя.')
tx('''## How to see it
Fear goes from nothing to a hundred, and nobody tells you the number. The room tells it: the dark grows bluer and deeper, shadows stretch out, yours too, the breath over your head comes shorter, the music box is fainter and at last out of tune, and whatever has got up grows larger, up to half as large again and more.

At **a hundred** the child wakes and cries, the lamp under the ceiling goes on, and everybody is carried out of the dream. The night does not count, and what was found in it stays lying where you stood ([[bed_shoebox]]).

Only in the dark does fear grow.''',
   '''## Как его увидеть
Страх идёт от нуля до ста, и числа тебе никто не скажет. Его видно по комнате: темнота гуще и синее, тени вытягиваются, и твоя тоже, дыхание над головой чаще, шкатулка играет тише, а потом и фальшивит, а всё, что встало, становится крупнее, раза в полтора.

На **ста** ребёнок просыпается и плачет, зажигается люстра, и всех выносит из сна. Ночь не засчитана, а найденное за ночь остаётся лежать там, где ты стоял ([[bed_shoebox]]).

Страх растёт только в темноте.''')
tx('''## What frightens, each second
The dark itself: **0.1**.
No light by the bed: **0.3** more.
A monster within fifteen blocks of the bed: from a third for a small one to **1.2** for the shadow; all together no more than **4**.
Noise by the bed: a shot, a whistle, clockwork, running feet, up to **1.5**. The nearer to the bed, the worse.

## What calms, each second
The music box: **0.9**.
A plush bear within reach of the bed: **0.45**.
A smile drawn where the child could see it: **0.2** each, up to three.
A light by the bed: **0.12**, and the 0.3 for the dark by the bed is gone as well.''',
   '''## Что пугает, за секунду
Сама темнота: **0,1**.
Нет света у кровати: ещё **0,3**.
Чудовище ближе пятнадцати блоков от кровати: от трети за мелкое до **1,2** за тень, а все вместе не больше **4**.
Шум у кровати: выстрел, свисток, стрекот пружины, топот, до **1,5**. Чем ближе к кровати, тем хуже.

## Что успокаивает, за секунду
Шкатулка: **0,9**.
Плюшевый медведь рядом с кроватью: **0,45**.
Улыбка, нарисованная там, где её видно из кровати: **0,2** за каждую, до трёх.
Свет у кровати: **0,12**, и к тому же пропадают те 0,3 за темноту.''')
tx('''## The music box
It stands by the crack. Use it to wind it: each turn is three seconds of music, and it holds a minute and a quarter, a full winding of 24 turns. While you wind it, it does not play.

## A light by the bed
Anything that gives light counts: a string of lamps ([[bed_defence]]), a yellow crayon ([[bed_crayons]]), a lamp you brought. It has to stand by the foot of the bed, along its side, or up on it by the pillow. The night light is too far away.

What gets up is a thing in the light of a lamp, too. So a lamp is both a comfort and a wall.''',
   '''## Шкатулка
Она стоит у щели. Используй её, чтобы завести: каждый поворот это три секунды музыки, а помещается в неё чуть больше минуты, это 24 поворота. Пока заводишь, она молчит.

## Свет у кровати
Годится всё, что светит: гирлянда ([[bed_defence]]), жёлтый мелок ([[bed_crayons]]), своя лампа. Стоять свет должен у ножек кровати, вдоль её края или наверху у подушки. Ночник слишком далеко.

А ещё в свете лампы любое чудовище снова вещь.''')

_ch('bed_shoebox', 'bed_paper', 'The shoe box', 'Коробка из-под обуви', *_IN)
draw('shoebox', 66, 'Whatever I put in here comes back in the morning.', 'Что я сюда положу, утром вернётся.')
tx('''## Three things a night
In the box by the crack there are three hollows. Lay a thing, or a whole stack of one kind, in a hollow: when you wake, it lies **under your bed in the waking world**, tied up in a parcel. Three things go in one sleep, whether you lay them all at once or come back.

Take a thing out again and it does not count. A parcel can be opened only by the one it was packed for. Where there is no bed, it lies beside you.

A gift for a night watched through comes in the same parcel ([[bed_badges]]).''',
   '''## Три вещи за ночь
В коробке у щели три ямки. Положи в ямку вещь или целую стопку одинаковых: когда проснёшься, она будет лежать **под твоей кроватью в яви**, завёрнутая в посылку. За один сон уходит три вещи, сразу или в несколько приёмов.

Вынешь вещь обратно, и она не считается. Посылку может открыть только тот, для кого она собрана. Если кровати нет, она лежит рядом с тобой.

В той же посылке приходит подарок за пережитую ночь ([[bed_badges]]).''')
tx('''## If something went wrong
If you fall in the room, or the child wakes, whatever you **found that night** stays there, tied up in a bundle, where you fell or stood. Come back another night and pick it up: nobody else can.

What was in the pockets of the room before that night stays with you, and what already lay in the shoe box goes home all the same.

Falling costs you the sleep, as a death in any dream does, but never anything you own awake.''',
   '''## Если не повезло
Если ты упал в комнате или ребёнок проснулся, всё **найденное за эту ночь** остаётся там, завязанное в узелок, на том месте, где ты упал или стоял. Вернись в другую ночь и подбери: кроме тебя, его никто не развяжет.

То, что лежало в карманах комнаты раньше, остаётся с тобой, а то, что уже лежит в коробке, всё равно уйдёт домой.

Падение, как и любая смерть во сне, стоит тебе этого сна, но ничего из того, что есть у тебя в яви.''')

_ch('bed_badges', 'bed_badge_1', 'Badges of courage', 'Значки храбрости', 'Keep the child asleep until morning', 'Сохраните сон ребёнка до утра', ['bed_badge_1', 'bed_badge_2', 'bed_badge_3', 'bed_badge_4', 'bed_badge_5', 'bed_badge_6', 'bed_badge_7'])
draw('badges', 64, 'This is for not being afraid. Or for being afraid and staying.', 'Это за то, что не испугался. Или испугался, но не ушёл.')
tx('''## What for
For each night watched through till morning the child gives you a badge, and with it comes a gift. The badge is a keepsake; the courage is yours for good and works in the rest of your dreams, whether you carry the badge or not.

**One night.** The Shades in your own dream strike a tenth weaker ([[shade]]).

**Two nights.** In a nightmare a small tin soldier stands beside you. He shoots at Shades, and the first blow the nightmare itself aims at you he takes instead and falls. In your next sleep he stands there again.

**Three nights.** Once in a sleep you can draw a door and leave by it ([[bed_door]]).

**Four nights.** A nightmare does not notice you for its first ten seconds, and one that wanders about on the plane notices you from nearer by, at six tenths of the usual distance ([[fears]]).''',
   '''## За что
За каждую ночь, пережитую до утра, ребёнок дарит значок, а с ним приходит подарок. Значок это память; храбрость остаётся с тобой навсегда и помогает в остальных снах, носишь ты его или нет.

**Одна ночь.** Тени в твоём собственном сне бьют на десятую часть слабее ([[shade]]).

**Две ночи.** В кошмаре рядом с тобой стоит маленький оловянный солдатик. Он стреляет по Теням, а первый удар самого кошмара принимает вместо тебя и падает. В следующем сне он снова на посту.

**Три ночи.** Раз за сон можно нарисовать дверь и выйти через неё ([[bed_door]]).

**Четыре ночи.** Кошмар не замечает тебя первые десять секунд, а те, что бродят по Плану, замечают с шести десятых обычного расстояния ([[fears]]).''')
tx('''**Five nights.** The dark that falls over your eyes in the crypt and near great nightmares lasts half as long, and is half as thick.

**Six nights.** In a dream you cannot be frightened: fear does not make your feet heavy, and your hands do not shake.

**Seven nights.** The bogeyman is yours: a companion, or the guard of your sleep ([[bed_bogey_after]]).''',
   '''**Пять ночей.** Темнота, которая застилает глаза в усыпальнице и рядом с большими кошмарами, держится вдвое меньше и вдвое реже.

**Шесть ночей.** Во сне тебя нельзя напугать: от страха не тяжелеют ноги и не дрожат руки.

**Семь ночей.** Бука теперь твой: спутник или сторож твоего сна ([[bed_bogey_after]]).''')
tx('''## The gifts
They lie in the parcel under your bed in the morning.

**First night:** a travelling fort ([[bed_travel_fort]]).
**Second:** three tin soldiers ([[bed_squad]]) and three handfuls of bricks ([[bed_bricks]]).
**Third:** a black crayon and an album ([[bed_crayons]], [[bed_album]]).
**Fourth:** a needle rapier and two cups of cocoa ([[bed_rapier]], [[bed_doll_house]]).
**Fifth:** a spool with a pin ([[bed_grapple]]).
**Sixth:** the vial «Small» ([[bed_vial]]).
**Seventh:** a night light with stars ([[bed_star_lamp]]).
**Every night after:** a handful of bricks and something small: marbles, a crayon, a soldier, paper planes, dominoes or more bricks.''',
   '''## Подарки
Утром они лежат в посылке под твоей кроватью.

**Первая ночь:** походная крепость ([[bed_travel_fort]]).
**Вторая:** три оловянных солдатика ([[bed_squad]]) и три горсти кубиков ([[bed_bricks]]).
**Третья:** чёрный мелок и альбом ([[bed_crayons]], [[bed_album]]).
**Четвёртая:** шпага из иглы и две чашки какао ([[bed_rapier]], [[bed_doll_house]]).
**Пятая:** катушка с булавкой ([[bed_grapple]]).
**Шестая:** пузырёк «Маленький» ([[bed_vial]]).
**Седьмая:** ночник со звёздами ([[bed_star_lamp]]).
**Каждая следующая:** горсть кубиков и что-нибудь маленькое: шарики, мелок, солдатик, самолётики, домино или ещё кубики.''')

# ================================================================ its places
_ch('bed_carpet', 'bed_thread', 'The carpet', 'Ковёр', *_IN)
draw('carpet', 70, 'It is a forest, only soft.', 'Это лес, только мягкий.')
tx('''## The forest of wool
In the middle of the room lies a carpet a hundred blocks long and eighty wide. Its pile stands higher than your head. You can push through it anywhere, but slowly; four trodden ways lead from the middle to the four sides, one goes round, and between them lie glades.

From below you see only trunks. Its picture, a moon among stars, can be seen from the bed, the desk or a paper plane.

**What lies here:** most of what has ever been lost in this room ([[bed_finds]]). Look along the ways and in the glades: whatever nobody has found yet winks now and then.''',
   '''## Лес из шерсти
Посреди комнаты лежит ковёр, сто блоков в длину и восемьдесят в ширину. Ворс выше твоей головы. Продраться сквозь него можно где угодно, но медленно; от середины к четырём сторонам ведут протоптанные тропы, одна идёт по кругу, а между ними есть поляны.

Снизу видны только стволы. Узор, луну среди звёзд, видно с кровати, со стола или с бумажного самолётика.

**Что здесь лежит:** большая часть всего, что в этой комнате когда-либо потеряли ([[bed_finds]]). Смотри вдоль троп и на полянах: то, чего ещё никто не нашёл, иногда поблёскивает.''')

_ch('bed_town', 'bed_key', 'The toy town and the train', 'Игрушечный город и поезд', 'Start the second night in the room under the bed', 'Начните вторую ночь в комнате под кроватью', ['bed_key'])
draw('town', 72, 'The train goes all round and never gets anywhere. That is what I like.', 'Поезд едет по кругу и никуда не приезжает. Это мне и нравится.')
tx('''## The town
South of the carpet stands a town of toy blocks: houses, a square with an alarm clock, street lamps that burn all night. Under a lamp every monster is a thing, so the streets are quieter than the floor around them.

By the camp in the strip of light stands the **bucket of bricks**: use it and take a handful, twelve times a night ([[bed_bricks]]).

From the second night on, cogwheels, springs, dominoes and bricks lie about the room as well.''',
   '''## Город
К югу от ковра стоит город из кубиков: дома, площадь с будильником, фонари, которые горят всю ночь. Под фонарём любое чудовище становится вещью, поэтому на улицах спокойнее, чем вокруг.

Возле лагеря в полосе света стоит **ведро с конструктором**: используй его и возьми горсть, двенадцать раз за ночь ([[bed_bricks]]).

Со второй ночи по комнате лежат ещё шестерёнки, пружины, домино и кубики.''')
tx('''## The train
The railway goes round the whole room: past the shelf, under the desk, along the wall by the door, round the town and past the bed. It stops in four places: by the bookshelf, by the desk, at the town and by the bed.

The engine wants a **key**. On your second night the captain has it ([[bed_captain]]). Use the key on the engine: it goes for two minutes and forty seconds, then wants winding again. Where it stops it stands the next night.

Sit in any of the three wagons, two to each. Use the engine as it goes and it whistles; by the bed that [[bed_child|frightens the child]]. Whatever gets onto the rails in the dark is thrown off, and hard.''',
   '''## Поезд
Железная дорога идёт вокруг всей комнаты: мимо полки, под столом, вдоль стены с дверью, вокруг города и мимо кровати. Остановок четыре: у книжной полки, у стола, в городе и у кровати.

Паровозу нужен **ключ**. На вторую ночь он есть у капитана ([[bed_captain]]). Используй ключ на паровозе: он будет ехать две минуты сорок секунд, потом заводи его снова. Где остановился, там и простоит до следующей ночи.

Садись в любой из трёх вагонов, по двое в каждый. Используй паровоз на ходу, и он свистнет; у кровати это [[bed_child|пугает ребёнка]]. Всё, что в темноте вылезет на рельсы, он отбрасывает, и больно.''')

_ch('bed_desk', 'bed_clip', 'The desk', 'Стол', 'Start the third night in the room under the bed', 'Начните третью ночь в комнате под кроватью')
draw('desk', 74, 'I draw here. Do not touch the lamp.', 'Тут я рисую. Лампу не трогай.')
tx('''## Thirty-seven blocks up
By the window stands the desk. From its edge hangs a tailor's tape down to the floor: climb it.

Up there are pencils like logs, copybooks like squares, and from your **third night** on the **eight crayons** ([[bed_crayons]]) and the **album** ([[bed_album]]) lie there, each in its own place until you take it. Paper and clips lie about as well.

From the edge of the desk a paper plane reaches the bed ([[bed_paper_plane]]).''',
   '''## Тридцать семь блоков над полом
У окна стоит стол. С его края до самого пола свисает портновский метр: по нему и лезь.

Наверху карандаши как брёвна и тетради как площади, а с **третьей ночи** там лежат **восемь мелков** ([[bed_crayons]]) и **альбом** ([[bed_album]]), каждый на своём месте, пока ты его не возьмёшь. Рядом попадаются бумага и скрепки.

С края стола бумажный самолётик долетает до кровати ([[bed_paper_plane]]).''')

# ================================================================ what one finds
_ch('bed_finds', 'bed_button', 'What lies about', 'Что валяется на полу', 'Pick up any small item in the room under the bed', 'Подберите любой мелкий предмет в комнате под кроватью',
    ['bed_button', 'bed_thread', 'bed_spring', 'bed_cog', 'bed_rubber_band', 'bed_cotton', 'bed_bead', 'bed_marble', 'bed_coin', 'bed_clip', 'bed_paper', 'bed_matchbox', 'bed_spool'])
spot(['bed_button', 'bed_thread', 'bed_spring'], '''## Small things
Every evening small things are strewn over the floor anew: some thirty on the first night, some fifty on the third. Use one, or strike it, to pick it up. What nobody has taken by the next night is gone. A thing you lay down yourself stays: use it on the floor.

**Always:** thread, buttons, beads, rubber bands, cotton wool, coins, paper, clothes-pegs, matchboxes, spools, marbles.
**From the second night:** springs, cogwheels, dominoes, bricks.
**From the third, on the desk:** paper and clips.''',
     '''## Мелочи
Каждый вечер по полу заново рассыпаны мелочи: в первую ночь штук тридцать, в третью около пятидесяти. Используй вещь или ударь по ней, чтобы поднять. Чего до следующей ночи никто не взял, то пропало. А то, что ты положил сам, останется: используй вещь на полу.

**Всегда:** нитки, пуговицы, бусины, резинки, вата, монеты, бумага, прищепки, спичечные коробки, катушки, шарики.
**Со второй ночи:** пружины, шестерёнки, домино, кубики.
**С третьей, на столе:** бумага и скрепки.''')
tx('''## What for
**Thread, buttons, springs, cogwheels, rubber, cotton, beads:** to mend toys ([[bed_mending]]).
**Beads and marbles:** to shoot from a slingshot ([[bed_slingshot]]).
**Cotton:** to mend a bear ([[bed_bear]]).
**Matchboxes, spools, clips, coins, buttons:** for furniture ([[bed_fort]]).
**Paper:** two slips make a paper plane, four a barricade of books ([[bed_paper_plane]], [[bed_defence]]).
**All of it:** the captain takes things for his orders ([[bed_captain]]).

A dust bunny that falls apart leaves cotton, now and then thread or a bead.''',
   '''## Зачем
**Нитки, пуговицы, пружины, шестерёнки, резинки, вата, бусины:** чинить игрушки ([[bed_mending]]).
**Бусины и шарики:** стрелять из рогатки ([[bed_slingshot]]).
**Вата:** чинить медведя ([[bed_bear]]).
**Коробки, катушки, скрепки, монеты, пуговицы:** на мебель ([[bed_fort]]).
**Бумага:** из двух листков складывают самолётик, из четырёх баррикаду ([[bed_paper_plane]], [[bed_defence]]).
**Всё это:** капитан принимает вещи для своих приказов ([[bed_captain]]).

Из рассыпавшегося пыльника выпадает вата, а иногда нитка или бусина.''')

_ch('bed_mending', 'bed_broken_yoyo', 'Mending toys', 'Как чинить игрушки', 'Obtain a broken toy or mend one', 'Получите сломанную игрушку или почините её',
    ['bed_broken_yoyo', 'bed_broken_slingshot', 'bed_broken_water_pistol', 'bed_broken_top', 'bed_broken_car', 'bed_broken_bear', 'bed_broken_soldier'])
draw('mending', 66, 'It is not broken for good. It only wants a button.', 'Она не насовсем сломалась. Ей просто нужна пуговица.')
tx('''## The pincushion
By the crack stands a red velvet pincushion. Lay a broken toy on it: over it hangs what it still wants, and how many.

Use a part on it and it is sewn in. With an **empty hand** everything it wants is taken out of your pockets at once. If you have nothing for it, an empty hand takes the toy back, with all the parts you gave.''',
   '''## Игольница
У щели стоит красная бархатная игольница. Положи на неё сломанную игрушку: над ней появится, чего ей не хватает и сколько.

Используй на ней деталь, и та будет пришита. **Пустой рукой** ты отдашь разом всё нужное, что есть в карманах. Если нужного нет совсем, пустая рука заберёт игрушку обратно, вместе со всеми деталями.''')
tx('''## What each wants
**Yo-yo:** 3 threads.
**Slingshot:** a rubber band, 2 threads.
**Water pistol:** a rubber band, a button.
**Top:** a spring, 2 beads.
**Clockwork car:** 2 springs, 2 cogwheels.
**Plush bear:** 3 cotton wool, 2 threads, a button.
**Tin soldier:** a spring.

## Where they lie
**First night:** the pistol and the yo-yo on the carpet.
**Second:** the slingshot and the top in the town, the car at the edge of the carpet nearest it.
**Third:** the bear by the toy chest, in the corner beyond the town.

Each lies in its place until you take it. Later some of them turn up a second time, anywhere.''',
   '''## Что кому нужно
**Йо-йо:** 3 нитки.
**Рогатка:** резинка, 2 нитки.
**Водяной пистолет:** резинка, пуговица.
**Волчок:** пружина, 2 бусины.
**Машинка:** 2 пружины, 2 шестерёнки.
**Плюшевый медведь:** 3 ваты, 2 нитки, пуговица.
**Солдатик:** пружина.

## Где они лежат
**Первая ночь:** пистолет и йо-йо на ковре.
**Вторая:** рогатка и волчок в городе, машинка между городом и ковром.
**Третья:** медведь у сундука с игрушками, в углу за городом.

Каждая лежит на своём месте, пока ты её не возьмёшь. Потом какая-нибудь может найтись ещё раз, где угодно.''')

# ================================================================ toys
_ch('bed_flashlight', 'bed_flashlight', 'The flashlight', 'Фонарик', 'Obtain a flashlight', 'Получите фонарик', ['bed_flashlight'])
draw('torch', 66, 'If you shine at it, it is only a jacket.', 'Если посветить, это просто куртка.')
tx('''## Light is stronger than a sword
It lies on the carpet from the first night on, at the edge nearest the crack. Use it to switch it on or off. It shines **sixteen blocks** ahead.

Whatever got up in the dark, as long as the beam is on it and a second longer, is a thing again: it stands still, shrinks by a quarter and does not bite. Tin soldiers shoot at whatever you shine on ([[bed_squad]]).

**Charge:** two minutes. It fills again by itself, in about half a minute, wherever there is light: in the evening anywhere in the room, in the dark under a lamp. It has to be switched off for that. When it is nearly empty it flickers.

Put away, it goes out.''',
   '''## Свет сильнее меча
Фонарик с первой ночи лежит на ковре, у края, ближнего к щели. Используй его, чтобы включить или выключить. Он светит на **шестнадцать блоков**.

Всё, что встало в темноте, пока на нём луч и ещё секунду после, снова вещь: замирает, уменьшается на четверть и не кусается. Солдатики стреляют по тому, на кого ты светишь ([[bed_squad]]).

**Заряд:** две минуты. Набирается сам, примерно за полминуты, везде, где есть свет: вечером в любом месте комнаты, в темноте под лампой. Для этого фонарик надо выключить. Когда заряд на исходе, он мигает.

Если убрать его из рук, он гаснет.''')
tx('''## Awake
It shines as far. The game's own monsters it does not turn into things, only dazzles: in the beam they go slower. It fills by daylight and by lamps.''',
   '''## В яви
Светит так же далеко. Обычных мобов в вещи не превращает, только слепит: в луче они идут медленнее. Заряжается от дневного света и от ламп.''')

_ch('bed_yoyo', 'bed_yoyo', 'The yo-yo', 'Йо-йо', 'Obtain a yo-yo', 'Получите йо-йо', ['bed_yoyo'])
draw('yoyo', 56, 'There and back. And there again.', 'Туда и обратно. И опять туда.')
tx('''It flies **six blocks** out and comes back, and strikes everybody on its way both times: 6 each, three hearts, so 12 to one who stands in the line. Against a wall it turns back sooner. It is thrown about once a second.

It holds 380 throws; an enchanting table gives it Unbreaking.

**From:** a broken one lies on the carpet from the first night ([[bed_mending]]). It works the same awake.''',
   '''Летит на **шесть блоков** и возвращается, и задевает всех на пути оба раза: по 6, то есть по три сердца, а тому, кто стоит на линии, 12. От стены поворачивает раньше. Бросать можно примерно раз в секунду.

Хватает на 380 бросков; на чародейском столе ему дают Прочность.

**Откуда:** сломанное лежит на ковре с первой ночи ([[bed_mending]]). В яви работает так же.''')

_ch('bed_slingshot', 'bed_slingshot', 'The slingshot', 'Рогатка', 'Obtain a slingshot', 'Получите рогатку', ['bed_slingshot'])
draw('sling', 56, 'Not at windows.', 'Только не в окно.')
tx('''Hold it to draw, let go to shoot. Drawn fully, which takes a little under a second, it shoots hardest.

**A bead** strikes for up to 4. **A marble** for up to 7, and bounces: up to three times, off walls, floors and whomever it did not fell. What missed can mostly be found again on the floor.

It holds 320 shots.

**From:** a torn one lies in the toy town from the second night ([[bed_mending]]). It works the same awake.''',
   '''Удерживай, чтобы натянуть, отпусти, чтобы выстрелить. Натянутая до конца, а это чуть меньше секунды, бьёт сильнее всего.

**Бусина** бьёт до 4. **Шарик** до 7 и отскакивает: до трёх раз, от стен, от пола и от того, кого не свалил. Промахнувшиеся чаще всего можно найти на полу.

Хватает на 320 выстрелов.

**Откуда:** порванная лежит в игрушечном городе со второй ночи ([[bed_mending]]). В яви работает так же.''')

_ch('bed_water_pistol', 'bed_water_pistol', 'The water pistol', 'Водяной пистолет', 'Obtain a water pistol', 'Получите водяной пистолет', ['bed_water_pistol'])
draw('pistol', 56, 'Dust does not like to wash.', 'Пыль не любит умываться.')
tx('''Hold it and it squirts in a thin stream. It holds 60 squirts, about nine seconds. Use it at water or a full cauldron to fill it: a saucer of water stands on the floor near the shoe box, and there is a glass on the bedside table.

**It washes away** dust, crayon drawings and cobwebs. Every drop costs a **dust bunny** 5: two of them, and a common one is gone.
**It puts out** fire, campfires and burning creatures.
**It hurts** those whom water hurts.

It also washes away a drawn friend: careful ([[bed_friend]]).

**From:** a leaking one lies on the carpet from the first night ([[bed_mending]]).''',
   '''Удерживай, и он бьёт тонкой струйкой. Вмещает 60 брызг, секунд на девять. Чтобы набрать, используй его на воде или на полном котле: блюдце с водой стоит на полу недалеко от коробки, а стакан на тумбочке у кровати.

**Смывает** пыль, рисунки мелком и паутину. Каждая капля стоит **пыльнику** 5: два попадания, и обычного нет.
**Тушит** огонь, костры и горящих.
**Ранит** тех, кому вода вредна.

Нарисованного друга он тоже смывает: осторожнее ([[bed_friend]]).

**Откуда:** дырявый лежит на ковре с первой ночи ([[bed_mending]]).''')

_ch('bed_top', 'bed_top', 'The spinning top', 'Волчок', 'Obtain a spinning top', 'Получите волчок', ['bed_top'])
draw('top', 56, 'It is singing. Do not disturb it.', 'Он поёт. Не мешай ему.')
tx('''Use it to send it off your hand. Where it comes down it stays, and for twelve seconds it hums and spins on the spot and throws aside whatever comes within a block and a half of it: 4 to a foe, and only a push to anyone else. Then it slows down and falls over; step up to it and it is yours again. Set it in a doorway, or between you and them.

It can be sent off 160 times.

**From:** a broken one lies in the toy town from the second night ([[bed_mending]]). It works the same awake.''',
   '''Используй его, чтобы запустить с руки. Где он опустился, там и останется: двенадцать секунд гудит, кружится на месте и расталкивает всех, кто подойдёт ближе полутора блоков; врагу 4 урона, остальных просто толкает. Потом замедляется и падает; подойди, и он снова твой. Ставь его в проходе или между собой и ими.

Хватает на 160 запусков.

**Откуда:** сломанный лежит в игрушечном городе со второй ночи ([[bed_mending]]). В яви работает так же.''')

_ch('bed_paper_plane', 'bed_paper_plane', 'The paper plane', 'Бумажный самолётик', 'Obtain a paper plane', 'Получите бумажный самолётик', ['bed_paper_plane'])
draw('plane', 50, 'I flew from the desk to the bed. Honestly.', 'Я долетел со стола до кровати. Честно.')
tx('''Use it, and you are off. Nose down it gathers speed, nose up it spends it; it cannot climb by itself, but from the desk, the bed or the shelf it crosses the whole room. You land softly, and it is in your hand again.

**From:** one lies on the carpet from the first night, others are folded of paper. It flies the same awake.''',
   '''Используй его, и ты летишь. Носом вниз он набирает скорость, носом вверх тратит; сам не поднимется, но со стола, с кровати или с полки перелетит всю комнату. Сядешь мягко, и он снова в руке.

**Откуда:** один лежит на ковре с первой ночи, другие складывают из бумаги. В яви летает так же.''')

_ch('bed_car', 'bed_car', 'The clockwork car', 'Заводная машинка', 'Obtain a clockwork car', 'Получите заводную машинку', ['bed_car'])
draw('car', 56, 'Two fit in. The second one screams.', 'Влезают двое. Второй визжит.')
tx('''Set it down and get in, two at the most. The first one steers. It goes twice as fast as you run.

**Winding:** use a clockwork key on it, a fifth of the spring for each turn; full, it goes for a minute and twenty seconds. Without a key: crouch and use it with an empty hand, a twelfth each time, up to a quarter.

What it runs into is thrown aside, the harder the faster. By the bed its whirr frightens the child.

To take it up: crouch and use it when it is wound more than a quarter, or strike it.

**From:** a broken one lies between the carpet and the town from the second night ([[bed_mending]]). It goes the same awake.''',
   '''Поставь её и садись, вдвоём тоже можно. Рулит первый. Едет вдвое быстрее, чем ты бегаешь.

**Как завести:** используй на ней заводной ключ, один поворот это пятая часть пружины; полной хватает на минуту двадцать. Без ключа: присядь и используй её пустой рукой, по двенадцатой части за раз, до четверти.

Всё, во что она врезается, отлетает, и чем быстрее, тем больнее. Возле кровати её стрекот пугает ребёнка.

Чтобы забрать: присядь и используй её, если она заведена больше чем на четверть, или просто ударь.

**Откуда:** сломанная лежит между ковром и городом со второй ночи ([[bed_mending]]). В яви ездит так же.''')

_ch('bed_bear', 'bed_bear', 'The plush bear', 'Плюшевый медведь', 'Obtain a plush bear', 'Получите плюшевого медведя', ['bed_bear'])
draw('bear', 70, 'He is not afraid of anybody. He is stuffed.', 'Он никого не боится. Он набитый.')
tx('''Set him down and he guards that place. He does not walk. Whoever comes within three blocks is swatted, for 4, and thrown back. Foes would rather go for him than for you, and he has 90 health, ten times what a dust bunny has.

**By the bed** he calms the child ([[bed_child]]).

**A tuft of cotton** used on him makes good 16. Crouch and use him to take him along: he keeps his wounds. If he is torn, a torn bear lies there, to be mended again.

**From:** a torn one lies by the toy chest from the third night ([[bed_mending]]). Awake he guards the same way, against monsters, though not against those who leave people alone.''',
   '''Посади его, и он будет охранять это место. Ходить он не умеет. Каждого, кто подойдёт ближе трёх блоков, бьёт лапой на 4 и отбрасывает. Враги охотнее идут на него, чем на тебя, а здоровья у него 90, раз в десять больше, чем у пыльника.

**У кровати** он успокаивает ребёнка ([[bed_child]]).

**Клочок ваты**, использованный на нём, возвращает 16. Присядь и используй его, чтобы забрать с собой: раны останутся при нём. Если его порвали, на полу лежит порванный мишка, и его можно починить снова.

**Откуда:** порванный лежит у сундука с игрушками с третьей ночи ([[bed_mending]]). В яви охраняет так же, от монстров, но не от тех, кто людей не трогает.''')

_ch('bed_squad', 'bed_soldier', 'The tin squad', 'Оловянный отряд', 'Obtain a tin soldier', 'Получите оловянного солдатика', ['bed_soldier'])
draw('squad', 66, 'Left, left. The last one is always late.', 'Левой, левой. Последний всегда опаздывает.')
tx('''Set one down and he is under your command. In the room he is a head taller than you, and there may be **six**.

**Use him:** he holds this place, or follows you again.
**Shine a flashlight** on somebody: the whole squad shoots at that one. Otherwise each picks for himself, first whoever goes for you.
**Crouch and use him:** he goes back into your pocket.

They shoot 14 blocks far, every two seconds or so, for 3. Each has 30 health. By the bed their shots frighten the child: rather post them a little way off.

One who falls lies there broken: a spring puts him right ([[bed_mending]]).''',
   '''Поставь солдатика, и он под твоей командой. В комнате он на голову выше тебя, и держать можно **шестерых**.

**Используй его:** он держит это место или снова идёт за тобой.
**Посвети фонариком** на кого-нибудь: весь отряд стреляет по нему. А так каждый выбирает сам, и первым того, кто идёт на тебя.
**Присядь и используй его:** он вернётся в карман.

Стреляют на 14 блоков, раза в две секунды, на 3. Здоровья у каждого 30. У самой кровати выстрелы пугают ребёнка: ставь их чуть поодаль.

Упавший лежит сломанным: пружина ставит его на ноги ([[bed_mending]]).''')
tx('''## Awake
Outside the room they are half a block tall, there may be **three**, they have 10 health and shoot less far. They do not beat anybody for you, but they draw foes away: every third shot makes a monster turn on the soldier and leave you alone.

They do not shoot at those who leave people alone, endermen for one, until those have been roused.

**From:** broken ones who had their spring pulled out ([[bed_broken]]), the captain ([[bed_captain]]), and the gift for the second night.''',
   '''## В яви
Вне комнаты они ростом в полблока, держать можно **троих**, здоровья у них 10, и стреляют они ближе. Победить за тебя они никого не победят, зато отвлекают: от каждого третьего выстрела монстр поворачивается к солдатику и бросает тебя.

По тем, кто людей не трогает, например по эндерменам, они не стреляют, пока тех не разозлили.

**Откуда:** сломанные, у которых вынули пружину ([[bed_broken]]), капитан ([[bed_captain]]) и подарок за вторую ночь.''')

_ch('bed_captain', 'bed_coin', 'The tin captain', 'Оловянный капитан', 'Talk to the tin captain', 'Поговорите с оловянным капитаном')
draw('captain', 72, 'He has one leg because there was not enough tin.', 'У него одна нога, потому что олова не хватило.')
tx('''From the second night on he stands in his camp, in the strip of light between the carpet and the town. First he gives you the **key** of the [[bed_town|engine]]. After that he has **one order** each night.

**To bring:** 4 buttons, 3 cogwheels, 3 springs, 3 coins or 5 wads of cotton wool; from the fourth night on 3 china cups, from the fifth 3 tufts of fur. Speak to him with them in your pockets.
**To do:** pull the springs out of 2 broken soldiers, beat 6 dust bunnies, or see to it that the child is never much afraid. The last he counts by himself in the morning: fear must not have gone over 45 all night. From the fifth night on also 3 moths, in whatever way, and from the sixth 3 pieces of clothes into the laundry basket.

For an order: a soldier (for the first one two), six marbles and a handful of bricks; for a quiet night the same without bricks.''',
   '''Со второй ночи он стоит в своём лагере, в полосе света между ковром и городом. Сначала он отдаст тебе **ключ** от [[bed_town|паровоза]]. А потом у него каждую ночь **один приказ**.

**Принести:** 4 пуговицы, 3 шестерёнки, 3 пружины, 3 монеты или 5 клочков ваты; с четвёртой ночи ещё 3 фарфоровые чашки, с пятой 3 клока меха. Поговори с ним, когда они у тебя в карманах.
**Сделать:** вынуть пружины у 2 сломанных солдатиков, разбить 6 пыльников или последить, чтобы ребёнок сильно не пугался. Последнее он засчитает утром сам: страх за всю ночь не должен подняться выше 45. С пятой ночи ещё извести 3 моли, любым способом, а с шестой убрать 3 вещи в корзину для белья.

За приказ: солдатик (за первый два), шесть шариков и горсть кубиков; за спокойную ночь то же, но без кубиков.''')

# ================================================================ building
_ch('bed_fort', 'bed_blanket', 'The blanket fort', 'Крепость из одеяла', 'Obtain a patchwork blanket or a clothes-peg', 'Получите лоскутное одеяло или прищепку',
    ['bed_peg', 'bed_blanket', 'bed_matchbox_bed', 'bed_spool_table', 'bed_pencil_case'])
draw('fort', 72, 'Whoever is inside does not count.', 'Кто внутри, тот в домике.')
tx('''## How to build it
Set up **clothes-pegs** as posts; each is three blocks high. They may stand up to six blocks from one another, and one blanket covers up to eight. Then use the **blanket** on any of them: it falls over them all, sags between them and hangs to the floor. On the side you stand on, it leaves a way in.

**From:** a blanket and four pegs lie by the crack from the first night, and more pegs turn up on the floor. Pegs can also be made of planks and an iron nugget, and a blanket of cotton and thread from the room, or of wool and string.

Crouch and use it to take the blanket down. If a peg goes, it falls by itself.''',
   '''## Как построить
Поставь **прищепки** вместо столбов, каждая высотой в три блока. Между соседними может быть до шести блоков, а одного одеяла хватает на восемь столбов. Потом используй **одеяло** на любой из них: оно ляжет на все разом, провиснет между ними и свесится до пола. С той стороны, где ты стоишь, останется вход.

**Откуда:** одеяло и четыре прищепки с первой ночи лежат у щели, прищепки попадаются и на полу. Прищепки ещё можно сделать из досок и кусочка железа, а одеяло из ваты и ниток, найденных в комнате, или из шерсти и нити.

Присядь и используй крепость, чтобы снять одеяло. Если убрать прищепку, оно упадёт само.''')
tx('''## What it is for
Whoever sits in it **with a light** is not seen by anything that got up in the dark: a lamp, a yellow scribble, anything. Without a light it is only a blanket.

If somebody was after you when you slipped in, they come and tug at the cloth. Under one of them it holds from three quarters of a minute to two minutes, under several far less, and then it comes down. When nobody tugs, it slowly holds again.

They are looking for the bed, not for you, so a fort does not guard the child. It is a place to breathe.''',
   '''## Зачем она
Того, кто сидит внутри **со светом**, не видит никто из тех, кто встал в темноте: годится лампа, жёлтый мелок, что угодно. Без света это просто одеяло.

Если за тобой гнались, когда ты нырнул внутрь, они придут и будут дёргать за край. Под одним одеяло держится от сорока секунд до двух минут, под несколькими куда меньше, а потом падает. Когда никто не дёргает, оно понемногу держит снова.

Они идут к кровати, а не к тебе, поэтому ребёнка крепость не защитит. Это место, где можно отдышаться.''')
tx('''## Furniture
**Matchbox bed:** to skip the rest of the evening ([[bed_night]]).
**Spool table:** use a thing on it and it lies there to be seen; use it again to take it.
**Pencil case:** a chest of 27 places.

They are put together in your hands or on a workbench. In the room they come up again at a touch. All of it can go home in the shoe box.''',
   '''## Мебель
**Кровать из коробка:** чтобы пропустить остаток вечера ([[bed_night]]).
**Стол из катушки:** используй на нём вещь, и она будет лежать на виду; используй ещё раз, чтобы забрать.
**Пенал:** сундук на 27 мест.

Собирают их в руках или на верстаке. В комнате всё это снимается в одно касание. Всё можно отправить домой в коробке из-под обуви.''')

_ch('bed_bricks', 'bed_brick_cube_red', 'Bricks', 'Конструктор', 'Obtain toy bricks', 'Получите кубики конструктора',
    [f'bed_brick_{f}_{c}' for f in ('cube', 'plate', 'slope', 'half', 'pillar', 'clear') for c in ('white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black')])
spot(['bed_brick_cube_red', 'bed_brick_slope_yellow', 'bed_brick_clear_light_blue'], '''**Sixteen colours, six forms:** brick, plate, slope, half, pillar and clear brick. They go on with a click and come off with a click, at one touch and with any hand. Nothing burns them, neither in the hand nor on the wall, and the studs on top hide where something stands on them.

A **slope** is walked up like a stair, but without steps. A **pillar** lies or stands, whichever side you set it on. A **half** can hang from above.

**In the room** a handful, 12 to 20 of one kind, comes out of the bucket by the camp ([[bed_town]]), from the captain and from the floor.''',
     '''**Шестнадцать цветов, шесть форм:** кубик, плитка, скос, половинка, столбик и прозрачный кубик. Ставятся со щелчком и снимаются со щелчком, в одно касание и любой рукой. Не горят ни в руке, ни на стене, а пупырышки сверху прячутся, если на них что-то стоит.

По **скосу** поднимаются как по лестнице, только без ступенек. **Столбик** ставят и кладут, смотря к какой стороне приложишь. **Половинка** может висеть сверху.

**В комнате** горсть, от 12 до 20 одинаковых, достают из ведра у лагеря ([[bed_town]]), получают от капитана и находят на полу.''')

_ch('bed_defence', 'bed_domino', 'Guarding the bed', 'Как защитить кровать', 'Obtain a domino or stay in the room under the bed until it gets dark', 'Получите домино или дождитесь темноты в комнате под кроватью',
    ['bed_book_pile', 'bed_caltrops', 'bed_domino', 'bed_garland'])
draw('defence', 66, 'One push, and all of them go. BAM.', 'Толкнул одну, и пошли все. БАМ.')
tx('''They all go to the bed by the shortest way, and gather at its foot and along its side. Whatever you build across that way, they go round, if the way round is not much longer. Where there is no way round at all they stand about for some ten seconds and take a piece off it, and then another: a wall holds them up, but does not stop them. The pieces lie where they fell.

**A barricade of books:** simply a wall, set down and taken up quickly.
**Scattered bricks:** whoever walks over them gets 2 twice a second and goes slowly. You as well, unless you crouch.
**A string of lamps:** by its light everything is a thing, and a light by the bed calms the child. It hangs on walls.
**Dominoes:** set up a row, each next to the last. Push the first with your hand, or let a monster walk into it: they fall one after another, and each strikes what it falls on for 5. A row may turn a corner. Use a fallen one to set it up again.''',
   '''Все они идут к кровати самым коротким путём и собираются у её ножек и вдоль края. Если перегородить этот путь, они пойдут в обход, когда обход не намного длиннее. Если обхода нет совсем, они потопчутся секунд десять и снимут с постройки кусок, потом ещё один: стена их задержит, но не остановит. Снятое лежит тут же.

**Баррикада из книг:** просто стена, которую быстро ставят и быстро снимают.
**Рассыпанные кубики:** каждый, кто по ним идёт, получает по 2 дважды в секунду и вязнет. Ты тоже, если не присядешь.
**Гирлянда:** в её свете всё становится вещами, а свет у кровати успокаивает ребёнка. Вешается на стену.
**Домино:** поставь ряд, одну кость за другой. Толкни первую рукой, или пусть на неё наткнётся чудовище: они упадут по очереди, и каждая бьёт того, на кого упала, на 5. Ряд может поворачивать. Используй упавшую кость, чтобы поставить её снова.''')
tx('''## One way of doing it
A lamp by the bed first: that alone turns the quiet part of the night in your favour. Then the bear by the pillow side, soldiers a dozen blocks before the bed with an order to hold, scattered bricks between them and the bed. Wind the music box whenever the breath over your head grows short, and keep the flashlight for what gets through.''',
   '''## Как это бывает
Сначала лампа у кровати: одна она уже склоняет спокойную часть ночи на твою сторону. Потом медведь поближе к подушке, солдатики блоках в двенадцати перед кроватью с приказом держать место, а между ними и кроватью рассыпанные кубики. Заводи шкатулку каждый раз, как дыхание над головой станет частым, а фонарик береги для тех, кто прорвался.''')

# ================================================================ drawing
_ch('bed_crayons', 'bed_crayon_yellow', 'Crayons', 'Мелки', 'Obtain any crayon', 'Получите любой мелок',
    ['bed_crayon_yellow', 'bed_crayon_brown', 'bed_crayon_blue', 'bed_crayon_green', 'bed_crayon_red', 'bed_crayon_black', 'bed_crayon_pink', 'bed_crayon_white'])
draw('crayons', 76, 'If I draw it, it is there.', 'Если я нарисовал, значит, оно есть.')
tx('''## What is drawn is so
Hold a crayon to a wall or floor within six blocks and move it. In the room what is drawn stays till morning. Water washes it off.

**Yellow** is light: as bright as a lamp, and it burns the shadow on the wall ([[bed_branch]]).
**Brown** on a wall is a ladder. Look ahead over an edge, and it lays a bridge of boards into the air, one after another, as you walk.
**Blue** is ice: on it you go twice as fast as you run.
**Green** is springy grass: it throws you eight blocks up, and you land on it unhurt. Crouch to walk over it.
**Red** is a line that nothing which got up in the dark steps over. It holds half a minute.
**Pink** is a smile, one at a touch. It calms the child, and a monster within six blocks of it grows small and silly and frightens four times less.
**White** rubs out what is drawn, your own and other people's.''',
   '''## Нарисованное настоящее
Веди мелком по стене или полу не дальше шести блоков. В комнате нарисованное остаётся до утра. Вода его смывает.

**Жёлтый** это свет: яркий, как лампа, и он жжёт тень на стене ([[bed_branch]]).
**Коричневый** на стене это лестница. А если смотреть вперёд через край, он кладёт в воздух мост, доску за доской, пока ты идёшь.
**Синий** это лёд: по нему едешь вдвое быстрее, чем бегаешь.
**Зелёный** это трава-пружина: подбрасывает на восемь блоков, и падать на неё не больно. Присядь, чтобы просто пройти.
**Красный** это черта, которую не переступит никто из вставших в темноте. Держится полминуты.
**Розовый** это улыбка, по одной за касание. Она успокаивает ребёнка, а чудовище в шести блоках от неё становится маленьким и смешным и пугает вчетверо меньше.
**Белый** стирает нарисованное, своё и чужое.''')
tx('''## Black: a hole
Draw it on a wall or a floor and go through, up to **five blocks** of anything but a chest. It stays twenty seconds, then all is as it was; whoever is still inside is put out where the hole began.

**From:** all eight lie on the desk from the third night ([[bed_desk]]).

**One stick is enough for:** yellow 48 blocks, brown 160, blue 140, green 40, red 120, black 10 holes, pink 24 smiles, white 220. They cannot be made; later nights bring new ones now and then.''',
   '''## Чёрный: дыра
Нарисуй её на стене или на полу и проходи, до **пяти блоков** чего угодно, только не сундука. Держится двадцать секунд, потом всё становится как было; кто не успел, того вынесет туда, где дыра начиналась.

**Откуда:** все восемь лежат на столе с третьей ночи ([[bed_desk]]).

**Одного мелка хватает на:** жёлтого 48 блоков, коричневого 160, синего 140, зелёного 40, красного 120, чёрного 10 дыр, розового 24 улыбки, белого 220. Сделать их нельзя, но потом находятся новые.''')
tx('''## Awake
The same, only weaker. What is drawn lasts **three minutes**, the red line ten seconds. A black hole goes through **three blocks** for ten seconds, but not through what is harder than obsidian, nor through chests, nor through land that is guarded from you.''',
   '''## В яви
То же самое, только слабее. Нарисованное держится **три минуты**, красная черта десять секунд, чёрная дыра тоже десять и проходит **три блока**, но не сундуки и не чужие защищённые земли.''')

_ch('bed_album', 'bed_album', 'The album', 'Альбом', 'Obtain an album', 'Получите альбом', ['bed_album', 'bed_drawing'])
spot(['bed_album', 'bed_drawing'], '''## Drawing
Use the album to open it. It has eight leaves of 32 by 32 dots. On the left are the crayons: you draw only with those you have in your pockets, and drawing in the album does not wear them down. On the right: three widths of line, fill, undo, rub everything out, tear the leaf out.

The right button of the mouse rubs out; the wheel and the arrows turn the leaves.''',
     '''## Рисование
Используй альбом, чтобы открыть. В нём восемь листов, 32 на 32 точки. Слева мелки: рисовать можно только теми, что лежат у тебя в карманах, и в альбоме они не стираются. Справа: три толщины линии, заливка, отмена, стереть всё, вырвать лист.

Правая кнопка мыши стирает, колесо и стрелки листают.''')
tx('''## What a leaf is good for
A torn-out leaf bears your name, and another grows in its place.

**Use it on a wall:** it hangs there like a picture, two blocks by two, under strips of tape. Strike it to take it down.
**Use it on the floor:** whoever is drawn on it stands up ([[bed_friend]]).

It is the same awake.

**From:** on the desk from the third night, and with the gift for it.''',
   '''## Что делать с листом
На вырванном листе твоё имя, а в альбоме на его месте вырастает новый.

**Используй его на стене:** он повиснет как картина, два на два блока, на полосках скотча. Ударь, чтобы снять.
**Используй его на полу:** тот, кто на нём нарисован, встанет ([[bed_friend]]).

В яви всё так же.

**Откуда:** на столе с третьей ночи и в подарке за неё.''')

_ch('bed_friend', 'bed_drawing', 'The drawn friend', 'Нарисованный друг', 'Place a drawing on the floor', 'Положите рисунок на пол')
draw('friend', 74, 'I drew him, and he said hello.', 'Я его нарисовал, а он поздоровался.')
tx('''The leaf is folded along the outline, and what is drawn on it jumps off the paper and goes with you: flat, of paper, exactly as you drew them. Blank paper that is closed in by lines belongs to them; what is outside is cut away.

**What they are like** goes by the colour there is most of:
**red** fights whatever goes for you, for 5;
**yellow** shines, as bright as a lamp;
**blue** runs for things up to 26 blocks away and brings them;
**pink** comforts: heals half a heart every three seconds within eight blocks, and calms the child by the bed;
**any other** simply plays, and foes run after them.

Outlines in black count for half, white for a third.''',
   '''Лист складывается по контуру, и то, что на нём нарисовано, спрыгивает с бумаги и идёт с тобой: плоское, бумажное, ровно такое, как ты нарисовал. Пустая бумага, обведённая линиями, тоже его; всё, что снаружи, отрезано.

**Нрав** зависит от того, какого цвета больше:
**красный** дерётся с тем, кто идёт на тебя, на 5;
**жёлтый** светит, как лампа;
**синий** бегает за вещами до 26 блоков и приносит;
**розовый** утешает: лечит полсердца раз в три секунды всех в восьми блоках, а у кровати успокаивает ребёнка;
**любой другой** просто играет, и враги бегают за ним.

Чёрный контур считается наполовину, белый на треть.''')
tx('''**One friend** at a time. They have 26 health and weigh nothing: a blow throws them far, and no fall hurts them.

**Water washes them away**, and awake rain does too. The wet leaf stays. In the room they stand up again the next night, awake the next day.

Crouch and use them to fold them up again. Use them with an empty hand and they hop for joy.''',
   '''**Друг** может быть только один. Здоровья у него 26, а весит он ничего: от удара далеко отлетает, зато не разбивается.

**Вода его смывает**, а в яви и дождь. Мокрый лист остаётся. В комнате он встанет снова на следующую ночь, в яви на следующий день.

Присядь и используй его, чтобы сложить обратно. А если тронуть его пустой рукой, он подпрыгнет от радости.''')

# ================================================================ who gets up in the dark
_ch('bed_dust', 'bed_cotton', 'Dust bunnies', 'Пыльники', 'Meet a dust bunny in the dark or shine a flashlight at it', 'Встретьте пыльника в темноте или посветите на него фонариком')
draw('dust', 72, 'They live under the wardrobe. They have no mother, so they roll together.', 'Они живут под шкафом. Мамы у них нет, вот они и слипаются.')
mob('bed_dust_bunny', '''**By light:** a ball of dust, and it does not stir. Only the two hollows in it are always turned to whoever has just looked away. **In the dark** it has ears and eyes and hops to the bed, in a flock.

It has 8 health and bites for 2. When two meet they **roll into one**: twice as much life, a harder bite, a larger shadow by the bed. Up to six can become one.

**What to do:** break them singly, before they meet. Beat a large one, and for every 8 it loses a small one falls off and lies dazed for a second: finish it then. Best of all is **water** ([[bed_water_pistol]]).

They leave cotton.''',
    '''**На свету:** комок пыли, и он не шевелится. Только две ямки на нём всегда смотрят на того, кто на миг отвернулся. **В темноте** у него уши и глаза, и он скачет к кровати, стайкой.

Здоровья у него 8, кусает на 2. Встретившись, двое **слипаются в одного**: вдвое больше жизни, больнее укус, крупнее тень у кровати. В одного могут слипнуться шестеро.

**Что делать:** разбивать по одному, пока не встретились. Если бить большого, от него с каждыми 8 урона отваливается маленький и секунду лежит оглушённый: тогда и добивай. А лучше всего **вода** ([[bed_water_pistol]]).

Остаётся от них вата.''', 34)

_ch('bed_sock_snake', 'bed_sock', 'The sock snake', 'Носочник', 'Obtain a lost sock or meet a sock snake', 'Получите потерянный носок или встретьте носочника', ['bed_sock'])
draw('sock', 66, 'It is not angry. It is looking for the other one.', 'Он не злой. Он ищет второй носок.')
mob('bed_sock_snake', '''**By light:** a pair of socks on the floor. **In the dark:** a snake of all the socks that were ever lost.

It winds, is quick when it hunts, has 44 health and bites for 4. The first bite takes your **boots** off, any further one slows you down. You get the boots back when it is over.

**What to do:** every evening the **missing sock** of tonight's snake lies somewhere on the floor. There are six patterns: hold the one with the same pattern to its nose. It falls asleep as a pair for good and leaves thread and cotton. A wrong sock only makes it sad.

It can be beaten, too, and then leaves thread.''',
    '''**На свету:** пара носков на полу. **В темноте:** змея из всех носков, какие когда-либо потерялись.

Ползёт извиваясь, на охоте быстрая, здоровья 44, кусает на 4. Первым укусом стаскивает с тебя **обувь**, следующими замедляет. Обувь вернётся, когда всё кончится.

**Что делать:** каждый вечер где-то на полу лежит **парный носок** сегодняшней змеи. Узоров шесть: поднеси к её носу носок с таким же. Она уснёт, уже навсегда парой, и оставит нитки и вату. От чужого носка ей только грустно.

Можно и победить, тогда останутся нитки.''', 24)

_ch('bed_broken', 'bed_spring', 'Broken soldiers', 'Сломанные солдатики', 'Meet a broken soldier in the dark or shine a flashlight at it', 'Встретьте сломанного солдатика в темноте или посветите на него фонариком')
draw('broken', 72, 'His key was lost. Now he walks where he likes.', 'У него потерялся ключ. Теперь он ходит, куда хочет.')
mob('bed_broken_soldier', '''**By light:** a toy soldier on his face, without a key. **In the dark** he marches in jerks, bayonet first. There are three, from the second night on.

He has 46 health and armour, and stabs for 6, but only straight ahead, and he turns slowly.

**What to do:** get behind him and use your hand on his back: the **spring** comes out and he falls apart. You have the spring and a broken soldier, and with that spring he is mended and **yours** ([[bed_mending]], [[bed_squad]]). While he is a thing, in the evening or in the beam of a flashlight, the spring can be pulled from any side.

Beaten down, he leaves only cogwheels.''',
    '''**На свету:** игрушечный солдатик лежит ничком, без ключа. **В темноте** он марширует рывками, штыком вперёд. Их трое, со второй ночи.

Здоровья 46, на нём броня, колет на 6, но только прямо перед собой, а поворачивается медленно.

**Что делать:** зайди сзади и тронь его за спину: **пружина** выйдет, и он развалится. У тебя пружина и сломанный солдатик, а этой же пружиной его чинят, и он **твой** ([[bed_mending]], [[bed_squad]]). Пока он вещь, вечером или в луче фонарика, пружину можно вынуть с любой стороны.

Если его просто победить, останутся одни шестерёнки.''', 26)

_ch('bed_branch', mc('dead_bush'), 'The shadow of the branches', 'Тень веток', 'Get caught by the shadow of the branches or shine a flashlight at it', 'Попадитесь тени веток или посветите на неё фонариком')
draw('branch', 72, 'It is only a tree. It is only a tree. It is only a tree.', 'Это просто дерево. Это просто дерево. Это просто дерево.')
tx('''**By light:** the pattern a tree throws on the wall. **In the dark** it has fingers. It creeps along the walls to the pillow and bends down over it, and nothing frightens the child more.

It cannot be struck. It takes hold of **your shadow**. You can see where it lies: on the side away from the lamp. If a wall is no more than nine blocks off on that side, your shadow stands on it, and there you can be caught. Whom it holds cannot walk or jump, and loses a heart a second.

**What to do:** do not let a light burn behind your back by a wall; if you are caught, put it out. The flashlight of a friend who lights you from behind throws a shadow as well.

**It burns away in light:** five and a half seconds of a flashlight on it, or as long beside a yellow sun drawn within four blocks. Then it is gone for the night.

It is there from the third night on.''',
   '''**На свету:** узор, который дерево бросает на стену. **В темноте** у него пальцы. Он ползёт по стенам к подушке и склоняется над ней, и сильнее этого ребёнка ничто не пугает.

Ударить её нельзя. А она хватает **твою тень**. Видно, куда та ложится: в сторону от лампы. Если с той стороны не дальше девяти блоков стена, тень встаёт на неё, и там её можно схватить. Кого держат, тот не может ни идти, ни прыгать и теряет по сердцу в секунду.

**Что делать:** не держать свет за спиной, когда стоишь у стены; если схватила, погасить его. Фонарик друга, который светит тебе в спину, тоже даёт тень.

**От света она сгорает:** пять с половиной секунд в луче фонарика или рядом с жёлтым солнцем, нарисованным не дальше четырёх блоков. И до конца ночи её нет.

Приходит с третьей ночи.''')

# ================================================================ what one carries home
_ch('bed_travel_fort', 'bed_travel_fort', 'The travelling fort', 'Походная крепость', 'Receive the gift for the first night', 'Получите подарок за первую ночь', ['bed_travel_fort'])
spot(['bed_travel_fort'], '''A blanket, four sticks and a mat that unfold out of your hand. Use it on level ground: it needs five blocks by five, almost free, and three high.

**Whoever is inside is not noticed** by creatures: those that were after you lose you. No light is needed for that.

**You can sleep in it**, at any hour: use the mat. It sets no spawn point, and there is no headboard at your head, but one who already dreams falls asleep as on a travelling pillow ([[pillow]]).

Crouch and use it to fold it up again.

**From:** the gift for the first night watched through. Another can be put together from a blanket and four pegs.''',
     '''Одеяло, четыре палки и подстилка, которые раскладываются прямо из рук. Используй её на ровном месте: нужно пять на пять блоков, почти пустых, и три в высоту.

**Кто внутри, того мобы не замечают**: те, что гнались за тобой, теряют тебя из виду. Свет для этого не нужен.

**В ней можно спать**, в любое время: используй подстилку. Точку возрождения она не ставит, и изголовья в ней нет, но тот, кто уже видит сны, засыпает в ней, как на походной подушке ([[pillow]]).

Присядь и используй, чтобы сложить обратно.

**Откуда:** подарок за первую пережитую ночь. Ещё одну можно сложить из одеяла и четырёх прищепок.''')

_ch('bed_door', 'bed_door_wax', 'A door out of a dream', 'Дверь из сна', 'Complete three nights in the room under the bed', 'Пройдите три ночи в комнате под кроватью', ['bed_door_wax'])
draw('door', 70, 'If you do not like it here, draw a door.', 'Если тебе здесь не нравится, нарисуй дверь.')
tx('''After three nights watched through, a **stub of black wax** is in your pocket each time you fall asleep. It is good for one door and gone when you wake.

Use it on a wall two blocks high, and there is a door. It stands a minute; whoever dreams can go through.

**In your own dream or in another's** it leads to your bed in the waking world: you wake by your own will, with all you gathered.
**From the plane** it leads home, into your own dream.
**In a nightmare** it leaves the nightmare on the other side. It is not solved and brings nothing, but it leaves no stain either and does not come back the next night ([[stains]]).''',
   '''После трёх пережитых ночей каждый раз, когда ты засыпаешь, в кармане лежит **огрызок чёрного мелка**. Его хватает на одну дверь, а с пробуждением он пропадает.

Используй его на стене высотой в два блока, и там будет дверь. Она стоит минуту; пройти может любой, кто видит этот сон.

**В своём сне и в чужом** она ведёт к твоей кровати в яви: ты просыпаешься по своей воле, со всем, что собрал.
**С плана** она ведёт домой, в твой собственный сон.
**В кошмаре** она оставляет кошмар по ту сторону. Он не разгадан и ничего не даёт, но и пятна не оставит, и на следующую ночь не вернётся ([[stains]]).''')

# the recipes of the ninety-six bricks are not shown one by one: one of each kind stands for all its colours
at('bed_bricks')
craft('bed_brick_cube_red', '''**Awake** they are made of clay and any dye. A stonecutter makes the other forms of them: three plates, two halves, a slope or a pillar out of one brick. Eight bricks round a dye take its colour.''',
      '''**В яви** их делают из глины и любого красителя. Остальные формы получаются из кубиков на камнерезе: из одного три плитки, две половинки, скос или столбик. Восемь кубиков вокруг красителя перекрашиваются.''')
craft('bed_brick_clear_light_blue', 'Clear bricks are made of glass and any dye.', 'Прозрачные кубики делают из стекла и любого красителя.')
_cur[0]['_shown'] |= {n for n in _RECIPES if n.startswith('bed_brick_')}
