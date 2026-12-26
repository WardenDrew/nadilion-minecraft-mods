package com.haskellfam.mixin;

import com.haskellfam.item.XpGemHold;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Player.class)
abstract class XpGemHoldMixin implements XpGemHold.Access {
    @Unique
    private XpGemHold haskellfam$xpGemHold;

    @Override
    public XpGemHold haskellfam$getXpGemHold() {
        if (haskellfam$xpGemHold == null) {
            haskellfam$xpGemHold = new XpGemHold();
        }
        return haskellfam$xpGemHold;
    }
}
