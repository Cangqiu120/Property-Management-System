package com.pms.propertymanagementsystem.common;

public class Constants {
    public static final String TOKEN_HEADER = "Authorization";  //HTTP 请求头中用于传递 Token 的字段名
    public static final String TOKEN_PREFIX = "Bearer ";  //Token 的前缀
    public static final String USER_ID = "userId";
    public static final String USERNAME = "username";
    public static final String ROLE = "role";

    public static class Role {
        public static final String ADMIN = "ADMIN";
        public static final String USER = "USER";
    }

    public static class Status {
        public static final Integer ENABLE = 1;
        public static final Integer DISABLE = 0;
    }
}
