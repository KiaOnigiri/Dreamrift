# Data packs for Dreamrift

What the mod knows of dreams, places, days and the forge is written in data, one file for each thing, and a data pack or another mod adds
its own in the same way, without a line of code. The files that come with the mod are the examples: `src/main/resources/data/dreamrift/`.
A file that is described badly is left out, and the log of the server says which file it is and what is wrong with it; the others do not
suffer by it. Rooms of the hotel have a section of their own in `README.md`.

(По-русски: ниже.)

## Dreams of creatures: `data/<namespace>/dreamrift_dreams/<name>.json`

What the dream of a kind of creature is built of. A creature without a file of its own dreams the dream of its group.

| Field | Meaning | If left out |
|---|---|---|
| `entities` | the creatures it is for | nobody by name |
| `group` | with no `entities`: the group it is for: `villager`, `monster`, `water`, `ambient` or `creature` | none |
| `radius` | how large the island is, 5 to 14 | 9 |
| `ground`, `soil` | the block on top and what is under it | grass, dirt |
| `scatter` | what lies about: a list of `{"block": …, "chance": 0.03}` | nothing |
| `log`, `leaves`, `trees` | trees, and how many | none |
| `pillar`, `pillars`, `pillar_height` | pillars, how many and how high | none; 3 high |
| `pool` | the block a pool in the middle is filled with | no pool |
| `motes` | how many dreams lie about | 6 |
| `shades`, `shade` | how many shades, and in whose likeness | none; a zombie |
| `dark` | whether it is dark there | `false` |
| `stall` | whether a stall stands there | `false` |

## Dreams of places: `data/<namespace>/dreamrift_places/<name>.json`

What one who falls asleep with a travel pillow inside a building comes into.

| Field | Meaning | If left out |
|---|---|---|
| `structures` | the building: one or more structures or tags of structures (`#minecraft:village`), with commas between | a whole dimension, see below |
| `dimension` | instead of a building: anywhere in this dimension | |
| `template` | the dream it is built of, by the name of a file in `dreamrift_dreams` | has to be there |
| `rule` | a nightmare that rules in it: `chase`, `darkness`, `doors`, `falling`, `silence`, `lateness`, `double`, `mire`, `familiar` | none |
| `reward` | what its memory gives, as for one of the mod's own places: `village`, `mine`, `ship`, `temple`, `stronghold`, `ancient_city`, `end_city`, `nether` | `dreams` |

## Events of the day: `data/<namespace>/dreamrift_diary/<name>.json`

Something that happened by day and comes back at night as an islet in one's dream.

```json
{
  "when": {"killed": "minecraft:elder_guardian"},
  "weight": 70,
  "once": false,
  "puts": {
    "floor": "minecraft:prismarine",
    "radius": 5,
    "build": {
      "key": {"P": "minecraft:prismarine_bricks", "L": "minecraft:sea_lantern"},
      "layers": [["P P", "   ", "P P"], ["L P", "   ", "P L"]]
    },
    "mob": {"type": "minecraft:guardian", "count": 2},
    "dreams": 4
  }
}
```

- `when`: one condition. `killed` (a creature or, with `#`, a tag of creatures), `broke` (a block or a tag of blocks), `entered` (a dimension)
  or `advancement` (one earned since the last sleep).
- `weight`: 1 to 100, how vivid it is; 50 if left out. The most vivid events of a day are dreamt first.
- `once`: `true` if it comes to a player only once. An advancement always does.
- `puts`: what stands on the islet. `floor` (a block; dreamstone if left out), `radius` (3 to 6), `build` (`key`: letters and their blocks;
  `layers`: from the floor up, each drawn in rows of letters as seen from above, the northern row first, a space for nothing),
  `blocks` (one by one: `at`, east, up and south of the middle, and `block`), `mob` (`type` and `count`, 1 to 4: shades in that likeness),
  `dreams` (0 to 12).

## Pairings of the oniric forge: `data/<namespace>/dreamrift_forge/<name>.json`

| Field | Meaning | If left out |
|---|---|---|
| `property` | what it gives, by the name of one of the mod's own properties (the names of the files that come with it) | has to be there |
| `size` | `big` or `small` | `small` |
| `target` | what it goes on: `helmet`, `chestplate`, `leggings`, `boots`, `melee`, `ranged`, `shield`, `digger`, `pickaxe`, `rod`, `weapon`, `weapon_or_tool` or `any` | has to be there |
| `catalysts` | one or two things laid beside the crystal, written as in a recipe (`item` or `tag`) | none |
| `essence` | asks for the essence of a dream as one of the catalysts: a creature, a list of them, `#hostile` or `*` for any | no essence |
| `vial` | asks for a vial with at least so many dreams, which are spent | no vial |
| `enabled` | `false` takes a pairing of the mod out | `true` |

