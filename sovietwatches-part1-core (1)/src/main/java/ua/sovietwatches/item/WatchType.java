package ua.sovietwatches.item;

public enum WatchType {
    KOMANDIRSKIE("watch_komandirskie", 1965, "2414A", 45),
    RAKETA_COPERNICUS("watch_raketa_copernicus", 1981, "2609.NP", 40),
    SLAVA_TANK("watch_slava_tank", 1978, "2428", 50),
    VOSTOK_AMPHIBIA("watch_vostok_amphibia", 1967, "2416B", 60),
    POLJOT_STURMANSKIE("watch_poljot_sturmanskie", 1961, "3133", 55);

    public final String registryName;
    public final int year;
    public final String caliber;
    public final int cooldownSeconds;

    WatchType(String registryName, int year, String caliber, int cooldownSeconds) {
        this.registryName = registryName;
        this.year = year;
        this.caliber = caliber;
        this.cooldownSeconds = cooldownSeconds;
    }
}
