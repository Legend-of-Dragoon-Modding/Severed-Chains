package legend.core.gte;

import org.joml.Matrix3f;
import org.joml.Vector2f;
import org.joml.Vector3f;

public class Gte {
  //Control Registers
  public final Matrix3f lightDirection = new Matrix3f();
  public final Matrix3f lightColour = new Matrix3f();
  public final Vector3f backgroundColour = new Vector3f();          //R45-47
  private final Vector2f screenOffset = new Vector2f();          //R56 57 60
  private float H;                   //R58

  /** Control register 8-12 light source/position matrix */
  public void setLightSourceMatrix(final Matrix3f matrix) {
    this.lightDirection.set(matrix);
  }

  /** Control register 13-15 background colour */
  public void setBackgroundColour(final float r, final float g, final float b) {
    this.backgroundColour.x = r;
    this.backgroundColour.y = g;
    this.backgroundColour.z = b;
  }

  /** Control register 16-20 light colour matrix */
  public void setLightColourMatrix(final Matrix3f matrix) {
    this.lightColour.set(matrix);
  }

  /** Control register 24/25 screen offset X/Y */
  public void getScreenOffset(final Vector2f out) {
    out.set(this.screenOffset);
  }

  /** Control register 24 screen offset X */
  public float getScreenOffsetX() {
    return this.screenOffset.x;
  }

  /** Control register 25 screen offset X */
  public float getScreenOffsetY() {
    return this.screenOffset.y;
  }

  /** Control register 24/25 screen offset */
  public void setScreenOffset(final float x, final float y) {
    this.screenOffset.set(x, y);
  }

  /** Control register 26 projection plane distance (H) */
  public float getProjectionPlaneDistance() {
    return this.H;
  }

  /** Control register 26 projection plane distance (H) */
  public void setProjectionPlaneDistance(final float distance) {
    this.H = distance;
  }
}
