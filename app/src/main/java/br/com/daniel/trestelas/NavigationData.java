package br.com.daniel.trestelas;

/** Chaves compartilhadas dos extras; evita divergências entre envio e leitura. */
public final class NavigationData {
    public static final String NAME = "br.com.daniel.trestelas.NAME";
    public static final String CITY = "br.com.daniel.trestelas.CITY";
    public static final String COLOR = "br.com.daniel.trestelas.COLOR";
    public static final String COLOR_RESPONSE = "br.com.daniel.trestelas.COLOR_RESPONSE";

    private NavigationData() { }

    public static String safe(String value) {
        return value == null ? "" : value;
    }
}
