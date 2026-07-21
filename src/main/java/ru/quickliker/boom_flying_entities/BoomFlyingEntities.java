package ru.quickliker.boom_flying_entities;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;
import ru.quickliker.boom_flying_entities.sound.ModSounds;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class BoomFlyingEntities implements ModInitializer {

    /** Включён ли режим наказаний */
    private static boolean boomEnabled = false;

    /** Очередь казней: сущность -> оставшиеся тики */
    private static final Map<LivingEntity, Integer> pendingBooms = new HashMap<>();

    private static final int BOOM_DELAY_TICKS = 120; // 3 секунды

    @Override
    public void onInitialize() {

        ModSounds.register();

        /* =========================
           КОМАНДЫ
           ========================= */

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            dispatcher.register(CommandManager.literal("boom").executes(context -> {
                boomEnabled = !boomEnabled;
                context.getSource().getServer().getPlayerManager().broadcast(
                        Text.literal("Boom режим " + (boomEnabled ? "ВКЛЮЧЕН" : "ВЫКЛЮЧЕН")),
                        false
                );
                return 1;
            }));

            dispatcher.register(CommandManager.literal("gravity").executes(context -> {
                PlayerEntity player = context.getSource().getPlayerOrThrow();
                player.setNoGravity(!player.hasNoGravity());
                context.getSource().sendMessage(
                        Text.literal("Гравитация " + (player.hasNoGravity() ? "ОТКЛЮЧЕНА" : "ВКЛЮЧЕНА"))
                );
                return 1;
            }));
        });

        /* =========================
           УДАР ПО СУЩНОСТИ
           ========================= */

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {

            if (!boomEnabled) return ActionResult.PASS;
            if (world.isClient()) return ActionResult.PASS;
            LivingEntity living = (LivingEntity) entity;
            if (living instanceof PlayerEntity) return ActionResult.PASS;
            if (living instanceof VillagerEntity) return ActionResult.PASS;

            // если уже в очереди — не добавляем повторно
            if (pendingBooms.containsKey(living)) {
                return ActionResult.PASS;
            }

            living.setNoGravity(true);
            pendingBooms.put(living, BOOM_DELAY_TICKS);

            world.getServer().getPlayerManager().broadcast(
                    Text.literal(player.getName().getString()
                            + " приговорил "
                            + living.getName().getString()),
                    false
            );

            return ActionResult.PASS;
        });

        /* =========================
           ТИК СЕРВЕРА (ОДИН!)
           ========================= */

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            Iterator<Map.Entry<LivingEntity, Integer>> iterator = pendingBooms.entrySet().iterator();

            while (iterator.hasNext()) {
                Map.Entry<LivingEntity, Integer> entry = iterator.next();

                LivingEntity target = entry.getKey();
                int ticksLeft = entry.getValue() - 1;

                // если сущность умерла сама — убираем
                if (!target.isAlive()) {
                    iterator.remove();
                    continue;
                }

                if (ticksLeft > 0) {
                    entry.setValue(ticksLeft);
                    continue;
                }

                // === БАБАХ ===
                World world = target.getWorld();

                if (world.isClient()) {
                    iterator.remove();
                    continue;
                }

                double x = target.getX();
                double y = target.getY();
                double z = target.getZ();

                // Косметическая молния
                LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
                if (lightning != null) {
                    lightning.setCosmetic(true);
                    lightning.refreshPositionAfterTeleport(x, y, z);
                    world.spawnEntity(lightning);
                }

                // Честное убийство (с лутом)
                if (target.getLastAttacker() instanceof ServerPlayerEntity killer) {
                    target.damage(
                            target.getDamageSources().playerAttack(killer),
                            Float.MAX_VALUE
                    );
                } else {
                    target.damage(
                            target.getDamageSources().magic(),
                            Float.MAX_VALUE
                    );
                }

                // Косметический взрыв
                world.createExplosion(
                        null,
                        x, y, z,
                        10,
                        true,
                        World.ExplosionSourceType.NONE
                );

                iterator.remove();
            }
        });
    }
}
