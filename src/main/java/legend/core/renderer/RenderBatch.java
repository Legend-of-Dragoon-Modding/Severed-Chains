package legend.core.renderer;

import legend.core.LitModel;
import legend.core.QueuePool;
import legend.core.gte.MV;
import legend.game.modding.coremod.CoreMod;
import org.joml.Matrix4f;

import java.nio.FloatBuffer;

import static legend.core.GameEngine.CONFIG;
import static legend.core.MathHelper.PI;

public class RenderBatch {
  public final RenderEngine engine;

  /** The PS1 native width (usually 320, sometimes 368) */
  public int nativeWidth = 320;
  /** The PS1 native height */
  public int nativeHeight = 240;
  /** The PS1 projection depth */
  public float projectionDepth;
  /** The ratio of 320 / {@link #nativeHeight} */
  public float nativeAspect = (float)this.nativeWidth / this.nativeHeight;
  /** Field of view calculated from aspect ratio and projection depth */
  public float fieldOfView;

  /** Used to center ortho rendering when not in 4:3 aspect ratio */
  public float widescreenOrthoOffsetX;

  public boolean needsSorting;
  private int sequence;

  public final Matrix4f perspectiveProjection = new Matrix4f();
  public final Matrix4f orthographicProjection = new Matrix4f();

  public final QueuePool<QueuedModel<?, ?>> modelPool;
  public final QueuePool<QueuedModel<?, ?>> orthoPool;

  public RenderBatch(final RenderEngine engine, final FloatBuffer lightingBuffer) {
    this.engine = engine;
    this.modelPool = this.makePool(lightingBuffer);
    this.orthoPool = this.makePool(lightingBuffer);
  }

  public RenderBatch(final RenderEngine engine, final RenderBatch current, final FloatBuffer lightingBuffer) {
    this(engine, lightingBuffer);
    this.nativeWidth = current.nativeWidth;
    this.nativeHeight = current.nativeHeight;
    this.projectionDepth = current.projectionDepth;
    this.nativeAspect = current.nativeAspect;
    this.fieldOfView = current.fieldOfView;
    this.widescreenOrthoOffsetX = current.widescreenOrthoOffsetX;
    this.perspectiveProjection.set(current.perspectiveProjection);
    this.orthographicProjection.set(current.orthographicProjection);
  }

  private QueuePool<QueuedModel<?, ?>> makePool(final FloatBuffer lightingBuffer) {
    final QueuePool<QueuedModel<?, ?>> pool = new QueuePool<>();
    pool.addType(QueuedModelStandard.class, () -> new QueuedModelStandard(this, this.engine.standardShader, this.engine.standardShaderOptions, lightingBuffer));
    pool.addType(QueuedModelTmd.class, () -> new QueuedModelTmd(this, this.engine.tmdShader, this.engine.tmdShaderOptions, lightingBuffer));
    pool.addType(QueuedModelBattleTmd.class, () -> new QueuedModelBattleTmd(this, this.engine.battleTmdShader, this.engine.battleTmdShaderOptions, lightingBuffer));
    return pool;
  }

  void reset() {
    this.modelPool.reset();
    this.orthoPool.reset();
    this.sequence = 0;
  }

  public void setProjectionSize(final int width, final int height) {
    this.nativeWidth = width;
    this.nativeHeight = height;
    this.updateFieldOfView();
  }

  public int getNativeWidth() {
    return this.nativeWidth;
  }

  public int getNativeHeight() {
    return this.nativeHeight;
  }

  public void setProjectionDepth(final float depth) {
    this.projectionDepth = depth;
    this.updateFieldOfView();
  }

  public void updateFieldOfView() {
    this.nativeAspect = (float)this.nativeWidth / (float)this.nativeHeight;
    final float halfHeight = this.nativeHeight / 2.0f;
    this.fieldOfView = (float)(Math.atan(halfHeight / this.projectionDepth) * 2.0);
    this.updateProjections();
  }