A pairing has one catalyst or two, an essence and a vial counted among them. The more particular ones are tried first.

---

# Наборы данных для Dreamrift

Всё, что мод знает о снах, местах, событиях дня и кузне, записано в данных, по файлу на каждую вещь. Набор данных или другой мод
добавляет своё точно так же, не трогая кода. Примерами служат файлы самого мода: `src/main/resources/data/dreamrift/`. Файл с ошибкой
пропускается, и в журнале сервера сказано, какой файл и что в нём не так; остальным это не мешает. Комнаты отеля описаны отдельно, в `README.md`.

## Сны существ: `data/<пространство имён>/dreamrift_dreams/<имя>.json`

Из чего сложен сон существа. Кому своего файла не досталось, тот видит сон своей группы.

| Поле | Что значит | Если не указано |
|---|---|---|
| `entities` | для каких существ | ни для кого поимённо |
| `group` | если нет `entities`: для какой группы: `villager`, `monster`, `water`, `ambient` или `creature` | ни для какой |
| `radius` | размер острова, от 5 до 14 | 9 |
| `ground`, `soil` | верхний блок и то, что под ним | трава, земля |
| `scatter` | что рассыпано вокруг: список `{"block": …, "chance": 0.03}` | ничего |
| `log`, `leaves`, `trees` | деревья и сколько их | нет |
| `pillar`, `pillars`, `pillar_height` | столбы, сколько и какой высоты | нет; высота 3 |
| `pool` | чем наполнен пруд посередине | пруда нет |
| `motes` | сколько лежит грёз | 6 |
| `shades`, `shade` | сколько теней и в чьём облике | нет; зомби |
| `dark` | темно ли там | `false` |
| `stall` | стоит ли там лавка | `false` |

## Сны мест: `data/<пространство имён>/dreamrift_places/<имя>.json`

Куда попадает тот, кто уснул с дорожной подушкой внутри постройки.

| Поле | Что значит | Если не указано |
|---|---|---|
| `structures` | постройка: одна или несколько структур или тегов структур (`#minecraft:village`) через запятую | целое измерение, см. ниже |
| `dimension` | вместо постройки: любое место в этом измерении | |
| `template` | из какого сна она сложена, по имени файла в `dreamrift_dreams` | указать обязательно |
| `rule` | какой кошмар в нём правит: `chase`, `darkness`, `doors`, `falling`, `silence`, `lateness`, `double`, `mire`, `familiar` | никакой |
| `reward` | что даёт память места, как у одного из мест самого мода: `village`, `mine`, `ship`, `temple`, `stronghold`, `ancient_city`, `end_city`, `nether` | `dreams` |

## События дня: `data/<пространство имён>/dreamrift_diary/<имя>.json`

То, что случилось днём и вернётся ночью островком в твоём сне. Пример выше.

- `when`: одно условие. `killed` (существо или, через `#`, тег существ), `broke` (блок или тег блоков), `entered` (измерение) или `advancement`
  (достижение, полученное с прошлого сна).
- `weight`: от 1 до 100, насколько событие яркое; 50, если не указано. Самые яркие события дня снятся первыми.
- `once`: `true`, если оно приходит игроку только один раз. Достижение всегда так.
- `puts`: что стоит на островке. `floor` (блок; дрёмокамень, если не указан), `radius` (от 3 до 6), `build` (`key`: буквы и их блоки; `layers`: слои от
  пола вверх, каждый нарисован строками букв при взгляде сверху, первой северная строка, пробел значит пусто), `blocks` (поблочно: `at`, на восток,
  вверх и на юг от середины, и `block`), `mob` (`type` и `count` от 1 до 4: тени в этом облике), `dreams` (от 0 до 12).

## Сочетания онирической кузни: `data/<пространство имён>/dreamrift_forge/<имя>.json`

| Поле | Что значит | Если не указано |
|---|---|---|
| `property` | что получится: имя одного из свойств мода (так же называются его файлы) | указать обязательно |
| `size` | `big` или `small` | `small` |
| `target` | на что ложится: `helmet`, `chestplate`, `leggings`, `boots`, `melee`, `ranged`, `shield`, `digger`, `pickaxe`, `rod`, `weapon`, `weapon_or_tool` или `any` | указать обязательно |
| `catalysts` | одна или две вещи рядом с кристаллом, записанные как в рецепте (`item` или `tag`) | нет |
| `essence` | одним из катализаторов нужна эссенция сна: существо, список существ, `#hostile` или `*`, если годится любая | не нужна |
| `vial` | нужен фиал, в котором не меньше стольких грёз; они уйдут | не нужен |
| `enabled` | `false` убирает сочетание самого мода | `true` |

В сочетании один или два катализатора, эссенция и фиал тоже считаются. Сначала пробуются те, что описаны точнее.
