package io.github.crittertrail;

/** Common-side species data. IDs are part of world saves: do not rename released entries. */
public enum PetSpecies {
    CRAB("crab", .78F, .49F, .33F, 10, .24, .25F, 0xBC4839, 0xF0AC70,
            "kelp_bite", "shellfish_platter", "tide_ball"),
    DEER("deer", .91F, 1.74F, 1.43F, 18, .30, .53F, 0x925634, 0xF2D7A5,
            "apple_slice", "orchard_mash", "willow_ring"),
    HAMSTER("hamster", .54F, .47F, .34F, 8, .26, .28F, 0xD49954, 0xF9DFBC,
            "seed_cluster", "grain_porridge", "chew_block"),
    CHAMELEON("chameleon", .62F, .90F, .72F, 10, .23, .29F, 0x5C9C4B, 0xC0DB75,
            "berry_lure", "honeyfruit_bowl", "vine_knot"),
    SNAKE("snake", .84F, .71F, .58F, 12, .27, .35F, 0xBE844F, 0x654635,
            "egg_morsel", "hunter_platter", "rattle_rope"),
    RED_PANDA("red_panda", .77F, .79F, .62F, 14, .26, .35F, 0xAC4C2B, 0xF1D9AF,
            "bamboo_berry_bite", "bamboo_fruit_bowl", "bamboo_spinner"),
    DEWBACK_SHREW("dewback_shrew", .48F, .39F, .28F, 8, .27, .23F, 0x587D59, 0xBAEDAC,
            "dew_sugar_seed", "berry_grain_bowl", "moss_puff"),
    KILNCREST_JERBOA("kilncrest_jerboa", .56F, .77F, .61F, 10, .29, .27F, 0xCC9265, 0xA64632,
            "toasted_seeds", "melon_root_platter", "clay_rattle"),
    FROSTCLAW_BADGER("frostclaw_badger", .81F, .66F, .51F, 16, .25, .38F, 0xDCE7ED, 0x485568,
            "snowberry_crunch", "winter_fruit_platter", "spruce_roller");

    public final String id;
    public final float width, height, eyeHeight;
    public final double health, speed;
    public final float shadow;
    public final int eggBase, eggSpots;
    public final String treat, meal, toy;

    public boolean allowsDeathRewards() {
        return this == CRAB || this == HAMSTER || this == SNAKE;
    }

    PetSpecies(String id, float width, float height, float eyeHeight, double health, double speed,
               float shadow, int eggBase, int eggSpots, String treat, String meal, String toy) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.eyeHeight = eyeHeight;
        this.health = health;
        this.speed = speed;
        this.shadow = shadow;
        this.eggBase = eggBase;
        this.eggSpots = eggSpots;
        this.treat = treat;
        this.meal = meal;
        this.toy = toy;
    }
}
