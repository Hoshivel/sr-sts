package com.hoshivel.srsts.mod.cards;

import basemod.abstracts.CustomCard;
import com.hoshivel.srsts.core.SrCardCatalog;
import com.hoshivel.srsts.core.TerrainBattlefield;
import com.hoshivel.srsts.core.TerrainReactions;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;
import com.hoshivel.srsts.mod.SrStsMod;
import com.hoshivel.srsts.mod.powers.HighGroundPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Shared CustomCard base class bridging all 36 Shattered Realms cards to {@link SrCardCatalog}
 * and the 5-zone {@link TerrainBattlefield}.
 *
 * <p>Maps {@code BASIC} and {@code COMMON} colorless cards to {@link CardRarity#UNCOMMON} so
 * all 36 cards are genuinely obtainable in vanilla Slay the Spire {@code srcColorlessCardPool}.
 */
public abstract class AbstractSrCard extends CustomCard {
    protected final SrCardCatalog.CardDefinition definition;
    protected final CardStrings cardStrings;

    protected AbstractSrCard(String cardId) {
        this(SrCardCatalog.getCard(cardId));
    }

    private AbstractSrCard(SrCardCatalog.CardDefinition def) {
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
        if (def.getType() == SrCardCatalog.CardType.ATTACK
                && def.getTarget() == SrCardCatalog.CardTarget.ALL_ENEMY) {
            this.isMultiDamage = true;
        }
    }

    public SrCardCatalog.CardDefinition getDefinition() {
        return definition;
    }

    private static String resolveName(String id) {
        CardStrings strings = CardCrawlGame.languagePack.getCardStrings(id);
        return (strings != null && strings.NAME != null) ? strings.NAME : id;
    }

    private static String resolveDescription(String id) {
        CardStrings strings = CardCrawlGame.languagePack.getCardStrings(id);
        return (strings != null && strings.DESCRIPTION != null) ? strings.DESCRIPTION : "";
    }

    private static CardType mapType(SrCardCatalog.CardType type) {
        if (type == SrCardCatalog.CardType.ATTACK) {
            return CardType.ATTACK;
        }
        if (type == SrCardCatalog.CardType.POWER) {
            return CardType.POWER;
        }
        return CardType.SKILL;
    }

    private static CardRarity mapRarity(SrCardCatalog.CardRarity rarity) {
        // Vanilla srcColorlessCardPool only includes UNCOMMON and RARE colorless cards.
        if (rarity == SrCardCatalog.CardRarity.RARE) {
            return CardRarity.RARE;
        }
        return CardRarity.UNCOMMON;
    }

    private static CardTarget mapTarget(SrCardCatalog.CardTarget target) {
        if (target == SrCardCatalog.CardTarget.ENEMY) {
            return CardTarget.ENEMY;
        }
        if (target == SrCardCatalog.CardTarget.ALL_ENEMY) {
            return CardTarget.ALL_ENEMY;
        }
        return CardTarget.SELF;
    }

    protected AbstractGameAction.AttackEffect resolveAttackEffect() {
        TerrainType terrain = definition.getTerrainType();
        if (terrain == TerrainType.FLAME) {
            return AbstractGameAction.AttackEffect.FIRE;
        }
        if (terrain == TerrainType.STORM || terrain == TerrainType.ASH) {
            return AbstractGameAction.AttackEffect.LIGHTNING;
        }
        if (terrain == TerrainType.VINE) {
            return AbstractGameAction.AttackEffect.POISON;
        }
        if (definition.getPushDirection() != 0) {
            return AbstractGameAction.AttackEffect.BLUNT_HEAVY;
        }
        return AbstractGameAction.AttackEffect.SLASH_HEAVY;
    }

    protected int resolveTargetZone(AbstractMonster m) {
        if (m != null) {
            return SrStsMod.resolveZoneForMonster(m);
        }
        return TerrainBattlefield.CENTER_ZONE;
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        applyElevationHighGroundIfUnpowered(TerrainBattlefield.CENTER_ZONE);
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        super.calculateCardDamage(mo);
        int zone = mo != null ? SrStsMod.resolveZoneForMonster(mo) : TerrainBattlefield.CENTER_ZONE;
        applyElevationHighGroundIfUnpowered(zone);
    }

    /**
     * Mirrors zone-elevation High Ground (+25%, e.g. Astrolabe Shard Zone 2) onto attack cards
     * whenever HighGroundPower has not already applied the +25% multiplier.
     */
    protected void applyElevationHighGroundIfUnpowered(int targetZone) {
        if (this.baseDamage <= 0) {
            return;
        }
        boolean hasPower = AbstractDungeon.player != null
                && AbstractDungeon.player.hasPower(HighGroundPower.POWER_ID);
        if (hasPower) {
            return;
        }
        if (SrStsMod.getBattlefield().hasHighGroundAdvantage(targetZone)) {
            this.damage = TerrainReactions.applyHighGroundBonus(this.damage);
            this.isDamageModified = this.damage != this.baseDamage;
            if (this.isMultiDamage && this.multiDamage != null) {
                for (int i = 0; i < this.multiDamage.length; i++) {
                    this.multiDamage[i] = TerrainReactions.applyHighGroundBonus(this.multiDamage[i]);
                }
            }
        }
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
        // Capture target zone and enemy ID BEFORE queueing lethal attack actions.
        SrStsMod.syncEnemiesWithDungeon();
        final int capturedZone = resolveTargetZone(m);
        final String capturedEnemyId = (m != null && !m.isDeadOrEscaped()) ? SrStsMod.enemyKey(m) : null;

        if (this.baseBlock > 0) {
            addToBot(new GainBlockAction(p, p, this.block));
        }

        if (this.baseDamage > 0) {
            AbstractGameAction.AttackEffect effect = resolveAttackEffect();
            if (this.isMultiDamage) {
                if (this.multiDamage == null) {
                    calculateCardDamage(m);
                }
                addToBot(new DamageAllEnemiesAction(p, this.multiDamage, this.damageTypeForTurn, effect));
            } else if (m != null) {
                addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn), effect));
            }
        }

        queueTerrainResolution(p, m, capturedZone, capturedEnemyId);
    }

    protected void queueTerrainResolution(final AbstractPlayer p,
                                          final AbstractMonster m,
                                          final int capturedZone,
                                          final String capturedEnemyId) {
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                SrStsMod.syncEnemiesWithDungeon();
                TerrainBattlefield battlefield = SrStsMod.getBattlefield();
                String liveEnemyId = (capturedEnemyId != null && battlefield.getEnemy(capturedEnemyId) != null)
                        ? capturedEnemyId
                        : null;
                List<ReactionEvent> triggered = battlefield.playCard(definition, upgraded, liveEnemyId, capturedZone);
                SrStsMod.mirrorCardOutcome(p, m, definition, upgraded, battlefield, triggered);
                this.isDone = true;
            }
        });
    }
}
