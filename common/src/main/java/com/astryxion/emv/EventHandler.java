package com.astryxion.emv;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class EventHandler {
    private static final double CLUSTER_RADIUS = 16.0;
    private static final Map<SpawnGroupData, Integer> PACK_VARIANTS = new IdentityHashMap<>();

    public static final class VariantGroupData implements SpawnGroupData {
        public final int variant;

        public VariantGroupData(int variant) {
            this.variant = variant;
        }
    }

    public static class VariantAgeableGroupData extends AgeableMob.AgeableMobGroupData {
        public final int variant;

        public VariantAgeableGroupData(int variant) {
            super(true);
            this.variant = variant;
        }
    }

    public record Rule(VariantId id, int bound) {}

    public static Rule ruleFor(Entity entity) {
        if (entity instanceof Chicken) {
            return new Rule(VariantId.CHICKEN, 8);
        }
        if (entity instanceof Cow) {
            return new Rule(VariantId.COW, 10);
        }
        if (entity instanceof Cat) {
            return new Rule(VariantId.CAT, 6);
        }
        if (entity instanceof Pig) {
            return new Rule(VariantId.PIG, 6);
        }
        if (entity instanceof Sheep) {
            return new Rule(VariantId.SHEEP, 7);
        }
        if (entity instanceof Wolf) {
            return new Rule(VariantId.WOLF, 7);
        }
        if (entity instanceof Skeleton) {
            return new Rule(VariantId.SKELETON, 5);
        }
        if (entity instanceof Spider spider && !(spider instanceof CaveSpider)) {
            return new Rule(VariantId.SPIDER, 5);
        }
        if (entity instanceof Zombie zombie && !(zombie instanceof Husk)) {
            return new Rule(VariantId.ZOMBIE, 9);
        }
        return null;
    }

    public static boolean usesSharedAgeableGroup(Entity entity) {
        return entity instanceof Chicken
            || entity instanceof Cow
            || entity instanceof Cat
            || entity instanceof Pig
            || entity instanceof Sheep;
    }

    public static void onEntityLoad(Entity entity) {
        Rule rule = ruleFor(entity);
        if (rule == null || Registration.has(entity, rule.id())) {
            return;
        }

        if (Config.spawnUsesClientToggles() && !Config.enabled(rule.id())) {
            Registration.set(entity, rule.id(), 0);
            return;
        }

        Registration.set(entity, rule.id(), pickSpawnVariant(entity, rule));
    }

    public static SpawnGroupData onFinalizeSpawn(Mob mob, SpawnGroupData groupData) {
        if (mob.level().isClientSide()) {
            return groupData;
        }

        Rule rule = ruleFor(mob);
        if (rule == null || Registration.has(mob, rule.id())) {
            return groupData;
        }

        if (Config.spawnUsesClientToggles()) {
            if (!Config.enabled(rule.id())) {
                Registration.set(mob, rule.id(), 0);
                return groupData;
            }
            if (!Config.isUniform() || !usesSharedAgeableGroup(mob)) {
                return groupData;
            }
            if (groupData instanceof VariantAgeableGroupData pack) {
                Registration.set(mob, rule.id(), pack.variant);
                return groupData;
            }
            if (groupData == null) {
                int variant = mob.getRandom().nextInt(rule.bound());
                Registration.set(mob, rule.id(), variant);
                return new VariantAgeableGroupData(variant);
            }
            return groupData;
        }

        if (!Config.isUniform()) {
            return groupData;
        }

        if (groupData instanceof VariantGroupData pack) {
            Registration.set(mob, rule.id(), pack.variant);
            return groupData;
        }

        if (groupData != null) {
            Integer packVariant = PACK_VARIANTS.get(groupData);
            if (packVariant != null) {
                Registration.set(mob, rule.id(), packVariant);
                return groupData;
            }
        }

        int variant = mob.getRandom().nextInt(rule.bound());
        Registration.set(mob, rule.id(), variant);
        if (groupData == null) {
            return new VariantGroupData(variant);
        }

        PACK_VARIANTS.put(groupData, variant);
        return groupData;
    }

    public static SpawnGroupData consumeNeoForgeSpawnData(Mob mob, SpawnGroupData groupData) {
        if (!Config.spawnUsesClientToggles()) {
            return groupData;
        }
        Rule rule = ruleFor(mob);
        if (rule == null || mob.level().isClientSide()) {
            return groupData;
        }
        if (!Config.enabled(rule.id())) {
            setIfAbsent(mob, rule, 0);
            return groupData;
        }
        if (!Config.isUniform() || !usesSharedAgeableGroup(mob)) {
            return groupData;
        }
        if (groupData instanceof VariantAgeableGroupData pack) {
            setIfAbsent(mob, rule, pack.variant);
            return groupData;
        }
        if (groupData == null) {
            int variant = mob.getRandom().nextInt(rule.bound());
            setIfAbsent(mob, rule, variant);
            return new VariantAgeableGroupData(variant);
        }
        return groupData;
    }

    public static void onBabySpawn(AgeableMob child, Mob parentA, Mob parentB) {
        if (child == null) {
            return;
        }

        Rule rule = ruleFor(child);
        if (rule == null || child.level().isClientSide() || Registration.has(child, rule.id())) {
            return;
        }

        if (Config.spawnUsesClientToggles() && !Config.enabled(rule.id())) {
            Registration.set(child, rule.id(), 0);
            return;
        }

        Registration.set(child, rule.id(), breedVariant(parentA, parentB, rule));
    }

    public static void endServerTick() {
        PACK_VARIANTS.clear();
        Config.reloadCommonIfChanged();
    }

    private static void setIfAbsent(Entity entity, Rule rule, int variant) {
        if (!Registration.has(entity, rule.id())) {
            Registration.set(entity, rule.id(), variant);
        }
    }

    public static int pickSpawnVariant(Entity entity, Rule rule) {
        if (Config.isUniform()) {
            Integer nearby = findNearbyVariant(entity, rule.id());
            if (nearby != null) {
                return nearby;
            }
        }
        return entity.getRandom().nextInt(rule.bound());
    }

    private static int breedVariant(Mob parentA, Mob parentB, Rule rule) {
        if (Config.isUniform()) {
            boolean hasA = Registration.has(parentA, rule.id());
            boolean hasB = Registration.has(parentB, rule.id());
            if (hasA && hasB) {
                int a = Registration.get(parentA, rule.id());
                int b = Registration.get(parentB, rule.id());
                return a == b || parentA.getRandom().nextBoolean() ? a : b;
            }
            if (hasA) {
                return Registration.get(parentA, rule.id());
            }
            if (hasB) {
                return Registration.get(parentB, rule.id());
            }
        }
        return parentA.getRandom().nextInt(rule.bound());
    }

    private static Integer findNearbyVariant(Entity entity, VariantId id) {
        if (!(entity.level() instanceof Level level)) {
            return null;
        }

        AABB box = entity.getBoundingBox().inflate(CLUSTER_RADIUS);
        List<Entity> nearby = level.getEntities(
            entity,
            box,
            other -> other.getType() == entity.getType() && Registration.has(other, id)
        );
        if (nearby.isEmpty()) {
            return null;
        }

        Entity closest = nearby.getFirst();
        double best = entity.distanceToSqr(closest);
        for (int i = 1; i < nearby.size(); i++) {
            Entity other = nearby.get(i);
            double distance = entity.distanceToSqr(other);
            if (distance < best) {
                best = distance;
                closest = other;
            }
        }
        return Registration.get(closest, id);
    }
}
