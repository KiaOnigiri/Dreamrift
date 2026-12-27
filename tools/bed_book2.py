# «Under the bed»: the later nights in the dream book: the doll's house, the wardrobe, the chair, and what is under the bed. Written as bed_book.py is, and run right after it.
_N4 = ('Start the fourth night in the room under the bed', 'Начните четвёртую ночь в комнате под кроватью')
_N5 = ('Start the fifth night in the room under the bed', 'Начните пятую ночь в комнате под кроватью')

# ================================================================ the fourth night
_ch('bed_doll_house', 'bed_cup', "The doll's house", 'Кукольный дом', *_N4, ['bed_cup', 'bed_needle', 'bed_scrap', 'bed_cocoa'])
draw('house', 82, 'Inside everything is like at ours, only the soup is painted.', 'Внутри всё как у нас, только суп нарисованный.')
tx('''## From the fourth night on
In the corner by the desk stands a doll's house, and its front is open. Three floors and an attic, and you are just the right size for them: chairs you can sit on, a bed, a piano, a kitchen with a painted stove.

In the evening a light burns in every room, and there every monster is only a thing. In the dark the lamps go out one after another: the mistress of the house does not need them ([[bed_doll]]).

If you help her, there is light in all the windows for good, and the house becomes the safest place in the room after a blanket fort.''',
   '''## С четвёртой ночи
В углу у стола стоит кукольный дом, и фасад у него распахнут. Три этажа и чердак, и всё тебе по росту: стулья, на которых можно сидеть, кровать, пианино, кухня с нарисованной плитой.

Вечером свет горит в каждой комнате, и любое чудовище там просто вещь. В темноте лампы гаснут одна за другой: хозяйке дома они ни к чему ([[bed_doll]]).

Если ей помочь, во всех окнах будет свет навсегда, и дом станет самым безопасным местом в комнате после крепости из одеяла.''')
tx('''## What lies here
**China cups**, on the tables and shelves. The seamstress pays for them ([[bed_seamstress]]).
**Needles and scraps of cloth**, where the sewing machine stands.
**Buttons, thread and beads**, in every room.

They lie there anew each night.

**A cup of cocoa** is a gift for the fourth night: three hearts at once, some hunger, and it takes away slowness, weakness and cold. The cup stays with you.''',
   '''## Что здесь лежит
**Фарфоровые чашки** на столах и полках. Портниха за них платит ([[bed_seamstress]]).
**Иглы и лоскуты ткани** там, где стоит швейная машинка.
**Пуговицы, нитки и бусины** в каждой комнате.

Каждую ночь они лежат там заново.

**Чашка какао** приходит в подарке за четвёртую ночь: сразу три сердца, немного сытости, и проходят замедление, слабость и холод. Чашка остаётся у тебя.''')

_ch('bed_doll', 'bed_black_button', 'The doll without an eye', 'Кукла без глаза', 'Meet the doll in the dark or shine a flashlight at her', 'Встретьте куклу в темноте или посветите на неё фонариком', ['bed_black_button'])
draw('doll', 76, 'She had two eyes. I did not lose it. It got lost.', 'У неё было два глаза. Я его не терял. Он сам потерялся.')
tx('''## By light and in the dark
In the evening a china doll sits in an armchair by the paper fire. In the dark she gets up and goes from room to room with her hands before her. She cannot see at all: she hears and she touches.

She hears **running, jumping and blows** from sixteen blocks, **steps** from five. Whoever crouches or stands still she passes by, if they are not right in her way.

Whom she has caught she feels over, face first. It hurts, and a second later she lets go: not the one. For a few seconds after that she does not want you.

She goes through her house for about two minutes. Then she comes out and goes to the bed, for there is somebody there who has two eyes.''',
   '''## На свету и в темноте
Вечером в кресле у бумажного камина сидит фарфоровая кукла. В темноте она встаёт и ходит по комнатам, вытянув руки. Она не видит: только слышит и трогает.

**Бег, прыжки и удары** она слышит за шестнадцать блоков, **шаги** за пять. Того, кто крадётся или стоит на месте, она не найдёт, если не наткнётся.

Того, кого поймала, она ощупывает, начиная с лица. Это больно, но через секунду отпускает: не тот. Потом несколько секунд ты ей не нужен.

По дому она ходит около двух минут, а потом идёт к кровати: там лежит тот, у кого два глаза.''')
tx('''## What she wants
**Her eye: a black button.** It hangs by one thread on the sleeve of a coat, high over the floor, by the wardrobe. On the fourth night the sleeve sticks out of the shut door; later the coat hangs inside.

Bring it down with a shot from the slingshot ([[bed_slingshot]]), or climb there and touch it. Then use the button on the doll. She will never frighten anybody again ([[bed_seamstress]]).

If you would rather not go to her: a flashlight, a lamp or a smile on the floor holds her as it holds everybody. Slippers muffle your steps altogether ([[bed_seamstress]]).''',
   '''## Чего она хочет
**Свой глаз: чёрную пуговицу.** Она висит на одной нитке на рукаве пальто, высоко над полом, у шкафа. В четвёртую ночь рукав торчит из закрытой дверцы, а позже это пальто висит внутри.

Сбей её из рогатки ([[bed_slingshot]]) или заберись и тронь рукой. Потом используй пуговицу на кукле. Больше она никого не напугает ([[bed_seamstress]]).

Если идти к ней не хочется: фонарик, лампа или улыбка на полу держат её, как и всех. А в тапочках тебя не слышно ([[bed_seamstress]]).''')

