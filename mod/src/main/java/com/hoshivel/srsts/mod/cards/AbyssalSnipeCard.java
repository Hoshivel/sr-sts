package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Dark Shadow Uncommon Attack: carves a Chasm (-1) ahead of target, deals damage, and Rift-pushes them in.
 */
public class AbyssalSnipeCard extends AbstractSrCard {
    public static final String ID = "sr_sts:AbyssalSnipe";

    public AbyssalSnipeCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new AbyssalSnipeCard();
    }
}
