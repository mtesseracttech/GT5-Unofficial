package gregtech.client.iconContainers.items;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.util.client.ResourceUtils;

/**
 * An item icon container for a single material's own icon, used by {@link gregtech.api.enums.MaterialIconOverrides}.
 * Its base icon and _OVERLAY icon are each optional: whichever file is missing is taken from the fallback container
 * (the material's {@link gregtech.api.enums.TextureSet} icon).
 */
public class GTMaterialItemIconContainer extends AbstractItemIconContainer {

    private final @Nullable IIcon icon, overlay;
    private final @NotNull IIconContainer fallback;

    private GTMaterialItemIconContainer(@Nullable IIcon icon, @Nullable IIcon overlay,
        @NotNull IIconContainer fallback) {
        this.icon = icon;
        this.overlay = overlay;
        this.fallback = fallback;
    }

    /**
     * Registers the icon and _OVERLAY textures at the given path, if they exist.
     *
     * @return the container, or {@code null} if neither texture exists (nothing is registered in that case)
     */
    public static @Nullable IIconContainer create(@NotNull String domain, @NotNull String iconPath,
        @NotNull IIconContainer fallback, @NotNull IIconRegister register) {
        IIcon icon = registerIfExists(domain, iconPath, register);
        IIcon overlay = registerIfExists(domain, iconPath + Textures.OverlaySuffix, register);
        if (icon == null && overlay == null) return null;
        return new GTMaterialItemIconContainer(icon, overlay, fallback);
    }

    private static @Nullable IIcon registerIfExists(String domain, String path, IIconRegister register) {
        ResourceLocation resource = ResourceUtils.getCompleteItemTextureResourceLocation(domain, path);
        if (!ResourceUtils.resourceExists(resource)) return null;
        return register.registerIcon(ResourceUtils.getIconRegisterName(domain, path));
    }

    @Override
    public IIcon getIcon() {
        return icon != null ? icon : fallback.getIcon();
    }

    @Override
    public IIcon getOverlayIcon() {
        return overlay != null ? overlay : fallback.getOverlayIcon();
    }
}