_ch('bed_seamstress', 'bed_needle', 'The seamstress', 'Портниха', "Give the doll without an eye her button", 'Отдайте кукле без глаза её пуговицу', ['bed_needle', 'bed_scrap', 'bed_slippers', 'bed_parachute'])
draw('seamstress', 72, 'Now she can see me, and says I have grown.', 'Теперь она меня видит и говорит, что я вырос.')
tx('''## She mends
With her eye back she sits at the sewing machine, day and night, and there is light in all her windows.

Use a **worn toy** on her: for **three buttons** it is as good as new, however thin it was worn. (A broken one is still mended on the pincushion: [[bed_mending]].)

## She trades
Use her with an empty hand, or with anything that is not worn, to see what she has. She takes buttons, and pays in them for china cups and empty spools. Every night she has everything again.''',
   '''## Она чинит
С новым глазом она сидит за швейной машинкой, днём и ночью, и во всех её окнах горит свет.

Используй на ней **изношенную игрушку**: за **три пуговицы** та станет как новая, как бы сильно ни истрепалась. (Сломанную по-прежнему чинят на игольнице: [[bed_mending]].)

## Она торгует
Используй её пустой рукой или с целой вещью в руке, чтобы посмотреть, что у неё есть. Она берёт пуговицы, и ими же платит за фарфоровые чашки и пустые катушки. Каждую ночь у неё снова есть всё.''')
tx('''## What she sews
**A patchwork blanket:** 6 buttons and 4 scraps ([[bed_fort]]).
**Slippers:** 5 buttons and 3 tufts of fur. In them the doll does not hear you, and the child does not wake from your running. One point of armour. They work awake as well.
**A handkerchief parachute:** 5 buttons and 4 pieces of silk. Hold it in either hand, and you come down like a feather; crouch to fall faster. It works awake too.

The slippers and the parachute, and with them lavender and candles, she has from the fifth night on, once the wardrobe is open ([[bed_wardrobe]]).''',
   '''## Что она шьёт
**Лоскутное одеяло:** 6 пуговиц и 4 лоскута ([[bed_fort]]).
**Тапочки:** 5 пуговиц и 3 клока меха. В них тебя не слышит кукла, а ребёнок не просыпается от твоей беготни. Единица брони. Работают и в яви.
**Парашют из платка:** 5 пуговиц и 4 куска шёлка. Держи его в любой руке, и будешь опускаться, как пёрышко; присядь, чтобы падать быстрее. В яви тоже работает.

Тапочки, парашют, а с ними лаванда и свечи появляются у неё с пятой ночи, когда открыт шкаф ([[bed_wardrobe]]).''')

