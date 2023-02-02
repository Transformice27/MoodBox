package com.tomuli.utils;

public enum TomuliWebErrorEnum {
    SUCCESS(200),
    FAILD(500),
    USER_UNACCESS(401),//无权限
    USER_UNLOGIN(402),//未登陆
    ;

    private int code;
    TomuliWebErrorEnum(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static TomuliWebErrorEnum getSysCodeEnumByCode(int code){
        for(TomuliWebErrorEnum sysCodeEnum: TomuliWebErrorEnum.values()){
            if(code == sysCodeEnum.getCode()){
                return sysCodeEnum;
            }
        }
        return null;
    }
}
