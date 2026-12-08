package team.laniakea.zazoomlenie.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {
    @Accessor(value = "xpos", remap = false)
    double zazoomlenie$getXpos();

    @Accessor(value = "ypos", remap = false)
    double zazoomlenie$getYpos();
}
