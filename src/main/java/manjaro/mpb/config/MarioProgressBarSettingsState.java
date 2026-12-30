package manjaro.mpb.config;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import manjaro.mpb.CharacterChoice;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


@State(
        name = "manjaro.mpb.config.MarioProgressBarSettingsState",
        storages = @Storage("MarioProgressBarPluginSettings.xml")
)
public class MarioProgressBarSettingsState implements PersistentStateComponent<MarioProgressBarSettingsState> {

  // Kept under the same option name so settings written by 1.9 (MARIO / LUIGI) still load.
  public CharacterChoice selectedCharacter = CharacterChoice.MARIO;

  public static MarioProgressBarSettingsState getInstance() {
    return ApplicationManager.getApplication().getService(MarioProgressBarSettingsState.class);
  }

  @Nullable
  @Override
  public MarioProgressBarSettingsState getState() {
    return this;
  }

  @Override
  public void loadState(@NotNull MarioProgressBarSettingsState state) {
    if (state.selectedCharacter != null) {
      XmlSerializerUtil.copyBean(state, this);
    }
  }

}
