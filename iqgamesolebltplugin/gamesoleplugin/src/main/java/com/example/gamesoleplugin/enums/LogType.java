package com.example.gamesoleplugin.enums;

public enum LogType {
    E("Error"),
    D("Debug"),
    I("Info"),
    W("Warning");

    public String name;

    LogType(String name){
        this.name = name;
    }

    public static LogType fromString(String s) {
        for (LogType type : LogType.values()) {
            if (type.name.equals(s))
                return type;
        }
        return null;
    }
    public String getText(){
        return name;
    }
}
