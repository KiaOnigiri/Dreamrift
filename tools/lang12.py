# The words of 0.29.0: the numbers a server may set (what an operator is told), and where a thing that no recipe makes comes from
# (a line under its name). Run from gen_data.py after lang11.py. Every "where" line says what the code does: the loot tables, the
# chances in them and the places that hand the thing out were read for each.
t(f'command.{M}.numbers.count', 'Dreamrift keeps %s numbers a server may set; %s of them are set otherwise than the mod was made with. They are in config/dreamrift-numbers.json, and what each is is said in dreamrift-numbers.txt beside it.',
  'В Dreamrift %s чисел, которые сервер может задать сам; иначе, чем в самом моде, заданы %s. Они лежат в config/dreamrift-numbers.json, а что значит каждое, написано рядом, в dreamrift-numbers.txt.')
t(f'command.{M}.numbers.line', '%s = %s (the mod was made with %s)', '%s = %s (в моде %s)')
t(f'command.{M}.numbers.reloaded', 'The numbers have been read anew: %s in all, %s set otherwise than the mod was made with. Those who are on the server have been told.',
  'Числа прочитаны заново: всего %s, иначе, чем в моде, заданы %s. Тем, кто сейчас на сервере, они отправлены.')
t(f'tooltip.{M}.where', 'Where from: %s', 'Откуда: %s')
# what the mods that show recipes (EMI, REI, JEI) are given to show
for name, en, ru in [
        ('crafting', 'Dreamrift: crafting', 'Разлом снов: верстак'), ('smithing', 'Oniric setting', 'Онирическая оправа'),
        ('time', 'Takes %s s of work', 'Работает %s с'),
        ('still', 'Spends %s dreams of the vial', 'Тратит %s грёз из фиала'),
        ('forge.small', 'A small property: one socket. Crystal: ripe onirite', 'Малое свойство: одно гнездо. Кристалл: зрелый онирит'),
        ('forge.big', 'A big property: two sockets. Crystal: reinforced onirite', 'Большое свойство: два гнезда. Кристалл: усиленный онирит'),
        ('forge.vial', 'Spends %s dreams of the vial', 'Тратит %s грёз из фиала'),
        ('needle', 'Scraps of the dreams of %s different kinds of creature, one or several at a time', 'Обрывки снов %s разных видов существ, по одному или сразу несколько'),
        ('moon_notch', 'Spends %s dreams of the vial; the vial stays', 'Тратит %s грёз из фиала; фиал остаётся'),
        ('setting', 'On a smithing table, with no template: any tool, weapon or piece of armour', 'На кузнечном столе, без шаблона: любой инструмент, оружие или часть брони')]:
    t(f'viewer.{M}.{name}', en, ru)
