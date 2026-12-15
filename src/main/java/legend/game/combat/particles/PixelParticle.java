package legend.game.combat.particles;

import legend.core.gte.MV;
import legend.core.renderer.QueuedModelStandard;
import legend.core.renderer.Translucency;
import legend.game.combat.effects.EffectManagerData6c;
import legend.game.combat.effects.EffectManagerParams;
import legend.game.combat.types.BattleObject;
import legend.game.scripting.ScriptState;
import org.joml.Vector2f;
import org.joml.Vector3f;

import javax.annotation.Nullable;

import static legend.core.GameEngine.RENDERER;
import static legend.game.Graphics.centreScreenX_1f8003dc;
import static legend.game.Graphics.centreScreenY_1f8003de;
import static legend.game.combat.SEffe.FUN_800cfc20;

public class PixelParticle extends ParticleEffectData98 {
  private final MV mv = new MV();

  public PixelParticle(final ParticleManager manager, @Nullable final BattleObject parentBobj, final ParticleEffectData98Inner24 effectInner, final int type, final int count) {
    super(manager, parentBobj, effectInner, type, count);
  }

  @Override
  protected void init(final int flags) {

  }

  @Override
  protected void reinitInstanceType(final EffectManagerData6c<EffectManagerParams.ParticleType> manager, final ParticleEffectInstance94 inst) {

  }

  @Override
  public void render(final ScriptState<EffectManagerData6c<EffectManagerParams.ParticleType>> state) {
    final EffectManagerData6c<EffectManagerParams.ParticleType> manager = state.innerStruct_00;
    this.countFramesRendered_52++;

    //LAB_800fde38
    for(int i = 0; i < this.countParticleInstance_50; i++) {
      final ParticleEffectInstance94 inst = this.particleArray_68[i];

      if(inst.tick(manager)) {
        inst.beforeRender(manager);

        final Vector3f colour = new Vector3f();
        inst.tickAttributes(manager, colour);

        final Vector2f ref = new Vector2f();

        float z = FUN_800cfc20(inst.managerRotation_68, inst.managerTranslation_2c, inst.particlePosition_50, ref) / 4.0f;
        final float zCombined = z + manager.params_10.z_22;
        if(zCombined >= 0xa0) {
          if(zCombined >= 0xffe) {
            z = 0xffe - manager.params_10.z_22;
          }

          //LAB_800fdf44
          this.mv.transfer.set(ref.x + centreScreenX_1f8003dc, ref.y + centreScreenY_1f8003de, (z + manager.params_10.z_22) * 4.0f);
          RENDERER.queueOrthoModel(RENDERER.opaqueQuad, this.mv, QueuedModelStandard.class)
            .translucency(Translucency.B_PLUS_F)
            .colour(colour);
        }
      }
    }

    //LAB_800fdfe8
    if(this.scaleOrUseEffectAcceleration_6c) {
      this.effectAcceleration_70.mul(this.scaleParticleAcceleration_80);
    }

    //LAB_800fe044
  }
}
