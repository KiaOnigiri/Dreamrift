# «Under the bed»: after the seventh night: the rooms of other children, what they are afraid of, the three open books, stickers. Written as bed_book.py is, and run after bed_book2.py.
_OPEN = ('Go through the back of the wardrobe after the seventh night', 'Пройдите через заднюю стенку шкафа после седьмой ночи')


def _room(theme, en, ru):
    return (f"Enter {en} behind the wardrobe", f'Попадите за шкафом {ru}')


def _dread(en, ru):
    return (f'Help a child who is afraid of {en}', f'Помогите ребёнку, который боится {ru}')


_ch('bed_others', 'bed_pillow', 'Behind the back of the wardrobe', 'За задней стенкой шкафа', *_OPEN, ['bed_pillow'])
draw('others', 78, 'Behind the coats there is a door, and behind the door somebody cries.', 'За пальто есть дверца, а за дверцей кто-то плачет.')
tx('''## Doors somebody has drawn
Once you have lived through all seven nights, the back of the wardrobe has doors in it, drawn in chalk ([[bed_wardrobe]]). Walk into one, and you are among somebody else's coats.

**The middle one** leads to a child you do not know. A drawing of theirs hangs on it. Each night it is another room: another toy lives in it, the furniture stands elsewhere, and this child is afraid of something else.

**The others** are there while a friend sleeps as well: one leads to the room of each, and one in their wardrobe leads home.

Your own night waits meanwhile, if nobody has stayed in it.''',
   '''## Дверцы, которые кто-то нарисовал
Когда позади все семь ночей, в задней стенке шкафа появляются дверцы, нарисованные мелом ([[bed_wardrobe]]). Зайди в любую и окажешься среди чужих пальто.

**Средняя** ведёт к ребёнку, которого ты не знаешь. На ней висит его рисунок. Каждую ночь за ней другая комната: в ней живёт другая игрушка, мебель стоит иначе, и боится этот ребёнок другого.

**Остальные** есть, пока спит ещё и друг: по одной в комнату к каждому, а в его шкафу такая же ведёт домой.

Твоя ночь тем временем стоит, если в ней никто не остался.''')
tx('''## One short night
**Evening, two minutes.** Two drawings hang by the window: one shows what this child is afraid of, the other what helps. One of its toys is awake and has lost something. It lies in this very room: find it and hand it over. Then the toy tells you what to do, and lends a hand after dark, every thirty-five seconds.

**The dark, four minutes at the most.** What the child is afraid of comes: height ([[bed_dread_height]]), water ([[bed_dread_water]]), a storm ([[bed_dread_storm]]) or silence ([[bed_dread_silence]]). None of them can be fought; each has a way to be got the better of, and then it is morning at once. Or hold out.

If the child cries, you are back among your own coats, and that room is gone.''',
   '''## Одна короткая ночь
**Вечер, две минуты.** У окна висят два рисунка: на одном то, чего этот ребёнок боится, на другом то, что помогает. Одна из его игрушек не спит, и она что-то потеряла. Вещь лежит в этой же комнате: найди её и отдай. Тогда игрушка скажет, что делать, а в темноте будет помогать сама, раз в тридцать пять секунд.

**Темнота, не больше четырёх минут.** Приходит то, чего ребёнок боится: высота ([[bed_dread_height]]), вода ([[bed_dread_water]]), гроза ([[bed_dread_storm]]) или тишина ([[bed_dread_silence]]). Биться с ними нельзя, но с каждой можно справиться, и тогда сразу наступит утро. А можно просто продержаться.

Если ребёнок заплакал, ты снова среди своих пальто, а той комнаты больше нет.''')
tx('''## What there is for it
A **sticker** for each quiet night, no two alike ([[bed_stickers]]). As long as there are some you have not got, the door leads to one of those.

A **present** out of the room. The first time it is what that kind of room is known for: a ship ([[bed_gift_pirates]]), stars ([[bed_gift_space]]), a shield ([[bed_gift_castle]]), a triceratops ([[bed_gift_dinos]]) or jam ([[bed_gift_dacha]]). After that, something small.

Both lie in the parcel under your bed in the morning. The door opens once in a sleep.

**The dark behind the coats** you came by leads back at any time. What you were lent there stays there.''',
   '''## Что за это будет
**Наклейка** за каждую спокойную ночь, все разные ([[bed_stickers]]). Пока каких-то у тебя нет, дверца ведёт за одной из них.

**Подарок** из этой комнаты. В первый раз то, чем такая комната славится: корабль ([[bed_gift_pirates]]), звёзды ([[bed_gift_space]]), щит ([[bed_gift_castle]]), трицератопс ([[bed_gift_dinos]]) или варенье ([[bed_gift_dacha]]). Потом что-нибудь маленькое.

Утром и то и другое лежит в посылке под твоей кроватью. За один сон дверца открывается один раз.

**Темнота за пальто**, из которой ты вышел, в любую минуту ведёт обратно. Что тебе там одолжили, там и останется.''')

