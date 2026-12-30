package dev.boxloom.fabric;

import dev.boxloom.server.core.BlockTargetHitEvent;
import dev.boxloom.server.core.BoxloomEventBroker;
import dev.boxloom.server.core.EventCursor;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.time.Duration;
import java.util.List;

import static dev.boxloom.fabric.PlayerBlockActionsGameTest.player;

public class BlockTargetHitGameTest {
    private static final BlockPos TARGET = new BlockPos(1, 2, 4);

    @GameTest(maxTicks = 40)
    public void emitsEachActualHitWithVanillaStrengthAndShooter(GameTestHelper test) throws Exception {
        test.setBlock(TARGET, Blocks.TARGET);
        var level = test.getLevel();
        var pos = test.absolutePos(TARGET);
        var shooter = player(test, GameType.SURVIVAL);

        // Read the same broker that the HTTP event stream uses.
        var field = BoxloomMod.class.getDeclaredField("events");
        field.setAccessible(true);
        var broker = (BoxloomEventBroker) field.get(null);
        var cursor = broker.openCursor(null);

        var arrow = new Arrow(EntityTypes.ARROW, level);
        arrow.setOwner(shooter);
        var initial = level.getBlockState(pos);
        initial.onProjectileHit(level, initial,
            new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ()), Direction.NORTH, pos, false),
            arrow);
        test.assertValueEqual(level.getBlockState(pos).getValue(BlockStateProperties.POWER), 15, "Center hit powers target");

        var powered = level.getBlockState(pos);
        var ownerlessArrow = new Arrow(EntityTypes.ARROW, level);
        powered.onProjectileHit(level, powered,
            new BlockHitResult(new Vec3(pos.getX() + 0.03, pos.getY() + 0.5, pos.getZ()), Direction.NORTH, pos, false),
            ownerlessArrow);
        test.assertValueEqual(level.getBlockState(pos).getValue(BlockStateProperties.POWER), 15, "Vanilla retains active pulse");

        var hits = hits(broker, cursor, pos);
        test.assertValueEqual(hits.size(), 2, "One event per projectile hit");
        var center = hits.get(0);
        test.assertValueEqual(center.getType(), "block.target_hit", "Event name");
        test.assertValueEqual(center.getDimension(), level.dimension().identifier().toString(), "Dimension");
        test.assertValueEqual(center.getTarget().getBlock(), "minecraft:target", "Block ID");
        test.assertValueEqual(center.getTarget().getFace(), "north", "Hit face");
        test.assertValueEqual(center.getProjectile(), "minecraft:arrow", "Projectile ID");
        test.assertValueEqual(center.getPower(), 15, "Center score");
        test.assertValueEqual(center.getPreviousPower(), 0, "Initial power");
        test.assertValueEqual(center.getPlayer().getUuid(), shooter.getUUID().toString(), "Shooter");
        var edge = hits.get(1);
        test.assertValueEqual(edge.getPower(), 1, "Edge score calculated during active pulse");
        test.assertValueEqual(edge.getPreviousPower(), 15, "Previous pulse power");
        test.assertTrue(edge.getPlayer() == null, "Ownerless projectile has no player");

        test.runAfterDelay(22, () -> {
            test.assertValueEqual(level.getBlockState(pos).getValue(BlockStateProperties.POWER), 0, "Native pulse expires");
            test.assertValueEqual(hits(broker, cursor, pos).size(), 2, "Power expiration emits no hit");
            test.succeed();
        });
    }

    private static List<BlockTargetHitEvent> hits(BoxloomEventBroker broker, EventCursor cursor, BlockPos pos) {
        return broker.awaitAfter(cursor, Duration.ZERO).stream()
            .filter(BlockTargetHitEvent.class::isInstance)
            .map(BlockTargetHitEvent.class::cast)
            .filter(event -> event.getTarget().getX() == pos.getX()
                && event.getTarget().getY() == pos.getY()
                && event.getTarget().getZ() == pos.getZ())
            .toList();
    }
}
