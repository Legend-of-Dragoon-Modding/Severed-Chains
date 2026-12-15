package legend.game.wmap;

import legend.core.gpu.Bpp;
import legend.core.gte.MV;
import legend.core.renderer.Obj;
import legend.core.renderer.QuadBuilder;
import legend.core.renderer.QueuedModelStandard;
import legend.core.renderer.Translucency;

import static legend.core.GameEngine.RENDERER;
import static legend.game.Graphics.centreScreenX_1f8003dc;
import static legend.game.Graphics.centreScreenY_1f8003de;

public class ZoomOverlay {
  private static final WmapRectMetrics06[] zoomUiMetrics_800ef104 = {
    new WmapRectMetrics06(0, 8, 96, 16, 32, 16),
    new WmapRectMetrics06(0, 16, 96, 16, 32, 16),
    new WmapRectMetrics06(0, 0, 64, 0, 32, 16),
    new WmapRectMetrics06(0, 8, 64, 16, 32, 16),
    new WmapRectMetrics06(0, 16, 96, 0, 32, 16),
    new WmapRectMetrics06(36, 0, 64, 48, 16, 16),
    new WmapRectMetrics06(36, 16, 80, 48, 16, 16),
  };

  private final Obj overlayTranslucent;
  private final Obj overlayOpaque;

  private final MV transforms = new MV();

  public ZoomOverlay() {
    final QuadBuilder builderTranslucent = new QuadBuilder("ZoomOverlayTranslucent");
    final QuadBuilder builderOpaque = new QuadBuilder("ZoomOverlayOpaque");
    int i = 0;
    for(; i < 2; i++) {
      builderTranslucent
        .add()
        .bpp(Bpp.BITS_4)
        .clut(640, 502)
        .vramPos(640, 256)
        .pos(centreScreenX_1f8003dc + zoomUiMetrics_800ef104[i].x_00 + 88.0f, centreScreenY_1f8003de + zoomUiMetrics_800ef104[i].y_01 - 96.0f, 0.0f)
        .size(zoomUiMetrics_800ef104[i].w_04, zoomUiMetrics_800ef104[i].h_05)
        .uv(zoomUiMetrics_800ef104[i].u_02, zoomUiMetrics_800ef104[i].v_03)
        .translucency(Translucency.HALF_B_PLUS_HALF_F)
        .monochrome(1.0f);
    }

    for(; i < 7; i++) {
      builderOpaque
        .add()
        .bpp(Bpp.BITS_4)
        .clut(640, i < 5 ? 502 : 503)
        .vramPos(640, 256)
        .pos(centreScreenX_1f8003dc + zoomUiMetrics_800ef104[i].x_00 + 88.0f, centreScreenY_1f8003de + zoomUiMetrics_800ef104[i].y_01 - 96.0f, 0.0f)
        .size(zoomUiMetrics_800ef104[i].w_04, zoomUiMetrics_800ef104[i].h_05)
        .uv(zoomUiMetrics_800ef104[i].u_02, zoomUiMetrics_800ef104[i].v_03);

        if(i >= 5) {
          builderOpaque.monochrome(1.0f);
        } else {
          builderOpaque.monochrome(0.5f);
        }
    }

    this.overlayTranslucent = builderTranslucent.build();
    this.overlayOpaque = builderOpaque.build();
  }

  public void render(final WMapModelAndAnimData258.ZoomState zoomState, final float brightness) {
    final int currentZoomLevel = switch(zoomState) {
      case LOCAL_0 -> 2;
      case CONTINENT_1, TRANSITION_MODEL_OUT_2 -> 3;
      case WORLD_3, TRANSITION_MODEL_IN_4 -> 4;
    };

    this.transforms.transfer.set(0.0f, 0.0f, 79.0f);

    for(int i = 0; i < 2; i++) {
      RENDERER.queueOrthoModel(this.overlayTranslucent, this.transforms, QueuedModelStandard.class)
        .vertices(i * 4, 4)
        .monochrome(brightness);
    }

    for(int i = 0; i < 5; i++) {
      this.transforms.transfer.set(0.0f, 0.0f, 80.0f + i * 0.1f);

      final QueuedModelStandard model = RENDERER.queueOrthoModel(this.overlayOpaque, this.transforms, QueuedModelStandard.class)
        .vertices(i * 4, 4)
        .monochrome(brightness);

      if(i + 2 == currentZoomLevel) {
        model.monochrome(8.0f * brightness);
      }
    }
  }

  public void delete() {
    if(this.overlayTranslucent != null) {
      this.overlayTranslucent.delete();
    }

    if(this.overlayOpaque != null) {
      this.overlayOpaque.delete();
    }
  }
}
