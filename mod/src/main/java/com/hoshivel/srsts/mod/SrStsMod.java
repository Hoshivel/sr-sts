package com.hoshivel.srsts.mod;

import basemod.BaseMod;
import basemod.ModLabel;
import basemod.ModLabeledButton;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import basemod.ModToggleButton;
import basemod.helpers.RelicType;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.OnPlayerTurnStartSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PostBattleSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PostRenderSubscriber;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.hoshivel.srsts.core.SrCardCatalog;
import com.hoshivel.srsts.core.SrLinks;
import com.hoshivel.srsts.core.SrRelicCatalog;
import com.hoshivel.srsts.core.TerrainBattlefield;
import com.hoshivel.srsts.core.TerrainBattlefield.EnemyState;
import com.hoshivel.srsts.core.TerrainReactions;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import com.hoshivel.srsts.core.TerrainReactions.TurnTickEvent;
import com.hoshivel.srsts.core.TerrainTrialCatalog;
import com.hoshivel.srsts.core.TerrainTrialCatalog.TrialDefinition;
import com.hoshivel.srsts.core.TerrainTrialCatalog.TrialSolveReport;
import com.hoshivel.srsts.mod.cards.AbyssalSnipeCard;
import com.hoshivel.srsts.mod.cards.AllShadowsAsOneCard;
import com.hoshivel.srsts.mod.cards.AshCatalystCard;
import com.hoshivel.srsts.mod.cards.BlazingStarlanceCard;
import com.hoshivel.srsts.mod.cards.BlizzardApproachesCard;
import com.hoshivel.srsts.mod.cards.BriarSnareCard;
import com.hoshivel.srsts.mod.cards.CinderMistAlchemyCard;
import com.hoshivel.srsts.mod.cards.CinderSweepCard;
import com.hoshivel.srsts.mod.cards.CrystalGuardCard;
import com.hoshivel.srsts.mod.cards.EmberReclaimCard;
import com.hoshivel.srsts.mod.cards.EternalFrostCard;
import com.hoshivel.srsts.mod.cards.FlameBladeDescentCard;
import com.hoshivel.srsts.mod.cards.FrostWardCard;
import com.hoshivel.srsts.mod.cards.GalePulseLeftCard;
import com.hoshivel.srsts.mod.cards.GlacialLanceCard;
import com.hoshivel.srsts.mod.cards.MistVeilCard;
import com.hoshivel.srsts.mod.cards.ParasiticSpreadCard;
import com.hoshivel.srsts.mod.cards.PhoenixAscensionCard;
import com.hoshivel.srsts.mod.cards.RiftRamCard;
import com.hoshivel.srsts.mod.cards.RiftShoveCard;
import com.hoshivel.srsts.mod.cards.ShadowBladeCard;
import com.hoshivel.srsts.mod.cards.ShatterSpikeCard;
import com.hoshivel.srsts.mod.cards.ShatteredConvergenceCard;
import com.hoshivel.srsts.mod.cards.SolarCataclysmCard;
import com.hoshivel.srsts.mod.cards.SparkStrikeCard;
import com.hoshivel.srsts.mod.cards.StarDevouringBrambleCard;
import com.hoshivel.srsts.mod.cards.StoneBulwarkCard;
import com.hoshivel.srsts.mod.cards.StormConduitCard;
import com.hoshivel.srsts.mod.cards.TempestArcCard;
import com.hoshivel.srsts.mod.cards.ThornBulwarkCard;
import com.hoshivel.srsts.mod.cards.ThornSproutCard;
import com.hoshivel.srsts.mod.cards.VantageLeapCard;
import com.hoshivel.srsts.mod.cards.VenomPierceCard;
import com.hoshivel.srsts.mod.cards.WhiteLotusHymnCard;
import com.hoshivel.srsts.mod.cards.WildfireArcCard;
import com.hoshivel.srsts.mod.cards.WorldTreeSanctuaryCard;
import com.hoshivel.srsts.mod.potions.FrostbiteDraughtPotion;
import com.hoshivel.srsts.mod.potions.RiftShiftTonicPotion;
import com.hoshivel.srsts.mod.potions.WildfireFlaskPotion;
import com.hoshivel.srsts.mod.powers.BriarRootPower;
import com.hoshivel.srsts.mod.powers.EternalFrostPower;
import com.hoshivel.srsts.mod.powers.FrostMarkPower;
import com.hoshivel.srsts.mod.powers.HighGroundPower;
import com.hoshivel.srsts.mod.powers.PhoenixEmberPower;
import com.hoshivel.srsts.mod.powers.ShatteredTreePower;
import com.hoshivel.srsts.mod.powers.ThornBulwarkPower;
import com.hoshivel.srsts.mod.powers.WildfirePower;
import com.hoshivel.srsts.mod.relics.AstralCrucibleRelic;
import com.hoshivel.srsts.mod.relics.AstrolabeShardRelic;
import com.hoshivel.srsts.mod.relics.BrambleSignetRelic;
import com.hoshivel.srsts.mod.relics.CinderLensRelic;
import com.hoshivel.srsts.mod.relics.EmberFlintRelic;
import com.hoshivel.srsts.mod.relics.FrostplumHairpinRelic;
import com.hoshivel.srsts.mod.relics.GlacialCoreRelic;
import com.hoshivel.srsts.mod.relics.ShatteredRealmsCrownRelic;
import com.hoshivel.srsts.mod.relics.ShatteredSeedRelic;
import com.hoshivel.srsts.mod.relics.StormCompassRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Main ModTheSpire + BaseMod entry point for Shattered Realms: Terrain Weaver v1.0.0 ({@code sr_sts}).
 * Wires all 36 cards across 5 Shattered Realms hero archetypes, 10 mechanical relics, 3 elemental
 * potions, 8 custom powers, the 5-zone live terrain HUD, and the interactive ModPanel codex & trial sandbox.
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
        PostRenderSubscriber {

    public static final String MOD_ID = "sr_sts";
    public static final String MOD_NAME = "Shattered Realms: Terrain Weaver";
    public static final String AUTHOR = "Hoshivel";
    public static final String BADGE_PATH = "srsts/images/badge.png";

    public static final String ABOUT_UI_ID = MOD_ID + ":AboutHub";
    public static final String CONFIG_UI_ID = MOD_ID + ":Config";
    public static final String REACTIONS_UI_ID = MOD_ID + ":Reactions";
    public static final String TRIALS_UI_ID = MOD_ID + ":Trials";

    private static final TerrainBattlefield BATTLEFIELD = new TerrainBattlefield();
    private static final StunnedMoves STUNNED_MOVES = new StunnedMoves();
    private static boolean awaitingFirstTurn = true;

    private static int codexIndex = 0;
    private static int trialStageIndex = 1;
    private static String codexDisplayText = "";
    private static String trialDisplayText = "";

    /**
     * Local Gson POJO for deserializing {@code keywords.json} without StSLib dependency.
     */
    private static final class KeywordEntry {
        String PROPER_NAME;
        String[] NAMES;
        String DESCRIPTION;
    }

    /**
     * Lazy factory so custom power instances are allocated only when newly applied.
     */
    private interface PowerFactory {
        AbstractPower create();
    }

    public SrStsMod() {
        SrStsConfig.load();
        BaseMod.subscribe(this);
    }

    /**
     * Entry point invoked automatically by ModTheSpire via {@link SpireInitializer}.
     */
    public static void initialize() {
        new SrStsMod();
    }

    public static TerrainBattlefield getBattlefield() {
        return BATTLEFIELD;
    }

    /**
     * Opens an external URL strictly gated by {@link SrLinks#isAllowedUrl(String)}.
     * This is the sole {@code Gdx.net.openURI} site in the entire mod.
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
     * Maps current Slay the Spire language to one of the 4 supported localization folders.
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
     * Generates a stable per-combat enemy key for a Slay the Spire monster instance.
     */
    public static String enemyKey(AbstractMonster monster) {
        return monster.id + "@" + System.identityHashCode(monster);
    }

    /**
     * Returns the living monster currently hovered by the player's cursor, or {@code null}.
     */
    public static AbstractMonster findHoveredMonster() {
        if (AbstractDungeon.getMonsters() == null || AbstractDungeon.getMonsters().monsters == null) {
            return null;
        }
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (!monster.isDeadOrEscaped() && monster.hb != null && monster.hb.hovered) {
                return monster;
            }
        }
        return null;
    }

    /**
     * Resolves a living monster into one of the 5 tactical zones (0..4).
     */
    public static int resolveZoneForMonster(AbstractMonster monster) {
        if (monster == null) {
            return TerrainBattlefield.CENTER_ZONE;
        }
        EnemyState state = BATTLEFIELD.getEnemy(enemyKey(monster));
        if (state != null) {
            return state.getZone();
        }
        float ratio = monster.hb != null ? (monster.hb.cX / Math.max(1.0f, Settings.WIDTH)) : 0.65f;
        if (ratio < 0.48f) {
            return TerrainBattlefield.FAR_LEFT_ZONE;
        }
        if (ratio < 0.58f) {
            return TerrainBattlefield.LEFT_FLANK_ZONE;
        }
        if (ratio < 0.68f) {
            return TerrainBattlefield.CENTER_ZONE;
        }
        if (ratio < 0.78f) {
            return TerrainBattlefield.RIGHT_FLANK_ZONE;
        }
        return TerrainBattlefield.FAR_RIGHT_ZONE;
    }

    /**
     * Synchronizes {@link TerrainBattlefield} enemies and live HP/Block vitals with the dungeon room,
     * placing solo enemies (including bosses and elites) into interior Center Zone 2.
     */
    public static void syncEnemiesWithDungeon() {
        if (AbstractDungeon.getMonsters() == null || AbstractDungeon.getMonsters().monsters == null) {
            return;
        }
        List<AbstractMonster> living = new ArrayList<AbstractMonster>();
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (!monster.isDeadOrEscaped()) {
                living.add(monster);
            }
        }
        Set<String> liveKeys = new HashSet<String>();
        int totalLiving = living.size();
        for (int idx = 0; idx < totalLiving; idx++) {
            AbstractMonster monster = living.get(idx);
            String key = enemyKey(monster);
            liveKeys.add(key);
            int liveHp = Math.max(1, monster.currentHealth);
            int liveBlock = Math.max(0, monster.currentBlock);
            if (BATTLEFIELD.getEnemy(key) == null) {
                int zone = TerrainBattlefield.defaultSpawnZone(idx, totalLiving);
                BATTLEFIELD.addEnemy(key, monster.name, Math.max(liveHp, monster.maxHealth), zone);
            }
            BATTLEFIELD.syncEnemyVitals(key, liveHp, liveBlock);
        }
        List<String> stale = new ArrayList<String>();
        for (String existingId : BATTLEFIELD.getEnemies().keySet()) {
            if (!liveKeys.contains(existingId)) {
                stale.add(existingId);
            }
        }
        for (String deadId : stale) {
            BATTLEFIELD.removeEnemy(deadId);
        }
    }

    /**
     * Mirrors secondary card effects (bonus block, energy, draw, heal, exact cliff-drops,
     * debuffs, reaction events, and all 8 custom powers) from {@link TerrainBattlefield#playCard} into StS.
     */
    public static void mirrorCardOutcome(AbstractPlayer p,
                                         AbstractMonster m,
                                         SrCardCatalog.CardDefinition def,
                                         boolean upgraded,
                                         TerrainBattlefield battlefield,
                                         List<ReactionEvent> triggered) {
        if (p == null || AbstractDungeon.actionManager == null) {
            return;
        }
        int baseCardBlock = def.getEffectiveBlock(upgraded);
        int bonusBlock = Math.max(0, battlefield.getLastBlockGained() - baseCardBlock);
        if (bonusBlock > 0) {
            AbstractDungeon.actionManager.addToBottom(new GainBlockAction(p, p, bonusBlock));
        }
        if (battlefield.getLastEnergyGained() > 0) {
            AbstractDungeon.actionManager.addToBottom(new GainEnergyAction(battlefield.getLastEnergyGained()));
        }
        if (battlefield.getLastCardsDrawn() > 0) {
            AbstractDungeon.actionManager.addToBottom(new DrawCardAction(p, battlefield.getLastCardsDrawn()));
        }
        if (battlefield.getLastHealGained() > 0) {
            AbstractDungeon.actionManager.addToBottom(new HealAction(p, p, battlefield.getLastHealGained()));
        }
        if ("BriarSnare".equals(def.getKey()) && m != null && !m.isDeadOrEscaped()) {
            AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                    m, p, new WeakPower(m, 1, false), 1));
        }
        mirrorCliffDropEnemies(p, battlefield);

        // Card bonusBlock already includes reaction block; pass grantEventBlock = false to prevent double-granting.
        handleReactions(triggered, false);
        syncPowersFromBattlefield();
    }

    /**
     * Mirrors all elemental potion side effects (block, Astral Crucible energy/draw,
     * exact RiftShiftTonic cliff-drop damage, reactions, and custom powers) into StS.
     */
    public static void mirrorPotionOutcome(AbstractPlayer p,
                                           TerrainBattlefield battlefield,
                                           List<ReactionEvent> triggered) {
        if (p == null || AbstractDungeon.actionManager == null) {
            return;
        }
        if (battlefield.getLastBlockGained() > 0) {
            AbstractDungeon.actionManager.addToBottom(new GainBlockAction(p, p, battlefield.getLastBlockGained()));
        }
        if (battlefield.getLastEnergyGained() > 0) {
            AbstractDungeon.actionManager.addToBottom(new GainEnergyAction(battlefield.getLastEnergyGained()));
        }
        if (battlefield.getLastCardsDrawn() > 0) {
            AbstractDungeon.actionManager.addToBottom(new DrawCardAction(p, battlefield.getLastCardsDrawn()));
        }
        mirrorCliffDropEnemies(p, battlefield);
        handleReactions(triggered, false);
        syncPowersFromBattlefield();
    }

    /**
     * Mirrors Chasm (-1) cliff-drop damage and Vulnerable strictly onto the exact enemies
     * pushed into a Chasm during the last action (never hitting unrelated chasm bystanders).
     */
    private static void mirrorCliffDropEnemies(AbstractPlayer p, TerrainBattlefield battlefield) {
        List<String> droppedIds = battlefield.getLastCliffDropEnemyIds();
        if (droppedIds.isEmpty() || AbstractDungeon.getMonsters() == null
                || AbstractDungeon.getMonsters().monsters == null) {
            return;
        }
        Map<String, AbstractMonster> byKey = new HashMap<String, AbstractMonster>();
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (!monster.isDeadOrEscaped()) {
                byKey.put(enemyKey(monster), monster);
            }
        }
        int dropPower = TerrainReactions.BASE_CLIFF_DROP_DAMAGE
                + battlefield.getModifiers().getWallSlamBonusDamage();
        for (String droppedId : droppedIds) {
            AbstractMonster monster = byKey.get(droppedId);
            if (monster != null && !monster.isDeadOrEscaped()) {
                AbstractDungeon.actionManager.addToBottom(new DamageAction(
                        monster,
                        new DamageInfo(p, dropPower, DamageInfo.DamageType.THORNS),
                        AbstractGameAction.AttackEffect.BLUNT_HEAVY
                ));
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                        monster, p, new VulnerablePower(monster, 2, false), 2
                ));
            }
        }
    }

    /**
     * Mirrors triggered reaction events onto matching live monsters using {@link ReactionEvent#getPerTargetDamage()}
     * so multi-enemy zones never multiply reaction damage across targets, and applies vanilla STUN intent
     * on Wall Slam Stun and Permafrost Shatter Freeze.
     *
     * @param events list of triggered reactions
     * @param grantEventBlock whether to grant {@link ReactionEvent#getBlockGained()} directly
     */
    public static void handleReactions(List<ReactionEvent> events, boolean grantEventBlock) {
        if (events == null || events.isEmpty() || AbstractDungeon.player == null
                || AbstractDungeon.actionManager == null) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        for (ReactionEvent event : events) {
            if (grantEventBlock && event.getBlockGained() > 0) {
                AbstractDungeon.actionManager.addToBottom(new GainBlockAction(p, p, event.getBlockGained()));
            }
            List<AbstractMonster> targets = findTargetsForEvent(event);
            int perTarget = event.getPerTargetDamage();
            if (perTarget > 0) {
                AbstractGameAction.AttackEffect fx = attackEffectForReaction(event.getReaction());
                for (AbstractMonster monster : targets) {
                    AbstractDungeon.actionManager.addToBottom(new DamageAction(
                            monster,
                            new DamageInfo(p, perTarget, DamageInfo.DamageType.THORNS),
                            fx
                    ));
                }
            }
            if (event.getReaction() == ReactionType.STEAM_MELTDOWN) {
                for (AbstractMonster monster : targets) {
                    AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                            monster, p,
                            new VulnerablePower(monster, TerrainReactions.BASE_STEAM_VULNERABLE_TURNS, false),
                            TerrainReactions.BASE_STEAM_VULNERABLE_TURNS
                    ));
                    AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                            monster, p,
                            new WeakPower(monster, TerrainReactions.BASE_STEAM_WEAK_TURNS, false),
                            TerrainReactions.BASE_STEAM_WEAK_TURNS
                    ));
                }
            } else if (event.getReaction() == ReactionType.WALL_SLAM) {
                for (AbstractMonster monster : targets) {
                    AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                            monster, p,
                            new VulnerablePower(monster, TerrainReactions.BASE_WALL_SLAM_VULNERABLE_TURNS, false),
                            TerrainReactions.BASE_WALL_SLAM_VULNERABLE_TURNS
                    ));
                    queueMonsterStunIntent(monster);
                }
            } else if (event.getReaction() == ReactionType.PERMAFROST_SHATTER) {
                for (AbstractMonster monster : targets) {
                    if (BATTLEFIELD.getModifiers().isGlacialCoreWeak()) {
                        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(
                                monster, p, new WeakPower(monster, 1, false), 1));
                    }
                    queueMonsterStunIntent(monster);
                }
            }
        }
    }

    private static void queueMonsterStunIntent(final AbstractMonster monster) {
        if (monster == null || AbstractDungeon.actionManager == null) {
            return;
        }
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override
            public void update() {
                if (!monster.isDeadOrEscaped()) {
                    STUNNED_MOVES.stun(monster);
                }
                this.isDone = true;
            }
        });
    }

    /**
     * Synchronizes all 8 custom Shattered Realms powers on player and living monsters
     * with the authoritative {@link TerrainBattlefield} state using lazy power instantiation.
     */
    public static void syncPowersFromBattlefield() {
        if (AbstractDungeon.player == null || AbstractDungeon.actionManager == null) {
            return;
        }
        final AbstractPlayer p = AbstractDungeon.player;
        final TerrainBattlefield.PlayerPowerState pp = BATTLEFIELD.getPlayerPowers();

        final int highGround = pp.getHighGroundTurns();
        syncPowerAmount(p, HighGroundPower.POWER_ID, highGround, new PowerFactory() {
            @Override
            public AbstractPower create() {
                return new HighGroundPower(p, highGround);
            }
        });
        final int phoenixEmber = pp.getPhoenixEmberStacks();
        syncPowerAmount(p, PhoenixEmberPower.POWER_ID, phoenixEmber, new PowerFactory() {
            @Override
            public AbstractPower create() {
                return new PhoenixEmberPower(p, phoenixEmber);
            }
        });
        final int eternalFrost = pp.getEternalFrostStacks();
        syncPowerAmount(p, EternalFrostPower.POWER_ID, eternalFrost, new PowerFactory() {
            @Override
            public AbstractPower create() {
                return new EternalFrostPower(p, eternalFrost);
            }
        });
        final int thornBulwark = pp.getThornBulwarkStacks();
        syncPowerAmount(p, ThornBulwarkPower.POWER_ID, thornBulwark, new PowerFactory() {
            @Override
            public AbstractPower create() {
                return new ThornBulwarkPower(p, thornBulwark);
            }
        });
        final int shatteredTree = pp.getWorldTreeStacks();
        syncPowerAmount(p, ShatteredTreePower.POWER_ID, shatteredTree, new PowerFactory() {
            @Override
            public AbstractPower create() {
                return new ShatteredTreePower(p, shatteredTree);
            }
        });

        if (AbstractDungeon.getMonsters() == null || AbstractDungeon.getMonsters().monsters == null) {
            return;
        }
        for (final AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (monster.isDeadOrEscaped()) {
                continue;
            }
            EnemyState state = BATTLEFIELD.getEnemy(enemyKey(monster));
            if (state == null) {
                continue;
            }
            final int frost = state.getFrostStacks();
            syncPowerAmount(monster, FrostMarkPower.POWER_ID, frost, new PowerFactory() {
                @Override
                public AbstractPower create() {
                    return new FrostMarkPower(monster, frost);
                }
            });
            final int wildfire = state.getWildfireStacks();
            syncPowerAmount(monster, WildfirePower.POWER_ID, wildfire, new PowerFactory() {
                @Override
                public AbstractPower create() {
                    return new WildfirePower(monster, wildfire);
                }
            });
            final int briar = state.getBriarRootTurns();
            syncPowerAmount(monster, BriarRootPower.POWER_ID, briar, new PowerFactory() {
                @Override
                public AbstractPower create() {
                    return new BriarRootPower(monster, briar);
                }
            });
        }
    }

    private static void syncPowerAmount(AbstractCreature owner, String powerId, int targetAmount,
                                        PowerFactory factory) {
        AbstractPower existing = owner.getPower(powerId);
        if (targetAmount <= 0) {
            if (existing != null) {
                AbstractDungeon.actionManager.addToBottom(
                        new RemoveSpecificPowerAction(owner, AbstractDungeon.player, powerId));
            }
        } else if (existing == null) {
            AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(owner, AbstractDungeon.player, factory.create(), targetAmount));
        } else if (existing.amount != targetAmount) {
            existing.amount = targetAmount;
            existing.updateDescription();
        }
    }

    /**
     * Triggered by {@link PhoenixEmberPower} when preventing lethal damage once per combat.
     * Mirrors both the 6 AoE solar rebirth Flame damage and all triggered rebirth terrain reactions.
     *
     * @param emberStacks active Phoenix Ember stacks
     * @return revived HP value
     */
    public static int triggerPhoenixRebirth(int emberStacks) {
        int revived = BATTLEFIELD.triggerPhoenixRebirthIfLethal(0);
        if (revived <= 0) {
            revived = Math.max(8, emberStacks * 3);
        }
        if (AbstractDungeon.player != null && AbstractDungeon.actionManager != null) {
            AbstractDungeon.actionManager.addToBottom(new DamageAllEnemiesAction(
                    AbstractDungeon.player,
                    DamageInfo.createDamageMatrix(6, true),
                    DamageInfo.DamageType.THORNS,
                    AbstractGameAction.AttackEffect.FIRE
            ));
            handleReactions(BATTLEFIELD.getLastRebirthReactions(), true);
        }
        syncPowersFromBattlefield();
        return revived;
    }

    private static List<AbstractMonster> findTargetsForEvent(ReactionEvent event) {
        List<AbstractMonster> matched = new ArrayList<AbstractMonster>();
        if (AbstractDungeon.getMonsters() == null || AbstractDungeon.getMonsters().monsters == null) {
            return matched;
        }
        String targetEnemyId = event.getTargetEnemyId();
        for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
            if (monster.isDeadOrEscaped()) {
                continue;
            }
            if (targetEnemyId != null) {
                if (targetEnemyId.equals(enemyKey(monster))) {
                    matched.add(monster);
                }
            } else if (resolveZoneForMonster(monster) == event.getTargetZone()) {
                matched.add(monster);
            }
        }
        return matched;
    }

    private static AbstractGameAction.AttackEffect attackEffectForReaction(ReactionType type) {
        if (type == ReactionType.WILDFIRE) {
            return AbstractGameAction.AttackEffect.FIRE;
        }
        if (type == ReactionType.ELECTRIFIED_MIST) {
            return AbstractGameAction.AttackEffect.LIGHTNING;
        }
        if (type == ReactionType.BRIAR_BIND) {
            return AbstractGameAction.AttackEffect.POISON;
        }
        return AbstractGameAction.AttackEffect.BLUNT_HEAVY;
    }

    private static void applyTurnTickDamages(List<TurnTickEvent> ticks) {
        if (ticks == null || ticks.isEmpty()
                || AbstractDungeon.player == null
                || AbstractDungeon.actionManager == null
                || AbstractDungeon.getMonsters() == null
                || AbstractDungeon.getMonsters().monsters == null) {
            return;
        }
        for (TurnTickEvent tick : ticks) {
            for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
                if (!monster.isDeadOrEscaped() && tick.getEnemyId().equals(enemyKey(monster))) {
                    AbstractDungeon.actionManager.addToBottom(new DamageAction(
                            monster,
                            new DamageInfo(AbstractDungeon.player, tick.getDamageDealt(), DamageInfo.DamageType.THORNS),
                            tick.isWildfire()
                                    ? AbstractGameAction.AttackEffect.FIRE
                                    : AbstractGameAction.AttackEffect.POISON
                    ));
                    break;
                }
            }
        }
    }

    @Override
    public void receiveEditCards() {
        if (!SrStsConfig.isEnableSharedPool()) {
            return;
        }
        // Hakuto (7)
        BaseMod.addCard(new FrostWardCard());
        BaseMod.addCard(new GlacialLanceCard());
        BaseMod.addCard(new BlizzardApproachesCard());
        BaseMod.addCard(new CrystalGuardCard());
        BaseMod.addCard(new ShatterSpikeCard());
        BaseMod.addCard(new WhiteLotusHymnCard());
        BaseMod.addCard(new EternalFrostCard());
        // Sekien (7)
        BaseMod.addCard(new SparkStrikeCard());
        BaseMod.addCard(new CinderSweepCard());
        BaseMod.addCard(new BlazingStarlanceCard());
        BaseMod.addCard(new EmberReclaimCard());
        BaseMod.addCard(new WildfireArcCard());
        BaseMod.addCard(new FlameBladeDescentCard());
        BaseMod.addCard(new PhoenixAscensionCard());
        // Dark Shadow (7)
        BaseMod.addCard(new RiftShoveCard());
        BaseMod.addCard(new GalePulseLeftCard());
        BaseMod.addCard(new VantageLeapCard());
        BaseMod.addCard(new ShadowBladeCard());
        BaseMod.addCard(new RiftRamCard());
        BaseMod.addCard(new AbyssalSnipeCard());
        BaseMod.addCard(new AllShadowsAsOneCard());
        // Aoiro (7)
        BaseMod.addCard(new ThornSproutCard());
        BaseMod.addCard(new BriarSnareCard());
        BaseMod.addCard(new StoneBulwarkCard());
        BaseMod.addCard(new VenomPierceCard());
        BaseMod.addCard(new ParasiticSpreadCard());
        BaseMod.addCard(new ThornBulwarkCard());
        BaseMod.addCard(new StarDevouringBrambleCard());
        // Ashen (8)
        BaseMod.addCard(new AshCatalystCard());
        BaseMod.addCard(new StormConduitCard());
        BaseMod.addCard(new MistVeilCard());
        BaseMod.addCard(new CinderMistAlchemyCard());
        BaseMod.addCard(new TempestArcCard());
        BaseMod.addCard(new SolarCataclysmCard());
        BaseMod.addCard(new ShatteredConvergenceCard());
        BaseMod.addCard(new WorldTreeSanctuaryCard());
    }

    @Override
    public void receiveEditRelics() {
        if (!SrStsConfig.isEnableSharedPool()) {
            return;
        }
        BaseMod.addRelic(new AstrolabeShardRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FrostplumHairpinRelic(), RelicType.SHARED);
        BaseMod.addRelic(new EmberFlintRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BrambleSignetRelic(), RelicType.SHARED);
        BaseMod.addRelic(new CinderLensRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GlacialCoreRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ShatteredSeedRelic(), RelicType.SHARED);
        BaseMod.addRelic(new StormCompassRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ShatteredRealmsCrownRelic(), RelicType.SHARED);
        BaseMod.addRelic(new AstralCrucibleRelic(), RelicType.SHARED);
    }

    @Override
    public void receiveEditStrings() {
        // Always load English first as an NPE-proof fallback for unsupported game languages.
        loadStringsForLocale("eng");
        String lang = getLocaleFolder();
        if (!"eng".equals(lang)) {
            loadStringsForLocale(lang);
        }
    }

    private static void loadStringsForLocale(String locale) {
        String base = "srsts/localization/" + locale + "/";
        BaseMod.loadCustomStringsFile(CardStrings.class, base + "cards.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, base + "relics.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, base + "powers.json");
        BaseMod.loadCustomStringsFile(PotionStrings.class, base + "potions.json");
        BaseMod.loadCustomStringsFile(UIStrings.class, base + "ui.json");
    }

    @Override
    public void receiveEditKeywords() {
        String lang = getLocaleFolder();
        String path = "srsts/localization/" + lang + "/keywords.json";
        if (Gdx.files == null || !Gdx.files.internal(path).exists()) {
            path = "srsts/localization/eng/keywords.json";
        }
        if (Gdx.files == null || !Gdx.files.internal(path).exists()) {
            return;
        }
        String json = Gdx.files.internal(path).readString(StandardCharsets.UTF_8.name());
        KeywordEntry[] entries = new Gson().fromJson(json, KeywordEntry[].class);
        if (entries == null) {
            return;
        }
        for (KeywordEntry entry : entries) {
            if (entry == null || entry.NAMES == null || entry.NAMES.length == 0 || entry.DESCRIPTION == null) {
                continue;
            }
            String[] lowered = new String[entry.NAMES.length];
            for (int i = 0; i < entry.NAMES.length; i++) {
                lowered[i] = entry.NAMES[i] == null ? "" : entry.NAMES[i].trim().toLowerCase(Locale.ROOT);
            }
            BaseMod.addKeyword(MOD_ID, entry.PROPER_NAME, lowered, entry.DESCRIPTION);
        }
    }

    @Override
    public void receivePostInitialize() {
        // Register all 3 elemental potions inside receivePostInitialize (never in constructor).
        if (SrStsConfig.isEnablePotions()) {
            BaseMod.addPotion(FrostbiteDraughtPotion.class,
                    new Color(0.26f, 0.78f, 0.96f, 1.0f),
                    new Color(0.76f, 0.94f, 1.00f, 1.0f),
                    new Color(0.95f, 0.99f, 1.00f, 1.0f),
                    FrostbiteDraughtPotion.ID);
            BaseMod.addPotion(WildfireFlaskPotion.class,
                    new Color(0.96f, 0.34f, 0.14f, 1.0f),
                    new Color(1.00f, 0.72f, 0.22f, 1.0f),
                    new Color(1.00f, 0.92f, 0.56f, 1.0f),
                    WildfireFlaskPotion.ID);
            BaseMod.addPotion(RiftShiftTonicPotion.class,
                    new Color(0.56f, 0.28f, 0.88f, 1.0f),
                    new Color(0.84f, 0.52f, 1.00f, 1.0f),
                    new Color(0.46f, 0.92f, 0.98f, 1.0f),
                    RiftShiftTonicPotion.ID);
        }

        Texture badge = TextureLoader.getTexture(BADGE_PATH);
        ModPanel settingsPanel = new ModPanel();
        boolean isJpn = "jpn".equals(getLocaleFolder());
        BitmapFont toggleFont = isJpn ? FontHelper.tipBodyFont : FontHelper.charDescFont;
        BitmapFont buttonFont = isJpn ? FontHelper.tipBodyFont : FontHelper.cardDescFont_N;
        float rowStep = isJpn ? 54.0f : 50.0f;
        float secondBtnX = isJpn ? 810.0f : 730.0f;
        float linkCol2X = isJpn ? 710.0f : 660.0f;
        float linkCol3X = isJpn ? 1080.0f : 990.0f;

        UIStrings aboutUi = CardCrawlGame.languagePack.getUIString(ABOUT_UI_ID);
        UIStrings configUi = CardCrawlGame.languagePack.getUIString(CONFIG_UI_ID);
        UIStrings reactionsUi = CardCrawlGame.languagePack.getUIString(REACTIONS_UI_ID);
        UIStrings trialsUi = CardCrawlGame.languagePack.getUIString(TRIALS_UI_ID);

        String[] about = (aboutUi != null && aboutUi.TEXT != null && aboutUi.TEXT.length >= 7)
                ? aboutUi.TEXT
                : new String[]{
                        "Shattered Realms: Terrain Weaver v1.0.0",
                        "5-zone elemental battlefield, 6 reactions, 36 cards, 10 relics, 3 potions & 8 Trials",
                        "Play Web Demo",
                        "Shattered Realms Site",
                        "Hoshivel Portal",
                        "GitHub Repo",
                        "Report Issues"
                };
        String[] cfg = (configUi != null && configUi.TEXT != null && configUi.TEXT.length >= 6)
                ? configUi.TEXT
                : new String[]{
                        "Enable Shared Colorless Card & Relic Pool",
                        "Show 5-Zone Live Terrain Battlefield HUD",
                        "Enable 3 Elemental Potions",
                        "Reaction Codex (Next)",
                        "Trial Sandbox (Next Stage)",
                        "Run DFS Trial Verification"
                };
        final String[] reactions = (reactionsUi != null && reactionsUi.TEXT != null && reactionsUi.TEXT.length >= 6)
                ? reactionsUi.TEXT
                : new String[]{
                        "Wildfire (Flame + Vine)",
                        "Steam Meltdown (Flame + Frost)",
                        "Permafrost Shatter (3x Frost)",
                        "Briar Bind (Rift into Vine)",
                        "Wall Slam (Rift into Wall/Edge)",
                        "Electrified Mist (Storm/Ash + Steam/Frost)"
                };
        final String trialPrefix = (trialsUi != null && trialsUi.TEXT != null && trialsUi.TEXT.length >= 2)
                ? trialsUi.TEXT[1]
                : "Optimal Solution: ";

        codexIndex = 0;
        codexDisplayText = "[1/" + reactions.length + "] " + reactions[0];
        trialStageIndex = 1;
        trialDisplayText = formatTrialBrief(TerrainTrialCatalog.getTrial(trialStageIndex));

        // Title and subtitle (1920x1080 virtual coordinates).
        settingsPanel.addUIElement(new ModLabel(about[0], 350.0f, 775.0f, settingsPanel, noOpLabel()));
        settingsPanel.addUIElement(new ModLabel(about[1], 350.0f, 728.0f, settingsPanel, noOpLabel()));

        // Three SpireConfig-persisted toggles with locale-aware spacing.
        settingsPanel.addUIElement(new ModLabeledToggleButton(
                cfg[0], 350.0f, 655.0f, Color.WHITE, toggleFont,
                SrStsConfig.isEnableSharedPool(), settingsPanel, noOpLabel(),
                new Consumer<ModToggleButton>() {
                    @Override
                    public void accept(ModToggleButton button) {
                        SrStsConfig.setEnableSharedPool(button.enabled);
                    }
                }
        ));
        settingsPanel.addUIElement(new ModLabeledToggleButton(
                cfg[1], 350.0f, 655.0f - rowStep, Color.WHITE, toggleFont,
                SrStsConfig.isShowTerrainHud(), settingsPanel, noOpLabel(),
                new Consumer<ModToggleButton>() {
                    @Override
                    public void accept(ModToggleButton button) {
                        SrStsConfig.setShowTerrainHud(button.enabled);
                    }
                }
        ));
        settingsPanel.addUIElement(new ModLabeledToggleButton(
                cfg[2], 350.0f, 655.0f - rowStep * 2.0f, Color.WHITE, toggleFont,
                SrStsConfig.isEnablePotions(), settingsPanel, noOpLabel(),
                new Consumer<ModToggleButton>() {
                    @Override
                    public void accept(ModToggleButton button) {
                        SrStsConfig.setEnablePotions(button.enabled);
                    }
                }
        ));

        // Interactive Reaction Codex stepper.
        settingsPanel.addUIElement(new ModLabeledButton(
                cfg[3], 350.0f, 468.0f, Color.WHITE, Color.GOLD, buttonFont, settingsPanel,
                new Consumer<ModLabeledButton>() {
                    @Override
                    public void accept(ModLabeledButton button) {
                        codexIndex = (codexIndex + 1) % reactions.length;
                        codexDisplayText = "[" + (codexIndex + 1) + "/" + reactions.length + "] " + reactions[codexIndex];
                    }
                }
        ));
        settingsPanel.addUIElement(new ModLabel(codexDisplayText, 350.0f, 422.0f, settingsPanel,
                new Consumer<ModLabel>() {
                    @Override
                    public void accept(ModLabel label) {
                        label.text = codexDisplayText;
                    }
                }
        ));

        // Interactive 8-Stage Trial Sandbox + live DFS solver preview.
        settingsPanel.addUIElement(new ModLabeledButton(
                cfg[4], 350.0f, 352.0f, Color.WHITE, Color.GOLD, buttonFont, settingsPanel,
                new Consumer<ModLabeledButton>() {
                    @Override
                    public void accept(ModLabeledButton button) {
                        trialStageIndex = (trialStageIndex % TerrainTrialCatalog.STAGE_COUNT) + 1;
                        trialDisplayText = formatTrialBrief(TerrainTrialCatalog.getTrial(trialStageIndex));
                    }
                }
        ));
        settingsPanel.addUIElement(new ModLabeledButton(
                cfg[5], secondBtnX, 352.0f, Color.WHITE, Color.GOLD, buttonFont, settingsPanel,
                new Consumer<ModLabeledButton>() {
                    @Override
                    public void accept(ModLabeledButton button) {
                        TrialDefinition trial = TerrainTrialCatalog.getTrial(trialStageIndex);
                        TrialSolveReport report = TerrainTrialCatalog.solveTrial(trial);
                        trialDisplayText = trialPrefix + report.formatSummary();
                    }
                }
        ));
        settingsPanel.addUIElement(new ModLabel(trialDisplayText, 350.0f, 306.0f, settingsPanel,
                new Consumer<ModLabel>() {
                    @Override
                    public void accept(ModLabel label) {
                        label.text = trialDisplayText;
                    }
                }
        ));

        // Official HTTPS allowlisted ecosystem links (strictly gated by SrLinks.isAllowedUrl).
        addLinkButton(settingsPanel, about[2], 350.0f, 222.0f, buttonFont, SrLinks.DEMO_URL);
        addLinkButton(settingsPanel, about[3], linkCol2X, 222.0f, buttonFont, SrLinks.SITE_URL);
        addLinkButton(settingsPanel, about[4], linkCol3X, 222.0f, buttonFont, SrLinks.HOSHIVEL_URL);
        addLinkButton(settingsPanel, about[5], 350.0f, 162.0f, buttonFont, SrLinks.REPO_URL);
        addLinkButton(settingsPanel, about[6], linkCol2X, 162.0f, buttonFont, SrLinks.ISSUES_URL);

        BaseMod.registerModBadge(badge, MOD_NAME, AUTHOR, about[1], settingsPanel);
    }

    private static String formatTrialBrief(TrialDefinition trial) {
        return "[" + trial.getStageNumber() + "/" + TerrainTrialCatalog.STAGE_COUNT + "] "
                + trial.getTitle() + " - " + trial.getObjective();
    }

    private void addLinkButton(ModPanel panel, String label, float x, float y,
                               BitmapFont font, final String targetUrl) {
        panel.addUIElement(new ModLabeledButton(
                label,
                x,
                y,
                Color.WHITE,
                Color.GOLD,
                font,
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
        BATTLEFIELD.reset();
        STUNNED_MOVES.clear();
        awaitingFirstTurn = true;
        syncEnemiesWithDungeon();

        // Single deterministic owner for all 10 relic combat-start terrain & modifier hooks.
        if (AbstractDungeon.player != null && AbstractDungeon.player.relics != null) {
            for (AbstractRelic relic : AbstractDungeon.player.relics) {
                if (relic.relicId != null && SrRelicCatalog.contains(relic.relicId)) {
                    relic.flash();
                    SrRelicCatalog.onBattleStart(relic.relicId, BATTLEFIELD);
                }
            }
        }
        syncPowersFromBattlefield();
    }

    @Override
    public void receivePostBattle(AbstractRoom room) {
        BATTLEFIELD.reset();
        STUNNED_MOVES.clear();
        awaitingFirstTurn = true;
    }

    @Override
    public void receiveOnPlayerTurnStart() {
        if (awaitingFirstTurn) {
            awaitingFirstTurn = false;
            return;
        }
        // An extra turn (Vault) skips the monsters' turn: whoever is stunned has yet to miss one.
        if (!AbstractDungeon.getCurrRoom().skipMonsterTurn) {
            STUNNED_MOVES.wakeAll();
        }
        syncEnemiesWithDungeon();
        List<TurnTickEvent> ticks = BATTLEFIELD.advanceTurnWithEvents();
        applyTurnTickDamages(ticks);

        // Mirror ThornBulwark bleed Block + EternalFrost turn-start reactions and AstralCrucible triggers.
        if (AbstractDungeon.player != null && AbstractDungeon.actionManager != null) {
            AbstractPlayer p = AbstractDungeon.player;
            if (BATTLEFIELD.getLastBlockGained() > 0) {
                AbstractDungeon.actionManager.addToBottom(
                        new GainBlockAction(p, p, BATTLEFIELD.getLastBlockGained()));
            }
            if (BATTLEFIELD.getLastEnergyGained() > 0) {
                AbstractDungeon.actionManager.addToBottom(
                        new GainEnergyAction(BATTLEFIELD.getLastEnergyGained()));
            }
            if (BATTLEFIELD.getLastCardsDrawn() > 0) {
                AbstractDungeon.actionManager.addToBottom(
                        new DrawCardAction(p, BATTLEFIELD.getLastCardsDrawn()));
            }
        }
        handleReactions(BATTLEFIELD.getLastTurnStartReactions(), false);
        syncPowersFromBattlefield();
    }

    @Override
    public void receivePostRender(SpriteBatch sb) {
        TerrainHudWidget.render(sb, BATTLEFIELD);
    }
}
