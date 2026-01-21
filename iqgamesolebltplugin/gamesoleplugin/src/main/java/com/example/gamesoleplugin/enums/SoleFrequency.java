package com.example.gamesoleplugin.enums;

public enum SoleFrequency {
    HZ25( "25Hz", 0x00),
    HZ100( "100Hz", 0x01),
    HZ200( "200Hz", 0x02),
    HZ500( "500Hz", 0x03);

    public String name;
    public byte code;

    SoleFrequency(String name, int code){
        this.name = name;
        this.code = (byte) code;
    }


    public byte getCode(){
        return code;
    }

    public static SoleFrequency fromCode(byte code) {
        for (SoleFrequency c : SoleFrequency.values()) {
            if ( c.code == code)
                return c;
        }
        return null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static SoleFrequency fromName(String name) {
        for (SoleFrequency c : SoleFrequency.values()) {
            if ( c.name.equals(name))
                return c;
        }
        return null;
    }

    public static int getIndex(String name){
        for (int i = 0; i< SoleFrequency.values().length; i ++) {
            if ( SoleFrequency.values()[i].name.equals(name))
                return i;
        }
        return 0;
    }
}