# ================================================================ five rooms
_ch('bed_others_pirates', 'bed_lost_pirates', 'The pirates\' room', 'Комната пиратов', *_room('pirates', "the pirates' room", 'в комнату пиратов'), ['bed_lost_pirates'])
draw('pirates', 74, 'A captain lives here. The parrot says so.', 'Тут живёт капитан. Так сказал попугай.')
tx('''The bed is a ship with a mast, the night light a ship's lantern, and there is a chart on the wall. The window looks out on the sea.

**Who lives here:** a parrot. He has lost his **gold earring**.
**What is loud:** a ship's bell.
**What sings:** a squeezebox.
**What floats:** a little ship.
**What it is known for:** a ship in a bottle ([[bed_gift_pirates]]).''',
   '''Кровать здесь корабль с мачтой, ночник корабельный фонарь, на стене карта. За окном море.

**Кто здесь живёт:** попугай. Он потерял **золотую серьгу**.
**Что громкое:** рында.
**Что поёт:** гармошка.
**Что плавает:** кораблик.
**Чем славится:** кораблём в бутылке ([[bed_gift_pirates]]).''')
_ch('bed_others_space', 'bed_lost_space', 'The room in space', 'Космическая комната', *_room('space', 'the room in space', 'в космическую комнату'), ['bed_lost_space'])
draw('space', 74, 'The robot counts to three, and then he starts again.', 'Робот считает до трёх, а потом сначала.')
tx('''The bed is a rocket, the night light a lamp in which something slowly rises and sinks, and planets hang from the ceiling. There is a good deal of sky in the window.

**Who lives here:** a robot of tin. He has lost the **red bulb** off his head.
**What is loud:** a xylophone.
**What sings:** a small robot that beeps.
**What floats:** a flying saucer.
**What it is known for:** glowing stars ([[bed_gift_space]]).''',
   '''Кровать здесь ракета, ночник лампа, в которой что-то медленно всплывает и тонет, с потолка свисают планеты. В окне очень много неба.

**Кто здесь живёт:** жестяной робот. Он потерял с головы **красную лампочку**.
**Что громкое:** ксилофон.
**Что поёт:** маленький робот, он пищит.
**Что плавает:** летающая тарелка.
**Чем славится:** светящимися звёздами ([[bed_gift_space]]).''')
_ch('bed_others_castle', 'bed_lost_castle', 'The castle room', 'Комната-замок', *_room('castle', 'the castle room', 'в комнату-замок'), ['bed_lost_castle'])
draw('castle', 74, 'This is the king\'s room. The king has gone to bed.', 'Это комната короля. Король уже лёг.')
tx('''The bed has a tower at every corner, the night light is a candle of glass, and there are banners on the wall. Other towers stand outside the window.

**Who lives here:** a knight. He has lost the **red plume** off his helmet.
**What is loud:** a gong.
**What sings:** a round box with a dancer on it.
**What floats:** a swan.
**What it is known for:** a cardboard shield ([[bed_gift_castle]]).''',
   '''У кровати по углам башни, ночник здесь стеклянная свеча, на стене знамёна. За окном другие башни.

**Кто здесь живёт:** рыцарь. Он потерял со шлема **красный плюмаж**.
**Что громкое:** гонг.
**Что поёт:** круглая шкатулка с балериной.
**Что плавает:** лебедь.
**Чем славится:** картонным щитом ([[bed_gift_castle]]).''')
_ch('bed_others_dinos', 'bed_lost_dinos', 'The dinosaur room', 'Комната динозавров', *_room('dinos', 'the dinosaur room', 'в комнату динозавров'), ['bed_lost_dinos'])
draw('dinos', 74, 'He has two horns. That is a mistake.', 'У него два рога. Это ошибка.')
tx('''The bed stands under a roof of leaves, the night light is a volcano, and somebody's footprints cross the wall. The window looks out on a forest of ferns.

**Who lives here:** a triceratops. He has lost his **third horn**.
**What is loud:** a drum.
**What sings:** a head that roars.
**What floats:** a rubber diplodocus.
**What it is known for:** a clockwork triceratops ([[bed_gift_dinos]]).''',
   '''Кровать здесь под крышей из листьев, ночник вулкан, а по стене прошёл кто-то огромный. За окном лес из папоротников.

**Кто здесь живёт:** трицератопс. Он потерял **третий рог**.
**Что громкое:** барабан.
**Что поёт:** голова, она рычит.
**Что плавает:** резиновый диплодок.
**Чем славится:** заводным трицератопсом ([[bed_gift_dinos]]).''')
_ch('bed_others_dacha', 'bed_lost_dacha', "The room at grandmother's", 'Комната у бабушки', *_room('dacha', "the room at grandmother's", 'в комнату у бабушки'), ['bed_lost_dacha'])
draw('dacha', 74, 'It smells of jam here. Even the pillow does.', 'Тут пахнет вареньем. Даже подушка.')
tx('''The bed is of iron, with knobs on it, a fire burns in the stove, and there are cornflowers on the wallpaper. Outside the window is a garden with sunflowers.

**Who lives here:** a cat. She has lost her **felt mouse**.
**What is loud:** the lids of two pots.
**What sings:** a cuckoo clock.
**What floats:** a washtub.
**What it is known for:** raspberry jam ([[bed_gift_dacha]]).''',
   '''Кровать здесь железная, с шишечками, в печке горит огонь, на обоях васильки. За окном сад с подсолнухами.

**Кто здесь живёт:** кошка. Она потеряла **войлочную мышку**.
**Что громкое:** крышки от двух кастрюль.
**Что поёт:** ходики с кукушкой.
**Что плавает:** таз.
**Чем славится:** малиновым вареньем ([[bed_gift_dacha]]).''')

