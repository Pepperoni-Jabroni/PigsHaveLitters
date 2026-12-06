package pepjebs.pigs_have_litters.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import pepjebs.pigs_have_litters.PigsHaveLittersMod;

import java.util.Random;

@Mixin(Pig.class)
public abstract class PigsHaveLittersMixin extends Animal {

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal other) {
        super.spawnChildFromBreeding(level, other);
        for (int i = 0; i < getPigletSpawnCount(); i++) {
            AgeableMob piglet = this.getBreedOffspring(level, other);
            if (piglet == null) return;
            piglet.setBaby(true);
            piglet.snapTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
            level.addFreshEntityWithPassengers(piglet);
        }
    }

    @Shadow @Nullable @Override
    public Pig getBreedOffspring(ServerLevel level, AgeableMob partner) { return null; }

    @Unique
    private int getPigletSpawnCount() {
        // Formatted "Probability:Count,..."
        String litterSizing = PigsHaveLittersMod.DEFAULT_LITTER_CHANCES;
        if (PigsHaveLittersMod.CONFIG != null) {
            litterSizing = PigsHaveLittersMod.CONFIG.litterSizingChances;
        }
        var confs = litterSizing.split(",");
        int currentSum = 0;
        Random random = new Random();
        float selection = random.nextFloat();
        for (var c : confs) {
            var entry = c.split(":");
            if (entry.length != 2) continue;
            int chances = Integer.parseInt(entry[0]);
            int pigletCount = Integer.parseInt(entry[1]) - 1;
            if (selection <= (chances / 100.0f) + (currentSum / 100.0f)) {
                return pigletCount;
            }
            currentSum += chances;
        }
        return 0;
    }

    // Dummy methods below
    protected PigsHaveLittersMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

}
