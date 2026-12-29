package com.hoshivel.srsts;

import basemod.BaseMod;
import basemod.ModLabel;
import basemod.ModLabeledButton;
import basemod.ModPanel;
import basemod.helpers.RelicType;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.OnPlayerTurnStartSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PostBattleSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.RenderSubscriber;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.hoshivel.srsts.cards.BriarSnareCard;
import com.hoshivel.srsts.cards.CinderSweepCard;
import com.hoshivel.srsts.cards.FrostWardCard;
import com.hoshivel.srsts.cards.GalePulseLeftCard;
import com.hoshivel.srsts.cards.GlacialLanceCard;
import com.hoshivel.srsts.cards.MistVeilCard;
import com.hoshivel.srsts.cards.PermafrostCoreCard;
import com.hoshivel.srsts.cards.RiftRamCard;
import com.hoshivel.srsts.cards.RiftShoveCard;
import com.hoshivel.srsts.cards.ShatterSpikeCard;
import com.hoshivel.srsts.cards.ShatteredConvergenceCard;
import com.hoshivel.srsts.cards.SolarCataclysmCard;
import com.hoshivel.srsts.cards.SparkStrikeCard;
import com.hoshivel.srsts.cards.StoneBulwarkCard;
import com.hoshivel.srsts.cards.ThornSproutCard;
import com.hoshivel.srsts.cards.WildfireArcCard;
import com.hoshivel.srsts.core.SrLinks;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.hoshivel.srsts.core.WeaverRelicCatalog;
import com.hoshivel.srsts.relics.AstrolabeShardRelic;
import com.hoshivel.srsts.relics.CinderLensRelic;
import com.hoshivel.srsts.relics.GlacialCoreRelic;
import com.hoshivel.srsts.relics.ShatteredSeedRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Main ModTheSpire + BaseMod entry point for Shattered Realms: Terrain Weaver (sr_sts).
 */
