"""Static regression checks; this module is checked but never executed."""

from typing import Literal, Optional

from typing_extensions import assert_type

from boxloom import (
    BoxloomClient,
    ChatEvent,
    Event,
    EventStream,
    EventSubscription,
    EventType,
    PlayerDeathEvent,
    PlayerSwingEvent,
    BlockAttackEvent,
    BlockProjectileHitEvent,
    BlockTargetHitEvent,
    Player,
    BlockUseEvent,
    ItemUseEvent,
    events,
    watch_chat,
    watch_event,
    subscribe_event,
)


def check_top_level() -> None:
    assert_type(watch_event(), EventStream[Event])
    assert_type(watch_event(None), EventStream[Event])
    assert_type(watch_event("chat.message"), EventStream[ChatEvent])
    assert_type(watch_event("player.death"), EventStream[PlayerDeathEvent])
    assert_type(watch_event("player.swing"), EventStream[PlayerSwingEvent])
    assert_type(watch_event("block.attack"), EventStream[BlockAttackEvent])
    assert_type(watch_event("block.use"), EventStream[BlockUseEvent])
    assert_type(watch_event("item.use"), EventStream[ItemUseEvent])
    assert_type(watch_event("block.target_hit"), EventStream[BlockTargetHitEvent])
    assert_type(watch_event("block.projectile_hit"), EventStream[BlockProjectileHitEvent])
    with watch_event("player.death") as deaths:
        assert_type(next(deaths), PlayerDeathEvent)
        for death in deaths:
            assert_type(death.position.x, float)
            assert_type(death.type, Literal["player.death"])
    with watch_event(event_type="chat.message") as chats:
        assert_type(next(chats), ChatEvent)
    with watch_chat() as legacy_chats:
        assert_type(next(legacy_chats), ChatEvent)


def check_client(client: BoxloomClient, kind: Optional[EventType]) -> None:
    assert_type(client.watch_event(), EventStream[Event])
    assert_type(client.watch_event(kind), EventStream[Event])
    assert_type(watch_event(kind), EventStream[Event])
    assert_type(client.watch_event("chat.message"), EventStream[ChatEvent])
    assert_type(client.watch_event("player.death"), EventStream[PlayerDeathEvent])
    assert_type(client.watch_event("player.swing"), EventStream[PlayerSwingEvent])
    assert_type(client.watch_event("block.attack"), EventStream[BlockAttackEvent])
    assert_type(client.watch_event("block.use"), EventStream[BlockUseEvent])
    assert_type(client.watch_event("item.use"), EventStream[ItemUseEvent])
    assert_type(client.watch_event("block.target_hit"), EventStream[BlockTargetHitEvent])
    assert_type(client.watch_event("block.projectile_hit"), EventStream[BlockProjectileHitEvent])
    with client.watch_event(event_type="player.death") as deaths:
        assert_type(next(deaths), PlayerDeathEvent)
    with client.watch_chat() as chats:
        assert_type(next(chats), ChatEvent)


