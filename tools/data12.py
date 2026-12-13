# What creatures remember (1.0.0): data/<namespace>/dreamrift_memories/*.json. These four come with the mod; a data pack or another mod adds
# its own the same way. "remembers" lists structures and tags of structures: the nearest of them all is the place. Run from gen_data.py after data11.py.
def memory(name, creatures, remembers, profession=None):
    j = {'creatures': creatures, 'remembers': remembers, 'place': name}
    if profession:
        j['profession'] = profession
    w(f'{D}/{M}/dreamrift_memories/{name}.json', j)

# a cartographer has charted the temples about, and the villages beyond his own
memory('chart', ['minecraft:villager'], ['minecraft:desert_pyramid', 'minecraft:jungle_pyramid', '#minecraft:village'], profession='minecraft:cartographer')
# an enderman has been where the eyes of ender lead
memory('stronghold', ['minecraft:enderman'], ['#minecraft:eye_of_ender_located'])
# a drowned went down with its ship
memory('shipwreck', ['minecraft:drowned'], ['#minecraft:shipwreck'])
# a pillager came from its outpost
memory('outpost', ['minecraft:pillager'], ['minecraft:pillager_outpost'])