@SpireInitializer
public class SrStsMod implements
        EditCardsSubscriber,
        EditRelicsSubscriber,
        EditStringsSubscriber,
        EditKeywordsSubscriber,
        PostInitializeSubscriber,
        OnStartBattleSubscriber,
        PostBattleSubscriber,
        OnPlayerTurnStartSubscriber,
        RenderSubscriber {

    public static final String MOD_ID = "sr_sts";
    public static final String MOD_NAME = "Shattered Realms: Terrain Weaver";
    public static final String AUTHOR = "Hoshivel";
    public static final String BADGE_PATH = "srsts/images/badge.png";
    public static final String ABOUT_UI_ID = MOD_ID + ":AboutHub";
    public static final String KEYWORDS_UI_ID = MOD_ID + ":Keywords";

    private static final TerrainStripEngine TERRAIN_ENGINE = new TerrainStripEngine();
    private static int reactionsThisTurn = 0;
    private static boolean awaitingFirstTurn = true;

    public SrStsMod() {
        BaseMod.subscribe(this);
    }

    /**
     * Called automatically by ModTheSpire via {@link SpireInitializer}.
     */
    public static void initialize() {
        new SrStsMod();
    }

    public static TerrainStripEngine getTerrainEngine() {
        return TERRAIN_ENGINE;
    }

    public static int getReactionsThisTurn() {
        return reactionsThisTurn;
    }

    /**
     * Opens an external URL strictly gated by {@link SrLinks#isAllowedUrl(String)}.
     *
     * @param url candidate destination URL
     * @return true if allowlisted and forwarded to LibGDX
     */
    public static boolean openAllowedUrl(String url) {
        if (!SrLinks.isAllowedUrl(url)) {
            return false;
        }
        if (Gdx.net != null) {
            Gdx.net.openURI(url);
        }
        return true;
    }

    /**
     * Records triggered reactions from card execution, mirrors reaction damage/debuffs
     * onto matching live monsters in the affected zone, and applies relic block hooks.
     *
     * @param events list of newly triggered reaction events
     */
    public static void handleReactions(List<TerrainStripEngine.ReactionEvent> events) {
        if (events == null || events.isEmpty() || AbstractDungeon.player == null) {
            return;
        }
        for (TerrainStripEngine.ReactionEvent event : events) {
            reactionsThisTurn += 1;
            int totalBlock = 0;
            for (WeaverRelicCatalog.RelicDefinition relic : WeaverRelicCatalog.allRelics()) {
                if (AbstractDungeon.player.hasRelic(relic.getId())) {
                    totalBlock += WeaverRelicCatalog.onReactionTriggered(
                            relic.getId(), event.getReaction(), reactionsThisTurn);
                }
            }
            if (totalBlock > 0 && AbstractDungeon.actionManager != null) {
                AbstractDungeon.actionManager.addToBottom(
                        new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, totalBlock));
            }
            if (AbstractDungeon.actionManager == null || AbstractDungeon.getMonsters() == null
                    || AbstractDungeon.getMonsters().monsters == null) {
                continue;
            }

            List<AbstractMonster> targets = findTargetsForEvent(event);
            if (event.getDamageDealt() > 0) {
                AbstractGameAction.AttackEffect fx = attackEffectForReaction(event.getReaction());
                for (AbstractMonster monster : targets) {
                    AbstractDungeon.actionManager.addToBottom(new DamageAction(
                            monster,
                            new DamageInfo(AbstractDungeon.player, event.getDamageDealt(), DamageInfo.DamageType.THORNS),
                            fx
                    ));
                }
            }
            if (event.getReaction() == TerrainStripEngine.ReactionType.STEAM_CLOUD) {
                for (AbstractMonster monster : targets) {
                    AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                            monster, AbstractDungeon.player,
                            new WeakPower(monster, TerrainStripEngine.BASE_STEAM_WEAK_TURNS, false),
                            TerrainStripEngine.BASE_STEAM_WEAK_TURNS
                    ));
                }
            } else if (event.getReaction() == TerrainStripEngine.ReactionType.RIFT_WALL_SLAM) {
                for (AbstractMonster monster : targets) {
                    AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                            monster, AbstractDungeon.player,
                            new VulnerablePower(monster, TerrainStripEngine.BASE_WALL_SLAM_VULNERABLE_TURNS, false),
                            TerrainStripEngine.BASE_WALL_SLAM_VULNERABLE_TURNS
                    ));
                }
            }
        }
    }

    private static List<AbstractMonster> findTargetsForEvent(TerrainStripEngine.ReactionEvent event) {
        List<AbstractMonster> matched = new ArrayList<AbstractMonster>();
        if (AbstractDungeon.getMonsters() == null || AbstractDungeon.getMonsters().monsters == null) {
            return matched;
        }
        String sourceId = event.getSourceEnemyId();
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (monster.isDeadOrEscaped()) {
                continue;
            }
            if (sourceId != null) {
                if (sourceId.equals(enemyKey(monster))) {
                    matched.add(monster);
                }
            } else if (resolveZoneForMonster(monster) == event.getZone()) {
                matched.add(monster);
            }
        }
        return matched;
    }

    private static AbstractGameAction.AttackEffect attackEffectForReaction(TerrainStripEngine.ReactionType type) {
        if (type == TerrainStripEngine.ReactionType.WILDFIRE_SPREAD
                || type == TerrainStripEngine.ReactionType.VINE_BURN_DETONATION) {
            return AbstractGameAction.AttackEffect.FIRE;
        }
        return AbstractGameAction.AttackEffect.BLUNT_HEAVY;
    }

    /**
     * Synchronizes {@link TerrainStripEngine} enemy entries with the live dungeon room:
     * adds newly spawned living monsters and removes dead or escaped ones.
     */
    public static void syncEnemiesWithDungeon() {
        if (AbstractDungeon.getMonsters() == null || AbstractDungeon.getMonsters().monsters == null) {
            return;
        }
        Set<String> liveKeys = new HashSet<String>();
        int idx = 0;
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (!monster.isDeadOrEscaped()) {
                String key = enemyKey(monster);
                liveKeys.add(key);
                if (TERRAIN_ENGINE.getEnemy(key) == null) {
                    int zone = idx % TerrainStripEngine.ZONE_COUNT;
                    TERRAIN_ENGINE.addEnemy(key, monster.name, Math.max(1, monster.maxHealth), zone);
                }
                idx++;
            }
        }
        List<String> stale = new ArrayList<String>();
        for (String existingId : TERRAIN_ENGINE.getEnemies().keySet()) {
            if (!liveKeys.contains(existingId)) {
                stale.add(existingId);
            }
        }
        for (String deadId : stale) {
            TERRAIN_ENGINE.removeEnemy(deadId);
        }
    }

    private static void applyTurnTickDamages(List<TerrainStripEngine.TurnTickEvent> ticks) {
        if (ticks == null || ticks.isEmpty()
                || AbstractDungeon.player == null
                || AbstractDungeon.actionManager == null
                || AbstractDungeon.getMonsters() == null
                || AbstractDungeon.getMonsters().monsters == null) {
            return;
        }
        for (TerrainStripEngine.TurnTickEvent tick : ticks) {
            for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
                if (!monster.isDeadOrEscaped() && tick.getEnemyId().equals(enemyKey(monster))) {
                    AbstractDungeon.actionManager.addToBottom(new DamageAction(
                            monster,
                            new DamageInfo(AbstractDungeon.player, tick.getDamageDealt(), DamageInfo.DamageType.THORNS),
                            tick.isBurn() ? AbstractGameAction.AttackEffect.FIRE : AbstractGameAction.AttackEffect.POISON
                    ));
                    break;
                }
            }
        }
    }

    /**
     * Maps current Slay the Spire language to the matching localization directory name.
     *
     * @return one of {@code zhs}, {@code zht}, {@code jpn}, or {@code eng}
     */
    public static String getLocaleFolder() {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return "zhs";
        }
        if (Settings.language == Settings.GameLanguage.ZHT) {
            return "zht";
        }
        if (Settings.language == Settings.GameLanguage.JPN) {
            return "jpn";
        }
        return "eng";
    }

    /**
     * Maps a living monster index into one of the three horizontal terrain zones (0..2).
     *
     * @param monster target monster (may be null)
     * @return zone index in {@code [0, 2]}
     */
    public static int resolveZoneForMonster(AbstractMonster monster) {
        if (monster == null) {
            return TerrainStripEngine.CENTER_ZONE;
        }
        String key = monster.id + "@" + System.identityHashCode(monster);
        TerrainStripEngine.EnemyState state = TERRAIN_ENGINE.getEnemy(key);
        if (state != null) {
            return state.getZone();
        }
        float ratio = monster.hb != null ? (monster.hb.cX / Math.max(1.0f, Settings.WIDTH)) : 0.5f;
        if (ratio < 0.58f) {
            return TerrainStripEngine.LEFT_ZONE;
        }
        if (ratio < 0.76f) {
            return TerrainStripEngine.CENTER_ZONE;
        }
        return TerrainStripEngine.RIGHT_ZONE;
    }

    /**
     * Generates a stable per-combat enemy key for a Slay the Spire monster instance.
     *
     * @param monster monster instance
     * @return deterministic enemy identifier within the current combat
     */
    public static String enemyKey(AbstractMonster monster) {
        return monster.id + "@" + System.identityHashCode(monster);
    }

    @Override
    public void receiveEditCards() {
        BaseMod.addCard(new SparkStrikeCard());
        BaseMod.addCard(new FrostWardCard());
        BaseMod.addCard(new RiftShoveCard());
        BaseMod.addCard(new ThornSproutCard());
        BaseMod.addCard(new CinderSweepCard());
        BaseMod.addCard(new GlacialLanceCard());
        BaseMod.addCard(new StoneBulwarkCard());
        BaseMod.addCard(new GalePulseLeftCard());
        BaseMod.addCard(new BriarSnareCard());
        BaseMod.addCard(new WildfireArcCard());
        BaseMod.addCard(new MistVeilCard());
        BaseMod.addCard(new RiftRamCard());
        BaseMod.addCard(new ShatterSpikeCard());
        BaseMod.addCard(new SolarCataclysmCard());
        BaseMod.addCard(new PermafrostCoreCard());
        BaseMod.addCard(new ShatteredConvergenceCard());
    }

    @Override
    public void receiveEditRelics() {
        BaseMod.addRelic(new AstrolabeShardRelic(), RelicType.SHARED);
        BaseMod.addRelic(new CinderLensRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GlacialCoreRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ShatteredSeedRelic(), RelicType.SHARED);
    }

    @Override
    public void receiveEditStrings() {
        String lang = getLocaleFolder();
        String base = "srsts/localization/" + lang + "/";
        BaseMod.loadCustomStringsFile(CardStrings.class, base + "cards.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, base + "relics.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, base + "powers.json");
        BaseMod.loadCustomStringsFile(UIStrings.class, base + "ui.json");
    }

    @Override
    public void receiveEditKeywords() {
        UIStrings kw = CardCrawlGame.languagePack.getUIString(KEYWORDS_UI_ID);
        if (kw == null || kw.TEXT == null || kw.TEXT.length < 18) {
            return;
        }
        // Pairs of [properName, comma-separated aliases, description] for 6 core keywords.
        for (int i = 0; i + 2 < kw.TEXT.length; i += 3) {
            String proper = kw.TEXT[i];
            String[] rawNames = kw.TEXT[i + 1].split(",");
            List<String> cleaned = new ArrayList<String>(rawNames.length);
            for (String raw : rawNames) {
                String alias = raw.trim().toLowerCase(Locale.ROOT);
                if (alias.length() > 0) {
                    cleaned.add(alias);
                }
            }
            if (!cleaned.isEmpty()) {
                BaseMod.addKeyword(proper, cleaned.toArray(new String[cleaned.size()]), kw.TEXT[i + 2]);
            }
        }
    }

    @Override
    public void receivePostInitialize() {
        Texture badge = ImageMaster.loadImage(BADGE_PATH);
        ModPanel settingsPanel = new ModPanel();
        UIStrings ui = CardCrawlGame.languagePack.getUIString(ABOUT_UI_ID);
        String[] text = (ui != null && ui.TEXT != null && ui.TEXT.length >= 8)
                ? ui.TEXT
                : new String[]{
                        "Shattered Realms: Terrain Weaver v0.1.0",
                        "3-zone elemental terrain strip & 6 reactions",
                        "Play Web Demo",
                        "Official Site",
                        "sr-mc (Minecraft)",
                        "sr-mini (2D)",
                        "sr-wallpaper",
                        "GitHub Issues"
                };

        settingsPanel.addUIElement(new ModLabel(text[0], 350.0f, 700.0f, settingsPanel, noOpLabel()));
        settingsPanel.addUIElement(new ModLabel(text[1], 350.0f, 650.0f, settingsPanel, noOpLabel()));

        addLinkButton(settingsPanel, text[2], 350.0f, 570.0f, SrLinks.DEMO_URL);
        addLinkButton(settingsPanel, text[3], 350.0f, 500.0f, SrLinks.SITE_URL);
        addLinkButton(settingsPanel, text[4], 350.0f, 430.0f, SrLinks.MC_URL);
        addLinkButton(settingsPanel, text[5], 350.0f, 360.0f, SrLinks.MINI_URL);
        addLinkButton(settingsPanel, text[6], 350.0f, 290.0f, SrLinks.WALLPAPER_URL);
        addLinkButton(settingsPanel, text[7], 350.0f, 220.0f, SrLinks.ISSUES_URL);

        BaseMod.registerModBadge(
                badge,
                MOD_NAME,
                AUTHOR,
                text[1],
                settingsPanel
        );
    }

    private void addLinkButton(ModPanel panel, String label, float x, float y, final String targetUrl) {
        panel.addUIElement(new ModLabeledButton(
                label,
                x,
                y,
                Color.WHITE,
                Color.GOLD,
                FontHelper.cardDescFont_N,
                panel,
                new Consumer<ModLabeledButton>() {
                    @Override
                    public void accept(ModLabeledButton button) {
                        openAllowedUrl(targetUrl);
                    }
                }
        ));
    }

    private static Consumer<ModLabel> noOpLabel() {
        return new Consumer<ModLabel>() {
            @Override
            public void accept(ModLabel label) {
                // Static label; no per-frame mutation required.
            }
        };
    }

    @Override
    public void receiveOnBattleStart(AbstractRoom room) {
        TERRAIN_ENGINE.reset();
        reactionsThisTurn = 0;
        awaitingFirstTurn = true;

        syncEnemiesWithDungeon();

        // Single deterministic owner for relic battle-start hooks.
        if (AbstractDungeon.player != null && AbstractDungeon.player.relics != null) {
            for (AbstractRelic relic : AbstractDungeon.player.relics) {
                if (relic.relicId != null && WeaverRelicCatalog.contains(relic.relicId)) {
                    relic.flash();
                    WeaverRelicCatalog.onBattleStart(relic.relicId, TERRAIN_ENGINE);
                }
            }
        }
    }

    @Override
    public void receivePostBattle(AbstractRoom room) {
        TERRAIN_ENGINE.reset();
        reactionsThisTurn = 0;
        awaitingFirstTurn = true;
    }

    @Override
    public void receiveOnPlayerTurnStart() {
        if (awaitingFirstTurn) {
            awaitingFirstTurn = false;
            reactionsThisTurn = 0;
            return;
        }
        syncEnemiesWithDungeon();
        List<TerrainStripEngine.TurnTickEvent> ticks = TERRAIN_ENGINE.advanceTurnWithEvents();
        applyTurnTickDamages(ticks);
        reactionsThisTurn = 0;
    }

    @Override
    public void receiveRender(SpriteBatch sb) {
        TerrainOverlayRenderer.render(sb, TERRAIN_ENGINE);
    }
}
