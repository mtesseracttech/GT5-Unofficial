package gregtech.api.enums;

import java.util.BitSet;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.IIconContainer;
import gregtech.client.iconContainers.items.GTMaterialItemIconContainer;

/**
 * Lets resource packs give a single material its own generated item icons, without any code change.
 *
 * <p>
 * For every icon a material's generated items use, the textures are looked up at
 * {@code materialicons/MATERIAL/<material name>/<icon>[_OVERLAY].png}, for example
 * {@code materialicons/MATERIAL/Tungsten/ingotHot_OVERLAY.png}. Each of the two files is optional: a missing one is
 * taken from the material's {@link TextureSet}, including any {@link TextureSet#withCustomTextures} overrides. When
 * neither file exists, the material's icon is exactly its TextureSet icon and nothing is registered.
 */
public final class MaterialIconOverrides {

    private static final String DIRECTORY = Textures.TextureMaterialIconDirectory + "MATERIAL/";

    /** The TextureSet icon indices each material's generated items use. Only filled on the client. */
    private static final Map<Materials, BitSet> USED_ITEM_ICONS = new IdentityHashMap<>();

    /** Icons for the materials that have at least one override file. Rebuilt on every item icon load. */
    private static Map<Materials, IIconContainer[]> itemIcons = Collections.emptyMap();

    private MaterialIconOverrides() {}

    /**
     * Records that a generated item of the given material uses the given TextureSet icon, so that an override for it
     * is looked up on icon load.
     */
    public static void trackItemIcon(Materials material, int textureIndex) {
        if (FMLLaunchHandler.side() != Side.CLIENT) return;
        if (material == null || textureIndex < 0 || textureIndex >= material.mIconSet.mTextures.length) return;
        USED_ITEM_ICONS.computeIfAbsent(material, m -> new BitSet())
            .set(textureIndex);
    }

    /**
     * @return the material's own icon for the given TextureSet index if a resource pack provides one, otherwise the
     *         icon of the material's TextureSet
     */
    public static IIconContainer getItemIcon(@NotNull Materials material, int textureIndex) {
        if (!itemIcons.isEmpty()) {
            IIconContainer[] icons = itemIcons.get(material);
            if (icons != null && icons[textureIndex] != null) return icons[textureIndex];
        }
        return material.mIconSet.mTextures[textureIndex];
    }

    /**
     * Looks up the override textures of all tracked icons and registers the ones that exist. Runs on every item icon
     * load, so files added or removed by a resource reload are picked up.
     */
    public static void loadItemIcons() {
        Map<Materials, IIconContainer[]> loaded = new IdentityHashMap<>();
        MaterialIconRegistry.IconType[] types = MaterialIconRegistry.IconType.VALUES;

        for (Map.Entry<Materials, BitSet> entry : USED_ITEM_ICONS.entrySet()) {
            Materials material = entry.getKey();
            BitSet used = entry.getValue();
            for (int i = used.nextSetBit(0); i >= 0; i = used.nextSetBit(i + 1)) {
                if ("/void".equals(types[i].suffix)) continue;

                IIconContainer icon = GTMaterialItemIconContainer.create(
                    Mods.GregTech.resourceDomain,
                    DIRECTORY + material.mName + types[i].suffix,
                    material.mIconSet.mTextures[i],
                    GregTechAPI.sItemIcons);
                if (icon != null) {
                    loaded.computeIfAbsent(material, m -> new IIconContainer[types.length])[i] = icon;
                }
            }
        }

        itemIcons = loaded.isEmpty() ? Collections.emptyMap() : loaded;
    }
}