# ================================================================ four fears
_ch('bed_dread_height', 'bed_pillow', 'Afraid of height', 'Страх высоты', *_dread('height', 'высоты'))
draw('height', 78, 'I did not look down. Only once.', 'Я не смотрел вниз. Только один раз.')
tx('''The floor falls away, tile after tile, and there is nothing under it but the dark. Narrow ways are left: to the bed, to the toy who lives here, and to every pillow.

**In the dark below stands a heron.** She puts her head up through a hole and looks about. Whoever looks down where there is no floor for half a second loses the tile they stand on. Look ahead of you while she is up.

If you fall, you fall for long and come out from under the ceiling. Nothing hurts, but the child is a good deal more afraid.

## What helps
**Throw seven pillows down the holes.** Eleven of them lie about, on the floor and on the furniture; you can carry three at a time. Each calms the child, and with the seventh it is soft down there, and no height any more.''',
   '''Пол проваливается плита за плитой, а под ним одна темнота. Остаются узкие дорожки: к кровати, к игрушке, которая здесь живёт, и к каждой подушке.

**Внизу, в темноте, стоит цапля.** Она высовывает голову в дыру и осматривается. У того, кто полсекунды смотрит вниз, туда, где нет пола, она выдёргивает плиту из-под ног. Пока она наверху, смотри перед собой.

Если упадёшь, лететь будешь долго и выпадешь из-под потолка. Это не больно, но ребёнку станет заметно страшнее.

## Что помогает
**Сбрось в дыры семь подушек.** Их лежит одиннадцать, на полу и на мебели, за раз унесёшь три. Каждая успокаивает ребёнка, а с седьмой внизу мягко, и это уже не высота.''')
_ch('bed_dread_water', mc('water_bucket'), 'Afraid of water', 'Страх воды', *_dread('water', 'воды'))
draw('water', 72, 'It is as long as the carpet. We measured the carpet.', 'Она длиной с ковёр. Ковёр мы мерили.')
tx('''In the evening a tap drips by the window. In the dark it runs, and the water rises, a block every twenty seconds.

**In it lives a pike.** Whoever swims for more than three seconds it goes for: a bite costs a heart and a half and throws you out of the water. What **floats** it does not touch: get in, and row. Furniture will do as well. From above you see where it is: a long shadow on the water, and a back that stands out of it.

## What helps
**Three plugs in the floor, each on a chain.** They sit fast while they are dry. When there is water over one, dive to its chain and pull it **five times**. With each plug the water falls by a block and rises more slowly after that; with the third all of it runs out.''',
   '''Вечером у окна капает кран. В темноте он течёт, и вода поднимается: каждые двадцать секунд на блок.

**В ней живёт щука.** Того, кто плывёт дольше трёх секунд, она находит: укус отнимает полтора сердца и вышвыривает из воды. То, что **плавает**, она не трогает: забирайся и греби. Мебель тоже годится. Сверху её видно: по воде идёт длинная тень, а спина торчит наружу.

## Что помогает
**Три пробки в полу, каждая на цепочке.** Пока пробка сухая, её не вытащить. Когда над ней вода, нырни к цепочке и дёрни **пять раз**. С каждой пробкой вода опускается на блок и потом поднимается медленнее, а с третьей уходит вся.''')
_ch('bed_dread_storm', mc('lightning_rod'), 'Afraid of a storm', 'Страх грозы', *_dread('storms', 'грозы'))
draw('storm', 74, 'He is loud. But I am louder.', 'Он громкий. А я громче.')
tx('''There is a flash outside the window, then a few seconds of nothing, then the thunder. With it comes the **Thunderer**, and you see him in the flash only. After every thunder he stands a step nearer to the bed. By the bed itself he frightens the child almost three times as much.

## What helps
**Your own thunder.** Three loud things stand about the room. Strike one **after the flash and before the thunder**: then that was you, and he goes a step back. **Seven** times, and he has nothing left to do here.

The same thing twice running he does not believe: go from one to another. A noise at any other time only frightens the child.

The nearer he stands, the shorter the wait between the flash and the thunder: from almost four seconds down to less than two.''',
   '''За окном вспышка, потом несколько секунд ничего, потом гром. С ним приходит **Громила**, и видно его только во вспышке. После каждого грома он стоит на шаг ближе к кровати. У самой кровати он пугает ребёнка почти втрое сильнее.

## Что помогает
**Собственный гром.** В комнате стоят три громкие вещи. Ударь в одну **после вспышки и раньше грома**: тогда гремел ты, и он отступает на шаг. **Семь** раз, и делать ему здесь больше нечего.

Одной и той же вещи дважды подряд он не верит: переходи от одной к другой. Шум не вовремя только пугает ребёнка.

Чем ближе он стоит, тем короче ждать между вспышкой и громом: сначала почти четыре секунды, потом меньше двух.''')
_ch('bed_dread_silence', mc('note_block'), 'Afraid of silence', 'Страх тишины', *_dread('silence', 'тишины'))
draw('silence', 72, 'She likes the box. Everybody likes the box.', 'Ей нравится шкатулка. Шкатулка всем нравится.')
tx('''**Hush** is white and soft and has no mouth, and near her you hear nothing at all, not even yourself. She goes to whatever sounds, lies down on it, and after a while it is still.

While nothing sounds within thirty-two blocks of the bed, the child grows more and more afraid. When there is nothing for her anywhere, she lies down on the bed itself.

Four things that sing stand about the room. **Use** one to wind it: it sings for twenty-six seconds, or till she comes.

## What helps
**The box**, a long way from the bed. She likes it best of all. Wind it up, wait till she has climbed in, and **shut the lid**: you have eight seconds. Then she sleeps, and it is only quiet.''',
   '''**Тишь** белая и мягкая, рта у неё нет, а рядом с ней не слышно вообще ничего, даже себя. Она идёт на всё, что звучит, ложится сверху, и скоро оно смолкает.

Пока ближе тридцати двух блоков от кровати ничего не звучит, ребёнку всё страшнее. А если звуков нет нигде, она ложится на саму кровать.

По комнате стоят четыре вещи, которые поют. **Используй** такую, чтобы завести: она поёт двадцать шесть секунд или пока не придёт Тишь.

## Что помогает
**Шкатулка**, далеко от кровати. Её она любит больше всего. Заведи, дождись, пока Тишь заберётся внутрь, и **закрой крышку**: на это есть восемь секунд. Она уснёт, и останется обычная ночная тишина.''')

