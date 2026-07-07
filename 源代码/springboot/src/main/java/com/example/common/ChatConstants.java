package com.example.common;

/**
 * 聊天模块常量
 */
public final class ChatConstants {

    private ChatConstants() {
    }

    public static final String CAT_PRIVATE = "PRIVATE";
    public static final String CAT_GROUP = "GROUP";

    public static final String MSG_TEXT = "TEXT";
    public static final String MSG_IMAGE = "IMAGE";
    public static final String MSG_VIDEO = "VIDEO";
    public static final String MSG_FILE = "FILE";

    /** 好友申请：待处理 */
    public static final int REQ_PENDING = 0;
    public static final int REQ_ACCEPTED = 1;
    public static final int REQ_REJECTED = 2;

    /** 群角色：成员 / 管理员 / 群主 */
    public static final int ROLE_MEMBER = 0;
    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_OWNER = 2;
}
