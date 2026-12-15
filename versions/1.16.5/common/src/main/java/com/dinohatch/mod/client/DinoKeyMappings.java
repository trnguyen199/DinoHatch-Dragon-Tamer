package com.dinohatch.mod.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import org.lwjgl.glfw.GLFW;

public class DinoKeyMappings {
    public static final String CATEGORY = "key.categories.dinohatch";

    public static final KeyBinding DESCEND = new KeyBinding(
            "key.dinohatch.descend",
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            CATEGORY
    );

    public static final KeyBinding SKILL = new KeyBinding(
            "key.dinohatch.skill",
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            CATEGORY
    );
}
