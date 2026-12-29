package com.hoshivel.srsts.cards;

import basemod.abstracts.CustomCard;
import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.hoshivel.srsts.core.WeaverCardCatalog;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared CustomCard base class bridging Slay the Spire cards to {@link WeaverCardCatalog}
 * and {@link TerrainStripEngine}.
 */
public abstract class AbstractWeaverCard extends CustomCard {
    protected final WeaverCardCatalog.CardDefinition definition;
    protected final CardStrings cardStrings;

    protected AbstractWeaverCard(String cardId) {
        this(WeaverCardCatalog.getCard(cardId));
    }

    private AbstractWeaverCard(WeaverCardCatalog.CardDefinition def) {
        super(
                def.getId(),
                resolveName(def.getId()),
                def.getImagePath(),
                def.getCost(),
                resolveDescription(def.getId()),
                mapType(def.getType()),
                CardColor.COLORLESS,
                mapRarity(def.getRarity()),
                mapTarget(def.getTarget())
        );
        this.definition = def;
        this.cardStrings = CardCrawlGame.languagePack.getCardStrings(def.getId());
        if (def.getBaseDamage() > 0) {
            this.baseDamage = def.getBaseDamage();
        }
        if (def.getBaseBlock() > 0) {
            this.baseBlock = def.getBaseBlock();
        }
        if (def.getBaseMagic() > 0) {
            this.baseMagicNumber = def.getBaseMagic();
            this.magicNumber = def.getBaseMagic();
        }
        if (def.getType() == WeaverCardCatalog.CardType.ATTACK
                && def.getTarget() == WeaverCardCatalog.CardTarget.ALL_ENEMY) {
            this.isMultiDamage = true;
        }
    }

    private static String resolveName(String id) {
        CardStrings strings = CardCrawlGame.languagePack.getCardStrings(id);
        return (strings != null && strings.NAME != null) ? strings.NAME : id;
    }

    private static String resolveDescription(String id) {
        CardStrings strings = CardCrawlGame.languagePack.getCardStrings(id);
        return (strings != null && strings.DESCRIPTION != null) ? strings.DESCRIPTION : "";
    }

    private static CardType mapType(WeaverCardCatalog.CardType type) {
        if (type == WeaverCardCatalog.CardType.ATTACK) {
            return CardType.ATTACK;
        }
        if (type == WeaverCardCatalog.CardType.POWER) {
            return CardType.POWER;
        }
        return CardType.SKILL;
    }

    private static CardRarity mapRarity(WeaverCardCatalog.CardRarity rarity) {
        if (rarity == WeaverCardCatalog.CardRarity.BASIC) {
            return CardRarity.BASIC;
        }
        if (rarity == WeaverCardCatalog.CardRarity.COMMON) {
            return CardRarity.COMMON;
        }
        if (rarity == WeaverCardCatalog.CardRarity.UNCOMMON) {
            return CardRarity.UNCOMMON;
        }
        return CardRarity.RARE;
    }

    private static CardTarget mapTarget(WeaverCardCatalog.CardTarget target) {
        if (target == WeaverCardCatalog.CardTarget.ENEMY) {
            return CardTarget.ENEMY;
        }
        if (target == WeaverCardCatalog.CardTarget.ALL_ENEMY) {
            return CardTarget.ALL_ENEMY;
        }
        return CardTarget.SELF;
    }

    @Override
    public void upgrade() {
        if (upgraded) {
            return;
        }
        upgradeName();
        if (definition.getUpgradedCost() != definition.getCost()) {
            upgradeBaseCost(definition.getUpgradedCost());
        }
        if (definition.getUpgradedDamage() > definition.getBaseDamage()) {
            upgradeDamage(definition.getUpgradedDamage() - definition.getBaseDamage());
        }
        if (definition.getUpgradedBlock() > definition.getBaseBlock()) {
            upgradeBlock(definition.getUpgradedBlock() - definition.getBaseBlock());
        }
        if (definition.getUpgradedMagic() > definition.getBaseMagic()) {
            upgradeMagicNumber(definition.getUpgradedMagic() - definition.getBaseMagic());
        }
        if (cardStrings != null && cardStrings.UPGRADE_DESCRIPTION != null) {
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
        }
        initializeDescription();
    }

    @Override
    public void use(final AbstractPlayer p, final AbstractMonster m) {
        if (this.baseBlock > 0) {
            addToBot(new GainBlockAction(p, p, this.block));
        }

        if (this.baseDamage > 0) {
            if (this.isMultiDamage) {
                if (this.multiDamage == null) {
                    calculateCardDamage(m);
                }
                addToBot(new DamageAllEnemiesAction(p, this.multiDamage, this.damageTypeForTurn,
                        AbstractGameAction.AttackEffect.FIRE));
            } else if (m != null) {
                addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                        AbstractGameAction.AttackEffect.SLASH_HEAVY));
            }
        }

        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                SrStsMod.syncEnemiesWithDungeon();
                TerrainStripEngine engine = SrStsMod.getTerrainEngine();
                int zone = SrStsMod.resolveZoneForMonster(m);
                List<TerrainStripEngine.ReactionEvent> triggered = new ArrayList<TerrainStripEngine.ReactionEvent>();
                applyTerrainEffect(p, m, engine, zone, triggered);
                SrStsMod.handleReactions(triggered);
                this.isDone = true;
            }
        });
    }

    protected void applyTerrainEffect(AbstractPlayer p,
                                      AbstractMonster m,
                                      TerrainStripEngine engine,
                                      int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        if (definition.getTerrainType() != TerrainStripEngine.TerrainType.NONE) {
            triggered.addAll(engine.applyTerrain(zone, definition.getTerrainType(), Math.max(1, this.magicNumber)));
        }
        if (definition.getPushDirection() != 0 && m != null) {
            String key = SrStsMod.enemyKey(m);
            if (engine.getEnemy(key) != null) {
                triggered.addAll(engine.pushEnemy(key, definition.getPushDirection()));
            }
        }
    }
}
