# «Under the bed»: which file each sound of the chapter is (they are made in bed_sounds.py). Run from bed_data.py, before sounds.json is written.
def bed_heard():
    many = {'breath_in': 2, 'breath_out': 2, 'floorboard': 2, 'clock': 2, 'brick_on': 2, 'brick_off': 2, 'domino': 3, 'paper': 2, 'cloth': 2, 'marble': 3, 'squirt': 2, 'soldier_step': 3, 'soldier_shot': 2, 'crayon': 4,
            'giggle': 2, 'dust_hop': 3, 'dust_hurt': 2, 'sock_slide': 2, 'broken_step': 2, 'branch_scratch': 3}
    for n in ('crawl stir dawn lamp_on child_cries door_opens door_creaks door_shuts breath_in breath_out sigh floorboard car clock air_evening air_night lullaby lullaby_sour wind_up pick put mend mended brick_on '
              'brick_off domino paper cloth bundle gift badge torch_on torch_off torch_dying yoyo sling_pull sling_shot marble squirt splash top_spin top_fall plane car_wind car_go bear soldier_step soldier_shot '
              'soldier_down captain train_go train_whistle crayon rub giggle hole_opens hole_shuts friend_rises friend_wet dust_hop dust_hurt dust_gone dust_merge sock_slide sock_bite sock_sleep sock_hurt '
              'broken_step broken_stab broken_falls branch_scratch branch_grab branch_burns').split():
        SOUNDS['bed.' + n] = ([f'bed_{n}{i + 1}' for i in range(many[n])] if n in many else ['bed_' + n], n in ('air_evening', 'air_night', 'lullaby', 'lullaby_sour'))
    # pain and death have words of their own, though for now they are heard as something else is
    for n, of in (('bear_hurt', 'bear'), ('bear_gone', 'cloth'), ('soldier_hurt', 'soldier_step'), ('friend_hurt', 'paper'), ('friend_gone', 'paper'), ('sock_no', 'sock_hurt'), ('sock_gone', 'sock_hurt'), ('broken_hurt', 'soldier_step')):
        SOUNDS['bed.' + n] = SOUNDS['bed.' + of]


bed_heard()
