package sosskloss.macmousefix.mixin;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.sdl.SDLVideo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * In exclusive fullscreen, Minecraft confines the mouse cursor to its window. macOS is given a fixed
 * rectangle for this and clips it to the window size it knows at that very moment.
 *
 * If a mod briefly leaves fullscreen while the resolution changes (e.g. Mac Resolution Fix), macOS still
 * sees the small window when the confinement is applied. The cursor then stays stuck in an area the size
 * of the windowed game, even though SDL and Minecraft both report the correct size.
 *
 * The fix: release the confinement after the change and apply it again a few frames later. Releasing and
 * applying it within the same frame is not enough, macOS does not pick up the new rectangle then.
 */
@Mixin(Window.class)
public abstract class WindowMixin {
    /** Checked without Minecraft classes, so the mod stays harmless in untested Minecraft versions. */
    @Unique
    private static final boolean macmousefix$IS_MACOS = System.getProperty("os.name", "").startsWith("Mac");

    /**
     * Times after the change in milliseconds, alternating between release and confine. Two rounds, in
     * case the transition to fullscreen has not finished by the first one.
     */
    @Unique
    private static final long[] macmousefix$STEPS = {400, 600, 1800, 2000};

    @Shadow
    private long handle;

    @Unique
    private long macmousefix$last; // when the change happened
    @Unique
    private int macmousefix$step = macmousefix$STEPS.length; // nothing to do

    @Shadow
    private void updateWindowMouseGrab() {
    }

    @Inject(method = {"setMode", "onResize"}, at = @At("RETURN"), require = 0)
    private void macmousefix$changed(CallbackInfo ci) {
        if (macmousefix$IS_MACOS) {
            macmousefix$last = System.nanoTime();
            macmousefix$step = 0;
        }
    }

    /** Called every frame, so this performs at most one step per frame. */
    @Inject(method = "updateFullscreenIfChanged", at = @At("RETURN"), require = 0)
    private void macmousefix$tick(CallbackInfo ci) {
        if (macmousefix$step >= macmousefix$STEPS.length
                || System.nanoTime() - macmousefix$last < macmousefix$STEPS[macmousefix$step] * 1_000_000L) {
            return;
        }
        if (macmousefix$step++ % 2 == 0) {
            SDLVideo.SDL_SetWindowMouseGrab(this.handle, false);
        } else {
            this.updateWindowMouseGrab(); // only confines if Minecraft wants it
        }
    }
}
