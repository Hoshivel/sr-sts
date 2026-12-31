package com.hoshivel.srsts.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catalog of all 8 custom Shattered Realms combat powers (3 debuffs + 5 buffs)
 * and their 32x32 / 84x84 icon asset paths.
 */
public final class SrPowerCatalog {
    public static final String MOD_ID = "sr_sts";

    public static final String FROST_MARK_ID = MOD_ID + ":FrostMark";
    public static final String WILDFIRE_ID = MOD_ID + ":Wildfire";
    public static final String BRIAR_ROOT_ID = MOD_ID + ":BriarRoot";
    public static final String HIGH_GROUND_ID = MOD_ID + ":HighGround";
    public static final String PHOENIX_EMBER_ID = MOD_ID + ":PhoenixEmber";
    public static final String ETERNAL_FROST_ID = MOD_ID + ":EternalFrost";
    public static final String THORN_BULWARK_ID = MOD_ID + ":ThornBulwark";
    public static final String SHATTERED_TREE_ID = MOD_ID + ":ShatteredTree";

    public enum PowerPolarity {
        BUFF,
        DEBUFF
    }

    /**
     * Immutable specification for a custom power.
     */
    public static final class PowerDefinition {
        private final String id;
        private final String key;
        private final PowerPolarity polarity;
        private final String icon32Path;
        private final String icon84Path;

        PowerDefinition(String key, PowerPolarity polarity, String iconSlug) {
            this.id = MOD_ID + ":" + key;
            this.key = key;
            this.polarity = polarity;
            this.icon32Path = "srsts/images/powers/" + iconSlug + "_32.png";
            this.icon84Path = "srsts/images/powers/" + iconSlug + "_84.png";
        }

        public String getId() {
            return id;
        }

        public String getKey() {
            return key;
        }

        public PowerPolarity getPolarity() {
            return polarity;
        }

        public String getIcon32Path() {
            return icon32Path;
        }

        public String getIcon84Path() {
            return icon84Path;
        }
    }

    private static final List<PowerDefinition> ALL_POWERS;
    private static final Map<String, PowerDefinition> POWERS_BY_ID;

    static {
        List<PowerDefinition> list = new ArrayList<PowerDefinition>(8);
        list.add(new PowerDefinition("FrostMark", PowerPolarity.DEBUFF, "frost_mark"));
        list.add(new PowerDefinition("Wildfire", PowerPolarity.DEBUFF, "wildfire"));
        list.add(new PowerDefinition("BriarRoot", PowerPolarity.DEBUFF, "briar_root"));
        list.add(new PowerDefinition("HighGround", PowerPolarity.BUFF, "high_ground"));
        list.add(new PowerDefinition("PhoenixEmber", PowerPolarity.BUFF, "phoenix_ember"));
        list.add(new PowerDefinition("EternalFrost", PowerPolarity.BUFF, "eternal_frost"));
        list.add(new PowerDefinition("ThornBulwark", PowerPolarity.BUFF, "thorn_bulwark"));
        list.add(new PowerDefinition("ShatteredTree", PowerPolarity.BUFF, "shattered_tree"));

        ALL_POWERS = Collections.unmodifiableList(list);
        Map<String, PowerDefinition> byId = new LinkedHashMap<String, PowerDefinition>();
        for (PowerDefinition p : list) {
            byId.put(p.getId(), p);
        }
        POWERS_BY_ID = Collections.unmodifiableMap(byId);
    }

    private SrPowerCatalog() {
    }

    public static List<PowerDefinition> allPowers() {
        return ALL_POWERS;
    }

    public static PowerDefinition getPower(String id) {
        PowerDefinition def = POWERS_BY_ID.get(id);
        if (def == null) {
            throw new IllegalArgumentException("Unknown power id: " + id);
        }
        return def;
    }

    public static boolean contains(String id) {
        return id != null && POWERS_BY_ID.containsKey(id);
    }
}