def check_constant_filters(client: BoxloomClient) -> None:
    assert_type(events.CHAT_MESSAGE, Literal["chat.message"])
    assert_type(events.PLAYER_DEATH, Literal["player.death"])
    assert_type(events.PLAYER_SWING, Literal["player.swing"])
    assert_type(events.BLOCK_ATTACK, Literal["block.attack"])
    assert_type(events.BLOCK_USE, Literal["block.use"])
    assert_type(events.ITEM_USE, Literal["item.use"])
    assert_type(events.BLOCK_TARGET_HIT, Literal["block.target_hit"])
    assert_type(events.BLOCK_PROJECTILE_HIT, Literal["block.projectile_hit"])
    assert_type(watch_event(events.CHAT_MESSAGE), EventStream[ChatEvent])
    assert_type(watch_event(events.PLAYER_DEATH), EventStream[PlayerDeathEvent])
    assert_type(watch_event(events.PLAYER_SWING), EventStream[PlayerSwingEvent])
    assert_type(watch_event(events.BLOCK_ATTACK), EventStream[BlockAttackEvent])
    assert_type(watch_event(events.BLOCK_USE), EventStream[BlockUseEvent])
    assert_type(watch_event(events.ITEM_USE), EventStream[ItemUseEvent])
    assert_type(watch_event(events.BLOCK_TARGET_HIT), EventStream[BlockTargetHitEvent])
    assert_type(watch_event(events.BLOCK_PROJECTILE_HIT), EventStream[BlockProjectileHitEvent])
    assert_type(client.watch_event(events.CHAT_MESSAGE), EventStream[ChatEvent])
    assert_type(client.watch_event(events.PLAYER_DEATH), EventStream[PlayerDeathEvent])
    assert_type(client.watch_event(events.PLAYER_SWING), EventStream[PlayerSwingEvent])
    assert_type(client.watch_event(events.BLOCK_ATTACK), EventStream[BlockAttackEvent])
    assert_type(client.watch_event(events.BLOCK_USE), EventStream[BlockUseEvent])
    assert_type(client.watch_event(events.ITEM_USE), EventStream[ItemUseEvent])
    assert_type(client.watch_event(events.BLOCK_TARGET_HIT), EventStream[BlockTargetHitEvent])
    assert_type(client.watch_event(events.BLOCK_PROJECTILE_HIT), EventStream[BlockProjectileHitEvent])


def check_type_discriminator(event: Event) -> None:
    if event.type == events.PLAYER_DEATH:
        assert_type(event, PlayerDeathEvent)
        assert_type(event.dimension, str)
        assert_type(event.position.x, float)
    elif event.type == events.CHAT_MESSAGE:
        assert_type(event, ChatEvent)
        assert_type(event.message, str)
        event.position.x  # type: ignore[attr-defined]
    elif event.type == events.PLAYER_SWING:
        assert_type(event, PlayerSwingEvent)
        assert_type(event.item, Optional[str])
        assert_type(event.hand, Literal["main_hand", "off_hand"])
    elif event.type == events.BLOCK_ATTACK:
        assert_type(event, BlockAttackEvent)
        assert_type(event.block_position.x, int)
    elif event.type == events.BLOCK_USE:
        assert_type(event, BlockUseEvent)
        assert_type(event.block, str)
    elif event.type == events.BLOCK_TARGET_HIT:
        assert_type(event, BlockTargetHitEvent)
        assert_type(event.power, int)
        assert_type(event.previous_power, int)
        assert_type(event.block_position.x, int)
        assert_type(event.player, Optional[Player])
    elif event.type == events.BLOCK_PROJECTILE_HIT:
        assert_type(event, BlockProjectileHitEvent)
        assert_type(event.hit_position.x, float)
        assert_type(event.projectile_uuid, str)
        assert_type(event.player, Optional[Player])
    else:
        assert_type(event, ItemUseEvent)
        assert_type(event.item, Optional[str])


def check_invalid_usage(client: BoxloomClient) -> None:
    # Unused-ignore checks fail if these calls ever stop producing type errors.
    watch_event("player.deth")  # type: ignore[call-overload]
    client.watch_event("player.deth")  # type: ignore[call-overload]
    with watch_event("chat.message") as chats:
        next(chats).position.x  # type: ignore[attr-defined]
    with watch_event() as events:
        event = next(events)
        event.type = "player.death"  # type: ignore[misc]


