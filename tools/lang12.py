# The words of 0.29.0: the numbers a server may set, as an operator is told of them. Run from gen_data.py after lang11.py.
t(f'command.{M}.numbers.count', 'Dreamrift keeps %s numbers a server may set; %s of them are set otherwise than the mod was made with. They are in config/dreamrift-numbers.json, and what each is is said in dreamrift-numbers.txt beside it.',
  'В Dreamrift %s чисел, которые сервер может задать сам; иначе, чем в самом моде, заданы %s. Они лежат в config/dreamrift-numbers.json, а что значит каждое, написано рядом, в dreamrift-numbers.txt.')
t(f'command.{M}.numbers.line', '%s = %s (the mod was made with %s)', '%s = %s (в моде %s)')
t(f'command.{M}.numbers.reloaded', 'The numbers have been read anew: %s in all, %s set otherwise than the mod was made with. Those who are on the server have been told.',
  'Числа прочитаны заново: всего %s, иначе, чем в моде, заданы %s. Тем, кто сейчас на сервере, они отправлены.')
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
# the names of the mod's tags of things, for the mods that show a tag by name
for name, en, ru in [
        ('crosses_layers', 'Crosses between waking and dreams', 'Проходит между явью и снами'), ('dreams', 'Dreams', 'Грёзы'),
        ('passes_to_waking', 'Passes out of a dream into waking', 'Проходит из сна в явь'), ('stays_in_dreams', 'Stays in dreams', 'Остаётся во снах'),
        ('forge_forbidden', 'Not for the oniric forge', 'Не для онирической кузни')]:
    t(f'tag.item.{M}.{name}', en, ru)
