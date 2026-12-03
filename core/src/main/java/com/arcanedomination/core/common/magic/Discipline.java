package com.arcanedomination.core.common.magic;

public enum Discipline {
    MATTER, DIMENSIONAL, KNOWLEDGE, SORCERY;

    public boolean supportsAutomation() {
        return this != SORCERY;
    }
}
