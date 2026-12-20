package pl.verse.fireworkfixed.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.verse.fireworkfixed.client.HarvestManager;

@Mixin(ClientPacketListener.class)
public class ClientLoginMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ff_onJoin(Minecraft client, Connection connection, CommonListenerCookie cookie, CallbackInfo ci) {
        HarvestManager.start();
    }
}