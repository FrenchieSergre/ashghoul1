package com.example.ashghoul;

/** Все персонажи придуманы для этого мода. Здесь удобно менять баланс. */
public enum Kind {
    KRAYNOVA("kraynova", true, 30, 4, 0.30),
    PLATON("platon", true, 60, 7, 0.27),
    MARK("mark", false, 30, 5, 0.32),
    AGATA("agata", false, 40, 4, 0.30),
    GLYBA("glyba", false, 90, 9, 0.23),
    TUMAN("tuman", false, 200, 12, 0.31);

    final String id;
    final boolean hunter;
    final double health, damage, speed;

    Kind(String id, boolean hunter, double health, double damage, double speed) {
        this.id = id; this.hunter = hunter; this.health = health; this.damage = damage; this.speed = speed;
    }
}
