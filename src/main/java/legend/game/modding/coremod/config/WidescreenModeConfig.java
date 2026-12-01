package legend.game.modding.coremod.config;

import legend.core.renderer.WidescreenMode;
import legend.game.saves.ConfigCategory;
import legend.game.saves.ConfigCollection;
import legend.game.saves.ConfigStorageLocation;
import legend.game.saves.EnumConfigEntry;

import static legend.core.GameEngine.RENDERER;

public class WidescreenModeConfig extends EnumConfigEntry<WidescreenMode> {
  public WidescreenModeConfig() {
    super(WidescreenMode.class, WidescreenMode.WIDESCREEN, ConfigStorageLocation.GLOBAL, ConfigCategory.GRAPHICS);
  }

  @Override
  public boolean hasHelp() {
    return true;
  }

  @Override
  public void onChange(final ConfigCollection configCollection, final WidescreenMode oldValue, final WidescreenMode newValue) {
    RENDERER.updateProjections();
  }
}