_ch('bed_rapier', 'bed_rapier', 'The needle rapier', 'Шпага из иглы', 'Receive the gift for the fourth night', 'Получите подарок за четвёртую ночь', ['bed_rapier'])
spot(['bed_rapier'], '''A needle with a button for a guard.

**A blow** is worth three hearts.
**A lunge** (use it): five hearts to whoever is before you, up to four blocks away. You go with it. Then a little over a second of rest.

It works under the bed and awake. The seamstress takes the wear out of it for three buttons.

**From:** the gift for the fourth night. Another can be made on the pincushion ([[bed_mending]]): lay a needle on it and give it 2 threads and a button.''',
     '''Игла, а вместо гарды пуговица.

**Удар:** три сердца.
**Выпад** (используй её): пять сердец тому, кто перед тобой, до четырёх блоков. Тебя бросает вперёд вместе с ней. Потом чуть больше секунды отдыха.

Работает и под кроватью, и в яви. Портниха за три пуговицы вернёт ей остроту.

**Откуда:** подарок за четвёртую ночь. Ещё одну можно сделать на игольнице ([[bed_mending]]): положи на неё иглу и отдай 2 нитки и пуговицу.''')

# ================================================================ the fifth night
_ch('bed_wardrobe', 'bed_fur', 'The wardrobe', 'Шкаф', *_N5, ['bed_fur', 'bed_silk', 'bed_hook', 'bed_lavender', 'bed_candle'])
draw('wardrobe', 82, 'If you go behind the coats, there are more coats. I have not got to the end.', 'Если зайти за пальто, там ещё пальто. До конца я не дошёл.')
tx('''## The wood of coats
From the fifth night on its doors stand open. Coats hang there like trees, and the farther in you go, the more of them there are: from outside the wardrobe is less than thirty blocks deep, inside more than ninety. Mothball snow lies on the ground.

There is a wall at the back, and something behind it. That is for later.

In the evening it is dim in there, but quiet: the moths sit on the sleeves, small and folded. That is the time to look for things. In the dark they are up ([[bed_moth]]), and something **scratches** ([[bed_hamster]]).''',
   '''## Лес из пальто
С пятой ночи его створки распахнуты. Внутри, как деревья, висят пальто, и чем дальше идёшь, тем их больше: снаружи шкаф и тридцати блоков в глубину не будет, а внутри больше девяноста. На земле лежит снег из нафталина.

В конце есть задняя стенка, и за ней что-то есть. Но это потом.

Вечером там сумрачно, но тихо: моль сидит на рукавах, маленькая, сложив крылья. Искать лучше тогда. В темноте она просыпается ([[bed_moth]]), а ещё кто-то **скребётся** ([[bed_hamster]]).''')
tx('''## What lies there
**Tufts of fur** and **pieces of silk**: the seamstress sews slippers and a parachute out of them ([[bed_seamstress]]).
**Bent pins:** for a spool with a pin ([[bed_grapple]]).
**Sunflower seeds:** somebody has laid them by ([[bed_hamster]]).
**A sachet of lavender:** moths cannot bear it.
**The stub of a candle:** moths cannot help it.

All of it lies there anew each night.''',
   '''## Что там лежит
**Клочья меха** и **куски шёлка**: Портниха шьёт из них тапочки и парашют ([[bed_seamstress]]).
**Гнутые булавки:** для катушки с булавкой ([[bed_grapple]]).
**Семечки:** их кто-то припас ([[bed_hamster]]).
**Саше лаванды:** моль его не выносит.
**Огарок свечи:** моль не может без него.

Каждую ночь всё это лежит там заново, на земле и в карманах пальто.''')

