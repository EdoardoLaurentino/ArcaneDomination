package com.teamresourceful.resourcefulbees.common.magic;

public enum Discipline {
    MATTER, DIMENSIONAL, KNOWLEDGE, SORCERY;

    public boolean supportsAutomation() {
        return this != SORCERY;
    }
}
