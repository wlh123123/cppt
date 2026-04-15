-- zjq.airp_activity_log definition

CREATE TABLE `airp_activity_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) unsigned NOT NULL COMMENT '用户ID',
  `user_name` varchar(64) DEFAULT NULL COMMENT '用户名',
  `action` varchar(64) NOT NULL COMMENT '动作标识，如 RESOURCE_APPROVE',
  `target_type` varchar(64) NOT NULL COMMENT '目标类型，如 RESOURCE/CATALOG',
  `target_id` bigint(20) unsigned DEFAULT NULL COMMENT '目标ID',
  `title` varchar(255) DEFAULT NULL COMMENT '标题/简述',
  `detail` text COMMENT '详情（可JSON）',
  `resource_library_type` varchar(128) DEFAULT NULL COMMENT '资源库类型编码（可选维度）',
  `ip` varchar(64) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(255) DEFAULT NULL COMMENT 'User-Agent',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`,`create_time`),
  KEY `idx_action_time` (`action`,`create_time`),
  KEY `idx_target` (`target_type`,`target_id`,`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=455 DEFAULT CHARSET=utf8mb4 COMMENT='行为流水表';


-- zjq.airp_ai_search_conversation definition

CREATE TABLE `airp_ai_search_conversation` (
  `conversation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '对话ID',
  `conversation_title` varchar(200) NOT NULL DEFAULT '' COMMENT '对话标题',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_user` varchar(64) NOT NULL DEFAULT '' COMMENT '创建用户',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新者',
  `update_user` varchar(64) NOT NULL DEFAULT '' COMMENT '更新用户',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0代表存在 1代表删除）',
  PRIMARY KEY (`conversation_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='AI检索对话历史表';


-- zjq.airp_attachment definition

CREATE TABLE `airp_attachment` (
  `attachment_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '附件ID（主键）',
  `file_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `file_size` bigint(20) NOT NULL COMMENT '文件大小（字节）',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型（扩展名，如pdf、mp4）',
  `content_type` varchar(100) DEFAULT NULL COMMENT 'Content-Type（如application/pdf）',
  `file_hash` varchar(64) DEFAULT NULL COMMENT '文件MD5哈希值（用于唯一标识文件）',
  `oss_path` varchar(500) DEFAULT NULL COMMENT 'OSS存储路径（上传到OSS后的完整路径，异步上传完成后填充）',
  `oss_bucket` varchar(100) DEFAULT NULL COMMENT 'OSS存储桶名称',
  `oss_key` varchar(500) DEFAULT NULL COMMENT 'OSS对象键',
  `storage_type` varchar(20) DEFAULT 'oss' COMMENT '存储类型（obs=华为云OBS，minio=MinIO，local=本地存储）',
  `business_type` varchar(50) DEFAULT NULL COMMENT '业务类型（如：message=消息附件，course=课程附件等）',
  `business_id` bigint(20) DEFAULT NULL COMMENT '业务ID（关联的业务记录ID）',
  `upload_task_id` bigint(20) DEFAULT NULL COMMENT '上传任务ID（关联airp_file_upload_task）',
  `status` char(1) DEFAULT '0' COMMENT '状态（0=正常，1=停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0=存在，2=删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者（用户ID）',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者（用户ID）',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`attachment_id`),
  KEY `idx_file_hash` (`file_hash`),
  KEY `idx_business_type_id` (`business_type`,`business_id`),
  KEY `idx_upload_task_id` (`upload_task_id`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_create_by` (`create_by`)
) ENGINE=InnoDB AUTO_INCREMENT=1148 DEFAULT CHARSET=utf8mb4 COMMENT='附件表';


-- zjq.airp_catalog definition

CREATE TABLE `airp_catalog` (
  `catalog_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编目ID',
  `catalog_name` varchar(100) NOT NULL COMMENT '编目名称',
  `catalog_description` text COMMENT '编目描述',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序字段',
  `status` char(1) DEFAULT '0' COMMENT '状态(0正常 1删除)',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`catalog_id`),
  UNIQUE KEY `uk_catalog_name` (`catalog_name`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_sort_order` (`sort_order`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=72 DEFAULT CHARSET=utf8mb4 COMMENT='编目表';


-- zjq.airp_course_base definition

CREATE TABLE `airp_course_base` (
  `course_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `course_name` varchar(200) NOT NULL COMMENT '课程名称',
  `course_category_id` varchar(100) DEFAULT NULL COMMENT '课程分类ID',
  `course_type` char(1) DEFAULT '0' COMMENT '课程类型：0=普通课程，1=微课',
  `course_category` varchar(100) NOT NULL COMMENT '课程分类',
  `subject_category` varchar(100) DEFAULT NULL COMMENT '学科分类',
  `course_cover` varchar(500) DEFAULT NULL COMMENT '课程封面图片路径',
  `promo_video` varchar(500) DEFAULT NULL COMMENT '宣传视频URL',
  `start_date` date NOT NULL COMMENT '课程开始日期',
  `end_date` date NOT NULL COMMENT '课程结束日期',
  `credit_setting` decimal(3,1) DEFAULT NULL COMMENT '学分设置',
  `credit_hours_setting` int(11) DEFAULT NULL COMMENT '学时设置',
  `student_count` int(11) DEFAULT '0' COMMENT '选课人数',
  `course_status` char(1) NOT NULL DEFAULT '0' COMMENT '开课状态：0未开始/1进行中/2已结束',
  `public_setting` char(1) NOT NULL DEFAULT '0' COMMENT '公开设置：0不公开/1范围公开/2全网公开',
  `resource_permission` char(1) NOT NULL DEFAULT '0' COMMENT '资源权限：0仅查看/1可查看和下载',
  `allow_view_after_end` char(1) NOT NULL DEFAULT '1' COMMENT '课程结束后允许查看：0-否，1-是',
  `allow_reference` char(1) NOT NULL DEFAULT '0' COMMENT '课程允许被引用：0-否，1-是',
  `publish_status` char(1) NOT NULL DEFAULT '0' COMMENT '发布状态：0-待发布，1-已上架，2-已下架',
  `source_course_id` bigint(20) DEFAULT NULL COMMENT '引用来源课程ID，表示该课程是从哪个课程引用过来的',
  `description` text COMMENT '课程描述',
  `course_overview` text COMMENT '课程概述，描述课程的基本介绍和内容',
  `course_keywords` varchar(200) DEFAULT NULL COMMENT '课程关键词，逗号分隔',
  `teaching_objectives` text COMMENT '授课目标，课程的教学目标和学习目标',
  `prerequisite_knowledge` text COMMENT '预备知识，学习本课程需要的前置知识',
  `summary_references` text COMMENT '参考资料，课程相关的参考书籍和资料',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`course_id`),
  KEY `idx_course_name` (`course_name`),
  KEY `idx_course_category` (`course_category`),
  KEY `idx_course_status` (`course_status`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_start_date` (`start_date`),
  KEY `idx_end_date` (`end_date`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`),
  KEY `idx_publish_status` (`publish_status`),
  KEY `idx_allow_reference` (`allow_reference`),
  KEY `idx_source_course_id` (`source_course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=111 DEFAULT CHARSET=utf8mb4 COMMENT='课程基础信息表';


-- zjq.airp_course_catalog definition

CREATE TABLE `airp_course_catalog` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父节点ID，NULL为根',
  `name` varchar(100) NOT NULL COMMENT '目录名称',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '排序',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态(0正常 1删除)',
  `create_by` varchar(64) DEFAULT NULL,
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT NULL,
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_parent_name` (`course_id`,`parent_id`,`name`),
  KEY `idx_course_parent` (`course_id`,`parent_id`),
  KEY `idx_course_sort` (`course_id`,`sort_order`)
) ENGINE=InnoDB AUTO_INCREMENT=166 DEFAULT CHARSET=utf8mb4 COMMENT='课程目录表';


-- zjq.airp_course_catalog_homework definition

CREATE TABLE `airp_course_catalog_homework` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `catalog_id` bigint(20) NOT NULL COMMENT '课程目录ID',
  `homework_id` bigint(20) NOT NULL COMMENT '作业ID',
  `is_required` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否必学：0-否 1-是',
  `knowledge_point` text COMMENT '关联知识点',
  `group_ids` text COMMENT '学生分组ID列表（JSON数组）',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序值',
  `create_by` varchar(64) DEFAULT NULL,
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT NULL,
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_catalog_homework` (`catalog_id`,`homework_id`),
  KEY `idx_catalog` (`catalog_id`),
  KEY `idx_homework` (`homework_id`)
) ENGINE=InnoDB AUTO_INCREMENT=155 DEFAULT CHARSET=utf8mb4 COMMENT='课程目录-作业关联';


-- zjq.airp_course_catalog_homework_setting definition

CREATE TABLE `airp_course_catalog_homework_setting` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `catalog_id` bigint(20) NOT NULL COMMENT '目录ID',
  `deadline` varchar(20) DEFAULT NULL COMMENT '截止时间（YYYY/MM/DD）',
  `task_unit` varchar(32) DEFAULT NULL COMMENT '任务对象（students/teachers）',
  `allow_resubmission` tinyint(1) DEFAULT '0' COMMENT '允许补交',
  `remind_before_end_enabled` tinyint(1) DEFAULT '0' COMMENT '作业结束前提醒是否开启',
  `remind_before_end_hours` int(11) DEFAULT '0' COMMENT '作业结束前提醒小时数',
  `remind_interval_enabled` tinyint(1) DEFAULT '0' COMMENT '期间间隔提醒是否开启',
  `remind_interval_hours` int(11) DEFAULT '0' COMMENT '期间间隔提醒小时数',
  `passing_score` int(11) DEFAULT '60' COMMENT '及格分数',
  `allow_redo_before_deadline` tinyint(1) DEFAULT '1' COMMENT '截止前允许重做',
  `redo_times` int(11) DEFAULT '0' COMMENT '允许重做次数',
  `best_score_highest` tinyint(1) DEFAULT '0' COMMENT '取最佳得分',
  `allow_view_answers_before_grade` tinyint(1) DEFAULT '1' COMMENT '评分前允许查看答案',
  `allow_view_score` tinyint(1) DEFAULT '1' COMMENT '允许查看分数',
  `show_correctness_on_redo` tinyint(1) DEFAULT '1' COMMENT '重做时显示对错',
  `shuffle_questions` tinyint(1) DEFAULT '1' COMMENT '打乱题目顺序',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标记（0正常 2删除）',
  `create_by` varchar(64) DEFAULT NULL,
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT NULL,
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_catalog` (`catalog_id`),
  KEY `idx_catalog` (`catalog_id`)
) ENGINE=InnoDB AUTO_INCREMENT=73 DEFAULT CHARSET=utf8mb4 COMMENT='课程目录-作业设置';


-- zjq.airp_course_catalog_resource definition

CREATE TABLE `airp_course_catalog_resource` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `catalog_id` bigint(20) NOT NULL COMMENT '课程目录ID',
  `resource_id` bigint(20) NOT NULL COMMENT '资源ID',
  `is_required` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否必学：0-否 1-是',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序值',
  `knowledge_point` text COMMENT '关联知识点',
  `create_by` varchar(64) DEFAULT NULL,
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT NULL,
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_catalog_resource` (`catalog_id`,`resource_id`),
  KEY `idx_catalog` (`catalog_id`),
  KEY `idx_resource` (`resource_id`)
) ENGINE=InnoDB AUTO_INCREMENT=181 DEFAULT CHARSET=utf8mb4 COMMENT='课程目录-资源关联';


-- zjq.airp_course_comment definition

CREATE TABLE `airp_course_comment` (
  `comment_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `root_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '根评论ID（楼主），0表示自身是根评论',
  `parent_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '父评论ID，0表示一级评论',
  `reply_to_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '被回复的评论ID',
  `student_id` varchar(100) NOT NULL COMMENT '发布人ID',
  `course_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '课程ID',
  `catalog_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '课程目录ID',
  `resource_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '资源ID',
  `homework_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '作业ID',
  `content` text NOT NULL COMMENT '评论内容（富文本）',
  `open_flag` char(1) NOT NULL DEFAULT '0' COMMENT '是否公开：0仅课程内可见 1公开',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`comment_id`),
  KEY `idx_course_resource` (`course_id`,`catalog_id`,`resource_id`),
  KEY `idx_root_parent` (`root_id`,`parent_id`),
  KEY `idx_student_time` (`student_id`,`create_time`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COMMENT='课程讨论区评论主表';


-- zjq.airp_course_comment_like definition

CREATE TABLE `airp_course_comment_like` (
  `like_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `comment_id` bigint(20) NOT NULL COMMENT '评论ID',
  `student_id` varchar(100) NOT NULL COMMENT '点赞用户ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`like_id`),
  UNIQUE KEY `uk_comment_student` (`comment_id`,`student_id`),
  KEY `idx_student_time` (`student_id`,`create_time`),
  KEY `idx_comment_time` (`comment_id`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程评论点赞表';


-- zjq.airp_course_comment_stat definition

CREATE TABLE `airp_course_comment_stat` (
  `comment_id` bigint(20) NOT NULL COMMENT '评论ID',
  `view_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '查看次数',
  `reply_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '回复数量',
  `like_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '点赞数量',
  `share_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '分享数量',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '统计更新时间',
  PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程评论互动统计表';


-- zjq.airp_course_favorites definition

CREATE TABLE `airp_course_favorites` (
  `favorite_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `course_category` varchar(100) DEFAULT NULL COMMENT '课程分类（冗余字段，不会修改）',
  `course_type` char(1) DEFAULT NULL COMMENT '课程类型：0=普通课程，1=微课（冗余字段，不会修改）',
  `favorite_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态：0-正常，1-已取消',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者ID（用户ID）',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者ID',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`favorite_id`),
  UNIQUE KEY `uk_user_course` (`create_by`,`course_id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_favorite_time` (`favorite_time`),
  KEY `idx_status` (`status`),
  KEY `idx_course_category` (`course_category`),
  KEY `idx_course_type` (`course_type`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COMMENT='课程收藏表';


-- zjq.airp_course_foot definition

CREATE TABLE `airp_course_foot` (
  `foot_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '足迹ID',
  `student_id` varchar(100) NOT NULL COMMENT '学生ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `catalog_id` bigint(20) DEFAULT '0' COMMENT '课程目录ID',
  `resource_id` bigint(20) DEFAULT '0' COMMENT '资源ID',
  `homework_id` bigint(20) DEFAULT '0' COMMENT '作业ID',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`foot_id`),
  UNIQUE KEY `uk_student_object` (`student_id`,`course_id`,`catalog_id`,`resource_id`,`homework_id`),
  KEY `idx_student_time` (`student_id`,`create_time`),
  KEY `idx_course_catalog` (`course_id`,`catalog_id`),
  KEY `idx_resource` (`resource_id`),
  KEY `idx_homework` (`homework_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=187 DEFAULT CHARSET=utf8mb4 COMMENT='课程足迹表';


-- zjq.airp_course_group definition

CREATE TABLE `airp_course_group` (
  `group_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '课程分组ID',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父分组ID（0表示顶级分组）',
  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
  `course_type` char(1) DEFAULT '0' COMMENT '课程类型：0=普通课程，1=微课',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0=存在 2=删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`group_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_course_type` (`course_type`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COMMENT='课程分组表';


-- zjq.airp_course_note definition

CREATE TABLE `airp_course_note` (
  `note_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '笔记ID',
  `student_id` varchar(100) NOT NULL COMMENT '学生ID',
  `course_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '课程ID，0表示个人笔记',
  `catalog_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '课程目录ID，0表示无目录',
  `resource_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '资源ID，0表示无关联资源',
  `homework_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '作业ID，0表示无关联作业',
  `note_title` varchar(500) DEFAULT NULL COMMENT '笔记标题',
  `content` text NOT NULL COMMENT '笔记内容（富文本）',
  `note_type` char(1) NOT NULL DEFAULT '1' COMMENT '笔记类型：1个人笔记 2课程笔记',
  `open_flag` char(1) NOT NULL DEFAULT '0' COMMENT '是否公开：0否 1是',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`note_id`),
  KEY `idx_student_time` (`student_id`,`del_flag`,`update_time`),
  KEY `idx_course_catalog` (`course_id`,`catalog_id`,`del_flag`),
  KEY `idx_resource` (`resource_id`,`del_flag`),
  KEY `idx_note_type` (`note_type`,`del_flag`),
  KEY `idx_open_flag` (`open_flag`,`del_flag`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=98 DEFAULT CHARSET=utf8mb4 COMMENT='课程笔记表';


-- zjq.airp_course_org_relation definition

CREATE TABLE `airp_course_org_relation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID（关联 airp_course_base.course_id）',
  `dept_id` varchar(100) NOT NULL COMMENT '部门ID（关联 airp_org_structure.dept_id）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者ID',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者ID',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_dept` (`course_id`,`dept_id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COMMENT='课程-组织公开范围关联表';


-- zjq.airp_course_student_group definition

CREATE TABLE `airp_course_student_group` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0：未删除 2：已删除）',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_user` varchar(50) DEFAULT NULL COMMENT '创建用户名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_user` varchar(50) DEFAULT NULL COMMENT '更新用户名',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=85 DEFAULT CHARSET=utf8mb4 COMMENT='课程学生分组表';


-- zjq.airp_course_student_group_relation definition

CREATE TABLE `airp_course_student_group_relation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `student_id` varchar(50) NOT NULL COMMENT '学生ID',
  `group_id` bigint(20) DEFAULT NULL COMMENT '分组ID（为空表示未分组）',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_user` varchar(50) DEFAULT NULL COMMENT '创建用户名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_user` varchar(50) DEFAULT NULL COMMENT '更新用户名',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_student_group` (`course_id`,`student_id`,`group_id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB AUTO_INCREMENT=178 DEFAULT CHARSET=utf8mb4 COMMENT='课程学生分组关联表';


-- zjq.airp_course_teacher_relation definition

CREATE TABLE `airp_course_teacher_relation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `teacher_id` varchar(50) NOT NULL COMMENT '教师ID',
  `is_incharge` char(1) NOT NULL DEFAULT '0' COMMENT '是否负责人：0-否 1-是',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_user` varchar(50) DEFAULT NULL COMMENT '创建用户名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_user` varchar(50) DEFAULT NULL COMMENT '更新用户名',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_teacher` (`course_id`,`teacher_id`),
  KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB AUTO_INCREMENT=248 DEFAULT CHARSET=utf8mb4 COMMENT='课程教师团队关联表';


-- zjq.airp_course_version definition

CREATE TABLE `airp_course_version` (
  `version_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '版本关系ID',
  `original_course_id` bigint(20) NOT NULL COMMENT '原始课程ID',
  `version_course_id` bigint(20) NOT NULL COMMENT '版本课程ID',
  `parent_version_id` bigint(20) DEFAULT NULL COMMENT '父版本关系ID（用于版本链）',
  `version_code` varchar(20) NOT NULL COMMENT '版本号（如：1.0, 1.1, 2.0.1）',
  `version_name` varchar(100) DEFAULT NULL COMMENT '版本名称',
  `version_description` varchar(500) DEFAULT NULL COMMENT '版本描述',
  `is_current` tinyint(1) DEFAULT '0' COMMENT '是否为当前版本：0-否，1-是',
  `status` tinyint(1) DEFAULT '0' COMMENT '版本状态：0-草稿，1-已发布，2-已归档）',
  `del_flag` tinyint(1) DEFAULT '0' COMMENT '删除标志（0代表存在 1代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`version_id`),
  KEY `idx_original_course` (`original_course_id`),
  KEY `idx_derived_course` (`version_course_id`),
  KEY `idx_parent_version` (`parent_version_id`),
  KEY `idx_version_code` (`version_code`),
  KEY `idx_is_current` (`is_current`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COMMENT='课程子版本表';


-- zjq.airp_eval_answer definition

CREATE TABLE `airp_eval_answer` (
  `answer_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '作答ID',
  `submission_id` bigint(20) NOT NULL COMMENT '提交ID',
  `homework_id` bigint(20) NOT NULL COMMENT '作业ID（冗余，便于统计）',
  `catalog_id` bigint(20) DEFAULT NULL COMMENT '课程目录ID（节级别）',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `parent_question_id` bigint(20) DEFAULT '0' COMMENT '材料题父题ID（非材料题填0）',
  `question_type` varchar(20) NOT NULL COMMENT '题目类型（single_choice/multiple_choice/judge/fill/material/essay）',
  `is_objective` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否客观题：1是 0否',
  `question_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '题目分值',
  `student_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '学生得分',
  `is_correct` tinyint(1) DEFAULT '0' COMMENT '客观题是否判定正确',
  `time_used` int(11) DEFAULT '0' COMMENT '该题用时（秒）',
  `student_answer` text COMMENT '学生答案（富文本/JSON）',
  `question_snapshot` text COMMENT '题目作答快照（题目与作答的完整状态序列化成 JSON 存下来的一份“快照”）',
  `auto_review_data` text COMMENT '自动批阅数据（JSON）',
  `manual_review_data` text COMMENT '手动批阅数据（JSON）',
  `review_mode` tinyint(1) NOT NULL DEFAULT '0' COMMENT '批阅入口（0未指定/混合 1按人批阅 2按题批阅）',
  `review_status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '批阅状态（0未批阅 1批阅中 2已完成）',
  `review_time` datetime DEFAULT NULL COMMENT '批阅时间',
  `review_by` varchar(64) DEFAULT '' COMMENT '批阅人ID',
  `review_user` varchar(100) DEFAULT NULL COMMENT '批阅人名称',
  `teacher_comment` text COMMENT '教师评语',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`answer_id`),
  UNIQUE KEY `uk_submission_question` (`submission_id`,`question_id`),
  KEY `idx_answer_submission` (`submission_id`),
  KEY `idx_answer_question` (`question_id`),
  KEY `idx_answer_parent` (`parent_question_id`),
  KEY `idx_answer_type` (`question_type`),
  KEY `idx_answer_correct` (`is_objective`,`is_correct`),
  KEY `idx_answer_catalog` (`catalog_id`),
  KEY `idx_answer_review` (`review_status`)
) ENGINE=InnoDB AUTO_INCREMENT=193 DEFAULT CHARSET=utf8mb4 COMMENT='题目作答详情表（总揽）';


-- zjq.airp_eval_choice_detail definition

CREATE TABLE `airp_eval_choice_detail` (
  `detail_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '选项作答ID',
  `answer_id` bigint(20) NOT NULL COMMENT '作答ID（airp_eval_answer）',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `option_id` bigint(20) DEFAULT NULL COMMENT '选项ID（airp_question_choice_option）',
  `option_key` varchar(10) DEFAULT NULL COMMENT '选项标识（A/B/C/D/T/F等）',
  `option_content` varchar(1000) DEFAULT NULL COMMENT '选项答案快照（防止题目修改）',
  `is_selected` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否被选中',
  `is_correct` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否正确选项',
  `score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '该选项得分（支持多选部分得分）',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '选项排序值',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`detail_id`),
  KEY `idx_choice_answer` (`answer_id`),
  KEY `idx_choice_question` (`question_id`),
  KEY `idx_choice_option` (`option_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选择/判断题作答明细';


-- zjq.airp_eval_fill_detail definition

CREATE TABLE `airp_eval_fill_detail` (
  `detail_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '填空作答ID',
  `answer_id` bigint(20) NOT NULL COMMENT '作答ID（airp_eval_answer）',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `blank_id` bigint(20) DEFAULT NULL COMMENT '空位ID（airp_question_fill_blank.blank_id）',
  `blank_order` int(11) NOT NULL DEFAULT '1' COMMENT '空位序号',
  `student_text` varchar(2000) DEFAULT NULL COMMENT '学生答案',
  `ref_answer` varchar(2000) DEFAULT NULL COMMENT '参考答案快照',
  `score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '该空位得分',
  `is_correct` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否判定正确',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`detail_id`),
  KEY `idx_fill_answer` (`answer_id`),
  KEY `idx_fill_question` (`question_id`),
  KEY `idx_fill_blank` (`blank_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='填空题作答明细';


-- zjq.airp_eval_statistics definition

CREATE TABLE `airp_eval_statistics` (
  `stat_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '统计ID',
  `homework_id` bigint(20) NOT NULL COMMENT '作业ID',
  `catalog_id` bigint(20) DEFAULT NULL COMMENT '课程目录ID（节级别）',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `total_students` int(11) NOT NULL DEFAULT '0' COMMENT '总学生数',
  `submitted_count` int(11) NOT NULL DEFAULT '0' COMMENT '已提交数',
  `graded_count` int(11) NOT NULL DEFAULT '0' COMMENT '已批阅数',
  `avg_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '平均分',
  `max_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '最高分',
  `min_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '最低分',
  `pass_rate` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '及格率（百分比数值）',
  `objective_avg_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '客观题平均分',
  `subjective_avg_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '主观题平均分',
  `question_stats` text COMMENT '题目统计（JSON）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`stat_id`),
  UNIQUE KEY `uk_homework_date` (`homework_id`,`stat_date`),
  KEY `idx_statistics_homework` (`homework_id`),
  KEY `idx_statistics_catalog` (`catalog_id`),
  KEY `idx_statistics_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业统计分析表';


-- zjq.airp_eval_submission definition

CREATE TABLE `airp_eval_submission` (
  `submission_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '提交ID',
  `student_id` varchar(100) NOT NULL COMMENT '学生ID',
  `homework_id` bigint(20) NOT NULL COMMENT '作业ID',
  `course_id` bigint(20) DEFAULT NULL COMMENT '课程ID（冗余，便于统计）',
  `catalog_id` bigint(20) DEFAULT NULL COMMENT '课程目录ID（节级别）',
  `attempt_number` int(11) NOT NULL DEFAULT '1' COMMENT '尝试次数（从1开始，记录学生第几次提交）',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `time_used` int(11) NOT NULL DEFAULT '0' COMMENT '用时（秒）',
  `total_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '总得分',
  `objective_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '客观题得分',
  `subjective_score` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '主观题得分',
  `submission_status` int(1) NOT NULL DEFAULT '1' COMMENT '提交状态（1进行中 2已提交 3已批阅 4已超时 5已放弃）',
  `review_mode` tinyint(1) NOT NULL DEFAULT '0' COMMENT '批阅入口（0未指定/混合 1按人批阅 2按题批阅）',
  `review_status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '批阅状态（0未批阅 1批阅中 2已完成）',
  `graded_question_count` int(11) NOT NULL DEFAULT '0' COMMENT '已批阅题目数',
  `total_question_count` int(11) NOT NULL DEFAULT '0' COMMENT '题目总数快照(提交或更新时动态获取)',
  `review_time` datetime DEFAULT NULL COMMENT '批阅时间(整份作业完成批阅的时间戳, 当 review_status 由 1→2（批阅中→已完成）时，写入当前时间)',
  `review_by` varchar(64) DEFAULT '' COMMENT '批阅人ID',
  `review_user` varchar(100) DEFAULT NULL COMMENT '批阅人名称',
  `teacher_comment` text COMMENT '教师评语',
  `homework_snapshot` text COMMENT '作业结构快照（JSON），学生提交 → 汇总题目作答数据 → 生成 JSON 存入',
  `latest_sync_time` datetime DEFAULT NULL COMMENT '最近同步统计时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`submission_id`),
  UNIQUE KEY `uk_homework_student_attempt` (`course_id`,`catalog_id`,`homework_id`,`student_id`,`attempt_number`),
  KEY `idx_submission_homework` (`homework_id`,`submission_status`),
  KEY `idx_submission_catalog` (`catalog_id`),
  KEY `idx_submission_student` (`student_id`,`submission_status`),
  KEY `idx_submission_review` (`review_status`,`review_time`),
  KEY `idx_submission_sync_time` (`latest_sync_time`)
) ENGINE=InnoDB AUTO_INCREMENT=349 DEFAULT CHARSET=utf8mb4 COMMENT='学生作业提交记录表';


-- zjq.airp_file_upload_chunk definition

CREATE TABLE `airp_file_upload_chunk` (
  `chunk_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分片ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID（关联airp_file_upload_task）',
  `chunk_index` int(11) NOT NULL COMMENT '分片索引（从0开始）',
  `chunk_size` bigint(20) NOT NULL COMMENT '分片大小（字节）',
  `chunk_hash` varchar(64) DEFAULT NULL COMMENT '分片MD5哈希值（用于校验分片完整性）',
  `temp_path` varchar(500) DEFAULT NULL COMMENT '临时存储路径（本地临时文件路径）',
  `temp_file_name` varchar(255) DEFAULT NULL COMMENT '临时文件名（如：0.chunk）',
  `chunk_status` char(1) DEFAULT '0' COMMENT '分片状态（0=未上传，1=已上传到临时目录，2=上传失败）',
  `upload_retry_count` int(11) DEFAULT '0' COMMENT '上传重试次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `upload_time` datetime DEFAULT NULL COMMENT '上传完成时间',
  `error_message` varchar(500) DEFAULT NULL COMMENT '错误信息',
  PRIMARY KEY (`chunk_id`),
  UNIQUE KEY `uk_task_chunk` (`task_id`,`chunk_index`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_chunk_status` (`chunk_status`),
  KEY `idx_chunk_index` (`chunk_index`)
) ENGINE=InnoDB AUTO_INCREMENT=1742 DEFAULT CHARSET=utf8mb4 COMMENT='文件分片表';


-- zjq.airp_file_upload_task definition

CREATE TABLE `airp_file_upload_task` (
  `task_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `task_code` varchar(64) NOT NULL COMMENT '任务编码（唯一标识，用于前端查询）',
  `file_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `file_size` bigint(20) NOT NULL COMMENT '文件总大小（字节）',
  `file_hash` varchar(64) NOT NULL COMMENT '文件MD5哈希值（用于唯一标识文件）',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型（扩展名，如pdf、mp4）',
  `content_type` varchar(100) DEFAULT NULL COMMENT 'Content-Type（如application/pdf）',
  `chunk_size` int(11) DEFAULT '5242880' COMMENT '分片大小（字节，默认5MB）',
  `chunk_count` int(11) NOT NULL COMMENT '总分片数量',
  `uploaded_chunk_count` int(11) DEFAULT '0' COMMENT '已上传分片数量',
  `upload_progress` decimal(5,2) DEFAULT '0.00' COMMENT '上传进度（百分比，0-100）',
  `business_type` varchar(20) NOT NULL COMMENT '业务类型（resource=资源管理，course=课程视频）',
  `business_id` bigint(20) DEFAULT NULL COMMENT '业务ID（资源库ID或课程ID）',
  `folder_id` bigint(20) DEFAULT NULL COMMENT '文件夹ID（资源管理的文件夹ID）',
  `temp_path` varchar(500) DEFAULT NULL COMMENT '临时存储路径（本地临时目录）',
  `temp_file_path` varchar(500) DEFAULT NULL COMMENT '合并后的临时文件路径',
  `oss_path` varchar(500) DEFAULT NULL COMMENT 'OSS存储路径（上传到OSS后的路径）',
  `oss_bucket` varchar(100) DEFAULT NULL COMMENT 'OSS存储桶名称',
  `oss_key` varchar(500) DEFAULT NULL COMMENT 'OSS对象键',
  `oss_etag` varchar(100) DEFAULT NULL COMMENT 'OSS文件的ETag（用于完整性校验）',
  `resource_id` bigint(20) DEFAULT NULL COMMENT '资源ID（创建资源记录后的ID）',
  `task_status` char(1) DEFAULT '0' COMMENT '任务状态（0=分片上传中，1=分片上传完成，2=合并中，3=合并完成，4=上传OSS中，5=已完成，6=已失败，7=已取消）',
  `error_message` varchar(1000) DEFAULT NULL COMMENT '错误信息',
  `error_code` varchar(50) DEFAULT NULL COMMENT '错误代码',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者（用户ID）',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者（用户ID）',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `start_time` datetime DEFAULT NULL COMMENT '开始上传时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间（用于清理过期任务）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `extra_data` text COMMENT '扩展数据（JSON格式）',
  PRIMARY KEY (`task_id`),
  UNIQUE KEY `uk_task_code` (`task_code`),
  KEY `idx_file_hash` (`file_hash`),
  KEY `idx_task_status` (`task_status`),
  KEY `idx_business_type` (`business_type`),
  KEY `idx_business_id` (`business_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_expire_time` (`expire_time`),
  KEY `idx_file_hash_status` (`file_hash`,`task_status`)
) ENGINE=InnoDB AUTO_INCREMENT=245 DEFAULT CHARSET=utf8mb4 COMMENT='文件上传任务表';


-- zjq.airp_homework definition

CREATE TABLE `airp_homework` (
  `homework_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '作业ID',
  `homework_title` varchar(255) NOT NULL COMMENT '作业标题',
  `homework_content` text COMMENT '作业描述内容',
  `group_id` bigint(20) DEFAULT NULL COMMENT '所属分组ID',
  `homework_type` int(2) DEFAULT '1' COMMENT '作业类型（1:普通作业, 2:考试, 3:测验, 4:练习）',
  `difficulty_level` int(1) DEFAULT '2' COMMENT '难度等级（1:简单, 2:适中, 3:困难）',
  `total_score` decimal(5,2) DEFAULT '100.00' COMMENT '作业总分',
  `pass_score` decimal(5,2) DEFAULT '60.00' COMMENT '及格分数',
  `time_limit` int(11) DEFAULT NULL COMMENT '时间限制（分钟，NULL表示无限制）',
  `attempt_limit` int(11) DEFAULT '1' COMMENT '尝试次数限制（0表示无限制）',
  `is_random_order` tinyint(1) DEFAULT '0' COMMENT '是否随机题目顺序（0:否, 1:是）',
  `is_random_option` tinyint(1) DEFAULT '0' COMMENT '是否随机选项顺序（0:否, 1:是）',
  `show_answer` tinyint(1) DEFAULT '0' COMMENT '是否显示答案（0:不显示, 1:显示）',
  `answer_show_time` int(1) DEFAULT '1' COMMENT '答案显示时机（1:提交后立即显示, 2:批阅完成后显示, 3:作业结束后显示, 4:始终不显示）',
  `show_analysis` tinyint(1) DEFAULT '0' COMMENT '是否显示解析（0:不显示, 1:显示）',
  `allow_late_submit` tinyint(1) DEFAULT '0' COMMENT '是否允许迟交（0:不允许, 1:允许）',
  `publish_status` int(1) DEFAULT '0' COMMENT '发布状态（0:草稿, 1:已发布, 2:已暂停, 3:已取消）',
  `progress_status` int(1) DEFAULT '0' COMMENT '进度状态（0:未开始, 1:进行中, 2:已结束, 3:已关闭）',
  `review_type` int(1) DEFAULT '1' COMMENT '批阅方式（1:自动批阅, 2:手动批阅, 3:混合批阅）',
  `reference_status` int(2) NOT NULL DEFAULT '0' COMMENT '引用状态（0:未引用, 1:已引用）',
  `reference_count` int(8) NOT NULL DEFAULT '0' COMMENT '引用次数',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `submit_deadline` datetime DEFAULT NULL COMMENT '最晚提交时间（用于允许迟交的情况）',
  `question_count` int(11) DEFAULT '0' COMMENT '题目数量',
  `submit_count` int(11) DEFAULT '0' COMMENT '提交次数',
  `complete_count` int(11) DEFAULT '0' COMMENT '完成次数',
  `avg_score` decimal(5,2) DEFAULT '0.00' COMMENT '平均分',
  `status` int(1) DEFAULT '1' COMMENT '状态（0:停用, 1:启用）',
  `del_flag` int(11) NOT NULL DEFAULT '0' COMMENT '删除标志（0=存在 2=删除）',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`homework_id`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_publish_status` (`publish_status`),
  KEY `idx_start_end_time` (`start_time`,`end_time`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_difficulty_level` (`difficulty_level`),
  KEY `idx_homework_type` (`homework_type`),
  KEY `idx_reference_status` (`reference_status`),
  KEY `idx_reference_count` (`reference_count`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COMMENT='作业基本信息表';


-- zjq.airp_homework_group definition

CREATE TABLE `airp_homework_group` (
  `group_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '作业分组ID',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父分组ID（0表示顶级分组）',
  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
  `del_flag` int(11) NOT NULL DEFAULT '0' COMMENT '删除标志（0=存在 2=删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`group_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COMMENT='作业分组表';


-- zjq.airp_homework_group_relation definition

CREATE TABLE `airp_homework_group_relation` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `homework_id` bigint(20) NOT NULL COMMENT '作业ID',
  `group_id` bigint(20) NOT NULL COMMENT '分组ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`relation_id`),
  UNIQUE KEY `uk_homework_group` (`homework_id`,`group_id`),
  KEY `idx_homework_id` (`homework_id`),
  KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB AUTO_INCREMENT=52 DEFAULT CHARSET=utf8mb4 COMMENT='作业分组关联表';


-- zjq.airp_homework_question_relation definition

CREATE TABLE `airp_homework_question_relation` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `homework_id` bigint(20) NOT NULL COMMENT '作业ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `homework_order` int(5) DEFAULT '1' COMMENT '题目在作业中的顺序',
  `homework_score` decimal(5,2) DEFAULT '10.00' COMMENT '题目在作业中的分值',
  `is_required` tinyint(1) DEFAULT '0' COMMENT '是否必答题（0否 1是）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`relation_id`),
  UNIQUE KEY `uk_homework_question` (`homework_id`,`question_id`),
  KEY `idx_homework_id` (`homework_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1514 DEFAULT CHARSET=utf8mb4 COMMENT='作业题目关联表';


-- zjq.airp_homework_question_sub_relation definition

CREATE TABLE `airp_homework_question_sub_relation` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `homework_id` bigint(20) NOT NULL COMMENT '作业ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID（材料题ID或填空题ID）',
  `question_type` varchar(20) NOT NULL COMMENT '题目类型（fill=填空、material=材料）',
  `question_sub_id` bigint(20) NOT NULL COMMENT '子组件ID（子题ID或空位ID）',
  `parent_question_sub_id` bigint(20) DEFAULT NULL COMMENT '父级子组件ID（用于材料题下的填空子题的空位）',
  `homework_order` int(5) DEFAULT '1' COMMENT '组件在作业中的顺序',
  `homework_score` decimal(5,2) DEFAULT '10.00' COMMENT '子组件在作业中的分值',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`relation_id`),
  UNIQUE KEY `uk_homework_question_sub` (`homework_id`,`question_id`,`question_type`,`question_sub_id`,`parent_question_sub_id`),
  KEY `idx_homework_id` (`homework_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_question_type_sub` (`question_type`,`question_sub_id`),
  KEY `idx_parent_sub_id` (`parent_question_sub_id`)
) ENGINE=InnoDB AUTO_INCREMENT=236 DEFAULT CHARSET=utf8mb4 COMMENT='作业子题关联表（支持材料题子题、填空题空位、嵌套结构）';


-- zjq.airp_message definition

CREATE TABLE `airp_message` (
  `message_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `message_type` varchar(50) NOT NULL COMMENT '消息类型：upload-上传结果、audit-审核结果、system-系统通知',
  `message_title` varchar(200) DEFAULT NULL COMMENT '消息标题',
  `message_content` text NOT NULL COMMENT '消息内容',
  `relation_type` varchar(50) DEFAULT NULL COMMENT '消息关联类型：resource-资源、course-课程、homework-作业',
  `relation_id` bigint(20) DEFAULT NULL COMMENT '消息关联的对象ID',
  `sender_type` varchar(20) NOT NULL COMMENT '发送者类型：system-系统、user-用户等',
  `sender_id` varchar(100) NOT NULL COMMENT '发送者ID（系统发送可为system）',
  `sender_name` varchar(100) NOT NULL COMMENT '发送者名称',
  `priority` tinyint(1) DEFAULT '1' COMMENT '优先级：1-普通、2-重要、3-紧急',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `status` char(1) NOT NULL DEFAULT '1' COMMENT '状态：0-草稿、1-已发送、2-已撤回',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0-存在 2-删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`message_id`),
  KEY `idx_message_type` (`message_type`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_sender_type` (`sender_type`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_expire_time` (`expire_time`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=130 DEFAULT CHARSET=utf8mb4 COMMENT='消息基础表';


-- zjq.airp_message_template definition

CREATE TABLE `airp_message_template` (
  `template_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `message_type` varchar(50) NOT NULL COMMENT '消息类型：upload-上传结果、audit-审核结果、system-系统通知',
  `template_name` varchar(200) DEFAULT NULL COMMENT '模板名称',
  `template_content` text NOT NULL COMMENT '模板内容',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0-存在 2-删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`template_id`),
  KEY `idx_message_type` (`message_type`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='消息模板表';


-- zjq.airp_org_structure definition

CREATE TABLE `airp_org_structure` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dept_id` varchar(100) NOT NULL COMMENT '组织ID（对应组织架构树报文中的id）',
  `tenant_code` varchar(50) NOT NULL COMMENT '租户编码',
  `parent_id` varchar(100) DEFAULT '0' COMMENT '父部门ID（0表示根节点）',
  `name` varchar(200) NOT NULL COMMENT '部门名称',
  `dept_type` varchar(20) NOT NULL COMMENT '架构树类型（student/teacher）',
  `latitude` varchar(50) NOT NULL COMMENT '层级纬度（College/MajorGroup）',
  `type` int(11) NOT NULL COMMENT '类型编码(1=部门 2=专业群 3=专业 4=学院 5=班级 6=课程)',
  `type_name` varchar(100) DEFAULT NULL COMMENT '类型名称',
  `source_dept_id` varchar(100) DEFAULT NULL COMMENT '源部门ID',
  `user_dept_id` varchar(100) DEFAULT NULL COMMENT '用户部门ID',
  `number` int(11) DEFAULT '0' COMMENT '序号',
  `secret_key` varchar(500) DEFAULT NULL COMMENT '密钥',
  `deleted` int(11) DEFAULT '1' COMMENT '删除标志（1存在 0删除）',
  `gmt_create` datetime DEFAULT NULL COMMENT '第三方创建时间',
  `gmt_update` datetime DEFAULT NULL COMMENT '第三方更新时间',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_id_tenant_latitude` (`dept_id`,`tenant_code`,`latitude`,`dept_type`),
  KEY `idx_tenant_code` (`tenant_code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_name` (`name`),
  KEY `idx_dept_type` (`dept_type`),
  KEY `idx_latitude` (`latitude`),
  KEY `idx_type` (`type`),
  KEY `idx_deleted` (`deleted`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_gmt_create` (`gmt_create`)
) ENGINE=InnoDB AUTO_INCREMENT=6619 DEFAULT CHARSET=utf8mb4 COMMENT='组织架构树表';


-- zjq.airp_org_student definition

CREATE TABLE `airp_org_student` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(100) NOT NULL COMMENT '学生ID（第三方系统，对应报文id）',
  `name` varchar(100) NOT NULL COMMENT '学生姓名',
  `username` varchar(100) DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `dept_name` varchar(200) DEFAULT NULL COMMENT '所属部门/班级（来自报文deptName）',
  `faculty_no` varchar(50) DEFAULT NULL COMMENT '学号（来自报文facultyNo）',
  `role_name` varchar(100) DEFAULT NULL COMMENT '角色名称（来自报文roleName）',
  `post_name` varchar(100) DEFAULT NULL COMMENT '岗位名称（来自报文postName）',
  `type` varchar(10) DEFAULT NULL COMMENT '状态类型（来自报文type）',
  `head_url` varchar(500) DEFAULT NULL COMMENT '头像URL（来自报文headUrl）',
  `dept_list` text COMMENT '部门关联列表（原样存储报文deptList JSON数组）',
  `role_list` text COMMENT '角色列表（原样存储报文roleList JSON数组）',
  `post_list` text COMMENT '岗位列表（原样存储报文postList JSON数组）',
  `user_info` text COMMENT '用户扩展信息（来自报文userInfo，字符串）',
  `job_title` varchar(500) DEFAULT NULL COMMENT '职称（来自报文jobTitle）',
  `position` varchar(500) DEFAULT NULL COMMENT '职位（来自报文position）',
  `user_type` varchar(50) DEFAULT NULL COMMENT '用户类型（teacher/student）',
  `tenant_code` varchar(50) DEFAULT NULL COMMENT '租户编码（可从deptList派生）',
  `deleted` int(11) DEFAULT '0' COMMENT '第三方删除标志（1存在 0删除）',
  `gmt_create` datetime DEFAULT NULL COMMENT '第三方创建时间（若可从deptList派生）',
  `gmt_update` datetime DEFAULT NULL COMMENT '第三方更新时间（若可从deptList派生）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_name` (`name`),
  KEY `idx_username` (`username`),
  KEY `idx_phone` (`phone`),
  KEY `idx_dept_name` (`dept_name`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_tenant_code` (`tenant_code`),
  KEY `idx_deleted` (`deleted`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=2628 DEFAULT CHARSET=utf8mb4 COMMENT='组织架构学生表';


-- zjq.airp_org_teacher definition

CREATE TABLE `airp_org_teacher` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(100) NOT NULL COMMENT '教师ID（第三方系统，对应报文id）',
  `name` varchar(100) NOT NULL COMMENT '教师姓名',
  `username` varchar(100) DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `dept_name` varchar(200) DEFAULT NULL COMMENT '所属部门（来自报文deptName）',
  `faculty_no` varchar(50) DEFAULT NULL COMMENT '教工号（来自报文facultyNo）',
  `role_name` varchar(100) DEFAULT NULL COMMENT '角色名称（来自报文roleName）',
  `post_name` varchar(100) DEFAULT NULL COMMENT '岗位名称（来自报文postName）',
  `type` varchar(10) DEFAULT NULL COMMENT '状态类型（来自报文type）',
  `head_url` varchar(500) DEFAULT NULL COMMENT '头像URL（来自报文headUrl）',
  `dept_list` text COMMENT '部门关联列表（原样存储报文deptList JSON数组）',
  `role_list` text COMMENT '角色列表（原样存储报文roleList JSON数组）',
  `post_list` text COMMENT '岗位列表（原样存储报文postList JSON数组）',
  `user_info` text COMMENT '用户扩展信息（来自报文userInfo，字符串）',
  `job_title` varchar(500) DEFAULT NULL COMMENT '职称（来自报文jobTitle）',
  `position` varchar(500) DEFAULT NULL COMMENT '职位（来自报文position）',
  `user_type` varchar(50) DEFAULT NULL COMMENT '用户类型（teacher/student）',
  `tenant_code` varchar(50) DEFAULT NULL COMMENT '租户编码（可从deptList派生）',
  `deleted` int(11) DEFAULT '0' COMMENT '第三方删除标志（1存在 0删除）',
  `gmt_create` datetime DEFAULT NULL COMMENT '第三方创建时间（若可从deptList派生）',
  `gmt_update` datetime DEFAULT NULL COMMENT '第三方更新时间（若可从deptList派生）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_name` (`name`),
  KEY `idx_username` (`username`),
  KEY `idx_phone` (`phone`),
  KEY `idx_dept_name` (`dept_name`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_tenant_code` (`tenant_code`),
  KEY `idx_deleted` (`deleted`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=7786 DEFAULT CHARSET=utf8mb4 COMMENT='组织架构教师表';


-- zjq.airp_question_base definition

CREATE TABLE `airp_question_base` (
  `question_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `question_title` varchar(500) NOT NULL DEFAULT '' COMMENT '题目标题',
  `question_content` text NOT NULL COMMENT '题目内容（富文本）',
  `question_type` varchar(20) NOT NULL COMMENT '题目类型（essay=问答、judge=判断、single_choice=单选、multiple_choice=多选、fill=填空、material=材料）',
  `difficulty` int(2) NOT NULL DEFAULT '0' COMMENT '难度等级（0=easy、1=moderate、2=difficult、3=unlimited）',
  `total_score` decimal(5,2) NOT NULL DEFAULT '0.00' COMMENT '题目总分',
  `analysis_content` text COMMENT '解析内容（富文本）',
  `reference_count` int(8) NOT NULL DEFAULT '0' COMMENT '引用次数',
  `status` int(11) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` int(11) NOT NULL DEFAULT '0' COMMENT '删除标志（0=存在 2=删除）',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`question_id`),
  KEY `idx_question_type` (`question_type`),
  KEY `idx_difficulty` (`difficulty`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_reference_count` (`reference_count`),
  KEY `idx_question_type_difficulty` (`question_type`,`difficulty`),
  KEY `idx_question_status_time` (`status`,`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=126 DEFAULT CHARSET=utf8mb4 COMMENT='题目基础信息表';


-- zjq.airp_question_group definition

CREATE TABLE `airp_question_group` (
  `group_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '题目分组ID',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父分组ID（0表示顶级分组）',
  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
  `del_flag` int(11) NOT NULL DEFAULT '0' COMMENT '删除标志（0=存在 2=删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`group_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COMMENT='题目分组表';


-- zjq.airp_question_group_relation definition

CREATE TABLE `airp_question_group_relation` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `group_id` bigint(20) NOT NULL COMMENT '分组ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`relation_id`),
  UNIQUE KEY `uk_question_group` (`question_id`,`group_id`)
) ENGINE=InnoDB AUTO_INCREMENT=152 DEFAULT CHARSET=utf8mb4 COMMENT='题目分组关联表';


-- zjq.airp_resource definition

CREATE TABLE `airp_resource` (
  `resource_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '资源ID',
  `resource_name` varchar(255) NOT NULL COMMENT '资源名称',
  `original_file_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_type` varchar(50) NOT NULL COMMENT '文件类型',
  `file_size` bigint(20) NOT NULL COMMENT '文件大小(字节)',
  `folder_id` bigint(20) DEFAULT NULL COMMENT '所属文件夹ID',
  `resource_library_id` bigint(20) DEFAULT NULL COMMENT '资源库ID',
  `storage_id` varchar(255) DEFAULT NULL COMMENT '存储ID',
  `storage_type` varchar(10) DEFAULT NULL COMMENT '存储类型（minio或obs）',
  `storage_path` varchar(800) DEFAULT NULL COMMENT '存储路径',
  `parent_storage_id` varchar(255) DEFAULT NULL COMMENT '父存储ID',
  `audit_status` char(1) NOT NULL DEFAULT '1' COMMENT '审核状态（0=待审核，1=审核通过，2=审核拒绝，3=上传中）',
  `audit_by` varchar(64) DEFAULT NULL COMMENT '审核人',
  `audit_user` varchar(100) DEFAULT NULL COMMENT '审核人用户名',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核备注',
  `is_favorite` char(1) NOT NULL DEFAULT '0' COMMENT '是否收藏（0否 1是）',
  `download_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '下载次数',
  `view_count` bigint(20) NOT NULL DEFAULT '0' COMMENT '查看次数',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `archive_status` char(1) DEFAULT '0' COMMENT '归档状态（0正常 1已归档）',
  `knowledge_base_status` tinyint(4) DEFAULT '0' COMMENT '知识库同步状态: 0-未同步, 1-同步中, 2-已同步, 3-同步失败',
  `knowledge_base_id` varchar(100) DEFAULT NULL COMMENT '知识库中的文件ID',
  `knowledge_base_sync_time` datetime DEFAULT NULL COMMENT '知识库同步时间',
  `knowledge_base_error_msg` varchar(500) DEFAULT NULL COMMENT '同步失败原因',
  `retry_count` int(11) DEFAULT '0' COMMENT '重试次数',
  PRIMARY KEY (`resource_id`),
  KEY `idx_folder_id` (`folder_id`),
  KEY `idx_audit_status` (`audit_status`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_file_type` (`file_type`),
  KEY `idx_resource_folder_library` (`folder_id`),
  KEY `idx_resource_audit_library` (`audit_status`),
  KEY `idx_resource_del_flag` (`del_flag`),
  KEY `idx_archive_status` (`archive_status`),
  KEY `idx_archive_del_flag` (`archive_status`,`del_flag`),
  KEY `idx_storage_id` (`storage_id`),
  KEY `idx_storage_type` (`storage_type`),
  KEY `idx_parent_storage_id` (`parent_storage_id`),
  KEY `idx_knowledge_base_status` (`knowledge_base_status`),
  KEY `idx_knowledge_base_sync_time` (`knowledge_base_sync_time`),
  KEY `idx_resource_library_id` (`resource_library_id`)
) ENGINE=InnoDB AUTO_INCREMENT=584 DEFAULT CHARSET=utf8mb4 COMMENT='资源文件表';


-- zjq.airp_resource_audit_log definition

CREATE TABLE `airp_resource_audit_log` (
  `audit_log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '审核记录ID',
  `resource_id` bigint(20) NOT NULL COMMENT '资源ID',
  `audit_status` char(1) NOT NULL COMMENT '审核状态（0待审核 1审核通过 2审核拒绝）',
  `audit_by` varchar(64) NOT NULL COMMENT '审核人',
  `audit_user` varchar(100) DEFAULT NULL COMMENT '审核人用户名',
  `audit_time` datetime NOT NULL COMMENT '审核时间',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`audit_log_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_audit_by` (`audit_by`),
  KEY `idx_audit_time` (`audit_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源审核记录表';


-- zjq.airp_resource_favorites definition

CREATE TABLE `airp_resource_favorites` (
  `favorite_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `resource_id` bigint(20) NOT NULL COMMENT '资源ID',
  `resource_type` varchar(50) NOT NULL COMMENT '资源类型(file/folder)',
  `resource_name` varchar(255) NOT NULL COMMENT '资源名称',
  `file_type` varchar(50) NOT NULL COMMENT '文件类型',
  `file_size` bigint(20) NOT NULL COMMENT '文件大小(字节)',
  `resource_path` varchar(500) DEFAULT NULL COMMENT '资源路径',
  `resource_library_id` bigint(20) DEFAULT NULL COMMENT '资源库ID',
  `resource_library_name` varchar(100) DEFAULT NULL COMMENT '资源库名称',
  `favorite_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `status` char(1) DEFAULT '0' COMMENT '状态(0正常 1删除)',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`favorite_id`),
  UNIQUE KEY `uk_user_resource` (`create_by`,`resource_id`,`resource_type`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_favorite_time` (`favorite_time`)
) ENGINE=InnoDB AUTO_INCREMENT=148 DEFAULT CHARSET=utf8mb4 COMMENT='资源收藏表';


-- zjq.airp_resource_folder definition

CREATE TABLE `airp_resource_folder` (
  `folder_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件夹ID',
  `folder_name` varchar(255) NOT NULL COMMENT '文件夹名称',
  `parent_folder_id` bigint(20) DEFAULT NULL COMMENT '父文件夹ID',
  `folder_path` varchar(500) NOT NULL COMMENT '文件夹路径',
  `folder_level` int(11) NOT NULL DEFAULT '1' COMMENT '文件夹层级',
  `resource_library_id` bigint(20) DEFAULT NULL COMMENT '资源库ID',
  `storage_id` varchar(255) DEFAULT NULL COMMENT '存储ID',
  `storage_type` varchar(10) DEFAULT NULL COMMENT '存储类型（minio或obs）',
  `storage_path` varchar(800) DEFAULT NULL COMMENT '存储路径',
  `parent_storage_id` varchar(255) DEFAULT NULL COMMENT '父存储ID',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '排序',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`folder_id`),
  KEY `idx_parent_folder` (`parent_folder_id`),
  KEY `idx_status` (`status`),
  KEY `idx_sort_order` (`sort_order`),
  KEY `idx_folder_parent_library` (`parent_folder_id`),
  KEY `idx_folder_del_flag` (`del_flag`),
  KEY `idx_storage_id` (`storage_id`),
  KEY `idx_storage_type` (`storage_type`),
  KEY `idx_parent_storage_id` (`parent_storage_id`),
  KEY `idx_resource_library_id` (`resource_library_id`)
) ENGINE=InnoDB AUTO_INCREMENT=581 DEFAULT CHARSET=utf8mb4 COMMENT='资源文件夹表';


-- zjq.airp_resource_library definition

CREATE TABLE `airp_resource_library` (
  `library_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '资源库类型ID',
  `library_name` varchar(50) NOT NULL COMMENT '资源库类型名称',
  `description` varchar(500) DEFAULT NULL COMMENT '资源库类型描述',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `order_num` int(11) DEFAULT '0' COMMENT '显示顺序',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`library_id`),
  KEY `idx_library_status` (`status`),
  KEY `idx_library_order` (`order_num`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=205 DEFAULT CHARSET=utf8mb4 COMMENT='资源库类型表';


-- zjq.airp_resource_tag definition

CREATE TABLE `airp_resource_tag` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `resource_id` bigint(20) NOT NULL COMMENT '资源ID',
  `tag_id` bigint(20) NOT NULL COMMENT '标签ID',
  `status` char(1) DEFAULT '0' COMMENT '状态(0正常 1删除)',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`relation_id`),
  UNIQUE KEY `uk_resource_tag` (`resource_id`,`tag_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_tag_id` (`tag_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=217 DEFAULT CHARSET=utf8mb4 COMMENT='资源标签关联表';


-- zjq.airp_sys_config definition

CREATE TABLE `airp_sys_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(128) NOT NULL COMMENT '配置项标识：oss=对象存储配置',
  `config_content` text NOT NULL COMMENT '配置内容，JSON 字符串存储具体键值对',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志：0=存在，2=删除',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注说明',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人ID',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人ID',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='配置中心表';


-- zjq.airp_tag definition

CREATE TABLE `airp_tag` (
  `tag_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `tag_name` varchar(50) NOT NULL COMMENT '标签名称',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父级标签ID',
  `description` varchar(500) DEFAULT NULL COMMENT '标签描述',
  `resource_count` int(11) DEFAULT '0' COMMENT '关联资源数量',
  `tag_color` varchar(20) DEFAULT NULL COMMENT '标签颜色',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序号',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`tag_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_tag_name` (`tag_name`),
  KEY `idx_status` (`status`),
  KEY `idx_del_flag` (`del_flag`)
) ENGINE=InnoDB AUTO_INCREMENT=109 DEFAULT CHARSET=utf8mb4 COMMENT='标签表';


-- zjq.gen_table definition

CREATE TABLE `gen_table` (
  `table_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_name` varchar(200) DEFAULT '' COMMENT '表名称',
  `table_comment` varchar(500) DEFAULT '' COMMENT '表描述',
  `sub_table_name` varchar(64) DEFAULT NULL COMMENT '关联子表的表名',
  `sub_table_fk_name` varchar(64) DEFAULT NULL COMMENT '子表关联的外键名',
  `class_name` varchar(100) DEFAULT '' COMMENT '实体类名称',
  `tpl_category` varchar(200) DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
  `tpl_web_type` varchar(30) DEFAULT '' COMMENT '前端模板类型（element-ui模版 element-plus模版）',
  `package_name` varchar(100) DEFAULT NULL COMMENT '生成包路径',
  `module_name` varchar(30) DEFAULT NULL COMMENT '生成模块名',
  `business_name` varchar(30) DEFAULT NULL COMMENT '生成业务名',
  `function_name` varchar(50) DEFAULT NULL COMMENT '生成功能名',
  `function_author` varchar(50) DEFAULT NULL COMMENT '生成功能作者',
  `gen_type` char(1) DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
  `gen_path` varchar(200) DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
  `options` varchar(1000) DEFAULT NULL COMMENT '其它生成选项',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`table_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成业务表';


-- zjq.gen_table_column definition

CREATE TABLE `gen_table_column` (
  `column_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编号',
  `table_id` bigint(20) DEFAULT NULL COMMENT '归属表编号',
  `column_name` varchar(200) DEFAULT NULL COMMENT '列名称',
  `column_comment` varchar(500) DEFAULT NULL COMMENT '列描述',
  `column_type` varchar(100) DEFAULT NULL COMMENT '列类型',
  `java_type` varchar(500) DEFAULT NULL COMMENT 'JAVA类型',
  `java_field` varchar(200) DEFAULT NULL COMMENT 'JAVA字段名',
  `is_pk` char(1) DEFAULT NULL COMMENT '是否主键（1是）',
  `is_increment` char(1) DEFAULT NULL COMMENT '是否自增（1是）',
  `is_required` char(1) DEFAULT NULL COMMENT '是否必填（1是）',
  `is_insert` char(1) DEFAULT NULL COMMENT '是否为插入字段（1是）',
  `is_edit` char(1) DEFAULT NULL COMMENT '是否编辑字段（1是）',
  `is_list` char(1) DEFAULT NULL COMMENT '是否列表字段（1是）',
  `is_query` char(1) DEFAULT NULL COMMENT '是否查询字段（1是）',
  `query_type` varchar(200) DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
  `html_type` varchar(200) DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  `dict_type` varchar(200) DEFAULT '' COMMENT '字典类型',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`column_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成业务表字段';


-- zjq.sys_config definition

CREATE TABLE `sys_config` (
  `config_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '参数主键',
  `config_name` varchar(100) DEFAULT '' COMMENT '参数名称',
  `config_key` varchar(100) DEFAULT '' COMMENT '参数键名',
  `config_value` varchar(500) DEFAULT '' COMMENT '参数键值',
  `config_type` char(1) DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`config_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COMMENT='参数配置表';


-- zjq.sys_dept definition

CREATE TABLE `sys_dept` (
  `dept_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '部门id',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父部门id',
  `ancestors` varchar(50) DEFAULT '' COMMENT '祖级列表',
  `dept_name` varchar(30) DEFAULT '' COMMENT '部门名称',
  `order_num` int(11) DEFAULT '0' COMMENT '显示顺序',
  `leader` varchar(20) DEFAULT NULL COMMENT '负责人',
  `phone` varchar(11) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) DEFAULT NULL COMMENT '邮箱',
  `status` char(1) DEFAULT '0' COMMENT '部门状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dept_id`)
) ENGINE=InnoDB AUTO_INCREMENT=110 DEFAULT CHARSET=utf8mb4 COMMENT='部门表';


-- zjq.sys_dict_data definition

CREATE TABLE `sys_dict_data` (
  `dict_code` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_sort` int(11) DEFAULT '0' COMMENT '字典排序',
  `dict_label` varchar(100) DEFAULT '' COMMENT '字典标签',
  `dict_value` varchar(100) DEFAULT '' COMMENT '字典键值',
  `dict_type` varchar(100) DEFAULT '' COMMENT '字典类型',
  `css_class` varchar(100) DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
  `list_class` varchar(100) DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_code`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';


-- zjq.sys_dict_type definition

CREATE TABLE `sys_dict_type` (
  `dict_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(100) DEFAULT '' COMMENT '字典类型',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_id`),
  UNIQUE KEY `dict_type` (`dict_type`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';


-- zjq.sys_job definition

CREATE TABLE `sys_job` (
  `job_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `job_name` varchar(64) NOT NULL DEFAULT '' COMMENT '任务名称',
  `job_group` varchar(64) NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
  `invoke_target` varchar(500) NOT NULL COMMENT '调用目标字符串',
  `cron_expression` varchar(255) DEFAULT '' COMMENT 'cron执行表达式',
  `misfire_policy` varchar(20) DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  `concurrent` char(1) DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1暂停）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注信息',
  PRIMARY KEY (`job_id`,`job_name`,`job_group`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='定时任务调度表';


-- zjq.sys_job_log definition

CREATE TABLE `sys_job_log` (
  `job_log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务日志ID',
  `job_name` varchar(64) NOT NULL COMMENT '任务名称',
  `job_group` varchar(64) NOT NULL COMMENT '任务组名',
  `invoke_target` varchar(500) NOT NULL COMMENT '调用目标字符串',
  `job_message` varchar(500) DEFAULT NULL COMMENT '日志信息',
  `status` char(1) DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
  `exception_info` varchar(2000) DEFAULT '' COMMENT '异常信息',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`job_log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务调度日志表';


-- zjq.sys_logininfor definition

CREATE TABLE `sys_logininfor` (
  `info_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '访问ID',
  `user_name` varchar(50) DEFAULT '' COMMENT '用户账号',
  `ipaddr` varchar(128) DEFAULT '' COMMENT '登录IP地址',
  `login_location` varchar(255) DEFAULT '' COMMENT '登录地点',
  `browser` varchar(50) DEFAULT '' COMMENT '浏览器类型',
  `os` varchar(50) DEFAULT '' COMMENT '操作系统',
  `status` char(1) DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
  `msg` varchar(255) DEFAULT '' COMMENT '提示消息',
  `login_time` datetime DEFAULT NULL COMMENT '访问时间',
  PRIMARY KEY (`info_id`),
  KEY `idx_sys_logininfor_s` (`status`),
  KEY `idx_sys_logininfor_lt` (`login_time`)
) ENGINE=InnoDB AUTO_INCREMENT=424 DEFAULT CHARSET=utf8mb4 COMMENT='系统访问记录';


-- zjq.sys_menu definition

CREATE TABLE `sys_menu` (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int(11) DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) DEFAULT NULL COMMENT '路由参数',
  `route_name` varchar(50) DEFAULT '' COMMENT '路由名称',
  `is_frame` int(11) DEFAULT '1' COMMENT '是否为外链（0是 1否）',
  `is_cache` int(11) DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) DEFAULT '#' COMMENT '菜单图标',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7015 DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';


-- zjq.sys_notice definition

CREATE TABLE `sys_notice` (
  `notice_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `notice_title` varchar(50) NOT NULL COMMENT '公告标题',
  `notice_type` char(1) NOT NULL COMMENT '公告类型（1通知 2公告）',
  `notice_content` longblob COMMENT '公告内容',
  `status` char(1) DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`notice_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';


-- zjq.sys_oper_log definition

CREATE TABLE `sys_oper_log` (
  `oper_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title` varchar(50) DEFAULT '' COMMENT '模块标题',
  `business_type` int(11) DEFAULT '0' COMMENT '业务类型（0其它 1新增 2修改 3删除）',
  `method` varchar(200) DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) DEFAULT '' COMMENT '请求方式',
  `operator_type` int(11) DEFAULT '0' COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
  `oper_name` varchar(50) DEFAULT '' COMMENT '操作人员',
  `dept_name` varchar(50) DEFAULT '' COMMENT '部门名称',
  `oper_url` varchar(255) DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) DEFAULT '' COMMENT '主机地址',
  `oper_location` varchar(255) DEFAULT '' COMMENT '操作地点',
  `oper_param` varchar(2000) DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) DEFAULT '' COMMENT '返回参数',
  `status` int(11) DEFAULT '0' COMMENT '操作状态（0正常 1异常）',
  `error_msg` varchar(2000) DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime DEFAULT NULL COMMENT '操作时间',
  `cost_time` bigint(20) DEFAULT '0' COMMENT '消耗时间',
  PRIMARY KEY (`oper_id`),
  KEY `idx_sys_oper_log_bt` (`business_type`),
  KEY `idx_sys_oper_log_s` (`status`),
  KEY `idx_sys_oper_log_ot` (`oper_time`)
) ENGINE=InnoDB AUTO_INCREMENT=204 DEFAULT CHARSET=utf8mb4 COMMENT='操作日志记录';


-- zjq.sys_post definition

CREATE TABLE `sys_post` (
  `post_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `post_code` varchar(64) NOT NULL COMMENT '岗位编码',
  `post_name` varchar(50) NOT NULL COMMENT '岗位名称',
  `post_sort` int(11) NOT NULL COMMENT '显示顺序',
  `status` char(1) NOT NULL COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`post_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='岗位信息表';


-- zjq.sys_role definition

CREATE TABLE `sys_role` (
  `role_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) NOT NULL COMMENT '角色权限字符串',
  `role_sort` int(11) NOT NULL COMMENT '显示顺序',
  `data_scope` char(1) DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  `menu_check_strictly` tinyint(1) DEFAULT '1' COMMENT '菜单树选择项是否关联显示',
  `dept_check_strictly` tinyint(1) DEFAULT '1' COMMENT '部门树选择项是否关联显示',
  `status` char(1) NOT NULL COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='角色信息表';


-- zjq.sys_role_dept definition

CREATE TABLE `sys_role_dept` (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `dept_id` bigint(20) NOT NULL COMMENT '部门ID',
  PRIMARY KEY (`role_id`,`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和部门关联表';


-- zjq.sys_role_menu definition

CREATE TABLE `sys_role_menu` (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`,`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和菜单关联表';


-- zjq.sys_user definition

CREATE TABLE `sys_user` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `user_name` varchar(30) NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) DEFAULT '00' COMMENT '用户类型（00系统用户）',
  `email` varchar(50) DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) DEFAULT '' COMMENT '手机号码',
  `sex` char(1) DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) DEFAULT '' COMMENT '密码',
  `status` char(1) DEFAULT '0' COMMENT '账号状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime DEFAULT NULL COMMENT '最后登录时间',
  `pwd_update_date` datetime DEFAULT NULL COMMENT '密码最后更新时间',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';


-- zjq.sys_user_post definition

CREATE TABLE `sys_user_post` (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `post_id` bigint(20) NOT NULL COMMENT '岗位ID',
  PRIMARY KEY (`user_id`,`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户与岗位关联表';


-- zjq.sys_user_role definition

CREATE TABLE `sys_user_role` (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和角色关联表';


-- zjq.airp_ai_search_message definition

CREATE TABLE `airp_ai_search_message` (
  `message_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `conversation_id` bigint(20) NOT NULL COMMENT '对话ID',
  `message_type` varchar(20) NOT NULL COMMENT '消息类型（user-用户消息，ai-AI回复）',
  `content` text NOT NULL COMMENT '消息内容',
  `knowledge_base_ids` text COMMENT '关联的知识库ID列表（JSON数组）',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_user` varchar(64) NOT NULL DEFAULT '' COMMENT '创建用户',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新者',
  `update_user` varchar(64) NOT NULL DEFAULT '' COMMENT '更新用户',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`message_id`),
  KEY `idx_conversation_id` (`conversation_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `airp_ai_search_conversation` (`conversation_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COMMENT='AI检索对话消息表';


-- zjq.airp_catalog_attribute definition

CREATE TABLE `airp_catalog_attribute` (
  `attribute_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '属性ID',
  `catalog_id` bigint(20) NOT NULL COMMENT '编目ID',
  `attribute_name` varchar(50) NOT NULL COMMENT '属性名称',
  `attribute_value` text COMMENT '属性值(文本类型为字符串, 单选/多选类型为JSON数组)',
  `attribute_color` varchar(20) DEFAULT NULL COMMENT '属性颜色(用于前端显示)',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序字段',
  `status` char(1) DEFAULT '0' COMMENT '状态(0正常 1删除)',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `attribute_type` varchar(20) NOT NULL DEFAULT 'input' COMMENT '属性类型(input=文本, radio=单选, checkbox=多选)',
  PRIMARY KEY (`attribute_id`),
  KEY `idx_catalog_id` (`catalog_id`),
  KEY `idx_attribute_name` (`attribute_name`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_catalog_attribute_catalog` FOREIGN KEY (`catalog_id`) REFERENCES `airp_catalog` (`catalog_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=219 DEFAULT CHARSET=utf8mb4 COMMENT='编目属性表';


-- zjq.airp_message_receive definition

CREATE TABLE `airp_message_receive` (
  `receive_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '接收记录ID',
  `message_id` bigint(20) NOT NULL COMMENT '消息ID',
  `receiver_id` varchar(100) NOT NULL COMMENT '接收者用户ID',
  `is_read` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已读：0-未读、1-已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `del_flag` char(1) NOT NULL DEFAULT '0' COMMENT '删除标志（0-存在 2-删除）',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`receive_id`),
  UNIQUE KEY `uk_message_receiver` (`message_id`,`receiver_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_read_time` (`read_time`),
  KEY `idx_del_flag` (`del_flag`),
  KEY `idx_receiver_read` (`receiver_id`,`is_read`,`del_flag`),
  CONSTRAINT `fk_message_receive_message` FOREIGN KEY (`message_id`) REFERENCES `airp_message` (`message_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=130 DEFAULT CHARSET=utf8mb4 COMMENT='消息接收表';


-- zjq.airp_question_choice_option definition

CREATE TABLE `airp_question_choice_option` (
  `option_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '选项ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `option_key` varchar(10) DEFAULT NULL COMMENT '选项标识（A、B、C、D等）',
  `option_content` text NOT NULL COMMENT '选项内容（富文本）',
  `is_correct` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否正确答案（0=否 1=是）',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '排序序号',
  PRIMARY KEY (`option_id`),
  KEY `idx_question_id` (`question_id`),
  CONSTRAINT `fk_choice_option_base_qid` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=198 DEFAULT CHARSET=utf8mb4 COMMENT='单选/多选题选项表';


-- zjq.airp_question_choice_scoring definition

CREATE TABLE `airp_question_choice_scoring` (
  `scoring_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评分设置ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `scoring_mode` int(11) NOT NULL DEFAULT '0' COMMENT '评分模式（0=漏选不得分 / 1=漏选得多少分）',
  `partial_credit_percentage` int(11) NOT NULL DEFAULT '50' COMMENT '漏选得分百分比（0-100）',
  PRIMARY KEY (`scoring_id`),
  UNIQUE KEY `uk_question_id` (`question_id`),
  CONSTRAINT `fk_choice_scoring_base_qid` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COMMENT='选择/多选题评分设置';


-- zjq.airp_question_essay_answer definition

CREATE TABLE `airp_question_essay_answer` (
  `answer_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '答案ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `reference_answer` text NOT NULL COMMENT '参考答案（富文本）',
  PRIMARY KEY (`answer_id`),
  UNIQUE KEY `uk_question_id` (`question_id`),
  CONSTRAINT `fk_essay_answer_base_qid` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COMMENT='问答题参考答案';


-- zjq.airp_question_essay_standard definition

CREATE TABLE `airp_question_essay_standard` (
  `standard_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评分标准ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `standard_content` text NOT NULL COMMENT '评分标准内容',
  `standard_score` decimal(5,2) NOT NULL DEFAULT '0.00' COMMENT '评分标准分值',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '排序序号',
  PRIMARY KEY (`standard_id`),
  KEY `idx_question_id` (`question_id`),
  CONSTRAINT `fk_essay_standard_base_qid` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=70 DEFAULT CHARSET=utf8mb4 COMMENT='问答题评分标准';


-- zjq.airp_question_fill_blank definition

CREATE TABLE `airp_question_fill_blank` (
  `blank_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '空位ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `blank_name` varchar(50) DEFAULT NULL COMMENT '空位标识（空位1、空位2等）',
  `blank_score` decimal(5,2) NOT NULL DEFAULT '0.00' COMMENT '该空分值',
  `scoring_mode` int(11) NOT NULL DEFAULT '0' COMMENT '评分模式（0=完全匹配才给分 1=酌情给分）',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '排序序号',
  PRIMARY KEY (`blank_id`),
  KEY `idx_question_id` (`question_id`),
  CONSTRAINT `fk_fill_blank_base_qid` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COMMENT='填空题空位';


-- zjq.airp_question_fill_blank_answer definition

CREATE TABLE `airp_question_fill_blank_answer` (
  `answer_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '答案ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `blank_id` bigint(20) NOT NULL COMMENT '空位ID',
  `reference_answer` varchar(1000) NOT NULL COMMENT '参考答案',
  `credit_percentage` int(11) NOT NULL DEFAULT '100' COMMENT '得分权重百分比',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '排序序号',
  PRIMARY KEY (`answer_id`),
  KEY `idx_blank_id` (`blank_id`),
  CONSTRAINT `fk_fill_blank_ans_bid` FOREIGN KEY (`blank_id`) REFERENCES `airp_question_fill_blank` (`blank_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=162 DEFAULT CHARSET=utf8mb4 COMMENT='填空题空位答案';


-- zjq.airp_question_fill_setting definition

CREATE TABLE `airp_question_fill_setting` (
  `setting_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '设置ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `case_insensitive` tinyint(1) NOT NULL DEFAULT '0' COMMENT '不区分大小写（0否 1是）',
  `ignore_symbol` tinyint(1) NOT NULL DEFAULT '0' COMMENT '忽略符号（0否 1是）',
  `ignore_answer_order` tinyint(1) NOT NULL DEFAULT '0' COMMENT '答案顺序不作要求（0否 1是）',
  PRIMARY KEY (`setting_id`),
  UNIQUE KEY `uk_question_id` (`question_id`),
  CONSTRAINT `fk_fill_setting_base_qid` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=42 DEFAULT CHARSET=utf8mb4 COMMENT='填空题全局评分设置';


-- zjq.airp_question_material_relation definition

CREATE TABLE `airp_question_material_relation` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `question_id` bigint(20) NOT NULL COMMENT '材料题ID（父题 question_id）',
  `sub_question_id` bigint(20) NOT NULL COMMENT '子题目ID（question_id）',
  `sort_order` int(11) NOT NULL DEFAULT '0' COMMENT '排序序号',
  PRIMARY KEY (`relation_id`),
  UNIQUE KEY `uk_sub_question` (`question_id`,`sub_question_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `fk_material_rel_sub_base` (`sub_question_id`),
  CONSTRAINT `fk_material_rel_question_base` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_material_rel_sub_base` FOREIGN KEY (`sub_question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=109 DEFAULT CHARSET=utf8mb4 COMMENT='材料题关联表';


-- zjq.airp_question_true_false definition

CREATE TABLE `airp_question_true_false` (
  `answer_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '答案ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `is_correct` tinyint(1) NOT NULL DEFAULT '0' COMMENT '正确答案（0=否 1=是）',
  PRIMARY KEY (`answer_id`),
  UNIQUE KEY `uk_question_id` (`question_id`),
  CONSTRAINT `fk_tf_base_qid` FOREIGN KEY (`question_id`) REFERENCES `airp_question_base` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 COMMENT='判断题答案表';


-- zjq.airp_resource_catalog definition

CREATE TABLE `airp_resource_catalog` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `resource_id` bigint(20) NOT NULL COMMENT '资源ID',
  `catalog_id` bigint(20) NOT NULL COMMENT '编目ID',
  `relation_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
  `status` char(1) DEFAULT '0' COMMENT '状态(0正常 1删除)',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`relation_id`),
  UNIQUE KEY `uk_resource_catalog` (`resource_id`,`catalog_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_catalog_id` (`catalog_id`),
  KEY `idx_relation_time` (`relation_time`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_resource_catalog_catalog` FOREIGN KEY (`catalog_id`) REFERENCES `airp_catalog` (`catalog_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=310 DEFAULT CHARSET=utf8mb4 COMMENT='资源编目关联表';


-- zjq.airp_resource_catalog_value definition

CREATE TABLE `airp_resource_catalog_value` (
  `value_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '属性值ID',
  `relation_id` bigint(20) NOT NULL COMMENT '关联ID（关联airp_resource_catalog表）',
  `resource_id` bigint(20) NOT NULL COMMENT '资源ID',
  `catalog_id` bigint(20) NOT NULL COMMENT '编目ID',
  `attribute_id` bigint(20) NOT NULL COMMENT '属性ID（关联airp_catalog_attribute表）',
  `attribute_value` text COMMENT '用户填写的属性值（支持长文本、JSON等）',
  `status` char(1) DEFAULT '0' COMMENT '状态(0正常 1删除)',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_user` varchar(100) DEFAULT NULL COMMENT '创建者用户名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_user` varchar(100) DEFAULT NULL COMMENT '更新者用户名',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`value_id`),
  UNIQUE KEY `uk_relation_attribute` (`relation_id`,`attribute_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_catalog_id` (`catalog_id`),
  KEY `idx_attribute_id` (`attribute_id`),
  KEY `idx_relation_id` (`relation_id`),
  KEY `idx_status` (`status`),
  KEY `idx_resource_catalog_status` (`resource_id`,`catalog_id`,`status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_update_time` (`update_time`),
  CONSTRAINT `fk_catalog_value_attribute` FOREIGN KEY (`attribute_id`) REFERENCES `airp_catalog_attribute` (`attribute_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_catalog_value_catalog` FOREIGN KEY (`catalog_id`) REFERENCES `airp_catalog` (`catalog_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_catalog_value_relation` FOREIGN KEY (`relation_id`) REFERENCES `airp_resource_catalog` (`relation_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_catalog_value_resource` FOREIGN KEY (`resource_id`) REFERENCES `airp_resource` (`resource_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=440 DEFAULT CHARSET=utf8mb4 COMMENT='资源编目属性值表';


-- zjq.airp_ai_search_document definition

CREATE TABLE `airp_ai_search_document` (
  `document_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文档ID',
  `message_id` bigint(20) NOT NULL COMMENT '消息ID',
  `resource_id` bigint(20) DEFAULT NULL COMMENT '关联的资源ID（通过knowledge_base_id查找）',
  `knowledge_base_id` varchar(100) DEFAULT NULL COMMENT '知识库ID',
  `document_name` varchar(500) NOT NULL COMMENT '文档名称',
  `storage_path` varchar(1000) DEFAULT NULL COMMENT '存储路径',
  `match_score` varchar(20) DEFAULT NULL COMMENT '匹配度（高、中、低）',
  `match_keywords` text COMMENT '匹配关键词（JSON数组）',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_user` varchar(64) NOT NULL DEFAULT '' COMMENT '创建用户',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新者',
  `update_user` varchar(64) NOT NULL DEFAULT '' COMMENT '更新用户',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`document_id`),
  KEY `idx_message_id` (`message_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_knowledge_base_id` (`knowledge_base_id`),
  CONSTRAINT `fk_document_message` FOREIGN KEY (`message_id`) REFERENCES `airp_ai_search_message` (`message_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI检索文档结果表';


-- zjq.v_resource_comprehensive_search source

CREATE OR REPLACE
ALGORITHM = UNDEFINED VIEW `v_resource_comprehensive_search` AS
select
    `r`.`resource_id` AS `resource_id`,
    `r`.`resource_name` AS `resource_name`,
    `r`.`original_file_name` AS `original_file_name`,
    `r`.`file_path` AS `file_path`,
    `r`.`file_type` AS `file_type`,
    `r`.`file_size` AS `file_size`,
    `r`.`resource_library_id` AS `resource_library_id`,
    `r`.`folder_id` AS `folder_id`,
    `r`.`audit_status` AS `audit_status`,
    `r`.`audit_by` AS `audit_by`,
    `r`.`audit_time` AS `audit_time`,
    `r`.`audit_remark` AS `audit_remark`,
    `r`.`is_favorite` AS `is_favorite`,
    `r`.`download_count` AS `download_count`,
    `r`.`view_count` AS `view_count`,
    `r`.`create_by` AS `create_by`,
    `r`.`create_user` AS `create_user`,
    `r`.`create_time` AS `create_time`,
    `r`.`update_by` AS `update_by`,
    `r`.`update_user` AS `update_user`,
    `r`.`update_time` AS `update_time`,
    `r`.`remark` AS `remark`,
    `f`.`folder_name` AS `folder_name`,
    `f`.`folder_path` AS `folder_path`,
    coalesce(json_arrayagg((case when (`rc`.`relation_id` is not null) then json_object('relationId', `rc`.`relation_id`, 'catalogId', `c`.`catalog_id`, 'catalogName', `c`.`catalog_name`, 'catalogDescription', `c`.`catalog_description`, 'sortOrder', `c`.`sort_order`, 'status', `c`.`status`, 'createTime', `rc`.`create_time`) else NULL end)), json_array()) AS `catalogs`,
    coalesce(json_arrayagg((case when (`rt`.`relation_id` is not null) then json_object('relationId', `rt`.`relation_id`, 'tagId', `t`.`tag_id`, 'tagName', `t`.`tag_name`, 'tagColor', `t`.`tag_color`, 'parentTagId', `t`.`parent_id`, 'tagDescription', `t`.`description`, 'resourceCount', `t`.`resource_count`, 'sortOrder', `t`.`sort_order`, 'status', `t`.`status`, 'createTime', `rt`.`create_time`) else NULL end)), json_array()) AS `tags`,
    concat_ws(' ', `r`.`resource_name`, `r`.`original_file_name`, group_concat(distinct (case when (`rc`.`relation_id` is not null) then `c`.`catalog_name` end) separator ','), group_concat(distinct (case when (`rt`.`relation_id` is not null) then `t`.`tag_name` end) separator ',')) AS `search_text`,
    group_concat(distinct (case when (`rc`.`relation_id` is not null) then `c`.`catalog_id` else NULL end) order by `c`.`catalog_id` ASC separator ',') AS `catalog_ids`,
    group_concat(distinct (case when (`rc`.`relation_id` is not null) then `c`.`catalog_name` else NULL end) order by `c`.`catalog_name` ASC separator ',') AS `catalog_names`,
    group_concat(distinct (case when (`rt`.`relation_id` is not null) then `t`.`tag_id` else NULL end) order by `t`.`tag_id` ASC separator ',') AS `tag_ids`,
    group_concat(distinct (case when (`rt`.`relation_id` is not null) then `t`.`tag_name` else NULL end) order by `t`.`tag_name` ASC separator ',') AS `tag_names`,
    group_concat(distinct (case when ((`rc`.`relation_id` is not null) and (`c`.`catalog_name` like '%学科%')) then `c`.`catalog_name` else NULL end) order by `c`.`catalog_name` ASC separator ',') AS `subjects`,
    group_concat(distinct (case when ((`rc`.`relation_id` is not null) and (`c`.`catalog_name` like '%类型%')) then `c`.`catalog_name` else NULL end) order by `c`.`catalog_name` ASC separator ',') AS `resource_types`,
    count(distinct `rc`.`relation_id`) AS `catalog_count`,
    count(distinct `rt`.`relation_id`) AS `tag_count`
from
    (((((`airp_resource` `r`
left join `airp_resource_folder` `f` on
    ((`r`.`folder_id` = `f`.`folder_id`)))
left join `airp_resource_catalog` `rc` on
    (((`r`.`resource_id` = `rc`.`resource_id`)
        and (`rc`.`status` = '0'))))
left join `airp_catalog` `c` on
    (((`rc`.`catalog_id` = `c`.`catalog_id`)
        and (`c`.`status` = '0'))))
left join `airp_resource_tag` `rt` on
    (((`r`.`resource_id` = `rt`.`resource_id`)
        and (`rt`.`status` = '0'))))
left join `airp_tag` `t` on
    (((`rt`.`tag_id` = `t`.`tag_id`)
        and (`t`.`del_flag` = '0'))))
where
    (`r`.`del_flag` = '0')
group by
    `r`.`resource_id`,
    `r`.`resource_name`,
    `r`.`original_file_name`,
    `r`.`file_path`,
    `r`.`file_type`,
    `r`.`file_size`,
    `r`.`resource_library_id`,
    `r`.`folder_id`,
    `r`.`audit_status`,
    `r`.`audit_by`,
    `r`.`audit_time`,
    `r`.`audit_remark`,
    `r`.`is_favorite`,
    `r`.`download_count`,
    `r`.`view_count`,
    `r`.`create_by`,
    `r`.`create_user`,
    `r`.`create_time`,
    `r`.`update_by`,
    `r`.`update_user`,
    `r`.`update_time`,
    `r`.`remark`,
    `f`.`folder_name`,
    `f`.`folder_path`
order by
    `r`.`create_time` desc;


-- zjq.v_resource_items source

CREATE OR REPLACE
ALGORITHM = UNDEFINED VIEW `v_resource_items` AS
select
    'folder' AS `item_type`,
    `airp_resource_folder`.`folder_id` AS `item_id`,
    `airp_resource_folder`.`folder_name` AS `item_name`,
    `airp_resource_folder`.`parent_folder_id` AS `parent_id`,
    `airp_resource_folder`.`folder_path` AS `item_path`,
    `airp_resource_folder`.`folder_level` AS `item_level`,
    `airp_resource_folder`.`resource_library_id` AS `resource_library_id`,
    `airp_resource_folder`.`sort_order` AS `sort_order`,
    `airp_resource_folder`.`status` AS `status`,
    `airp_resource_folder`.`create_by` AS `create_by`,
    `airp_resource_folder`.`create_user` AS `create_user`,
    `airp_resource_folder`.`create_time` AS `create_time`,
    `airp_resource_folder`.`update_by` AS `update_by`,
    `airp_resource_folder`.`update_user` AS `update_user`,
    `airp_resource_folder`.`update_time` AS `update_time`,
    `airp_resource_folder`.`remark` AS `remark`,
    NULL AS `file_type`,
    NULL AS `file_size`,
    NULL AS `original_file_name`,
    NULL AS `audit_status`,
    NULL AS `audit_by`,
    NULL AS `audit_time`,
    NULL AS `audit_user`,
    NULL AS `audit_remark`,
    NULL AS `is_favorite`,
    NULL AS `download_count`,
    NULL AS `view_count`,
    NULL AS `tag_names`,
    NULL AS `archive_status`
from
    `airp_resource_folder`
where
    (`airp_resource_folder`.`status` = '0')
union all
select
    'file' AS `item_type`,
    `r`.`resource_id` AS `item_id`,
    `r`.`resource_name` AS `item_name`,
    `r`.`folder_id` AS `parent_id`,
    concat(coalesce((select `airp_resource_folder`.`folder_path` from `airp_resource_folder` where (`airp_resource_folder`.`folder_id` = `r`.`folder_id`)), '/'), '/', `r`.`original_file_name`) AS `item_path`,
    coalesce((select (`airp_resource_folder`.`folder_level` + 1) from `airp_resource_folder` where (`airp_resource_folder`.`folder_id` = `r`.`folder_id`)), 1) AS `item_level`,
    `r`.`resource_library_id` AS `resource_library_id`,
    0 AS `sort_order`,
    '0' AS `status`,
    `r`.`create_by` AS `create_by`,
    `r`.`create_user` AS `create_user`,
    `r`.`create_time` AS `create_time`,
    `r`.`update_by` AS `update_by`,
    `r`.`update_user` AS `update_user`,
    `r`.`update_time` AS `update_time`,
    `r`.`remark` AS `remark`,
    `r`.`file_type` AS `file_type`,
    `r`.`file_size` AS `file_size`,
    `r`.`original_file_name` AS `original_file_name`,
    `r`.`audit_status` AS `audit_status`,
    `r`.`audit_by` AS `audit_by`,
    `r`.`audit_time` AS `audit_time`,
    `r`.`audit_user` AS `audit_user`,
    `r`.`audit_remark` AS `audit_remark`,
    `r`.`is_favorite` AS `is_favorite`,
    `r`.`download_count` AS `download_count`,
    `r`.`view_count` AS `view_count`,
    coalesce(group_concat(distinct (case when (`rt`.`relation_id` is not null) then `t`.`tag_name` else NULL end) order by `t`.`tag_name` ASC separator ','), NULL) AS `tag_names`,
    `r`.`archive_status` AS `archive_status`
from
    ((`airp_resource` `r`
left join `airp_resource_tag` `rt` on
    (((`r`.`resource_id` = `rt`.`resource_id`)
        and (`rt`.`status` = '0'))))
left join `airp_tag` `t` on
    (((`rt`.`tag_id` = `t`.`tag_id`)
        and (`t`.`del_flag` = '0'))))
where
    (isnull(`r`.`archive_status`)
        or (`r`.`archive_status` = '0'))
group by
    `r`.`resource_id`,
    `r`.`resource_name`,
    `r`.`original_file_name`,
    `r`.`file_path`,
    `r`.`file_type`,
    `r`.`file_size`,
    `r`.`resource_library_id`,
    `r`.`folder_id`,
    `r`.`audit_status`,
    `r`.`audit_by`,
    `r`.`audit_time`,
    `r`.`audit_user`,
    `r`.`audit_remark`,
    `r`.`is_favorite`,
    `r`.`download_count`,
    `r`.`view_count`,
    `r`.`create_by`,
    `r`.`create_user`,
    `r`.`create_time`,
    `r`.`update_by`,
    `r`.`update_user`,
    `r`.`update_time`,
    `r`.`remark`,
    `r`.`archive_status`;
    
    




INSERT INTO airp_sys_config
(id, config_key, config_content, del_flag, remark, create_by, create_user, create_time, update_by, update_user, update_time)
VALUES(1, 'storage', '{"type":"minio","obs":{"endpoint":"https://obs.cn-south-1.myhuaweicloud.com","accessKeyId":"HPUA5AIX6P0KOTSKASSC","secretAccessKey":"vCAaUir3oQxaKCdELpWfRcAkw3GcfllTsYjchmxp","bucketName":"zhizhengqiao","region":"cn-north-4","urlExpirationSeconds":604800},"minio":{"endpoint":"https://minio.youzhikeji.cn","accessKey":"admin","secretKey":"minio_L001","bucketName":"zhizhengqiao9","secure":true,"connectTimeout":10000,"readTimeout":30000,"writeTimeout":30000,"urlExpirationSeconds":604800},"common":{"type":"oss","bucketName":"zhizhengqiao9","rootName":"common","basePath":"/data/zjq/files","urlPrefix":"http://localhost:8089/files"}}', '0', NULL, NULL, NULL, '2025-11-12 15:04:10', '1972284642153336837', 'jxzy02', '2025-11-26 18:32:30');
INSERT INTO airp_sys_config
(id, config_key, config_content, del_flag, remark, create_by, create_user, create_time, update_by, update_user, update_time)
VALUES(2, 'homepage', '{"video":null,"college":"信宜市职业技术学校","url":"https://edu.youzhikeji.cn/g1","company":"广东职教桥","contacts":"","banner":"/attachment/file?id=1087","intro":"<p>数控技术应用专业群，是学校为服务区域先进制造与装备产业发展而重点打造的核心专业集群。该专业群以数控技术应用为核心，协同模具制造技术、机电技术应用等专业，构建了覆盖数字化设计、精密加工与智能控制的人才培养体系。专业群依托雄厚的“双师型”师资与配备多轴加工中心、工业机器人等先进设备的现代化实训中心，通过深化产教融合、校企合作，积极推行“订单培养”与“课证赛融通”模式，致力于培养掌握数控编程、工艺实施、设备运维等核心技能，兼具工匠精神与创新意识的高素质技术技能人才。毕业生深受企业欢迎，广泛就业于精密制造、智能装备等关键技术岗位，同时拥有通畅的升学发展渠道。</p>","cover":"/attachment/file?id=1086","repository":"<p>学校创办于1940年，前身为信宜师范学校，办学历史悠久、源远流长。2013年，为进一步优化职业教育结构布局信宜市委、市政府对城区的职业教育进行资源整合，保留信宜市职业技术学校、信宜市职业教育中心、信宜市教师进修学校、信宜市广播电视大学，实行“四个牌子、两个校区、一套班子”的管理模式。信宜市职业技术学校(信宜职教中心)是广东省重点中等职业学校、教育部县级职教中心改革发展课题广东省课题组成员单位，先后被评为全国中等职业学校班主任工作创新改革实验校、全国青少年校园足球特色学校等先进单位，是广东省中职德育队伍建设培训基地，也是目前茂名地区规模最大的中职学校，在全省享有“东有普宁、西有信宜”的盛誉。</p>"}', '0', NULL, '', '', '2025-11-14 11:42:46', '48', 'admin', '2026-01-04 11:19:50');
INSERT INTO airp_sys_config
(id, config_key, config_content, del_flag, remark, create_by, create_user, create_time, update_by, update_user, update_time)
VALUES(3, 'majorgroup', '{"banner":"/attachment/file?id=1088","files1":[{"url":"/attachment/file?id=1089","name":"数控专业介绍.docx"}],"files2":[],"files3":[]}', '0', NULL, '', '', '2025-11-14 11:48:13', '48', 'admin', '2025-11-27 21:45:14');
INSERT INTO airp_sys_config
(id, config_key, config_content, del_flag, remark, create_by, create_user, create_time, update_by, update_user, update_time)
VALUES(4, 'common', '{"title":"数智微课","dashboard":"https://aigc.zhijiaoqiao.cn/aigc-jxzy-org/#/organization/teacher","kkview":"https://file.edu.youzhikeji.cn/onlinePreview?url=","viewer":"https://file.edu.youzhikeji.cn/onlinePreview?url=","major":"数控","admin":"Sk15000000001","graph":"https://aigc.zhijiaoqiao.cn/iedu-zyk","aisearch":"https://aigc.zhijiaoqiao.cn/zjqAI/chat/share?shareId=96x0qju7168xt89gn32xppxx","approval":"https://aigc.zhijiaoqiao.cn/flow-jxzy-system-alone/#/workbench?token="}', '0', NULL, '', '', '2025-11-21 15:37:13', '48', 'admin', '2025-12-25 14:01:44');



INSERT INTO airp_message_template
(template_id, message_type, template_name, template_content, del_flag, create_by, create_user, create_time, update_by, update_user, update_time, remark)
VALUES(1, 'upload', '资源上传结果通知', '您的资源[{0}]已完成上传，请留意审核结果与后续操作。', '0', 'system', '系统', '2025-11-11 09:04:24', 'system', '系统', '2025-11-11 09:31:37', '内置模板');
INSERT INTO airp_message_template
(template_id, message_type, template_name, template_content, del_flag, create_by, create_user, create_time, update_by, update_user, update_time, remark)
VALUES(2, 'audit', '审核状态提醒', '您提交的[{0}]已[{1}]，详情请前往后台查看。', '0', 'system', '系统', '2025-11-11 09:04:24', 'system', '系统', '2025-11-11 09:31:52', '内置模板');
INSERT INTO airp_message_template
(template_id, message_type, template_name, template_content, del_flag, create_by, create_user, create_time, update_by, update_user, update_time, remark)
VALUES(3, 'system', '系统通知', '系统通知：{0}', '0', 'system', '系统', '2025-11-11 09:04:24', 'system', '系统', '2025-11-11 09:04:24', '内置模板');
    