_ch('bed_moth', 'bed_lavender', 'Moths', 'Моль', 'Meet a moth in the dark or shine a flashlight at it', 'Встретьте моль в темноте или посветите на неё фонариком', ['bed_lavender', 'bed_candle'])
draw('moth', 72, 'It ate my jumper. The one with the deer. I am not even cross.', 'Она съела мой свитер. С оленем. Я даже рад.')
tx('''## What it wants
By light it is a small brown butterfly on a sleeve. In the dark it is as large as a wolf, and hungry: each bite wears what you have on a good deal thinner. When it finds a **blanket on its pegs**, it eats a hole in it.

## What stops it
**Lavender.** With a sachet on you, moths stay five blocks away; one that lies on the floor keeps them off for eight. Little by little the scent goes.
**A candle.** Moths see it from eighteen blocks and fly to nothing else. Whoever flies into the flame burns, and takes a quarter of the candle with it.
**A flashlight:** in its beam it comes down like a leaf.''',
   '''## Чего ей надо
На свету это маленькая бурая бабочка на рукаве. В темноте она размером с волка и голодная: кусает, и одежда на тебе с каждым укусом сильно изнашивается. **Одеяло на прищепках** она ест до дыр.

## Что её остановит
**Лаванда.** Пока саше при тебе, моль не подлетит ближе пяти блоков, а от лежащего на полу держится за восемь. Понемногу запах выветривается.
**Свеча.** Моль видит её огонь за восемнадцать блоков и летит только к нему. Кто влетел в пламя, сгорает, а свечи становится на четверть меньше.
**Фонарик:** в луче она падает, будто лист.''')

_ch('bed_hamster', 'bed_seed', 'The hamster', 'Хомяк', 'Feed the one who scratches in the wardrobe', 'Накормите того, кто скребётся в шкафу', ['bed_seed'])
draw('hamster', 72, 'He ran away in spring. We looked everywhere. He was in the wardrobe!', 'Он убежал весной. Мы везде искали. А он в шкафу!')
tx('''## Who scratches
Not a monster at all, but a hamster as large as a bear, and he is as frightened as everybody else. While nobody knows who it is, the child is a little more afraid each time he scratches in the dark.

He sits in one of his holes at the back of the wardrobe. Come **crouching**: from anybody who walks upright he runs. Hold out a **sunflower seed**. After **three** seeds he is yours, for good, and the scratching is over.''',
   '''## Кто скребётся
Не чудовище, а хомяк размером с медведя, и он сам всего боится. Пока никто не знает, кто это, ребёнку с каждым разом страшнее.

Он сидит в одной из нор в глубине шкафа. Подходи **присев**: от идущего в полный рост он удирает. Протяни **семечку**. После **трёх** он твой навсегда.''')
tx('''## What he is good for
**He carries you.** Use him with an empty hand and hold on: he runs faster than you, jumps higher, and does not hurt himself when he falls.
**He has cheeks.** Crouch and use him: there is room for eighteen things in them, and they are still there the next night.

He waits where you left him. The monsters leave him alone.''',
   '''## Зачем он нужен
**Он возит.** Используй его пустой рукой и держись: он быстрее тебя, выше прыгает и не ушибается.
**У него есть щёки.** Присядь и используй его: туда влезает восемнадцать вещей, и на следующую ночь они там.

Он ждёт там, где его оставили. Чудовища его не трогают.''')

_ch('bed_grapple', 'bed_grapple', 'The spool with a pin', 'Катушка с булавкой', 'Receive the gift for the fifth night', 'Получите подарок за пятую ночь', ['bed_grapple'])
draw('grapple', 60, 'I am a mountaineer. The mountain is the curtain.', 'Я альпинист. Гора это штора.')
tx('**From:** the gift for the fifth night. Another can be made on the pincushion ([[bed_mending]]): lay a bent pin on it and give it a spool and 4 threads.',
   '**Откуда:** подарок за пятую ночь. Ещё одну можно сделать на игольнице ([[bed_mending]]): положи на неё гнутую булавку и отдай катушку и 4 нитки.')
spot(['bed_grapple'], '''**Throw it** (use it): the pin flies up to **twenty-four blocks** and holds in what it strikes, and the thread draws you there. At an edge it sets you on top; under a ceiling you hang.
**Crouch** to let go. Use it again, and the pin comes back.

Small things and small creatures it draws to you. In somebody large and hairy it holds as in a wall.

It works awake too.''',
     '''**Брось её** (используй): булавка летит до **двадцати четырёх блоков**, цепляется за то, во что попала, и нитка тянет тебя туда. У края ты окажешься наверху, а под потолком повиснешь.
**Присядь**, чтобы отцепиться. Используй ещё раз, и булавка вернётся.

Мелкие вещи и существ она притянет к тебе. В большом и мохнатом держится, как в стене.

Работает и в яви.''')

