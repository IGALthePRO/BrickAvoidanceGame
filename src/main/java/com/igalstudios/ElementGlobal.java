package com.igalstudios;

public class ElementGlobal {
    private char Type;

    public ElementGlobal(char T) {
        this.Type = T;
    }

    public char getType() {
        return Type;
    }

    public void setType(char T) {
        this.Type = T;
    }

    @Override
    public String toString() {
        return "ElementGlobal{" +
                "Type=" + Type +
                '}';
    }
}