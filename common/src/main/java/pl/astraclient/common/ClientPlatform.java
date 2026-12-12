package pl.astraclient.common;

/**
 * Minecraft-independent information exposed by a version adapter.
 * Keep Minecraft-specific classes out of this shared contract.
 */
public interface ClientPlatform {
    String minecraftVersion();

    String loaderName();

    String loaderVersion();
}
