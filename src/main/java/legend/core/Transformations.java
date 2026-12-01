package legend.core;

import legend.core.gte.GsCOORDINATE2;
import legend.core.gte.MV;
import legend.core.renderer.WidescreenMode;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import static legend.core.GameEngine.CONFIG;
import static legend.core.GameEngine.GTE;
import static legend.core.GameEngine.RENDERER;
import static legend.game.Graphics.GsGetLw;
import static legend.game.modding.coremod.CoreMod.WIDESCREEN_MODE_CONFIG;

public final class Transformations {
  private Transformations() { }

  private static final Vector4f toScreenTempVec = new Vector4f();
  private static final Matrix4f toScreenTempMat = new Matrix4f();

  public static void toScreenspace(final Vector3f worldspaceCoord, final MV transforms, final Vector2f out) {
    toScreenTempVec.set(worldspaceCoord, 1.0f);
    toScreenTempMat.set(transforms).setTranslation(transforms.transfer);

    toScreenTempVec.mul(toScreenTempMat);
    toScreenTempVec.mul(RENDERER.camera().getView());
    toScreenTempVec.mul(RENDERER.getPerspectiveProjection());

    final float renderAspect;
    if(CONFIG.getConfig(WIDESCREEN_MODE_CONFIG.get()) == WidescreenMode.WIDESCREEN) {
      renderAspect = RENDERER.getRenderAspectRatio();
    } else {
      renderAspect = RENDERER.getNativeAspectRatio();
    }

    out.set(toScreenTempVec.x / toScreenTempVec.w / 2 * (RENDERER.getNativeWidth() * renderAspect / RENDERER.getNativeAspectRatio()) + GTE.getScreenOffsetX(), (-toScreenTempVec.y / toScreenTempVec.w / 2) * RENDERER.getNativeHeight() + GTE.getScreenOffsetY());
  }

  private static final MV toScreenTempLw = new MV();

  public static void toScreenspace(final Vector3f worldspaceCoord, final GsCOORDINATE2 transforms, final Vector2f out) {
    GsGetLw(transforms, toScreenTempLw);
    toScreenspace(worldspaceCoord, toScreenTempLw, out);
  }
}
