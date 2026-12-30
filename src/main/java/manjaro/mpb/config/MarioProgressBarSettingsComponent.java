package manjaro.mpb.config; // Copyright 2000-2022 JetBrains s.r.o. and other contributors. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.


import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBRadioButton;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.UIUtil;
import manjaro.mpb.CharacterChoice;
import manjaro.mpb.MBCharacter;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import static manjaro.mpb.CharacterChoice.MARIO;


public class MarioProgressBarSettingsComponent {

    private final JPanel configMainPanel;

    private final Map<JBRadioButton, CharacterChoice> charactersRadioButtons = new LinkedHashMap<>();

    public MarioProgressBarSettingsComponent() {
        JBLabel title = new JBLabel("Choose your character :", UIUtil.ComponentStyle.REGULAR);
        ButtonGroup characterSelectGroup = new ButtonGroup();
        FormBuilder formBuilder = FormBuilder.createFormBuilder().addComponent(title);
        for (CharacterChoice choice : CharacterChoice.values()) {
            JBRadioButton radioButton = new JBRadioButton(choice.getLabel());
            characterSelectGroup.add(radioButton);
            charactersRadioButtons.put(radioButton, choice);
            formBuilder.addLabeledComponent(preview(choice), radioButton);
        }
        configMainPanel = formBuilder.addComponentFillVertically(new JPanel(), 0).getPanel();
    }

    /**
     * Small icon shown left of each radio button: the sprite for a fixed choice, both sprites
     * side by side for the random choice.
     */
    private static JComponent preview(CharacterChoice choice) {
        MBCharacter fixed = choice.getFixedCharacter();
        if (fixed != null) {
            return new JLabel(fixed.getIcon());
        }
        JPanel both = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        both.setOpaque(false);
        both.add(new JLabel(MBCharacter.MARIO.getIcon()));
        both.add(new JLabel(MBCharacter.LUIGI.getIcon()));
        return both;
    }

    public JComponent getPreferredFocusedComponent() {
        if (charactersRadioButtons.isEmpty()) {
            return null;
        }
        return charactersRadioButtons.keySet().iterator().next();
    }

    public JPanel getPanel() {
        return configMainPanel;
    }

    @NotNull
    public CharacterChoice getChosenChoice() {
        return charactersRadioButtons.entrySet().stream()
                .filter(entry -> entry.getKey().isSelected())
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(MARIO);
    }

    public void setChosenChoice(@NotNull CharacterChoice newChoice) {
        for (Map.Entry<JBRadioButton, CharacterChoice> entry : charactersRadioButtons.entrySet()) {
            entry.getKey().setSelected(entry.getValue() == newChoice);
        }
    }

}
