# The deeds of a dreamer, as the game's own tab of advancements shows them. Each deed is a chapter of the dream book opening, or a
# rank reached: its name is the chapter's name and its words are the chapter's hint, so the tab says nothing the book does not.
# Run from gen_data.py after the book is finished. The game grants them from core/Deeds.java; none is earned by a trigger of its own.
t('advancement.dreamrift.root.title', 'Dreamrift', 'Разлом снов')
t('advancement.dreamrift.root.desc', 'What a dreamer has seen and done. The dream book tells the rest', 'Что сновидец видел и сделал. Остальное расскажет сонник')
t('advancement.dreamrift.all_fears.title', 'Nine fears', 'Девять страхов')
t('advancement.dreamrift.all_fears.desc', 'Learn every one of the nine rules a nightmare can have', 'Узнай все девять правил, какие бывают у кошмара')
t('advancement.dreamrift.moon_held.title', 'The Moon on a Thread', 'Луна на нитке')
t('advancement.dreamrift.moon_held.desc', 'Hold the moon until the thread wears through by itself', 'Держите луну, пока нитка не перетрётся сама')
t('advancement.dreamrift.whole_book.title', 'The book is written', 'Сонник дописан')
t('advancement.dreamrift.whole_book.desc', 'Open every chapter of the dream book and read all twelve pages of the old story', 'Открой все главы сонника и прочти все двенадцать страниц старой истории')

# (id, parent, what it is, frame). What it is: a chapter, 'rank N from-chapter', or one of the two that count chapters
_DEEDS = [
    ('rank_1', 'root', 'rank 1 first_dream', 'task'),
    ('shrine', 'root', 'shrine', 'task'),
    ('moth', 'root', 'moth', 'task'),
    ('brew', 'moth', 'brew', 'task'),
    ('places', 'shrine', 'places', 'task'),
    ('abode', 'places', 'abode', 'goal'),
    ('spindle', 'rank_1', 'spindle', 'task'),
    ('mob_dreams', 'spindle', 'mob_dreams', 'task'),
    ('inner_dream', 'mob_dreams', 'inner_dream', 'goal'),
    ('place_dreams', 'mob_dreams', 'place_dreams', 'task'),
    ('nightmare', 'rank_1', 'nightmare', 'task'),
    ('all_fears', 'nightmare', 'fears', 'challenge'),
    ('rank_2', 'nightmare', 'rank 2 lucid', 'goal'),
    ('crypt', 'rank_2', 'crypt', 'task'),
    ('terror', 'crypt', 'terror', 'challenge'),
    ('needle', 'rank_2', 'needle', 'task'),
    ('rank_3', 'needle', 'rank 3 walker', 'goal'),
    ('whale', 'rank_3', 'whale', 'task'),
    ('shop', 'rank_3', 'shop', 'task'),
    ('orders', 'shop', 'orders', 'task'),
    ('lighthouse', 'rank_3', 'lighthouse', 'task'),
    ('rapids', 'rank_3', 'rapids', 'task'),
    ('hunt', 'rank_3', 'hunt', 'task'),
    ('companions', 'rank_3', 'companions', 'task'),
    ('forge', 'rank_3', 'forge', 'task'),
    ('constellations', 'rank_3', 'constellations', 'task'),
    ('player_dreams', 'rank_3', 'player_dreams', 'task'),
    ('uninvited', 'player_dreams', 'uninvited', 'task'),
    ('story', 'rank_3', 'story', 'task'),
    ('last_pier', 'story', 'last_pier', 'goal'),
    ('first_island', 'last_pier', 'first_island', 'challenge'),
    ('eater_trail', 'rank_3', 'eater_trail', 'task'),
    ('nest', 'eater_trail', 'nest', 'goal'),
    ('eater', 'nest', 'eater', 'task'),
    ('rank_4', 'eater', 'rank 4 weaver', 'challenge'),
    ('loom', 'rank_4', 'loom', 'task'),
    ('trials', 'loom', 'trials', 'goal'),
    ('source', 'rank_4', 'source', 'goal'),
    ('night_vial', 'rank_1', 'night_vial', 'task'),
    ('moon_nail', 'night_vial', 'moon_nail', 'goal'),
    ('moon_held', 'moon_nail', 'held', 'challenge'),
    ('whole_book', 'root', 'book', 'challenge'),
]
def _deed(did, parent, icon, title, desc, frame, criteria):
    d = {'display': {'icon': {'item': icon}, 'title': {'translate': title}, 'description': {'translate': desc}, 'frame': frame, 'show_toast': did != 'root',
                     'announce_to_chat': frame == 'challenge', 'hidden': False}, 'criteria': criteria}
    if parent:
        d['parent'] = f'{M}:deeds/{parent}'
    else:
        d['display']['background'] = f'{M}:textures/block/dreamstone.png'
    w(f'{D}/{M}/advancements/deeds/{did}.json', d)

_deed('root', None, f'{M}:sonnik', 'advancement.dreamrift.root.title', 'advancement.dreamrift.root.desc', 'task', {'done': {'trigger': 'minecraft:tick'}})
_DEED_OF_CHAPTER = {}
for did, parent, what, frame in _DEEDS:
    parts = what.split()
    never = {'done': {'trigger': 'minecraft:impossible'}}
    if parts[0] == 'rank':
        ch = BOOK_BY.get(parts[2]) or sys.exit('deeds: no chapter ' + parts[2])
        _deed(did, parent, ch['icon'], f'sonnik.{M}.rank.{parts[1]}', f'book.{M}.{parts[2]}.hint', frame, never)
    elif what == 'fears':
        _deed(did, parent, f'{M}:nightmare_trophy', 'advancement.dreamrift.all_fears.title', 'advancement.dreamrift.all_fears.desc', frame, never)
    elif what == 'held':
        _deed(did, parent, f'{M}:eater_nail', 'advancement.dreamrift.moon_held.title', 'advancement.dreamrift.moon_held.desc', frame, never)
    elif what == 'book':
        _deed(did, parent, 'minecraft:writable_book', 'advancement.dreamrift.whole_book.title', 'advancement.dreamrift.whole_book.desc', frame, never)
    else:
        ch = BOOK_BY.get(what) or sys.exit('deeds: no chapter ' + what)
        if not EN.get(f'book.{M}.{what}.hint'):
            sys.exit('deeds: chapter without a hint ' + what)
        _deed(did, parent, ch['icon'], ch['title'], f'book.{M}.{what}.hint', frame, never)
        _DEED_OF_CHAPTER[what] = did
print('deeds:', len(_DEEDS) + 1)

# Where the amulet and the mask are worn when Trinkets is there: the amulet about the neck, the mask on the face. The slots are asked
# for and the things are tagged into them; without Trinkets nothing reads these files.
tag('items', 'trinkets', 'chest/necklace', [f'{M}:dreamer_amulet'])
tag('items', 'trinkets', 'head/face', [f'{M}:sleepwalker_mask'])
w(f'{D}/trinkets/entities/{M}.json', {'entities': ['player'], 'slots': ['chest/necklace', 'head/face']})

t('message.dreamrift.gaze.guarded', 'The gaze does not pass onto land that is guarded from you', 'Взгляд не проникает на землю, которая от тебя закрыта')
t('message.dreamrift.shard.guarded', 'This memory is of a chest on land guarded from you: it does not give itself up', 'Это воспоминание о сундуке на земле, закрытой от тебя: оно не даётся')
