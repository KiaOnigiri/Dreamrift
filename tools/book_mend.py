# The book no longer promises that the game will say a thing (1.2.1): nothing is announced in the chat or over the hotbar any more. Run from gen_data.py when every word is there.
def mend(key, en, new_en, ru, new_ru):
    for d, old, new in ((EN, en, new_en), (RU, ru, new_ru)):
        if d[key].count(old) != 1:
            sys.exit(f'mend: {key} does not say {old!r}')
        d[key] = d[key].replace(old, new)
_b, _s = f'book.{M}.', f'sonnik.{M}.'
mend(_s + 'uninvited.text', 'You are warned of him as of any stranger, and before long you see him through walls.', 'He is heard as he comes, like any stranger, and before long you see him through walls.',
     'О нём предупреждают, как о любом чужом, и вскоре его видно сквозь стены.', 'Его приход слышно, как приход любого чужого, и вскоре его видно сквозь стены.')
mend(_s + 'eater_trail.text', ' runs towards the nest, and one who looks into it is told which way that is.', ' runs towards the nest.',
     'течёт в сторону гнезда, а тому, кто в него заглянет, скажут, в какой это стороне.', 'течёт в сторону гнезда.')
mend(_b + 'eater_trail.1', ' runs straight towards the nearest nest, and if you use the remains they tell you the way by the eight winds: north, north-east, and so on.', ' runs straight towards the nearest nest.',
     'течёт прямо к ближайшему гнезду, а если его использовать, тебе назовут сторону по восьми ветрам: север, северо-восток и так далее.', 'течёт прямо к ближайшему гнезду.')
mend(_b + 'gifts.1', 'If more than one gift is earned, they are named in the chat and you pick one.',
     'If more than one gift is earned, you wake to a note with all of them on it and pick one. Touch the headboard with an empty hand to read the note again.',
     'Если заработано несколько даров, они названы в чате, и ты выбираешь один.', 'Если заработано несколько даров, утром ты находишь записку, где они перечислены, и выбираешь один. Чтобы прочесть её снова, коснись изголовья пустой рукой.')
mend(_b + 'invasion.1', 'Every dreamer who is awake is told, and one who lies down later is told on falling asleep.', 'Every dreamer in the world hears it begin.',
     'Каждому сновидцу, который не спит, об этом сообщают, а тому, кто ляжет позже, скажут при засыпании.', 'Каждый сновидец в мире слышит, как оно начинается.')
mend(_b + 'invasion.3', 'You hear it roar, and a line says it is near.', 'You hear it roar.', 'Слышен его рёв, и строка сообщает, что он рядом.', 'Слышен его рёв.')
mend(_b + 'bottles.3', 'If the one who wrote it is on the server, they are told that you read it, and from then on you remember them by the letter', 'If the one who wrote it is on the server, from then on you remember them by the letter',
     'Если автор письма сейчас на сервере, ему сообщат, что ты его прочёл, а ты с этого часа помнишь его по письму', 'Если автор письма сейчас на сервере, с этого часа ты помнишь его по письму')
mend(_b + 'trials.6', 'If you are about when someone reaches your chest, you are told who and in what time.', 'Who has reached your chest, and in what time, is written on the board in the quiet backwater.',
     'Если ты в игре, когда кто-то дошёл до твоего ларца, тебе скажут кто и за сколько.', 'Кто дошёл до твоего ларца и за сколько, написано на доске в тихой заводи.')
mend(_b + 'diary_more.1', ', with a path of light to it, and as the dream opens a line of grey words says what has come.', ', with a path of light to it.',
     'с тропой света к нему, и, когда сон открывается, серая строка говорит, что пришло.', 'с тропой света к нему.')
mend(_b + 'sonnik.1', 'But only one who carries it is told aloud when a chapter opens.', 'When something is written in it by itself, its pages rustle, and a golden ribbon hangs out of it until you open it.',
     'Но вслух об открытой главе говорят только тому, у кого книга при себе.', 'Когда в ней само собой что-то записывается, она шуршит страницами, и из неё свисает золотая лента, пока ты её не откроешь.')
mend(_b + 'needle.2', ', or away from the edge, and it tells you which of these is the matter.', ', or away from the edge.', ' и вдали от края, и она сама говорит, что именно мешает.', ' и вдали от края.')
mend(_b + 'rifts.1', 'to look in without going in: it tells whose dream it is, of what kind, and who is inside.', 'to look in without going in: it names the one whose dream it is. Of what kind the dream is, you see by its edges.',
     'чтобы заглянуть, не входя: он скажет, чей это сон, какой он и кто внутри.', 'чтобы заглянуть, не входя: он назовёт того, чей это сон. А какой он, видно по его краям.')
mend(_s + 'monocle.text', 'it tells whose dream lies behind, whether a dream catcher seals it, and whether a nightmare walks there.', 'it tells whose dream lies behind it and how far off it is.',
     'он скажет, чей сон за ним, запечатан ли он ловцом и ходит ли там кошмар.', 'он скажет, чей сон за ним и далеко ли до него.')
mend(_b + 'monocle.1', 'whose it is, whether it is sealed, whether the dream is quiet.', 'whose it is and how far off.', 'чей он, запечатан ли и спокоен ли сон за ним.', 'чей он и далеко ли до него.')
mend(_b + 'source.1', 'Anyone else is told what it is forty blocks before it; if they step through, they are set back where they last stood below it.', 'Anyone else who steps through is set back where they last stood below it.',
     'Любому другому за сорок блоков до него говорят, что это такое; если шагнуть сквозь завесу, окажешься там, где последний раз стоял ниже.', 'Любой другой, шагнув сквозь завесу, окажется там, где последний раз стоял ниже.')
mend(_b + 'diary_more.2', '**line**: what the dreamer is told: a key of a language file, or the words themselves.\n', '', '**line**: что сказать сновидцу: ключ языкового файла или сами слова.\n', '')
mend(_b + 'traps.2', 'glows through walls for as long; you are told at once.', 'glows through walls for as long; you hear it snap.', 'светится сквозь стены; тебе сразу сообщают.', 'светится сквозь стены; ты слышишь, как силок сработал.')
mend(_s + 'guests.text', 'And you can always wake: then everyone is out.', 'And you can always wake: then everyone is out. What went on in the night the book writes down here by itself.',
     'И ты всегда можешь проснуться: тогда всех выбросит.', 'И ты всегда можешь проснуться: тогда всех выбросит. Что было ночью, книга записывает здесь сама.')
# (the things say nothing of where they come from: only the book does)
EN[_b + 'sonnik.2'] = """## Where a thing comes from
A thing no recipe makes is looked for by its name on the first page: its chapter says who drops it, where it lies, who sells it, or how it is caught, dug or grown."""
RU[_b + 'sonnik.2'] = """## Откуда берётся вещь
Вещь, которую не делает ни один рецепт, ищи по названию на первой странице: в её главе сказано, с кого она падает, где лежит, кто её продаёт, как её ловят, добывают или выращивают."""