# ================================================================ what each room is known for
_GIFT = ("Keep a child asleep in %s until morning", 'Сохраните сон ребёнка до утра %s')
_ch('bed_gift_pirates', 'bed_ship_bottle', 'A ship in a bottle', 'Корабль в бутылке', _GIFT[0] % "the pirates' room", _GIFT[1] % 'в комнате пиратов', ['bed_ship_bottle'])
spot(['bed_ship_bottle'], '''**Use it on water**, and she comes out: a ship for two, almost twice as fast as a boat, with a hold of twenty-seven places.

**Crouch and use her** with an empty hand while nobody is aboard, and she goes back into the bottle with everything in her hold. The same happens if somebody breaks her.

A name given to the bottle on an anvil is the name of the ship.

**From:** the first quiet night in the pirates' room.''',
     '''**Используй её на воде**, и корабль выйдет: на двоих, почти вдвое быстрее лодки, с трюмом на двадцать семь мест.

**Присядь и используй корабль** пустой рукой, пока на борту никого нет, и он уйдёт обратно в бутылку вместе со всем, что в трюме. То же случится, если его сломать.

Имя, которое дали бутылке на наковальне, станет именем корабля.

**Откуда:** первая спокойная ночь в комнате пиратов.''')
_ch('bed_gift_space', 'bed_glow_star', 'Glowing stars', 'Светящиеся звёзды', _GIFT[0] % 'the room in space', _GIFT[1] % 'в космической комнате', ['bed_glow_star'])
spot(['bed_glow_star'], '''They stick to any side of a solid block: a ceiling, a wall, a floor. They shine with a **light of seven**, and never go out. A touch takes one off again.

**From:** quiet nights in the room in space: thirty-two for the first, sixteen for each one after.''',
     '''Клеятся на любую сторону твёрдого блока: на потолок, на стену, на пол. Светят на **семь** и никогда не гаснут. Чтобы снять, тронь.

**Откуда:** спокойные ночи в космической комнате: тридцать две за первую, по шестнадцать за каждую следующую.''')
_ch('bed_gift_castle', 'bed_shield', 'The cardboard shield', 'Картонный щит', _GIFT[0] % 'the castle room', _GIFT[1] % 'в комнате-замке', ['bed_shield'])
spot(['bed_shield'], '''It stops blows as a shield of wood does, though it is worn out a little sooner.

**Crouch behind it**, and you are a wall: somebody has painted bricks on it, with a window. Creatures notice you from an **eighth** of the usual way.

It is repaired with paper on an anvil, and works awake and in dreams.

**From:** the first quiet night in the castle room.''',
     '''Держит удары, как деревянный, только изнашивается немного раньше.

**Присядь за ним**, и ты стена: на нём нарисованы кирпичи и окошко. Существа замечают тебя за **восьмую** часть обычного расстояния.

Чинится бумагой на наковальне. Работает и в яви, и во снах.

**Откуда:** первая спокойная ночь в комнате-замке.''')
_ch('bed_gift_dinos', 'bed_plough', 'The clockwork triceratops', 'Заводной трицератопс', _GIFT[0] % 'the dinosaur room', _GIFT[1] % 'в комнате динозавров', ['bed_plough'])
spot(['bed_plough'], '''**Set him down and use him** to wind him up: he goes straight on, the way you look. Wound three times he walks forty-six blocks.

**Behind him lies ploughed land**, three blocks wide. Grass and flowers he puts aside for you. Ripe crops he cuts, and sows again from what has fallen.

Monsters in his way are struck for two and a half hearts and thrown aside; everybody else is only pushed.

Touch him, or crouch and use him, to take him up again.

**From:** the first quiet night in the dinosaur room.''',
     '''**Поставь его и используй**, чтобы завести: он пойдёт прямо, туда, куда ты смотришь. Заведённый три раза пройдёт сорок шесть блоков.

**За ним остаётся вспаханная земля**, три блока в ширину. Траву и цветы он срывает и оставляет тебе. Спелый урожай срезает и тут же сеет заново.

Монстров на пути он бьёт на два с половиной сердца и отбрасывает, остальных просто отодвигает.

Чтобы забрать, тронь его или присядь и используй.

**Откуда:** первая спокойная ночь в комнате динозавров.''')
_ch('bed_gift_dacha', 'bed_jam', 'Raspberry jam', 'Малиновое варенье', _GIFT[0] % "the room at grandmother's", _GIFT[1] % 'в комнате у бабушки', ['bed_jam'])
spot(['bed_jam'], '''**Eight spoons** to a jar. Each one:

fills you like bread,
mends two hearts in five seconds,
warms you when you are freezing,
takes away one thing you have caught: poison, weakness, slowness, whatever it is.

The jar stays with you.

**From:** quiet nights in the room at grandmother's, a jar for each.''',
     '''В банке **восемь ложек**. Каждая:

насыщает, как хлеб,
лечит два сердца за пять секунд,
согревает, если замёрз,
снимает что-нибудь одно дурное: яд, слабость, медлительность, что найдётся.

Банка остаётся у тебя.

**Откуда:** спокойные ночи в комнате у бабушки, по банке за каждую.''')

