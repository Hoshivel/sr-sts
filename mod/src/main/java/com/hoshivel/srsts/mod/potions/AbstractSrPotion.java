package com.hoshivel.srsts.mod.potions;

import basemod.abstracts.CustomPotion;
import com.hoshivel.srsts.core.SrPotionCatalog;
import com.hoshivel.srsts.core.TerrainBattlefield;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.mod.SrStsMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Shared CustomPotion base class bridging the 3 Shattered Realms elemental potions
 * to {@link SrPotionCatalog} and {@link TerrainBattlefield}.
 */
public abstract class AbstractSrPotion extends CustomPotion {
    protected AbstractSrPotion(String potionId, PotionSize size, PotionColor color) {
        super(
                resolveName(potionId),
                potionId,
                mapRarity(SrPotionCatalog.getPotion(potionId).getRarity()),
                size,
                color
        );
        SrPotionCatalog.PotionDefinition def = SrPotionCatalog.getPotion(potionId);
        this.isThrown = def.isTargetRequired();
        this.targetRequired = def.isTargetRequired();
        initializeData();
    }

    private static String resolveName(String id) {
        PotionStrings strings = CardCrawlGame.languagePack.getPotionString(id);
        return (strings != null && strings.NAME != null) ? strings.NAME : id;
    }

    private static PotionRarity mapRarity(SrPotionCatalog.PotionRarity rarity) {
        if (rarity == SrPotionCatalog.PotionRarity.COMMON) {
            return PotionRarity.COMMON;
        }
        if (rarity == SrPotionCatalog.PotionRarity.UNCOMMON) {
            return PotionRarity.UNCOMMON;
        }
        return PotionRarity.RARE;
    }

    @Override
    public void initializeData() {
        this.potency = getPotency();
        PotionStrings strings = CardCrawlGame.languagePack.getPotionString(this.ID);
        if (strings != null && strings.DESCRIPTIONS != null && strings.DESCRIPTIONS.length >= 2) {
            this.description = strings.DESCRIPTIONS[0] + this.potency + strings.DESCRIPTIONS[1];
        } else if (strings != null && strings.DESCRIPTIONS != null && strings.DESCRIPTIONS.length == 1) {
            this.description = strings.DESCRIPTIONS[0];
        } else {
            this.description = this.name;
        }
        this.tips.clear();
        this.tips.add(new PowerTip(this.name, this.description));
    }

    @Override
    public void use(final AbstractCreature target) {
        if (AbstractDungeon.actionManager == null) {
            return;
        }
        final int effectivePotency = this.potency;
        final String potionId = this.ID;
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override
            public void update() {
                SrStsMod.syncEnemiesWithDungeon();
                TerrainBattlefield battlefield = SrStsMod.getBattlefield();
                AbstractMonster monster = target instanceof AbstractMonster ? (AbstractMonster) target : null;
                int targetZone = monster != null
                        ? SrStsMod.resolveZoneForMonster(monster)
                        : TerrainBattlefield.CENTER_ZONE;
                String enemyId = monster != null ? SrStsMod.enemyKey(monster) : null;

                List<ReactionEvent> events = SrPotionCatalog.applyPotion(
                        potionId, battlefield, enemyId, targetZone, effectivePotency);
                SrStsMod.mirrorPotionOutcome(AbstractDungeon.player, battlefield, events);
                this.isDone = true;
            }
        });
    }
}
