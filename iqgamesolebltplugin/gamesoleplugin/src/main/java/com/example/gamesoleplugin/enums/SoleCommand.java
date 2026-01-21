package com.example.gamesoleplugin.enums;

public enum SoleCommand {
    START_STREAM("0"),
    STOP_STREAM("1"),
    SHUT_DOWN("2"),
    START_RECORD_TRIAL("3"),
    STOP_RECORD_TRIAL("4"),
    DISCONNECT("5"),
    SWAP_FOOT_SIDE("6");

    public String name;

    SoleCommand(String name){
        this.name = name;
    }

    public static SoleCommand fromString(String s) {
        for (SoleCommand command : SoleCommand.values()) {
            if (command.name.equals(s))
                return command;
        }
        return null;
    }
    public String getText(){
        return name;
    }
}
