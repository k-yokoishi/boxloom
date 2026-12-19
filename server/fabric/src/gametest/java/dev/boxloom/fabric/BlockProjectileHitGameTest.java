package dev.boxloom.fabric;

import dev.boxloom.server.core.BlockProjectileHitEvent;
import dev.boxloom.server.core.BlockTargetHitEvent;
import dev.boxloom.server.core.BoxloomEventBroker;
import dev.boxloom.server.core.ProjectileBlockEvent;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.time.Duration;
import java.util.List;

import static dev.boxloom.fabric.PlayerBlockActionsGameTest.player;

public class BlockProjectileHitGameTest {
    @GameTest(maxTicks = 30)
    public void reportsStoneAndTargetCollisionsWithExactPosition(GameTestHelper test) throws Exception {
        var stone = new BlockPos(1, 2, 4);
        var target = new BlockPos(3, 2, 4);
        test.setBlock(stone, Blocks.STONE);
        test.setBlock(target, Blocks.TARGET);
        var level = test.getLevel();
        var stonePos = test.absolutePos(stone);
        var targetPos = test.absolutePos(target);
        var shooter = player(test, GameType.SURVIVAL);

        var field = BoxloomMod.class.getDeclaredField("events");
        field.setAccessible(true);
        var broker = (BoxloomEventBroker) field.get(null);
        var cursor = broker.openCursor(null);

        var arrow = new Arrow(EntityTypes.ARROW, level);
        arrow.setOwner(shooter);
        launch(test, arrow, stonePos);
        var snowball = new Snowball(EntityTypes.SNOWBALL, level);
        launch(test, snowball, targetPos);

        test.runAfterDelay(6, () -> {
            var hits = broker.awaitAfter(cursor, Duration.ZERO).stream()
                .filter(ProjectileBlockEvent.class::isInstance)
                .map(ProjectileBlockEvent.class::cast)
                .filter(event -> event.getTarget().getY() == stonePos.getY()
                    && event.getTarget().getZ() == stonePos.getZ()
                    && (event.getTarget().getX() == stonePos.getX() || event.getTarget().getX() == targetPos.getX()))
                .toList();
            var stoneHits = hits.stream().filter(event -> event.getTarget().getX() == stonePos.getX()).toList();
            test.assertValueEqual(stoneHits.stream().map(event -> event.getType()).toList(),
                List.of("block.projectile_hit"), "Stone emits one generic event");
            var stoneHit = (BlockProjectileHitEvent) stoneHits.getFirst();
            test.assertValueEqual(stoneHit.getTarget().getBlock(), "minecraft:stone", "Stone ID");
            test.assertValueEqual(stoneHit.getTarget().getFace(), "north", "Hit face");
            test.assertValueEqual(stoneHit.getDimension(), level.dimension().identifier().toString(), "Dimension");
            test.assertValueEqual(stoneHit.getProjectile(), "minecraft:arrow", "Arrow ID");
            test.assertValueEqual(stoneHit.getProjectileUuid(), arrow.getUUID().toString(), "Arrow UUID");
            test.assertValueEqual(stoneHit.getPlayer().getUuid(), shooter.getUUID().toString(), "Shooter");
            test.assertTrue(Math.abs(stoneHit.getHitX() - (stonePos.getX() + 0.5)) < 0.001, "Exact hit x");
            test.assertTrue(Math.abs(stoneHit.getHitY() - (stonePos.getY() + 0.5)) < 0.001, "Exact hit y");
            test.assertTrue(Math.abs(stoneHit.getHitZ() - stonePos.getZ()) < 0.001, "Exact hit z");

            var targetHits = hits.stream().filter(event -> event.getTarget().getX() == targetPos.getX()).toList();
            test.assertValueEqual(targetHits.stream().map(event -> event.getType()).toList(),
                List.of("block.projectile_hit", "block.target_hit"), "Target emits both events in order");
            var projectileHit = (BlockProjectileHitEvent) targetHits.getFirst();
            test.assertValueEqual(projectileHit.getTarget().getBlock(), "minecraft:target", "Target ID");
            test.assertValueEqual(projectileHit.getProjectile(), "minecraft:snowball", "Snowball ID");
            test.assertValueEqual(projectileHit.getProjectileUuid(), snowball.getUUID().toString(), "Snowball UUID");
            test.assertTrue(projectileHit.getPlayer() == null, "Ownerless projectile");
            var targetHit = (BlockTargetHitEvent) targetHits.getLast();
            test.assertValueEqual(targetHit.getPower(), 15, "Target score stays available");
            test.succeed();
        });
    }

    private static void launch(GameTestHelper test, Projectile projectile, BlockPos block) {
        projectile.setPos(block.getX() + 0.5, block.getY() + 0.5, block.getZ() - 1.5);
        projectile.setNoGravity(true);
        projectile.setDeltaMovement(0, 0, 2);
        test.getLevel().addFreshEntity(projectile);
    }
}
