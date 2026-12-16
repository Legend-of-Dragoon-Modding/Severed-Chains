package legend.game.scripting;

import legend.core.Transformations;
import legend.core.gte.MV;
import legend.core.renderer.QueuedModelStandard;
import legend.game.inventory.screens.FontOptions;
import legend.game.inventory.screens.TextColour;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3i;

import static legend.core.GameEngine.RENDERER;
import static legend.game.Graphics.centreScreenX_1f8003dc;
import static legend.game.Graphics.centreScreenY_1f8003de;
import static legend.game.Text.renderText;

public interface ScriptedObject {
  Vector3f getPosition();

  Vector3i GREY = new Vector3i(0x80, 0x80, 0x80);
  FontOptions FONT = new FontOptions().colour(TextColour.WHITE_246).shadowColour(TextColour.BLACK_8).size(0.2f);

  default Vector3i getColour() {
    return GREY;
  }

  default void renderScriptDebug(final ScriptState<? extends ScriptedObject> state) {
    final Vector2f viewspace = new Vector2f();
    Transformations.toScreenspace(this.getPosition(), new MV(), viewspace);
    renderScriptDebug(viewspace, this.getColour());
    renderScriptDebugText(state, viewspace.x + centreScreenX_1f8003dc - 9.0f, viewspace.y + centreScreenY_1f8003de - 9.0f);
  }

  static void renderScriptDebug(final Vector2f viewspace, final Vector3i colour) {
    final MV transforms = new MV();

    transforms.scaling(20.0f, 20.0f, 1.0f);
    transforms.transfer.set(viewspace, 10.0f);
    RENDERER.queueOrthoModel(RENDERER.lineBox, transforms, QueuedModelStandard.class)
      .colour(colour.x / 255.0f, colour.y / 255.0f, colour.z / 255.0f)
      .screenspaceOffset(centreScreenX_1f8003dc, centreScreenY_1f8003de);
  }

  static void renderScriptDebugText(final ScriptState<? extends ScriptedObject> state, final float x, final float y) {
    renderText("Script " + state.index, x, y, FONT);
    renderText(state.innerStruct_00.getClass().getSimpleName(), x, y + 3.0f, FONT);
    renderText(state.name, x, y + 6.0f, FONT);
  }
}