def check_subscriptions(client: BoxloomClient, kind: Optional[EventType]) -> None:
    def on_death(event: PlayerDeathEvent) -> None:
        assert_type(event.position.x, float)

    def on_chat(event: ChatEvent) -> None:
        assert_type(event.message, str)

    def on_player_swing(event: PlayerSwingEvent) -> None:
        assert_type(event.item, Optional[str])

    def on_block_attack(event: BlockAttackEvent) -> None:
        assert_type(event.item, Optional[str])

    def on_block_use(event: BlockUseEvent) -> None:
        assert_type(event.item, Optional[str])

    def on_item_use(event: ItemUseEvent) -> None:
        assert_type(event.item, Optional[str])

    def on_target_hit(event: BlockTargetHitEvent) -> None:
        assert_type(event.power, int)

    def on_projectile_hit(event: BlockProjectileHitEvent) -> None:
        assert_type(event.hit_position.x, float)

    def on_any(event: Event) -> None:
        check_type_discriminator(event)

    assert_type(subscribe_event("player.death", callback=on_death), EventSubscription)
    assert_type(subscribe_event("chat.message", callback=on_chat), EventSubscription)
    assert_type(subscribe_event(callback=on_any), EventSubscription)
    assert_type(client.subscribe_event("player.death", callback=on_death), EventSubscription)
    assert_type(client.subscribe_event("chat.message", callback=on_chat), EventSubscription)
    assert_type(subscribe_event(events.CHAT_MESSAGE, callback=on_chat), EventSubscription)
    assert_type(client.subscribe_event(events.CHAT_MESSAGE, callback=on_chat), EventSubscription)
    assert_type(subscribe_event(events.PLAYER_DEATH, callback=on_death), EventSubscription)
    assert_type(client.subscribe_event(events.PLAYER_DEATH, callback=on_death), EventSubscription)
    assert_type(subscribe_event(events.PLAYER_SWING, callback=on_player_swing), EventSubscription)
    assert_type(client.subscribe_event(events.PLAYER_SWING, callback=on_player_swing), EventSubscription)
    assert_type(subscribe_event(events.BLOCK_ATTACK, callback=on_block_attack), EventSubscription)
    assert_type(client.subscribe_event(events.BLOCK_ATTACK, callback=on_block_attack), EventSubscription)
    assert_type(subscribe_event(events.BLOCK_USE, callback=on_block_use), EventSubscription)
    assert_type(client.subscribe_event(events.BLOCK_USE, callback=on_block_use), EventSubscription)
    assert_type(subscribe_event(events.ITEM_USE, callback=on_item_use), EventSubscription)
    assert_type(client.subscribe_event(events.ITEM_USE, callback=on_item_use), EventSubscription)
    assert_type(subscribe_event(events.BLOCK_TARGET_HIT, callback=on_target_hit), EventSubscription)
    assert_type(client.subscribe_event("block.target_hit", callback=on_target_hit), EventSubscription)
    assert_type(subscribe_event(events.BLOCK_PROJECTILE_HIT, callback=on_projectile_hit), EventSubscription)
    assert_type(client.subscribe_event("block.projectile_hit", callback=on_projectile_hit), EventSubscription)
    assert_type(client.subscribe_event(kind, callback=on_any), EventSubscription)
    assert_type(subscribe_event("player.swing", callback=on_player_swing), EventSubscription)
    assert_type(client.subscribe_event("player.swing", callback=on_player_swing), EventSubscription)
    assert_type(subscribe_event("block.attack", callback=on_block_attack), EventSubscription)
    assert_type(client.subscribe_event("block.attack", callback=on_block_attack), EventSubscription)
    assert_type(subscribe_event("block.use", callback=on_block_use), EventSubscription)
    assert_type(client.subscribe_event("block.use", callback=on_block_use), EventSubscription)
    assert_type(subscribe_event("item.use", callback=on_item_use), EventSubscription)
    assert_type(client.subscribe_event("item.use", callback=on_item_use), EventSubscription)
    subscribe_event("player.deth", callback=on_any)  # type: ignore[call-overload]
    subscribe_event("player.swing", callback=on_death)  # type: ignore[call-overload]
    subscribe_event("chat.message", callback=on_death)  # type: ignore[call-overload]
    subscribe_event(events.CHAT_MESSAGE, callback=on_death)  # type: ignore[arg-type]
    client.subscribe_event(events.PLAYER_DEATH, callback=on_chat)  # type: ignore[arg-type]
    client.subscribe_event(callback=on_death)  # type: ignore[arg-type]

    async def async_callback(event: PlayerDeathEvent) -> None:
        pass

    subscribe_event("player.death", callback=async_callback)  # type: ignore[call-overload]