# ================================================================ the sixth night
_ch('bed_sitter', 'bed_wear_hat', 'The one on the chair', 'Тот, кто на стуле', 'Start the sixth night in the room under the bed and pull something off the chair', 'Начните шестую ночь в комнате под кроватью и стащите что-нибудь со стула',
    ['bed_wear_hat', 'bed_wear_scarf', 'bed_wear_robe', 'bed_wear_jumper', 'bed_wear_shirt', 'bed_wear_belt', 'bed_wear_trousers'])
draw('sitter', 86, 'Mum says it is clothes. Clothes do not look at you.', 'Мама говорит, это одежда. Одежда так не смотрит.')
tx('''## By light it is clothes
From the sixth night on the clothes lie on the chair by the desk: a hat, a scarf, a dressing gown, a jumper, a shirt, a belt, trousers. Climb up by the braces that hang from the seat.

In the dark all of it gets up, up to **twenty blocks high**, and goes to the bed. It picks up whoever is near, looks at them, and throws them away. It takes more than a sword to stop it.

In a beam of light it falls down in a heap wherever it is.''',
   '''## На свету это одежда
С шестой ночи на стуле у стола лежит одежда: шляпа, шарф, халат, свитер, рубашка, ремень, брюки. Залезть туда можно по подтяжкам, которые свисают с сиденья.

В темноте всё это встаёт, до **двадцати блоков ростом**, и идёт к кровати. Кто рядом, того поднимет, рассмотрит и отшвырнёт. Мечом его не остановить.

В луче света он падает грудой там, где стоял.''')
tx('''## Take him apart
While he is only clothes, **hold use** on a thing for a second and it is in your hands, with whatever was in its pockets. Carry it to the **laundry basket** under the desk and use it there: what lies in the basket stays there. Anything else crawls back to him when the light goes out.

What he lacks he lacks:
without the **hat** he does not see,
without the **jumper** he has no arms to grab with,
without the **trousers** he creeps, and more slowly,
without the **gown** he is easier to hurt.

When all seven are gone, there is nobody. Each night they lie on the chair again.

A heap on the floor can be pulled to pieces too, but then a thing comes apart at the seams: two scraps of cloth, and it does not come back that night.''',
   '''## Разбери его
Пока он просто одежда, **держи «использовать»** на вещи около секунды, и она у тебя вместе с тем, что было в карманах. Отнеси её в **корзину для белья** под столом и используй там: что в корзине, то там и останется. Всё остальное уползёт обратно к нему, когда погаснет свет.

Чего у него нет, того нет:
без **шляпы** он не видит,
без **свитера** у него нет рук, чтобы хватать,
без **брюк** он ползёт, и медленнее,
без **халата** его легче ранить.

Когда нет ни одной из семи, нет никого. Каждую ночь они снова лежат на стуле.

Груду на полу тоже можно растащить, но вещь расходится по швам: два лоскута, и этой ночью её больше нет.''')

_ch('bed_hand', 'bed_wear_scarf', 'The hand', 'Рука', 'Get caught by the hand under the edge of the bed or shine a flashlight at it', 'Попадитесь руке у края кровати или посветите на неё фонариком')
draw('hand', 70, 'That is why you must not let your foot hang out.', 'Вот поэтому ногу свешивать нельзя.')
tx('''From the sixth night on a woollen glove lies on the floor by the bed. In the dark there is a hand in it.

It goes along the edge of the bed on its fingers and reaches for everybody who comes **nearer than ten blocks** to the edge. Whom it has got it drags towards the dark under the bed, and lets go again.

**Do not go to the edge**, or come by the blanket, from above. **Shine at its fingers**, and it draws back under the bed for five seconds. It cannot be killed: nobody knows what it belongs to. Not yet ([[bed_bogey]]).''',
   '''С шестой ночи на полу у кровати лежит шерстяная перчатка. В темноте в ней есть рука.

Она ходит на пальцах вдоль края кровати и тянется к каждому, кто подошёл к краю **ближе десяти блоков**. Кого схватит, того тащит в темноту под кроватью, а потом отпускает.

**Не подходи к краю** или спускайся по одеялу, сверху. **Посвети ей на пальцы**, и она на пять секунд спрячется под кровать. Убить её нельзя: никто не знает, чья она. Пока не знает ([[bed_bogey]]).''')

