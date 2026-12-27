# «Under the bed»: which family of makers (tools/sound/bed.py) each sound event of the chapter takes. Run from bed_data.py, before sounds.json is written.
def bed_heard():
    from sound import events
    other = {'lullaby': 'mus_bed_box', 'lullaby_sour': 'mus_bed_box_sour'}
    for n in ('crawl stir dawn lamp_on child_cries door_opens door_creaks door_shuts breath_in breath_out sigh floorboard car clock lullaby lullaby_sour wind_up evening_far night_far pick put mend mended brick_on '
              'brick_off domino paper cloth bundle gift badge torch_on torch_off torch_dying yoyo sling_pull sling_shot marble squirt splash top_spin top_fall plane car_wind car_go bear bear_hurt bear_gone '
              'soldier_step soldier_shot soldier_hurt soldier_down captain train_go train_whistle crayon rub giggle hole_opens hole_shuts friend_rises friend_wet friend_hurt friend_gone dust_idle dust_hop dust_hurt '
              'doll_idle doll_up doll_feels doll_grab doll_no doll_hurt doll_falls seamstress sews thread_snaps pour toy_piano knock rapier '
              'moth_flies moth_eats moth_hurt moth_falls moth_burns scratches hamster_squeaks hamster_sniffs hamster_eats hamster_cheeks hook_flies hook_holds reel wood_far '
              'sitter_idle sitter_up sitter_step sitter_drags sitter_grabs sitter_throws sitter_torn sitter_hurt sitter_falls hand_step hand_grabs hand_shrinks shrinks '
              'bogey_comes bogey_breath bogey_step bogey_growls bogey_idle bogey_claps bogey_shakes bogey_laughs bogey_grows bogey_shrinks bogey_sulks bogey_small star_lamp '
            'little_door tile_falls falling heron_rises heron_steps heron_snaps tap_drips tap_runs pike_comes pike_bites pike_bumps plug_tug plug_out thunder lug_pushes box_sings box_shuts '
              + ''.join(f'rings_{r} sings_{r} host_{r} ' for r in ('pirates', 'space', 'castle', 'dinos', 'dacha')) +
              'page_turns pops_up wolf_rides wolf_snaps tab_pulled flap flap_scratches found_one paw tale_ends sticker_on sticker_off cork plough reads '
            'dust_gone dust_merge sock_idle sock_slide sock_bite sock_sleep sock_no sock_hurt sock_gone broken_idle broken_step broken_stab broken_hurt broken_falls branch_scratch branch_grab branch_burns').split():
        SOUNDS['bed.' + n] = ([other.get(n, 'bed_' + n)], False)
    # what never ceases has no words to it; and steps, and what blocks say, have the game's own
    for n in ('evening', 'night', 'fear', 'blanket', 'under', 'wood', 'other', 'height', 'water', 'rain'):
        events.NEW['bed.air_' + n] = ('air_bed_' + n, None, None)
    for n in ('evening', 'dark', 'wood', 'bogey', 'bogey_large', 'bogey_small', 'other', 'book'):
        events.NEW['bed.music_' + n] = ('mus_bed_' + n, None, None)
    for n in ('friend', 'doll', 'hamster'):
        events.NEW[f'bed.{n}_step'] = (f'bed_{n}_step', events.G, 'footsteps')
    for n in ('board', 'wool', 'card', 'plastic', 'tin', 'fluff'):
        for e, f, words in (('break', 'dig', 'break'), ('place', 'dig', 'place'), ('step', 'step', 'footsteps'), ('hit', 'step', 'hit'), ('fall', 'step', None)):
            events.NEW[f'block.bed_{n}.{e}'] = (f'bed_{n}_{f}', events.G if words else None, words)


bed_heard()
