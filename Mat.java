package cz.anythinggear;

/** Vsechny materialy. tier: 0=drevo 1=kamen 2=zelezo 3=diamant 4=netherite (jake bloky jdou tezit). */
public enum Mat {
	//            id            armorBase  helm chest legs boots  tough  kb    ench toolDur speed dmg  tier
	CLAY       ("clay",         2,   1, 2, 1, 1,   0f, 0f,    5,   25,   2.0f, 0.0f, 0),
	SAND       ("sand",         2,   1, 2, 1, 1,   0f, 0f,    5,   25,   2.0f, 0.0f, 0),
	GRAVEL     ("gravel",       3,   1, 2, 2, 1,   0f, 0f,    5,   35,   2.0f, 0.0f, 0),
	FEATHER    ("feather",      1,   1, 1, 1, 1,   0f, 0f,    5,   15,   2.0f, 0.0f, 0),
	WOOD       ("wood",        12,   2, 3, 2, 1,   0f, 0f,   10,  200,   4.0f, 1.0f, 1),
	HAY        ("hay",          8,   1, 3, 2, 1,   0f, 0f,    8,   80,   3.0f, 0.5f, 0),
	SUGARCANE  ("sugarcane",    5,   1, 2, 2, 1,   0f, 0f,    8,   50,   6.0f, 0.5f, 0),
	REDSTONE   ("redstone",    25,   3, 6, 5, 2,   1f, 0f,   14,  800,   7.0f, 2.5f, 2),
	OBSIDIAN   ("obsidian",    35,   3, 8, 6, 3,   2f, 0.05f,15, 1800,   8.5f, 3.5f, 3),
	EMERALD    ("emerald",     42,   4, 9, 7, 4,   4f, 0.15f,25, 2600,  10.0f, 5.0f, 4),
	TNT        ("tnt",         15,   2, 5, 4, 2,   0f, 0f,   12,  250,   6.0f, 2.0f, 2),
	END_CRYSTAL("end_crystal", 30,   3, 7, 5, 2,   1f, 0f,   18, 1000,   8.0f, 3.0f, 3),
	AMETHYST   ("amethyst",    20,   2, 6, 5, 2,   0.5f, 0f, 20,  500,   6.5f, 2.25f, 2),
	COAL       ("coal",        14,   2, 4, 3, 2,   0f, 0f,   10,  200,   5.0f, 1.5f, 1),
	LAVA       ("lava",        35,   3, 8, 6, 3,   2f, 0f,   15, 1800,   8.5f, 3.5f, 3),
	WATER      ("water",       35,   3, 8, 6, 3,   2f, 0f,   15, 1800,   8.5f, 3.5f, 3);

	public final String id;
	public final int armorBase;
	public final int[] defense; // helma, hrudnik, kalhoty, boty
	public final float toughness, knockbackRes;
	public final int enchant, toolDurability;
	public final float toolSpeed, toolDamage;
	public final int tier;

	Mat(String id, int armorBase, int h, int c, int l, int b, float toughness, float kb,
		int enchant, int toolDur, float speed, float dmg, int tier) {
		this.id = id;
		this.armorBase = armorBase;
		this.defense = new int[] {h, c, l, b};
		this.toughness = toughness;
		this.knockbackRes = kb;
		this.enchant = enchant;
		this.toolDurability = toolDur;
		this.toolSpeed = speed;
		this.toolDamage = dmg;
		this.tier = tier;
	}
}