_ch('bed_vial', 'bed_vial', 'The vial «Small»', 'Пузырёк «Маленький»', 'Receive the gift for the sixth night', 'Получите подарок за шестую ночь', ['bed_vial'])
draw('vial', 58, 'It tastes of cough medicine. And then the cat is large.', 'На вкус как микстура. А потом кот большой.')
tx('**From:** the gift for the sixth night.', '**Откуда:** подарок за шестую ночь.')
spot(['bed_vial'], '''**Six sips**, each of them a **minute** long. You are half a block high.

You get through a gap of half a block.
Creatures notice you from a third of the usual way.
You strike half as hard.

Where there is no room for you as you were, you do not grow until there is. Milk ends it at once, wherever you may stand up.

It works awake and in dreams.''',
     '''**Шесть глотков**, каждый на **минуту**. Ты ростом в полблока.

Пролезаешь в щель в полблока.
Существа замечают тебя за треть обычного расстояния.
Бьёшь вдвое слабее.

Если там, где ты стоишь, тебе прежнему не хватит места, ты не вырастешь, пока не выберешься. Молоко снимает действие сразу.

Работает в яви, во снах и под кроватью.''')

# ================================================================ the seventh night
_ch('bed_below', 'bed_coin', 'Under the bed itself', 'Под самой кроватью', 'Start the seventh night in the room under the bed', 'Начните седьмую ночь в комнате под кроватью')
draw('below', 66, 'Everything that was ever lost is there. Even you.', 'Там всё, что когда-нибудь потерялось. Даже ты.')
tx('''## Now you can go in
Until the seventh night you come out from under the bed wherever you go in. From the seventh on it has an inside: forty-eight blocks by a hundred, a comb like a fence, a spring like a tower, dust like snow, and at the far end somebody's lair ([[bed_bogey]]).

## What you have lost awake
Whatever of yours **burnt** or **fell out of the world** while you were awake lies here: what you threw, and what you dropped as you died. **One thing a night**, the one you would miss most first. Pick it up, and in the morning it lies in the parcel under your own bed.

Twenty-seven such things are kept. What you would miss the least is forgotten first.''',
   '''## Теперь туда можно
До седьмой ночи, куда под кровать ни зайди, выйдешь там же. С седьмой у неё есть нутро: сорок восемь блоков на сто, гребень как забор, пружина как башня, пыль как снег, а в дальнем конце чьё-то логово ([[bed_bogey]]).

## Что ты потерял в яви
Здесь лежит всё твоё, что в яви **сгорело** или **упало в пустоту**: и то, что ты бросил сам, и то, что выпало, когда ты погиб. **По одной вещи за ночь**, сначала та, которой больше жаль. Подбери её, и утром она будет в посылке под твоей кроватью.

Помнятся двадцать семь таких вещей. Первой забывается та, которой жаль меньше всего.''')

