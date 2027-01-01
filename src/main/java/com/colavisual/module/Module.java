package com.colavisual.module;

public class Module {
    public final String name;
    public final String description;
    public final Category category;
    public boolean enabled;

    public Module(String name, String description, Category category, boolean defaultState) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultState;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }
}