# ================================================================ the books
_ch('bed_books', 'bed_page', 'Three open books', 'Три раскрытые книги', 'Enter an open book on the shelf', 'Войдите в раскрытую книгу на полке')
draw('books', 70, 'I read with my feet.', 'Я читаю ногами.')
tx('''On the bookshelf three books lie open, each with a ribbon hanging down from it to climb by. The first opens on the **fourth** night, the second on the **sixth**, the third after the **seventh**.

**Touch the page**, and you are in it. There everything is of paper, and each book has a rule of its own that it does not tell you: [[bed_book_1]], [[bed_book_2]], [[bed_book_3]].

Nothing in a book hurts. At the worst you are a few pages back.

**The page you came in by** leads out again. Whoever is with you can come along, but only one book can be read at a time. Your night waits meanwhile, if nobody has stayed in the room.''',
   '''На книжной полке лежат раскрытыми три книги, из каждой свисает лента, по которой можно залезть. Первая раскрывается в **четвёртую** ночь, вторая в **шестую**, третья после **седьмой**.

**Тронь страницу**, и ты внутри. Там всё из бумаги, и у каждой книги есть правило, о котором она молчит: [[bed_book_1]], [[bed_book_2]], [[bed_book_3]].

В книге ничего не болит. В худшем случае окажешься на несколько страниц раньше.

**Страница, с которой ты вошёл**, ведёт обратно. Тот, кто с тобой, может пойти следом, но читать можно только одну книгу сразу. Ночь тем временем стоит, если в комнате никто не остался.''')
_ch('bed_book_1', mc('paper'), 'The book that folds', 'Книга-раскладушка', 'Enter the first open book on the shelf', 'Войдите в первую раскрытую книгу на полке')
draw('book_1', 72, 'From the side I am only a line. He cannot eat a line.', 'Сбоку я просто полоска. Полоску он не съест.')
tx('''Hills, trees and houses stand up out of the page as you come to them, and they are flat. So are you here: seen from the edge, there is nothing of you.

**The wolf** rides to and fro in slots that run along the way you go. He takes whoever faces him or turns their back on him, and carries them back to the beginning of the leaf. **Turn your side to him**, as he comes: look across the slot and not along it, and he goes by. The sixth time he takes you, the book falls shut.

**Paper tabs** are there to be pulled. One unfolds a bridge over the gap. The waves have a way through them, and it wanders.

**The end:** the last tab, at the foot of the last picture.''',
   '''Холмы, деревья и дома встают со страницы, когда ты подходишь, и все они плоские. Ты здесь тоже: сбоку тебя просто нет.

**Волк** ездит туда и обратно в прорезях, которые тянутся вдоль дороги. Он хватает того, кто стоит к нему лицом или спиной, и относит в начало разворота. **Повернись к нему боком**, когда он близко: смотри поперёк прорези, а не вдоль, и он проедет мимо. На шестой раз книга захлопнется.

**Бумажные язычки** для того, чтобы их тянуть. Один раскладывает мост через обрыв. В волнах есть проход, и он ходит.

**Конец:** последний язычок, у последней картинки.''')
_ch('bed_book_2', mc('oak_trapdoor'), 'The book with flaps', 'Книга с окошками', 'Enter the second open book on the shelf', 'Войдите во вторую раскрытую книгу на полке')
draw('book_2', 76, 'Knock, knock. Who is there?', 'Тук-тук. Кто там?')
tx('''A house as high as the page, with twenty-four flaps in it. **Five are hiding** here, and the door opens when all of them have been found.

Stand by a flap and listen. Somebody **knocks**: open it. Something **scratches**: leave it shut. Behind that one is a paw: it throws you off the walk, and one of those you have found goes and hides again, somewhere else. Where you hear nothing, there is nobody.

On the ground floor there is one of each to learn on.

**The end:** the door. All five wait for you before it.''',
   '''Дом высотой со страницу, и в нём двадцать четыре створки. Здесь **спрятались пятеро**, и дверь откроется, когда найдёшь всех.

Встань у створки и послушай. **Стучат**: открывай. **Скребутся**: не трогай. Там лапа, она сбросит тебя с карниза, а один из найденных убежит и спрячется снова, уже в другом месте. Где тихо, там никого.

На первом этаже есть и то и другое, чтобы научиться.

**Конец:** дверь. Все пятеро ждут тебя перед ней.''')
_ch('bed_book_3', 'bed_book_wax', 'The book to colour in', 'Книга-раскраска', 'Enter the third open book on the shelf', 'Войдите в третью раскрытую книгу на полке', ['bed_book_wax'])
draw('book_3', 74, 'I have not coloured the wolf. And I am not going to.', 'Волка я не раскрасил. И не буду.')
tx('''A white world of outlines. What is only drawn is not there: you walk through it, and fall through a bridge.

On the first page lies a **crayon** of all colours. **Use** it on an outline from up to seven blocks away, and the thing is coloured in, and real: a bridge bears you, a stair takes you up, a lamp gives light. **Clouds are springy:** jump on one, and it throws you up to the next.

**So is the wolf**, if you colour him. Nobody makes you.

A little later a **rubber** wakes up. It goes to what was coloured first and rubs it out again, then to the next. It is slow; do not dawdle, and keep out of its way.

**The end:** the sun. Colour it in.''',
   '''Белый мир из одних контуров. Чего только контур, того ещё нет: сквозь стены проходишь, сквозь мост падаешь.

На первой странице лежит **мелок**, в котором все цвета. **Используй** его на контуре, хоть за семь блоков, и вещь раскрасится и станет настоящей: мост держит, лестница ведёт наверх, лампа светит. **Облака пружинят:** подпрыгни на одном, и оно забросит тебя на следующее.

**Волк тоже**, если его раскрасить. Никто не заставляет.

Чуть погодя проснётся **ластик**. Он идёт к тому, что раскрашено раньше всего, стирает его, потом к следующему. Он медленный, но не мешкай и не стой у него на пути.

**Конец:** солнце. Раскрась его.''')
_ch('bed_pages', 'bed_mark', 'Pages and bookmarks', 'Страницы и закладки', 'Read one of the three books to the end', 'Дочитайте до конца одну из трёх книг', ['bed_page', 'bed_mark'])
spot(['bed_page'], '''**A book page.** Hold use for a couple of seconds within sixteen blocks of the bed where a child sleeps, your own or somebody else's, and you read it aloud. The child is calmer at once, by **fourteen of a hundred**. Then the page is worn out.

**From:** each book read to the end gives three pages, once in a sleep.''',
     '''**Книжная страница.** Держи «использовать» пару секунд не дальше шестнадцати блоков от кровати, где спит ребёнок, твоя она или чужая, и ты прочтёшь её вслух. Ребёнок сразу успокоится, на **четырнадцать из ста**. После этого страница истрепалась.

**Откуда:** каждая дочитанная книга даёт три страницы, раз за сон.''')
spot(['bed_mark'], '''**A bookmark.** Lay it on the floor anywhere in your own room under the bed. From then on you come in there, and not by the wall: on the desk, on the bed, by the wardrobe.

There is one place at a time. Take it up, and you come in as before.

**From:** the first time you read a book to the end: one from each of the three.''',
     '''**Закладка.** Положи её на пол где угодно в своей комнате под кроватью. С этих пор ты будешь попадать туда, а не к стене: на стол, на кровать, к шкафу.

Место только одно. Подбери закладку, и будешь входить как раньше.

**Откуда:** каждая из трёх книг даёт одну, когда дочитаешь её впервые.''')

