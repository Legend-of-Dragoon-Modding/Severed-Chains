package legend.core.gte;

import legend.core.MathHelper;
import org.joml.Matrix3f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3i;

import javax.annotation.Nullable;

public class Gte {
  private static class Color {
    public int r;
    public int g;
    public int b;
    public int c;

    public void val(final int val) {
      this.r = val        & 0xff;
      this.g = val >>>  8 & 0xff;
      this.b = val >>> 16 & 0xff;
      this.c = val >>> 24 & 0xff;
    }
  }

  //Data Registers
  private final Color RGBC = new Color();                     //R6

  //Control Registers
  private final Matrix3f lightDirection = new Matrix3f();
  private final Matrix3f lightColour = new Matrix3f();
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

  private final Vector3f colourTemp = new Vector3f();

  /**
   * 0x1b NCCS - normal colour colour single vector, 12-bit fraction, saturate IR1/2/3
   */
  public void normalColour(final Vector3f normal, final int colour, @Nullable final Vector3i out) {
    this.RGBC.val(colour);

    MathHelper.clamp(normal.mul(this.lightDirection, this.colourTemp), 0.0f, Float.MAX_VALUE)
      .mul(this.lightColour)
      .add(this.backgroundColour);

    this.RGBC.r = (int)Math.clamp(this.RGBC.r * this.colourTemp.x, 0, 0xff);
    this.RGBC.g = (int)Math.clamp(this.RGBC.g * this.colourTemp.y, 0, 0xff);
    this.RGBC.b = (int)Math.clamp(this.RGBC.b * this.colourTemp.z, 0, 0xff);

    if(out != null) {
      out.x = this.RGBC.r;
      out.y = this.RGBC.g;
      out.z = this.RGBC.b;
    }
  }
}