_ch('bed_bogey', 'bed_crayon_white', 'The bogeyman', 'Бука', 'Wait for the dark of the seventh night', 'Дождитесь темноты в седьмую ночь')
draw('bogey', 92, 'He is as big as I am scared. So I try not to be.', 'Он такой большой, насколько мне страшно. Поэтому я стараюсь не бояться.')
tx('''## As large as the child is afraid
On the seventh night, when the door has shut, nothing happens for a while. Then all the lights go out, and somebody stands by the bed who has been under it all along.

**To strike him is of no use:** the child is only more afraid, and he is only larger. What makes him smaller is light, and laughing. This night the dark lasts longer than usual, up to eight minutes, and it is over as soon as you have done with him.''',
   '''## Ростом со страх ребёнка
В седьмую ночь, когда дверь закрылась, сначала ничего не происходит. Потом гаснет весь свет, и у кровати стоит тот, кто всё это время был под ней.

**Бить его бесполезно:** ребёнку от этого только страшнее, а он только больше. Меньше его делают свет и смех. В эту ночь темнота длится дольше обычного, до восьми минут, и кончается, как только ты с ним разобрался.''')
tx('''## Higher than the bed
All you see of him is eyes and teeth. Each step he takes shakes the room, and books come down.

**Light four lights.** Each has a switch of its own, and with each he is smaller at once. A cord leads from the light to the switch, and while the light is out, a small lamp burns in it.
The **moon** over the crack where you came in: a switch on the skirting board under it;
the **lamp on the desk**: a button on its foot;
the **coloured lights** over the bed: a green box on the floor, by the leg of the bedside cabinet;
the **real moon** behind the curtain: the red tassel on the rope, up on the desk by the window.

## As high as the wardrobe
Now he goes from one light to the next and claps it out. Light it again, or **shine into his eyes**: he holds his hands before them and cannot clap.

**Climb him.** Go up to him, look at him and go on: his fur is as good as a ladder. The pin on its thread holds in it too ([[bed_grapple]]). Then **draw on his face** with any crayon: a moustache, glasses, flowers. He has to laugh, and so has the child. Hold on (crouch) when he shakes himself.''',
   '''## Выше кровати
От него видны только глаза и зубы. От каждого шага трясётся комната и сверху падают книги.

**Зажги четыре света.** У каждого свой выключатель, и с каждым он сразу меньше. От света к выключателю идёт шнур, а пока свет не горит, в выключателе светится огонёк.
**Луна** над щелью, откуда ты вылез: выключатель под ней, на плинтусе;
**лампа на столе**: кнопка у неё на подставке;
**гирлянда** над кроватью: зелёная коробочка на полу, у ножки тумбочки. Шнур спускается за кроватью и идёт вдоль стены;
**настоящая луна** за шторой: красная кисть на верёвке, на столе у окна.

## Ростом со шкаф
Теперь он ходит от света к свету и гасит их хлопком в ладоши. Зажигай снова или **свети ему в глаза**: он закроет их руками и хлопнуть не сможет.

**Залезь на него.** Подойди, смотри на него и иди вперёд: шерсть не хуже лестницы. Булавка на нитке в ней тоже держится ([[bed_grapple]]). А потом **нарисуй ему что-нибудь на морде** любым мелком: усы, очки, цветочки. Он засмеётся, и ребёнок тоже. Когда он отряхивается, держись (присядь).''')
tx('''## No larger than you
He runs away under the bed: hurt, with horns made of pencils and a moustache of chalk. Go after him. Soon he is tired and sits down with his back to you.

**Do not strike him now**, that undoes everything. **Make a face at him:** come within five blocks, take the flashlight, switched on, and **crouch**, so that it shines on your face from below. He looks. Two seconds later he cannot help it any more.''',
   '''## Ростом с тебя
Он убегает под кровать: обиженный, с рогами из карандашей и усами от мелка. Иди за ним. Скоро он устанет и сядет к тебе спиной.

**Не бей его теперь**, это всё испортит. **Скорчи ему рожу:** подойди на пять блоков, возьми включённый фонарик и **присядь**, чтобы он светил тебе в лицо снизу. Он посмотрит. Через две секунды ему уже не удержаться.''')

