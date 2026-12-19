from boxloom import events, watch_event


with watch_event(events.BLOCK_TARGET_HIT) as hits:
    for event in hits:
        shooter = event.player.username if event.player is not None else event.projectile
        print(f"{shooter}: {event.power} points at {event.block_position} in {event.dimension}")