  public void updateProjections() {
    if(RenderEngine.legacyMode != 0) {
      this.perspectiveProjection.setPerspectiveLH(PI / 4.0f, (float)this.engine.getRenderWidth() / this.engine.getRenderHeight(), 0.1f, 500.0f);
      this.orthographicProjection.setOrtho2D(0.0f, this.engine.getRenderWidth(), this.engine.getRenderHeight(), 0.0f);
      return;
    }

    final WidescreenMode widescreenMode = CoreMod.WIDESCREEN_MODE_CONFIG.isValid() ? CONFIG.getConfig(CoreMod.WIDESCREEN_MODE_CONFIG.get()) : WidescreenMode.WIDESCREEN;

    // LOD uses a left-handed projection with a negated Y axis because reasons.
    if(widescreenMode == WidescreenMode.WIDESCREEN) {
      final float renderRatio = (float)this.engine.getRenderWidth() / this.engine.getRenderHeight();

      // Horizontal scale factor
      final float pixelAspectCorrection = (this.nativeHeight * this.nativeAspect) / this.nativeWidth;

      // Extend the PS1 native res width as if it was widescreen in the same ratio as the window
      final float w = Math.round(this.nativeWidth * (renderRatio / this.nativeAspect)) + 1 & ~1;
      final float h = this.nativeHeight;

      this.orthographicProjection.setOrthoLH(0.0f, w, h, 0.0f, 0.0f, 1000000.0f);
      this.widescreenOrthoOffsetX = (w - this.nativeWidth) / 2.0f;

      this.perspectiveProjection.setPerspectiveLH(this.fieldOfView, renderRatio / pixelAspectCorrection, 0.1f, 1000000.0f);
      this.perspectiveProjection.negateY();
    } else if(widescreenMode == WidescreenMode.ORIGINAL || widescreenMode == WidescreenMode.STRETCHED) {
      final float ratio = this.nativeAspect;
      this.orthographicProjection.setOrthoLH(0.0f, this.nativeWidth, this.nativeHeight, 0.0f, 0.0f, 1000000.0f);
      this.widescreenOrthoOffsetX = 0.0f;

      this.perspectiveProjection.setPerspectiveLH(this.fieldOfView, ratio, 0.1f, 1000000.0f);
      this.perspectiveProjection.negateY();
    }
  }

  public <T extends QueuedModel<?, ?>> T queueModel(final Obj obj, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    this.temp.identity();

    final T entry = this.modelPool.acquire(type);
    entry.acquire(obj, this.sequence++, this.temp);
    return entry;
  }

  public <T extends QueuedModel<?, ?>> T queueModel(final Obj obj, final MV mv, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    final T entry = this.modelPool.acquire(type);
    entry.acquire(obj, this.sequence++, mv);
    return entry;
  }

  public <T extends QueuedModel<?, ?> & LitModel> T queueModel(final Obj obj, final MV mv, final MV lightMv, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    final T entry = this.modelPool.acquire(type);
    entry.acquire(obj, this.sequence++, mv);
    entry.setLightTransforms(lightMv);
    return entry;
  }

  public <T extends QueuedModel<?, ?>> T queueModel(final Obj obj, final Matrix4f mv, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    final T entry = this.modelPool.acquire(type);
    entry.acquire(obj, this.sequence++, mv);
    return entry;
  }

  public <T extends QueuedModel<?, ?> & LitModel> T queueModel(final Obj obj, final Matrix4f mv, final MV lightMv, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    final T entry = this.modelPool.acquire(type);
    entry.acquire(obj, this.sequence++, mv);
    entry.setLightTransforms(lightMv);
    return entry;
  }

  private final Matrix4f temp = new Matrix4f();

  private static boolean shouldSnap() {
    return CONFIG.getConfig(CoreMod.SHADER_ENABLE_CRT_CONFIG.get()) && CONFIG.getConfig(CoreMod.SHADER_PIXELATE_CONFIG.get()) != legend.core.renderer.PixelateMode.NONE;
  }

  private static Matrix4f setSnappedTranslation(final Matrix4f dest, final float x, final float y, final float z) {
    if(shouldSnap()) {
      return dest.setTranslation(Math.round(x), Math.round(y), z);
    }
    return dest.setTranslation(x, y, z);
  }

  public <T extends QueuedModel<?, ?>> T queueOrthoModel(final Obj obj, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    setSnappedTranslation(this.temp.identity(), this.widescreenOrthoOffsetX, 0.0f, 0.0f);

    final T entry = this.orthoPool.acquire(type);
    entry.acquire(obj, this.sequence++, this.temp);
    return entry;
  }

  public <T extends QueuedModel<?, ?>> T queueOrthoModel(final Obj obj, final MV mv, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    setSnappedTranslation(this.temp.set(mv), mv.transfer.x + this.widescreenOrthoOffsetX, mv.transfer.y, mv.transfer.z);

    final T entry = this.orthoPool.acquire(type);
    entry.acquire(obj, this.sequence++, this.temp);
    return entry;
  }

  /** NOTE: you have to add widescreenOrthoOffsetX yourself */
  public <T extends QueuedModel<?, ?>> T queueOrthoModel(final Obj obj, final Matrix4f transforms, final Class<T> type) {
    if(obj == null) {
      throw new IllegalArgumentException("obj is null");
    }

    this.needsSorting = true;
    final T entry = this.orthoPool.acquire(type);
    this.temp.set(transforms);
    setSnappedTranslation(this.temp, transforms.m30(), transforms.m31(), transforms.m32());
    entry.acquire(obj, this.sequence++, this.temp);
    return entry;
  }
}
