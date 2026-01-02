package com.alc.common;


/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/26
 */
public class HttpConstants {


    public enum HttpMethod{
        POST,
        GET,
        PUT,
        DELETE
    }

    public enum ParamLocation {
        QUERY,
        PATH,
        HEADER,
        BODY
    }

    public enum ParamType {
        STRING,
        NUMBER,
        BOOLEAN,
        OBJECT,
        ARRAY
    }
}