for name, en, ru in [
        ('caught_moth', 'Catch a dream moth with a moth net.', 'Поймай мотыля грёз сачком.'),
        ('cloud_wool', 'Lies on the islets of the plane. The Sandman sells it.', 'Лежит на островках плана. Продаёт Песочник.'),
        ('dreamstone', 'The stone the islets of the plane are made of. The Sandman sells it.', 'Камень, из которого сложены островки плана. Продаёт Песочник.'),
        ('moon_glass', 'Stands on islets of the plane and lies in its caches. The Sandman sells it.', 'Стоит на островках плана и лежит в его тайниках. Продаёт Песочник.'),
        ('shifting_brick', 'Stands on islets of the plane. The Sandman sells it.', 'Стоит на островках плана. Продаёт Песочник.'),
        ('dream_pollen', 'Falls from every dream moth. A moth lantern gathers it of itself.', 'Падает с каждого мотыля грёз. Мотыльковый фонарь копит её сам.'),
        ('sleep_core', 'One always lies in the chest of a sleeping shrine. One Drowser in five leaves one.', 'Всегда лежит в сундуке усыпальни. Остаётся от каждого пятого дремотника.'),
        ('tangled_thread', 'Falls from every Sleepless, and from every second sleeping guard of an Abode.', 'Падает с каждого Бессонного и с каждого второго спящего стража Обители.'),
        ('sonnik_page', 'Lies in one old chest of the world in four. The Sandman sells it.', 'Лежит в каждом четвёртом старом сундуке мира. Продаёт Песочник.'),
        ('potion_page', "Fold scraps of dreams on the interpreter's table. The Sandman sells it.", 'Сложи обрывки снов на столе толкователя. Продаёт Песочник.'),
        ('moon_water', 'Take it with a glass bottle out of a moon basin that has gathered moonlight.', 'Набери стеклянным пузырьком из лунной купели, в которой собрался лунный свет.'),
        ('moon_notch', 'Put together at a workbench: moon glass, an essence of a dream and a vial with dreams in it.', 'Складывается на верстаке: лунное стекло, эссенция сна и фиал с грёзами.'),
        ('night_candle', 'The Sandman sells it. The Night Terror leaves one every second time.', 'Продаёт Песочник. Ночной кошмар оставляет одну через раз.'),
        ('nightmare_scrap', 'Left by a nightmare you have got the better of. Falls from Shades, 15 times in a hundred.', 'Остаётся от побеждённого кошмара. Падает с Теней, 15 раз из ста.'),
        ('nightmare_trophy', 'Falls from a wandering nightmare you have slain, 35 times in a hundred. Every fighter has some of a fallen Great Nightmare.',
         'Падает с убитого тобой блуждающего кошмара, 35 раз из ста. Каждый, кто бился с Большим кошмаром, получает их, когда тот падёт.'),
        ('midnight_cloak', 'Falls from the Night Terror, 35 times in a hundred.', 'Падает с Ночного кошмара, 35 раз из ста.'),
        ('vigil_lantern', 'Falls from the Night Terror, 30 times in a hundred.', 'Падает с Ночного кошмара, 30 раз из ста.'),
        ('nightmare_dagger', 'Falls from the Night Terror, 20 times in a hundred.', 'Падает с Ночного кошмара, 20 раз из ста.'),
        ('terror_trophy', 'Falls from the Night Terror, one time in ten.', 'Падает с Ночного кошмара, один раз из десяти.'),
        ('eater_heart', 'Taken out of the Dream Eater the first time you bring it down.', 'Вынимается из Пожирателя снов, когда одолеешь его в первый раз.'),
        ('sleepwalker_mask', 'Falls from the Dream Eater, 30 times in a hundred.', 'Падает с Пожирателя снов, 30 раз из ста.'),
        ('weaver_mantle', 'Falls from the Dream Eater, one time in four.', 'Падает с Пожирателя снов, один раз из четырёх.'),
        ('eater_fang', 'Falls from the Dream Eater, one time in five.', 'Падает с Пожирателя снов, один раз из пяти.'),
        ('eater_trophy', 'Falls from the Dream Eater, one time in ten.', 'Падает с Пожирателя снов, один раз из десяти.'),
        ('mature_onirite', 'Raw onirite ripens in your pocket: one crystal for each full sleep. One always falls from the Dream Eater.',
         'Сырой онирит дозревает в кармане: один кристалл за каждый полный сон. Один всегда падает с Пожирателя снов.'),
        ('raw_onirite', 'Mined from the crystals of onirite on the plane; lies in its caches.', 'Добывается из кристаллов онирита на плане; лежит в его тайниках.'),
        ('sleep_fish', "Caught with the dreamer's rod: six catches in ten.", 'Ловится удочкой сновидца: шесть уловов из десяти.'),
        ('sleep_grass', 'Grows under the sleep trees of the plane. The Sandman sells it.', 'Растёт под сонными деревьями плана. Продаёт Песочник.'),
        ('sleep_sapling', 'Falls from the leaves of a sleep tree, about once in fourteen. The Sandman sells it.', 'Падает с листвы сонного дерева, примерно раз из четырнадцати. Продаёт Песочник.'),
        ('first_dream', 'The First Dreamer gives it, once, to one who has come to him on the plane.', 'Первый сновидец даёт её, один раз, тому, кто пришёл к нему на плане.')]:
    t(f'where.{M}.{name}', en, ru)
# the names of the mod's tags of things, for the mods that show a tag by name
for name, en, ru in [
        ('crosses_layers', 'Crosses between waking and dreams', 'Проходит между явью и снами'), ('dreams', 'Dreams', 'Грёзы'),
        ('passes_to_waking', 'Passes out of a dream into waking', 'Проходит из сна в явь'), ('stays_in_dreams', 'Stays in dreams', 'Остаётся во снах'),
        ('forge_forbidden', 'Not for the oniric forge', 'Не для онирической кузни')]:
    t(f'tag.item.{M}.{name}', en, ru)
