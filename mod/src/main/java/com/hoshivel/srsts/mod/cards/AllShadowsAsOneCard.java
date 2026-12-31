package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Dark Shadow Rare Attack: deals AoE damage and Rift-pushes all enemies outward toward walls, vines, or edges.
 */
public class AllShadowsAsOneCard extends AbstractSrCard {
    public static final String ID = "sr_sts:AllShadowsAsOne";

    public AllShadowsAsOneCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new AllShadowsAsOneCard();
    }
}
