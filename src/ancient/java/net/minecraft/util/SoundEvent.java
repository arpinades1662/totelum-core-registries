//? if <1.9 {
package net.minecraft.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Until 1.9 the sounds were only names, and the game had others: here are those of 1.12.2 and what each one was. */
public class SoundEvent {
    public static final Registry REGISTRY = new Registry();
    private static final String GAME = "ambient.cave.cave=ambient.cave ambient.weather.rain=weather.rain,weather.rain.above ambient.weather.thunder=entity.lightning.thunder creeper.primed=entity.creeper.primed "
            + "fire.fire=block.fire.ambient,block.furnace.fire_crackle fire.ignite=item.flintandsteel.use fireworks.blast=entity.firework.blast "
            + "fireworks.blast_far=entity.firework.blast_far fireworks.largeBlast=entity.firework.large_blast fireworks.largeBlast_far=entity.firework.large_blast_far "
            + "fireworks.launch=entity.firework.launch fireworks.twinkle=entity.firework.twinkle fireworks.twinkle_far=entity.firework.twinkle_far "
            + "game.hostile.die=entity.hostile.death,entity.witch.death game.hostile.hurt=entity.hostile.hurt,entity.witch.hurt game.hostile.hurt.fall.big=entity.hostile.big_fall "
            + "game.hostile.hurt.fall.small=entity.hostile.small_fall game.hostile.swim=entity.hostile.swim game.hostile.swim.splash=entity.hostile.splash "
            + "game.neutral.die=entity.generic.death,entity.squid.death,entity.snowman.death game.neutral.hurt=entity.generic.hurt,entity.squid.hurt,entity.snowman.hurt "
            + "game.neutral.hurt.fall.big=entity.generic.big_fall game.neutral.hurt.fall.small=entity.generic.small_fall game.neutral.swim=entity.generic.swim "
            + "game.neutral.swim.splash=entity.generic.splash game.player.die=entity.player.death "
            + "game.player.hurt=entity.player.hurt,entity.player.hurt_drown,entity.player.hurt_on_fire game.player.hurt.fall.big=entity.player.big_fall "
            + "game.player.hurt.fall.small=entity.player.small_fall game.player.swim=entity.player.swim game.player.swim.splash=entity.player.splash "
            + "game.potion.smash=entity.splash_potion.break game.tnt.primed=entity.tnt.primed gui.button.press=ui.button.click "
            + "item.fireCharge.use=item.firecharge.use,entity.blaze.shoot liquid.lava=block.lava.ambient liquid.lavapop=block.lava.pop liquid.water=block.water.ambient "
            + "minecart.base=entity.minecart.riding minecart.inside=entity.minecart.inside mob.bat.death=entity.bat.death mob.bat.hurt=entity.bat.hurt mob.bat.idle=entity.bat.ambient "
            + "mob.bat.loop=entity.bat.loop mob.bat.takeoff=entity.bat.takeoff mob.blaze.breathe=entity.blaze.ambient mob.blaze.death=entity.blaze.death mob.blaze.hit=entity.blaze.hurt "
            + "mob.cat.hiss=entity.cat.hiss mob.cat.hitt=entity.cat.hurt,entity.cat.death mob.cat.meow=entity.cat.ambient mob.cat.purr=entity.cat.purr "
            + "mob.cat.purreow=entity.cat.purreow mob.chicken.hurt=entity.chicken.hurt,entity.chicken.death mob.chicken.plop=entity.chicken.egg mob.chicken.say=entity.chicken.ambient "
            + "mob.chicken.step=entity.chicken.step mob.cow.hurt=entity.cow.hurt,entity.cow.death mob.cow.say=entity.cow.ambient mob.cow.step=entity.cow.step "
            + "mob.creeper.death=entity.creeper.death mob.creeper.say=entity.creeper.hurt mob.enderdragon.end=entity.enderdragon.death "
            + "mob.enderdragon.growl=entity.enderdragon.growl,entity.enderdragon.ambient mob.enderdragon.hit=entity.enderdragon.hurt mob.enderdragon.wings=entity.enderdragon.flap "
            + "mob.endermen.death=entity.endermen.death mob.endermen.hit=entity.endermen.hurt mob.endermen.idle=entity.endermen.ambient "
            + "mob.endermen.portal=entity.endermen.teleport,item.chorus_fruit.teleport,entity.shulker.teleport mob.endermen.scream=entity.endermen.scream "
            + "mob.endermen.stare=entity.endermen.stare mob.ghast.charge=entity.ghast.warn mob.ghast.death=entity.ghast.death mob.ghast.fireball=entity.ghast.shoot "
            + "mob.ghast.moan=entity.ghast.ambient mob.ghast.scream=entity.ghast.hurt,entity.ghast.scream mob.guardian.attack=entity.guardian.attack "
            + "mob.guardian.curse=entity.elder_guardian.curse mob.guardian.death=entity.guardian.death mob.guardian.elder.death=entity.elder_guardian.death "
            + "mob.guardian.elder.hit=entity.elder_guardian.hurt mob.guardian.elder.idle=entity.elder_guardian.ambient mob.guardian.flop=entity.guardian.flop,entity.elder_guardian.flop "
            + "mob.guardian.hit=entity.guardian.hurt mob.guardian.idle=entity.guardian.ambient mob.guardian.land.death=entity.guardian.death_land,entity.elder_guardian.death_land "
            + "mob.guardian.land.hit=entity.guardian.hurt_land,entity.elder_guardian.hurt_land mob.guardian.land.idle=entity.guardian.ambient_land,entity.elder_guardian.ambient_land "
            + "mob.horse.angry=entity.horse.angry "
            + "mob.horse.armor=entity.horse.armor,item.armor.equip_chain,item.armor.equip_diamond,item.armor.equip_generic,item.armor.equip_gold,item.armor.equip_iron "
            + "mob.horse.breathe=entity.horse.breathe mob.horse.death=entity.horse.death mob.horse.donkey.angry=entity.donkey.angry "
            + "mob.horse.donkey.death=entity.donkey.death,entity.mule.death mob.horse.donkey.hit=entity.donkey.hurt,entity.mule.hurt "
            + "mob.horse.donkey.idle=entity.donkey.ambient,entity.mule.ambient mob.horse.gallop=entity.horse.gallop mob.horse.hit=entity.horse.hurt mob.horse.idle=entity.horse.ambient "
            + "mob.horse.jump=entity.horse.jump mob.horse.land=entity.horse.land "
            + "mob.horse.leather=entity.horse.saddle,entity.pig.saddle,item.armor.equip_leather,item.armor.equip_elytra mob.horse.skeleton.death=entity.skeleton_horse.death "
            + "mob.horse.skeleton.hit=entity.skeleton_horse.hurt mob.horse.skeleton.idle=entity.skeleton_horse.ambient mob.horse.soft=entity.horse.step "
            + "mob.horse.wood=entity.horse.step_wood mob.horse.zombie.death=entity.zombie_horse.death mob.horse.zombie.hit=entity.zombie_horse.hurt "
            + "mob.horse.zombie.idle=entity.zombie_horse.ambient mob.irongolem.death=entity.irongolem.death mob.irongolem.hit=entity.irongolem.hurt "
            + "mob.irongolem.throw=entity.irongolem.attack mob.irongolem.walk=entity.irongolem.step mob.magmacube.big=entity.magmacube.squish mob.magmacube.jump=entity.magmacube.jump "
            + "mob.magmacube.small=entity.small_magmacube.squish mob.pig.death=entity.pig.death mob.pig.say=entity.pig.ambient,entity.pig.hurt mob.pig.step=entity.pig.step "
            + "mob.rabbit.death=entity.rabbit.death mob.rabbit.hop=entity.rabbit.jump mob.rabbit.hurt=entity.rabbit.hurt mob.rabbit.idle=entity.rabbit.ambient "
            + "mob.sheep.say=entity.sheep.ambient,entity.sheep.hurt,entity.sheep.death mob.sheep.shear=entity.sheep.shear,entity.mooshroom.shear mob.sheep.step=entity.sheep.step "
            + "mob.silverfish.hit=entity.silverfish.hurt,entity.endermite.hurt mob.silverfish.kill=entity.silverfish.death,entity.endermite.death "
            + "mob.silverfish.say=entity.silverfish.ambient,entity.endermite.ambient mob.silverfish.step=entity.silverfish.step,entity.endermite.step "
            + "mob.skeleton.death=entity.skeleton.death,entity.stray.death,entity.wither_skeleton.death "
            + "mob.skeleton.hurt=entity.skeleton.hurt,entity.stray.hurt,entity.wither_skeleton.hurt "
            + "mob.skeleton.say=entity.skeleton.ambient,entity.stray.ambient,entity.wither_skeleton.ambient "
            + "mob.skeleton.step=entity.skeleton.step,entity.stray.step,entity.wither_skeleton.step mob.slime.attack=entity.slime.attack "
            + "mob.slime.big=entity.slime.squish,entity.slime.jump,entity.slime.hurt,entity.slime.death,entity.magmacube.hurt,entity.magmacube.death,block.slime.break,block.slime.place "
            + "mob.slime.small=entity.small_slime.squish,entity.small_slime.jump,entity.small_slime.hurt,entity.small_slime.death,entity.small_magmacube.hurt,entity.small_magmacube.death,block.slime.step,block.slime.hit,block.slime.fall "
            + "mob.spider.death=entity.spider.death mob.spider.say=entity.spider.ambient,entity.spider.hurt mob.spider.step=entity.spider.step mob.villager.death=entity.villager.death "
            + "mob.villager.haggle=entity.villager.trading mob.villager.hit=entity.villager.hurt mob.villager.idle=entity.villager.ambient mob.villager.no=entity.villager.no "
            + "mob.villager.yes=entity.villager.yes mob.wither.death=entity.wither.death mob.wither.hurt=entity.wither.hurt mob.wither.idle=entity.wither.ambient "
            + "mob.wither.shoot=entity.wither.shoot mob.wither.spawn=entity.wither.spawn mob.wolf.bark=entity.wolf.ambient mob.wolf.death=entity.wolf.death "
            + "mob.wolf.growl=entity.wolf.growl mob.wolf.howl=entity.wolf.howl mob.wolf.hurt=entity.wolf.hurt mob.wolf.panting=entity.wolf.pant mob.wolf.shake=entity.wolf.shake "
            + "mob.wolf.step=entity.wolf.step mob.wolf.whine=entity.wolf.whine mob.zombie.death=entity.zombie.death,entity.husk.death,entity.zombie_villager.death "
            + "mob.zombie.hurt=entity.zombie.hurt,entity.husk.hurt,entity.zombie_villager.hurt mob.zombie.infect=entity.zombie.infect mob.zombie.metal=entity.zombie.attack_iron_door "
            + "mob.zombie.remedy=entity.zombie_villager.cure mob.zombie.say=entity.zombie.ambient,entity.husk.ambient,entity.zombie_villager.ambient "
            + "mob.zombie.step=entity.zombie.step,entity.husk.step,entity.zombie_villager.step mob.zombie.unfect=entity.zombie_villager.converted "
            + "mob.zombie.wood=entity.zombie.attack_door_wood mob.zombie.woodbreak=entity.zombie.break_door_wood mob.zombiepig.zpig=entity.zombie_pig.ambient "
            + "mob.zombiepig.zpigangry=entity.zombie_pig.angry mob.zombiepig.zpigdeath=entity.zombie_pig.death mob.zombiepig.zpighurt=entity.zombie_pig.hurt music.game=music.game "
            + "music.game.creative=music.creative music.game.end=music.end music.game.end.credits=music.credits music.game.end.dragon=music.dragon music.game.nether=music.nether "
            + "music.menu=music.menu note.bassattack=block.note.bass note.bd=block.note.basedrum note.harp=block.note.harp note.hat=block.note.hat note.pling=block.note.pling "
            + "note.snare=block.note.snare portal.portal=block.portal.ambient portal.travel=block.portal.travel portal.trigger=block.portal.trigger "
            + "random.anvil_break=block.anvil.destroy random.anvil_land=block.anvil.land,block.anvil.place,block.anvil.step,block.anvil.hit,block.anvil.fall "
            + "random.anvil_use=block.anvil.use "
            + "random.bow=entity.arrow.shoot,entity.skeleton.shoot,entity.snowball.throw,entity.egg.throw,entity.enderpearl.throw,entity.experience_bottle.throw,entity.splash_potion.throw,entity.witch.throw,entity.bobber.throw,entity.endereye.launch,entity.snowman.shoot,entity.firework.shoot,block.dispenser.launch "
            + "random.bowhit=entity.arrow.hit random.break=entity.item.break,item.shield.break random.burp=entity.player.burp "
            + "random.chestclosed=block.chest.close,block.enderchest.close random.chestopen=block.chest.open,block.enderchest.open "
            + "random.click=block.lever.click,block.dispenser.dispense,block.dispenser.fail,block.comparator.click,block.stone_button.click_on,block.stone_button.click_off,block.stone_pressureplate.click_on,block.stone_pressureplate.click_off,block.metal_pressureplate.click_on,block.metal_pressureplate.click_off,block.tripwire.click_on,block.tripwire.click_off,block.tripwire.attach "
            + "random.door_close=block.wooden_door.close,block.iron_door.close,block.wooden_trapdoor.close,block.iron_trapdoor.close,block.fence_gate.close,block.chest.locked "
            + "random.door_open=block.wooden_door.open,block.iron_door.open,block.wooden_trapdoor.open,block.iron_trapdoor.open,block.fence_gate.open "
            + "random.drink=entity.generic.drink,entity.witch.drink random.eat=entity.generic.eat,entity.horse.eat random.explode=entity.generic.explode,entity.lightning.impact "
            + "random.fizz=block.fire.extinguish,block.lava.extinguish,entity.generic.extinguish_fire,entity.generic.burn,block.redstone_torch.burnout "
            + "random.levelup=entity.player.levelup random.orb=entity.experience_orb.pickup random.pop=entity.item.pickup random.splash=entity.bobber.splash "
            + "random.successful_hit=entity.arrow.hit_player "
            + "random.wood_click=block.wood_button.click_on,block.wood_button.click_off,block.wood_pressureplate.click_on,block.wood_pressureplate.click_off "
            + "tile.piston.in=block.piston.contract tile.piston.out=block.piston.extend dig.glass=block.glass.break "
            + "dig.stone=block.glass.place,block.metal.break,block.metal.place,block.stone.break,block.stone.place,block.anvil.break "
            + "step.stone=block.glass.step,block.glass.hit,block.glass.fall,block.metal.step,block.metal.hit,block.metal.fall,block.stone.step,block.stone.hit,block.stone.fall "
            + "dig.wood=block.wood.break,block.wood.place,block.ladder.break,block.ladder.place,entity.armorstand.break,entity.armorstand.hit "
            + "step.ladder=block.ladder.step,block.ladder.hit,block.ladder.fall step.wood=block.wood.step,block.wood.hit,block.wood.fall "
            + "step.gravel=block.gravel.step,block.gravel.hit,block.gravel.fall,item.hoe.till dig.grass=block.grass.break,block.grass.place,block.waterlily.place "
            + "dig.cloth=block.cloth.break,block.cloth.place step.cloth=block.cloth.step,block.cloth.hit,block.cloth.fall dig.sand=block.sand.break,block.sand.place "
            + "step.sand=block.sand.step,block.sand.hit,block.sand.fall dig.snow=block.snow.break,block.snow.place step.snow=block.snow.step,block.snow.hit,block.snow.fall "
            + "dig.gravel=block.gravel.break,block.gravel.place step.grass=block.grass.step,block.grass.hit,block.grass.fall records.11=record.11 records.13=record.13 "
            + "records.blocks=record.blocks records.cat=record.cat records.chirp=record.chirp records.far=record.far records.mall=record.mall records.mellohi=record.mellohi "
            + "records.stal=record.stal records.strad=record.strad records.wait=record.wait records.ward=record.ward";

