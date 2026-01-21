package com.example.gamesoleplugin.enums;

public enum Side {
    RIGHT (1),
    LEFT (0),
    NONE (2);
    public int value;
    Side(int value){
        this.value = value;
    }

    public static Side fromValue(int s) {
        for (Side side : Side.values()) {
            if ( side.value == s)
                return side;
        }
        return null;
    }
    public int getValue(){
        return value;
    }
}
