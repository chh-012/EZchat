/*
 Navicat Premium Dump SQL

 Source Server         : mysql8.0
 Source Server Type    : MySQL
 Source Server Version : 80040 (8.0.40)
 Source Host           : localhost:3308
 Source Schema         : 220019

 Target Server Type    : MySQL
 Target Server Version : 80040 (8.0.40)
 File Encoding         : 65001

 Date: 03/04/2026 17:17:08
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_carousel
-- ----------------------------
DROP TABLE IF EXISTS `sys_carousel`;
CREATE TABLE `sys_carousel`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '图片地址',
  `link` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '关联',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_carousel
-- ----------------------------
INSERT INTO `sys_carousel` VALUES (1, 'http://localhost:9090/files/8efe0e26447b43e3988185bfe582dd9a.jpg', '');
INSERT INTO `sys_carousel` VALUES (5, 'http://localhost:9090/files/8efe0e26447b43e3988185bfe582dd9a.jpg', '');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '名称',
  `value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '内容',
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '类型',
  PRIMARY KEY (`name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES ('coffee', 'el-icon-coffee\r\n', 'icon');
INSERT INTO `sys_dict` VALUES ('comment', 'el-icon-chat-dot-square', 'icon');
INSERT INTO `sys_dict` VALUES ('document', 'el-icon-document', 'icon');
INSERT INTO `sys_dict` VALUES ('house', 'el-icon-house', 'icon');
INSERT INTO `sys_dict` VALUES ('img', 'el-icon-picture-outline', 'icon');
INSERT INTO `sys_dict` VALUES ('menu', 'el-icon-menu', 'icon');
INSERT INTO `sys_dict` VALUES ('orange', 'el-icon-orange', 'icon');
INSERT INTO `sys_dict` VALUES ('s-custom', 'el-icon-s-custom', 'icon');
INSERT INTO `sys_dict` VALUES ('s-grid', 'el-icon-s-grid', 'icon');
INSERT INTO `sys_dict` VALUES ('s-marketing', 'el-icon-s-marketing', 'icon');
INSERT INTO `sys_dict` VALUES ('star', 'el-icon-star-off', 'icon');
INSERT INTO `sys_dict` VALUES ('user', 'el-icon-user', 'icon');

-- ----------------------------
-- Table structure for sys_file
-- ----------------------------
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件名称',
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件类型',
  `size` bigint NULL DEFAULT NULL COMMENT '文件大小(kb)',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '下载链接',
  `md5` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件md5',
  `is_delete` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除',
  `enable` tinyint(1) NULL DEFAULT 1 COMMENT '是否禁用链接',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 353 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_file
-- ----------------------------
INSERT INTO `sys_file` VALUES (338, '4955a19ad1358a43432266b0a70eadd7.jpg', 'jpg', 60, 'http://localhost:9090/files/e26b213567c340ea872550c30012d953.jpg', '4955a19ad1358a43432266b0a70eadd7', 0, 1);
INSERT INTO `sys_file` VALUES (340, '7afb49821990bd9c71df56cef8f0a32.jpg', 'jpg', 95, 'http://localhost:9090/files/a2c28288cd4344c997bb9a48a933d314.jpg', 'c7a55bc499049ce893ea13219ceccf1a', 0, 1);
INSERT INTO `sys_file` VALUES (341, '8733789e367ef19411990c5a34a9db47.jpg', 'jpg', 125, 'http://localhost:9090/files/8efe0e26447b43e3988185bfe582dd9a.jpg', '34f7c92d473277f6f9340f406523db59', 0, 1);
INSERT INTO `sys_file` VALUES (342, '5cb82a2c87b6c8fe016bc8880cabbb9b.mp4', 'mp4', 18418, 'http://localhost:9090/files/9331165cf4dc45a79cd901e063661ed9.mp4', '5cb82a2c87b6c8fe016bc8880cabbb9b', 0, 1);
INSERT INTO `sys_file` VALUES (343, '22b2acad7a31d572f559b89cf492a819.jpg', 'jpg', 57, 'http://localhost:9090/files/b4757bf802324c9382078f4b4de00969.jpg', '028bac4b26a831e10a7662ad4fb88352', 0, 1);
INSERT INTO `sys_file` VALUES (344, 'LKD2f0oIqKnI2d9caf14083e56cb198a0e072423ff7c.jpg', 'jpg', 31, 'http://localhost:9090/files/44b53a50b386406cb1f8e01eff936337.jpg', '2d9caf14083e56cb198a0e072423ff7c', 0, 1);
INSERT INTO `sys_file` VALUES (345, 'l0tfr47m8aUQd41d8cd98f00b204e9800998ecf8427e.txt', 'txt', 0, 'http://localhost:9090/files/f0db43513c63460dba27390b8dc91ff9.txt', 'd41d8cd98f00b204e9800998ecf8427e', 0, 1);
INSERT INTO `sys_file` VALUES (346, '35bc32372338b627a04fc6974e693f6e.jpg', 'jpg', 88, 'http://localhost:9090/files/295056dad4fb445abde8c5a1bbd83b12.jpg', '8f348bad962db15b206ea5742063b634', 0, 1);
INSERT INTO `sys_file` VALUES (347, '6I3q1TXLZcKe89ac01b9911d8a86b7661848cd1ca492.jpg', 'jpg', 38, 'http://localhost:9090/files/ecf6e16df48c4f5ca85edc638c37bee6.jpg', '89ac01b9911d8a86b7661848cd1ca492', 0, 1);
INSERT INTO `sys_file` VALUES (348, 'k4YfqbFJiKye021e22ffc92a8e34794a3090ae0a9c81.jpg', 'jpg', 101, 'http://localhost:9090/files/197bc939a4ea4558899a27110300e7d5.jpg', '021e22ffc92a8e34794a3090ae0a9c81', 0, 1);
INSERT INTO `sys_file` VALUES (349, 'yDL7qs4w5snka191e31ad7b3e912e475c79ee655ad30.jpg', 'jpg', 75, 'http://localhost:9090/files/90a98f576de344509de3f831586ae148.jpg', 'a191e31ad7b3e912e475c79ee655ad30', 0, 1);
INSERT INTO `sys_file` VALUES (350, 'zOTtMaKzAobQb2edc3966a2140bb9a85fbc0507bf272.jpg', 'jpg', 159, 'http://localhost:9090/files/b3cb14b91f094610b41957f1dbb39910.jpg', 'b2edc3966a2140bb9a85fbc0507bf272', 0, 1);
INSERT INTO `sys_file` VALUES (351, 'f5hym55o238S0b878168ba11a51029d22c58f9faaab1.jpg', 'jpg', 110, 'http://localhost:9090/files/adfa562d40ab431dbc234404ebd25c14.jpg', '0b878168ba11a51029d22c58f9faaab1', 0, 1);
INSERT INTO `sys_file` VALUES (352, 'ln0drsQhp5wF4102a54d8c62cd0a51f24815adad9b2a.jpg', 'jpg', 67, 'http://localhost:9090/files/5b4e33d6e3ec45f08c3faba259386b3c.jpg', '4102a54d8c62cd0a51f24815adad9b2a', 0, 1);

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '路径',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图标',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '描述',
  `pid` int NULL DEFAULT NULL COMMENT '父级id',
  `page_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '页面路径',
  `sort_num` int NULL DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 117 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (98, '首页', '/home', 'el-icon-house', NULL, NULL, 'Home', 98);
INSERT INTO `sys_menu` VALUES (99, '用户管理', '/user', 'el-icon-user', NULL, NULL, 'User', 99);
INSERT INTO `sys_menu` VALUES (100, '系统管理', NULL, 'el-icon-document', NULL, NULL, NULL, 1000);
INSERT INTO `sys_menu` VALUES (101, '角色管理', '/role', 'el-icon-s-custom', NULL, 100, 'Role', 101);
INSERT INTO `sys_menu` VALUES (102, '菜单管理', '/menu', 'el-icon-menu', '', 100, 'Menu', 102);
INSERT INTO `sys_menu` VALUES (103, '文件管理', '/file', 'el-icon-document', NULL, 100, 'File', 103);
INSERT INTO `sys_menu` VALUES (104, '轮播图管理', '/carousel', 'el-icon-s-grid', '', 100, 'Carousel', 104);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '描述',
  `flag` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '唯一标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '管理员', '管理员', 'ROLE_ADMIN');
INSERT INTO `sys_role` VALUES (2, '用户', '用户', 'ROLE_USER');

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` int NOT NULL COMMENT '角色id',
  `menu_id` int NOT NULL COMMENT '菜单id',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色菜单关系表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (1, 98);
INSERT INTO `sys_role_menu` VALUES (1, 99);
INSERT INTO `sys_role_menu` VALUES (1, 100);
INSERT INTO `sys_role_menu` VALUES (1, 101);
INSERT INTO `sys_role_menu` VALUES (1, 102);
INSERT INTO `sys_role_menu` VALUES (1, 103);
INSERT INTO `sys_role_menu` VALUES (1, 104);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码(BCrypt加密)',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '昵称',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '邮箱',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '地址',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '手机号',
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '头像',
  `signature` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '个性签名',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色(ROLE_ADMIN,ROLE_USER)',
  `status` int NOT NULL COMMENT '状态(0-禁用,1-启用)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE,
  INDEX `idx_user_role`(`role` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 86 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (3, 'admin', '$2a$10$u9KQGOjzh4eipM0AiZVvnegqO0HaJ.9FipzgEDXot5a2kfBVQgfQy', 'admin', '1@qq.com', '浙江杭州', '15888888888', 'http://localhost:9090/files/e26b213567c340ea872550c30012d953.jpg', NULL, 'ROLE_ADMIN', 1, '2026-04-03 02:44:09', '2026-04-03 02:44:09');
INSERT INTO `sys_user` VALUES (23, 'user', '$2a$10$M2Y3d8A9GxQB6ZqRzIqgqONviHFtT29O2sTEpyJW87N/R4TTqVRCC', 'user', '2@qq.com', '浙江杭州', '15888888888', 'http://localhost:9090/files/a2c28288cd4344c997bb9a48a933d314.jpg', NULL, 'ROLE_USER', 1, '2026-01-17 02:44:09', '2026-04-03 02:44:09');
INSERT INTO `sys_user` VALUES (83, 'user2', '$2a$10$F1z0AUmzO5DoNrzZ.ei22eUbU8jm/GPOo79CNwkxt5dyOKz0acaji', 'user2', '3@qq.com', '浙江杭州', '15888888888', 'http://localhost:9090/files/e26b213567c340ea872550c30012d953.jpg', NULL, 'ROLE_USER', 1, '2026-01-17 02:44:09', '2026-04-03 16:39:28');
INSERT INTO `sys_user` VALUES (85, 'user3', '$2a$10$9K83I1FPAOH2U2njIooOtOL2wamClAmZH4Sf6VB1MAx7pwOu6u6Ny', 'user3', 'user@qq.com', '浙江杭州', '15888888888', 'http://localhost:9090/files/5b4e33d6e3ec45f08c3faba259386b3c.jpg', NULL, 'ROLE_USER', 1, '2026-04-03 00:24:06', '2026-04-03 16:43:59');

-- ----------------------------
-- Table structure for wx_friend
-- ----------------------------
DROP TABLE IF EXISTS `wx_friend`;
CREATE TABLE `wx_friend`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `friend_id` int NOT NULL,
  `remark` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_friend`(`user_id` ASC, `friend_id` ASC) USING BTREE,
  INDEX `idx_friend`(`friend_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '好友' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_friend
-- ----------------------------
INSERT INTO `wx_friend` VALUES (13, 23, 83, NULL, '2026-04-03 15:50:46');
INSERT INTO `wx_friend` VALUES (14, 83, 23, NULL, '2026-04-03 15:50:46');
INSERT INTO `wx_friend` VALUES (15, 23, 85, NULL, '2026-04-03 15:51:14');
INSERT INTO `wx_friend` VALUES (16, 85, 23, NULL, '2026-04-03 15:51:14');

-- ----------------------------
-- Table structure for wx_friend_request
-- ----------------------------
DROP TABLE IF EXISTS `wx_friend_request`;
CREATE TABLE `wx_friend_request`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `from_user_id` int NOT NULL COMMENT '申请人',
  `to_user_id` int NOT NULL COMMENT '被申请人',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待处理 1已同意 2已拒绝',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_from_to`(`from_user_id` ASC, `to_user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '好友申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_friend_request
-- ----------------------------
INSERT INTO `wx_friend_request` VALUES (8, 23, 83, 1, '2026-04-03 15:49:57', '2026-04-03 15:50:46');
INSERT INTO `wx_friend_request` VALUES (9, 23, 85, 1, '2026-04-03 15:49:58', '2026-04-03 15:51:14');

-- ----------------------------
-- Table structure for wx_group
-- ----------------------------
DROP TABLE IF EXISTS `wx_group`;
CREATE TABLE `wx_group`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `avatar` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `owner_id` int NOT NULL,
  `announcement` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '群公告',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '群' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_group
-- ----------------------------
INSERT INTO `wx_group` VALUES (4, '三人帮', NULL, 23, '三人帮专属群', '2026-04-03 15:51:43');
INSERT INTO `wx_group` VALUES (5, '两人帮', NULL, 23, NULL, '2026-04-03 15:51:52');

-- ----------------------------
-- Table structure for wx_group_member
-- ----------------------------
DROP TABLE IF EXISTS `wx_group_member`;
CREATE TABLE `wx_group_member`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `group_id` int NOT NULL,
  `user_id` int NOT NULL,
  `role` tinyint NOT NULL DEFAULT 0 COMMENT '0成员 1管理员 2群主',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_group_user`(`group_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '群成员' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_group_member
-- ----------------------------
INSERT INTO `wx_group_member` VALUES (11, 4, 23, 2, '2026-04-03 15:51:43');
INSERT INTO `wx_group_member` VALUES (12, 4, 85, 0, '2026-04-03 15:51:43');
INSERT INTO `wx_group_member` VALUES (13, 4, 83, 0, '2026-04-03 15:51:43');
INSERT INTO `wx_group_member` VALUES (14, 5, 23, 2, '2026-04-03 15:51:52');
INSERT INTO `wx_group_member` VALUES (15, 5, 83, 0, '2026-04-03 15:51:52');

-- ----------------------------
-- Table structure for wx_message
-- ----------------------------
DROP TABLE IF EXISTS `wx_message`;
CREATE TABLE `wx_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'PRIVATE / GROUP',
  `from_user_id` int NOT NULL,
  `to_user_id` int NULL DEFAULT NULL COMMENT '私聊对方',
  `group_id` int NULL DEFAULT NULL COMMENT '群聊群ID',
  `msg_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'TEXT' COMMENT 'TEXT IMAGE VIDEO FILE',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '文本或说明',
  `media_url` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片/视频/文件访问URL',
  `file_name` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `file_size` bigint NULL DEFAULT NULL,
  `quote_message_id` bigint NULL DEFAULT NULL COMMENT '引用消息ID',
  `at_user_ids` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '被@用户id逗号分隔',
  `recalled` tinyint NOT NULL DEFAULT 0 COMMENT '是否已撤回',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_private`(`from_user_id` ASC, `to_user_id` ASC, `create_time` ASC) USING BTREE,
  INDEX `idx_group`(`group_id` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 70 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_message
-- ----------------------------
INSERT INTO `wx_message` VALUES (62, 'GROUP', 23, NULL, 4, 'TEXT', '都在干嘛？', NULL, NULL, NULL, NULL, NULL, 0, '2026-04-03 16:38:27');
INSERT INTO `wx_message` VALUES (63, 'GROUP', 23, NULL, 4, 'TEXT', '我靠了', NULL, NULL, NULL, NULL, NULL, 1, '2026-04-03 16:38:43');
INSERT INTO `wx_message` VALUES (64, 'GROUP', 83, NULL, 4, 'TEXT', '不闹', NULL, NULL, NULL, NULL, NULL, 0, '2026-04-03 16:39:45');
INSERT INTO `wx_message` VALUES (66, 'GROUP', 23, NULL, 4, 'VIDEO', '', 'http://localhost:9090/files/9331165cf4dc45a79cd901e063661ed9.mp4', '5cb82a2c87b6c8fe016bc8880cabbb9b.mp4', NULL, NULL, NULL, 0, '2026-04-03 16:42:48');
INSERT INTO `wx_message` VALUES (67, 'GROUP', 85, NULL, 4, 'IMAGE', '', 'http://localhost:9090/files/a2c28288cd4344c997bb9a48a933d314.jpg', NULL, NULL, NULL, NULL, 0, '2026-04-03 16:44:24');
INSERT INTO `wx_message` VALUES (68, 'GROUP', 85, NULL, 4, 'TEXT', '嘿嘿☺️', NULL, NULL, NULL, 64, NULL, 0, '2026-04-03 16:44:41');
INSERT INTO `wx_message` VALUES (69, 'GROUP', 23, NULL, 4, 'TEXT', '@所有人 不闹', NULL, NULL, NULL, NULL, '83,85', 0, '2026-04-03 16:49:52');

-- ----------------------------
-- Table structure for wx_moment
-- ----------------------------
DROP TABLE IF EXISTS `wx_moment`;
CREATE TABLE `wx_moment`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '文字',
  `images_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '图片URL JSON数组',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_time`(`user_id` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '朋友圈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_moment
-- ----------------------------
INSERT INTO `wx_moment` VALUES (5, 23, '爱上你、没有道理', '[\"http://localhost:9090/files/295056dad4fb445abde8c5a1bbd83b12.jpg\"]', '2026-04-03 15:52:13');
INSERT INTO `wx_moment` VALUES (6, 85, '喜欢你、海枯石烂', '[\"http://localhost:9090/files/ecf6e16df48c4f5ca85edc638c37bee6.jpg\",\"http://localhost:9090/files/b4757bf802324c9382078f4b4de00969.jpg\"]', '2026-04-03 15:53:33');
INSERT INTO `wx_moment` VALUES (7, 83, '钟意你、天涯海角', '[\"http://localhost:9090/files/197bc939a4ea4558899a27110300e7d5.jpg\",\"http://localhost:9090/files/90a98f576de344509de3f831586ae148.jpg\",\"http://localhost:9090/files/b3cb14b91f094610b41957f1dbb39910.jpg\",\"http://localhost:9090/files/adfa562d40ab431dbc234404ebd25c14.jpg\"]', '2026-04-03 15:54:59');

-- ----------------------------
-- Table structure for wx_moment_comment
-- ----------------------------
DROP TABLE IF EXISTS `wx_moment_comment`;
CREATE TABLE `wx_moment_comment`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `moment_id` int NOT NULL,
  `user_id` int NOT NULL,
  `content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `reply_to_user_id` int NULL DEFAULT NULL COMMENT '回复某人',
  `parent_id` int NULL DEFAULT NULL COMMENT '父评论，用于盖楼',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_moment`(`moment_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '朋友圈评论' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_moment_comment
-- ----------------------------
INSERT INTO `wx_moment_comment` VALUES (14, 5, 83, '又开始了', NULL, NULL, '2026-04-03 15:59:47');
INSERT INTO `wx_moment_comment` VALUES (15, 5, 85, '深情大师', NULL, NULL, '2026-04-03 16:00:11');
INSERT INTO `wx_moment_comment` VALUES (16, 5, 23, '对滴', 83, NULL, '2026-04-03 16:00:31');
INSERT INTO `wx_moment_comment` VALUES (17, 5, 23, '谢谢哇', 85, NULL, '2026-04-03 16:00:38');

-- ----------------------------
-- Table structure for wx_moment_like
-- ----------------------------
DROP TABLE IF EXISTS `wx_moment_like`;
CREATE TABLE `wx_moment_like`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `moment_id` int NOT NULL,
  `user_id` int NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_moment_user`(`moment_id` ASC, `user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 49 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '朋友圈赞' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_moment_like
-- ----------------------------
INSERT INTO `wx_moment_like` VALUES (26, 4, 23, '2026-04-03 02:05:42');
INSERT INTO `wx_moment_like` VALUES (28, 3, 85, '2026-04-03 02:08:34');
INSERT INTO `wx_moment_like` VALUES (39, 1, 85, '2026-04-03 02:11:54');
INSERT INTO `wx_moment_like` VALUES (40, 4, 85, '2026-04-03 02:11:55');
INSERT INTO `wx_moment_like` VALUES (42, 1, 83, '2026-04-03 02:35:10');
INSERT INTO `wx_moment_like` VALUES (43, 3, 23, '2026-04-03 03:18:45');
INSERT INTO `wx_moment_like` VALUES (44, 5, 23, '2026-04-03 15:57:50');
INSERT INTO `wx_moment_like` VALUES (45, 5, 83, '2026-04-03 15:59:41');
INSERT INTO `wx_moment_like` VALUES (46, 5, 85, '2026-04-03 16:00:13');
INSERT INTO `wx_moment_like` VALUES (47, 7, 23, '2026-04-03 16:01:34');

SET FOREIGN_KEY_CHECKS = 1;