_ch('bed_stickers', 'bed_sticker', 'Stickers', 'Наклейки', 'Earn a sticker', 'Получите наклейку', ['bed_sticker'])
draw('stickers', 66, 'This one is the best one. And this one.', 'Вот эта самая лучшая. И вот эта.')
tx('''There are **twenty-four**. Twenty for the rooms behind the wardrobe: five kinds of room, four fears, and a different one for each ([[bed_others]]). Three for the books, read to the end ([[bed_books]]). One for a night watched through in the room of a friend.

Which of them you have had, you see in your **album**, on its last page ([[bed_album]]).

## Where they go
**On anything you look at:** a block, a chest, a machine, on whatever side. **Crouch** where your hand would open or start something. A chest with a sticker on it opens as before; to take the sticker off, crouch and touch it.
**On armour:** in your inventory, take the sticker with the cursor and right-click the piece with it. Three to a piece, and everybody sees them on you. To take one off, right-click any sticker with the armour.''',
   '''Их **двадцать четыре**. Двадцать за комнаты за шкафом: пять видов комнат, четыре страха, и на каждый случай своя ([[bed_others]]). Три за книги, дочитанные до конца ([[bed_books]]). Одна за ночь, которую досмотрел до утра в комнате друга.

Какие у тебя уже были, видно в **альбоме**, на последней странице ([[bed_album]]).

## Куда их клеить
**На всё, на что смотришь:** на блок, сундук, машину, с любой стороны. Там, где от руки что-то открывается или включается, **присядь**. Сундук с наклейкой открывается как раньше, а чтобы снять её, присядь и тронь.
**На броню:** в инвентаре возьми наклейку курсором и щёлкни ею по вещи правой кнопкой. На одну вещь влезает три, и их видно всем. Чтобы снять, возьми броню и щёлкни ею правой кнопкой по любой наклейке.''')
