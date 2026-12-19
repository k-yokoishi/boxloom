from boxloom import events, watch_event


with watch_event(events.BLOCK_PROJECTILE_HIT) as hits:
    for hit in hits:
        shooter = hit.player.username if hit.player is not None else hit.projectile
        print(f"{shooter}: {hit.projectile} hit {hit.block} at {hit.hit_position}")