    static {
        for (String line : GAME.split(" ")) {
            int cut = line.indexOf('=');
            String old = line.substring(0, cut);
            //? if =1.7.10 {
            // The fireballs sounded all the same, and there were neither guardians nor rabbits.
            if (old.equals("item.fireCharge.use")) old = "mob.ghast.fireball";
            if (old.startsWith("mob.guardian.") || old.startsWith("mob.rabbit.")) continue;
            //?}
            for (String name : line.substring(cut + 1).split(",")) REGISTRY.add("minecraft:" + name, new SoundEvent(new ResourceLocation(old)));
        }
    }

    private final ResourceLocation name;

    public SoundEvent(ResourceLocation name) {
        this.name = name;
    }

    /** As this version calls it. */
    public ResourceLocation getSoundName() {
        return name;
    }

    /** Its numbers are the same on both sides as long as they have the same mods. */
    public static final class Registry {
        private final Map<String, SoundEvent> byName = new HashMap<>();
        private final Map<SoundEvent, Integer> numbers = new IdentityHashMap<>();
        private final List<SoundEvent> all = new ArrayList<>();

        private Registry() {
        }

        public void add(String id, SoundEvent sound) {
            byName.put(id, sound);
            numbers.put(sound, all.size());
            all.add(sound);
        }

        public SoundEvent getObject(ResourceLocation id) {
            return byName.get(id.toString());
        }

        public int getIDForObject(SoundEvent sound) {
            return numbers.getOrDefault(sound, -1);
        }

        public SoundEvent getObjectById(int number) {
            return number < 0 || number >= all.size() ? null : all.get(number);
        }
    }
}
//?}
