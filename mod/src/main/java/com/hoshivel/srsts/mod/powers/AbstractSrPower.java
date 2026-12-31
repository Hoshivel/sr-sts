package com.hoshivel.srsts.mod.powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.hoshivel.srsts.core.SrPowerCatalog;
import com.hoshivel.srsts.mod.TextureLoader;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

/**
 * Shared base class for all 5 custom Shattered Realms combat powers.
 * Always loads both 84x84 ({@code region128}) and 32x32 ({@code region48}) custom
 * PNG assets via {@link TextureLoader}; never delegates to vanilla atlas lookup.
 */
public abstract class AbstractSrPower extends AbstractPower {
    protected final PowerStrings powerStrings;

    protected AbstractSrPower(String powerId, AbstractCreature owner, int amount) {
        SrPowerCatalog.PowerDefinition def = SrPowerCatalog.getPower(powerId);
        this.ID = def.getId();
        this.owner = owner;
        this.amount = amount;
        this.type = def.getPolarity() == SrPowerCatalog.PowerPolarity.BUFF
                ? PowerType.BUFF
                : PowerType.DEBUFF;
        this.powerStrings = CardCrawlGame.languagePack.getPowerStrings(def.getId());
        this.name = (powerStrings != null && powerStrings.NAME != null) ? powerStrings.NAME : def.getKey();

        Texture tex84 = TextureLoader.getTexture(def.getIcon84Path());
        Texture tex32 = TextureLoader.getTexture(def.getIcon32Path());
        if (tex84 != null) {
            this.region128 = new TextureAtlas.AtlasRegion(tex84, 0, 0, tex84.getWidth(), tex84.getHeight());
        }
        if (tex32 != null) {
            this.region48 = new TextureAtlas.AtlasRegion(tex32, 0, 0, tex32.getWidth(), tex32.getHeight());
        }
        updateDescription();
    }

    @Override
    public void updateDescription() {
        if (powerStrings != null && powerStrings.DESCRIPTIONS != null && powerStrings.DESCRIPTIONS.length >= 2) {
            this.description = powerStrings.DESCRIPTIONS[0] + this.amount + powerStrings.DESCRIPTIONS[1];
        } else if (powerStrings != null && powerStrings.DESCRIPTIONS != null && powerStrings.DESCRIPTIONS.length == 1) {
            this.description = powerStrings.DESCRIPTIONS[0];
        } else {
            this.description = this.name;
        }
    }
}