_ch('bed_bogey_after', 'bed_cotton', 'What is left of him', 'Что от него осталось', 'Make the bogeyman laugh', 'Рассмешите Буку')
draw('bogey_after', 66, 'He was afraid too. He was alone there, and it is dark.', 'Он тоже боялся. Он был там один, а там темно.')
tx('''Something black and soft that is afraid of the dark itself. You are asked what is to become of him.

## He comes with you
He is your **companion**, as a nightmareling or a calf is ([[companions]]), but he needs no collar: he goes with you in dreams, and awake by night. By day he sleeps, a spark at your shoulder.

**Once a night**, when more than two enemies are after you, or you have less than half your health left and somebody is after you, he is as large as he ever was. Everything within twenty-four blocks that is not a boss forgets you and runs, for ten seconds.

If you had a companion, he takes its place, and its collar comes back to you.''',
   '''Что-то чёрное и мягкое, и оно само боится темноты. Тебя спросят, что с ним делать.

## Забрать с собой
Он станет твоим **спутником**, как кошмарик или китёнок ([[companions]]), только ошейник ему не нужен: он ходит с тобой и во сне, и в яви ночью. Днём спит искрой у плеча.

**Раз за ночь**, когда за тобой гонятся больше двух врагов или у тебя меньше половины здоровья и хоть один враг, он вырастает до прежнего размера. Все, кто ближе двадцати четырёх блоков, кроме боссов, забывают о тебе и бегут, десять секунд.

Если у тебя уже был спутник, он займёт его место, а ошейник вернётся к тебе.''')
tx('''## He stays under the bed
He guards your sleep. **Nightmares come to you half as often**, from now on ([[fears]]).

## If you think better of it
In your room under the bed you can ask him again, any night: use him where he lies, or use him as he goes with you. If you put a collar on another companion, he goes back under the bed by himself, and guards you from there.''',
   '''## Оставить под кроватью
Он будет сторожить твой сон. **Кошмары приходят к тебе вдвое реже**, с этих пор и всегда ([[fears]]).

## Если передумаешь
В своей комнате под кроватью его можно спросить ещё раз, в любую ночь: используй его там, где он лежит, или когда он ходит с тобой. Если надеть ошейник на другого спутника, он сам уйдёт обратно под кровать и будет сторожить оттуда.''')
draw('bogey_again', 84, 'We played at being scared. I won.', 'Мы играли в страшное. Я победил.')
tx('''## Let it be large again
He misses how large he was. When you ask him in your own room, in the evening or in the dark, there is a **third drawing**: for tonight he is as large as the child is afraid, and it is a game. As soon as it is dark he claps his hands, and all is as it was in the seventh night: the four lights, the drawing on his face, the face you make at him ([[bed_bogey]]). Nobody else comes that night.

**Each time you have laughed him small he tries a little harder**, up to five times over: he claps more often, shakes himself more often, and holds out longer.

In the morning there are **buttons** in the parcel, eight and one more for each time he has tried harder, and a crayon. If the child cries, or you walk off in the middle of it, nothing is lost: he is who he was, and you can ask him again. Where several watch, whoever's room it is decides.''',
   '''## Пусть побудет большим
Он скучает по тому, каким был. Когда спрашиваешь его в своей комнате, вечером или уже в темноте, есть и **третий рисунок**: на эту ночь он снова ростом со страх ребёнка, и это игра. Как только стемнеет, он хлопнет в ладоши, и всё пойдёт как в седьмую ночь: четыре света, рисунок на морде и твоя рожа ([[bed_bogey]]). Больше в эту ночь никто не придёт.

**С каждым разом, когда ты его рассмешишь, он старается немного больше**, и так до пяти раз: чаще хлопает, чаще отряхивается, дольше держится.

Утром в посылке лежат **пуговицы**, восемь и ещё по одной за каждый раз, что он старался больше, и мелок. Если ребёнок заплакал или ты ушёл посреди игры, ничего не пропало: он тот же, кем был, и его можно позвать снова. Если вас несколько, решает хозяин комнаты.''')

_ch('bed_star_lamp', 'bed_star_lamp', 'The night light with stars', 'Ночник со звёздами', 'Receive the gift for the seventh night', 'Получите подарок за седьмую ночь', ['bed_star_lamp'])
draw('star_lamp', 66, 'If you wake up, there is a sky. Nobody comes when there is a sky.', 'Если проснёшься, там небо. Когда небо, никто не приходит.')
tx('**From:** the gift for the seventh night.', '**Откуда:** подарок за седьмую ночь.')
spot(['bed_star_lamp'], '''Set it down anywhere. Stars drift over the walls and the ceiling, whatever they are made of. Use it to switch it on or off.

**While it burns, no monster comes out of the dark within twenty-four blocks of it.** Those that are there already do not mind it, and spawners and raids do not ask.

A touch takes it up again.''',
     '''Поставь его куда угодно. По стенам и потолку поплывут звёзды, из чего бы те ни были. Используй его, чтобы включить или выключить.

**Пока он горит, ближе двадцати четырёх блоков от него монстры не появляются из темноты.** Тех, кто уже пришёл, он не прогонит, а рассадникам и набегам он не указ.

Чтобы забрать, просто тронь его.''')
