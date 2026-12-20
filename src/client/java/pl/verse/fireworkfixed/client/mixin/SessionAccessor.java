package pl.verse.fireworkfixed.client.mixin;

import net.minecraft.client.User;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.UUID;

@Mixin(User.class)
public interface SessionAccessor {
    @Accessor("accessToken")
    String getAccessToken();

    @Accessor("uuid")
    UUID getUuid();
}