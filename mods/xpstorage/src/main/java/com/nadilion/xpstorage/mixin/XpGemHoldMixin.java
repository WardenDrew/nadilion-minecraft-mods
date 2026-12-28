package com.nadilion.xpstorage.mixin;

import com.nadilion.xpstorage.item.XpGemHold;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Player.class)
abstract class XpGemHoldMixin implements XpGemHold.Access {
    @Unique
    private XpGemHold ndln_xpstorage$xpGemHold;

    @Override
    public XpGemHold ndln_xpstorage$getXpGemHold() {
        if (ndln_xpstorage$xpGemHold == null) {
            ndln_xpstorage$xpGemHold = new XpGemHold();
        }
        return ndln_xpstorage$xpGemHold;
    }
}
