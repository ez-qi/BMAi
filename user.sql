/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 50744 (5.7.44-log)
 Source Host           : localhost:3306
 Source Schema         : user

 Target Server Type    : MySQL
 Target Server Version : 50744 (5.7.44-log)
 File Encoding         : 65001

 Date: 21/05/2026 19:53:25
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for login_log
-- ----------------------------
DROP TABLE IF EXISTS `login_log`;
CREATE TABLE `login_log`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录用户名',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录IP',
  `login_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '登录日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of login_log
-- ----------------------------
INSERT INTO `login_log` VALUES (1, 'sgq', '0:0:0:0:0:0:0:1', '2026-05-14 20:04:49');
INSERT INTO `login_log` VALUES (2, 'sgq', '0:0:0:0:0:0:0:1', '2026-05-14 20:07:25');
INSERT INTO `login_log` VALUES (3, 'sgq', '0:0:0:0:0:0:0:1', '2026-05-14 20:08:12');
INSERT INTO `login_log` VALUES (4, 'admin', '0:0:0:0:0:0:0:1', '2026-05-21 19:14:48');
INSERT INTO `login_log` VALUES (5, 'admin', '0:0:0:0:0:0:0:1', '2026-05-21 19:37:01');
INSERT INTO `login_log` VALUES (6, 'admin', '0:0:0:0:0:0:0:1', '2026-05-21 19:37:24');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密密码',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'user' COMMENT '角色（admin/user）',
  `status` int(11) NULL DEFAULT 1 COMMENT '状态（1启用/0禁用）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'sgq', '$2a$10$KNx/.d5EBSMh25pQz8pbBe8/P3.W84zklB68S6mC9jw9ELFb0MBMS', 'sgq@qq.com', 'admin', 1);
INSERT INTO `user` VALUES (2, 'admin', '$2a$10$RrYJG5oDP0B79x7iv2GgbunsCN8k2ARvFX3TOLikltP0tr0ONR.DS', 'admin@demo.com', 'admin', 1);

SET FOREIGN_KEY_CHECKS = 1;
