package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Uncommon Skill: gain Block and collide Flame with Frost to guarantee Steam Meltdown.
 */
public class MistVeilCard extends AbstractSrCard {
    public static final String ID = "sr_sts:MistVeil";

    public MistVeilCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new MistVeilCard();
    }
}
