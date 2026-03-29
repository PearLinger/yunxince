/*
 Navicat Premium Data Transfer

 Source Server         : 139.129.160.76
 Source Server Type    : PostgreSQL
 Source Server Version : 160000 (160000)
 Source Host           : 139.129.160.76:6593
 Source Catalog        : yunxince
 Source Schema         : public

 Target Server Type    : PostgreSQL
 Target Server Version : 160000 (160000)
 File Encoding         : 65001

 Date: 25/01/2025 23:17:39
*/


-- ----------------------------
-- Sequence structure for project_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."project_id_seq";
CREATE SEQUENCE "public"."project_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for table_name_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."table_name_id_seq";
CREATE SEQUENCE "public"."table_name_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for upper_computer_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."upper_computer_id_seq";
CREATE SEQUENCE "public"."upper_computer_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 2147483647
START 1
CACHE 1;

-- ----------------------------
-- Table structure for assessment_file
-- ----------------------------
DROP TABLE IF EXISTS "public"."assessment_file";
CREATE TABLE "public"."assessment_file" (
  "id" int4 NOT NULL DEFAULT 0,
  "video" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "note" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "assessment_user_id" int8 NOT NULL DEFAULT 0,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "size" int4 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."assessment_file"."video" IS '视频地址';
COMMENT ON COLUMN "public"."assessment_file"."note" IS '备注';
COMMENT ON COLUMN "public"."assessment_file"."assessment_user_id" IS '所属评测人id';
COMMENT ON COLUMN "public"."assessment_file"."name" IS '默认取文件名';
COMMENT ON COLUMN "public"."assessment_file"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."assessment_file"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."assessment_file"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."assessment_file"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."assessment_file"."size" IS '大小';
COMMENT ON TABLE "public"."assessment_file" IS '附件';

-- ----------------------------
-- Table structure for assessment_graph_data
-- ----------------------------
DROP TABLE IF EXISTS "public"."assessment_graph_data";
CREATE TABLE "public"."assessment_graph_data" (
  "id" int8 NOT NULL DEFAULT 0,
  "data" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
  "assessment_graph_record_id" int8 NOT NULL DEFAULT 0,
  "correct" bool NOT NULL DEFAULT false,
  "update_time" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."assessment_graph_data"."data" IS 'json数据';
COMMENT ON COLUMN "public"."assessment_graph_data"."assessment_graph_record_id" IS '所属图表记录id';
COMMENT ON TABLE "public"."assessment_graph_data" IS '采集数据表';

-- ----------------------------
-- Table structure for assessment_graph_record
-- ----------------------------
DROP TABLE IF EXISTS "public"."assessment_graph_record";
CREATE TABLE "public"."assessment_graph_record" (
  "id" int8 NOT NULL,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "time" int4 NOT NULL DEFAULT 0,
  "video" varchar(32) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "result" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "note" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "assessment_question_id" int8 NOT NULL DEFAULT 0,
  "assessment_user_id" int8 NOT NULL DEFAULT 0,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "assessment_start_time" int8 NOT NULL DEFAULT 0,
  "assessment_end_time" int8 NOT NULL DEFAULT 0,
  "question_template_id" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."assessment_graph_record"."name" IS '图谱名称';
COMMENT ON COLUMN "public"."assessment_graph_record"."time" IS '评测时长';
COMMENT ON COLUMN "public"."assessment_graph_record"."video" IS '配套视频地址';
COMMENT ON COLUMN "public"."assessment_graph_record"."result" IS '判定结果';
COMMENT ON COLUMN "public"."assessment_graph_record"."note" IS '备注';
COMMENT ON COLUMN "public"."assessment_graph_record"."assessment_question_id" IS '所属评测题id';
COMMENT ON COLUMN "public"."assessment_graph_record"."assessment_user_id" IS '所属评测用户id';
COMMENT ON COLUMN "public"."assessment_graph_record"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."assessment_graph_record"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."assessment_graph_record"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."assessment_graph_record"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."assessment_graph_record"."assessment_start_time" IS '评测开始时间ms';
COMMENT ON COLUMN "public"."assessment_graph_record"."assessment_end_time" IS '评测结束时间ms';
COMMENT ON COLUMN "public"."assessment_graph_record"."question_template_id" IS '关联模板题库模板id';
COMMENT ON TABLE "public"."assessment_graph_record" IS '测评图谱表';

-- ----------------------------
-- Table structure for assessment_question
-- ----------------------------
DROP TABLE IF EXISTS "public"."assessment_question";
CREATE TABLE "public"."assessment_question" (
  "id" int8 NOT NULL,
  "assessment_user_id" int8 NOT NULL DEFAULT 0,
  "question_template_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "note" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "graph_num" int4 NOT NULL,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "question_template_id" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."assessment_question"."assessment_user_id" IS '所属评测用户id';
COMMENT ON COLUMN "public"."assessment_question"."question_template_name" IS '来源模板编码';
COMMENT ON COLUMN "public"."assessment_question"."note" IS '备注';
COMMENT ON COLUMN "public"."assessment_question"."graph_num" IS '图谱数量';
COMMENT ON COLUMN "public"."assessment_question"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."assessment_question"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."assessment_question"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."assessment_question"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."assessment_question"."name" IS '问题名称';
COMMENT ON COLUMN "public"."assessment_question"."question_template_id" IS '问题模板id，会将原模板问题和编排表拷贝';
COMMENT ON TABLE "public"."assessment_question" IS '测评问题表';

-- ----------------------------
-- Table structure for assessment_report
-- ----------------------------
DROP TABLE IF EXISTS "public"."assessment_report";
CREATE TABLE "public"."assessment_report" (
  "id" int4 NOT NULL DEFAULT 0,
  "note" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "report" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "assessment_user_id" int8 NOT NULL DEFAULT 0,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "report_content_config" varchar(512) COLLATE "pg_catalog"."default" DEFAULT ''::character varying
)
;
COMMENT ON COLUMN "public"."assessment_report"."note" IS '备注';
COMMENT ON COLUMN "public"."assessment_report"."report" IS '报告地址';
COMMENT ON COLUMN "public"."assessment_report"."assessment_user_id" IS '所属测评人';
COMMENT ON COLUMN "public"."assessment_report"."name" IS '报告名称';
COMMENT ON COLUMN "public"."assessment_report"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."assessment_report"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."assessment_report"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."assessment_report"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."assessment_report"."report_content_config" IS '报告内容配置';
COMMENT ON TABLE "public"."assessment_report" IS '报告';

-- ----------------------------
-- Table structure for assessment_user
-- ----------------------------
DROP TABLE IF EXISTS "public"."assessment_user";
CREATE TABLE "public"."assessment_user" (
  "id" int8 NOT NULL DEFAULT 0,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "note" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "code" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "alias" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "sex" int4 DEFAULT 0,
  "native_place" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "cert_type" int4 DEFAULT 0,
  "cert_code" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "age" int4 DEFAULT 0,
  "avatar" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "height" int4 DEFAULT 0,
  "weight" int4 DEFAULT 0,
  "physical_condition" int4 DEFAULT 0,
  "condition_desc" int4 DEFAULT 0,
  "company" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "job" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "address" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "go_abroad" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "chief_assessment_name" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "chief_assessment_job" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "chief_assessment_qualification" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "chief_assessment_qualification_code" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "chief_assessment_institution" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "re_check_name" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "re_check_job" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "re_check_qualification" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "re_check_qualification_code" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "re_check_institution" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "assessment_address" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "assessment_environment" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "assessment_time" int8 DEFAULT 0,
  "assessment_result" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "graph_feature" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "assessment_condition" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "salary" varchar(32) COLLATE "pg_catalog"."default" DEFAULT 0,
  "project_id" int8 DEFAULT 0,
  "nation" varchar(128) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."assessment_user"."id" IS '主键id';
COMMENT ON COLUMN "public"."assessment_user"."name" IS '评测人姓名';
COMMENT ON COLUMN "public"."assessment_user"."note" IS '备注信息';
COMMENT ON COLUMN "public"."assessment_user"."code" IS '编码';
COMMENT ON COLUMN "public"."assessment_user"."alias" IS '别名';
COMMENT ON COLUMN "public"."assessment_user"."sex" IS '性别，0男1女';
COMMENT ON COLUMN "public"."assessment_user"."native_place" IS '籍贯';
COMMENT ON COLUMN "public"."assessment_user"."cert_type" IS '证件类型0身份证';
COMMENT ON COLUMN "public"."assessment_user"."cert_code" IS '证件号码';
COMMENT ON COLUMN "public"."assessment_user"."age" IS '年龄';
COMMENT ON COLUMN "public"."assessment_user"."avatar" IS '头像';
COMMENT ON COLUMN "public"."assessment_user"."height" IS '身高';
COMMENT ON COLUMN "public"."assessment_user"."weight" IS '体重';
COMMENT ON COLUMN "public"."assessment_user"."physical_condition" IS '身体状况0好';
COMMENT ON COLUMN "public"."assessment_user"."condition_desc" IS '状况描述：饥饿，寒冷，疼痛，服药，吸毒';
COMMENT ON COLUMN "public"."assessment_user"."company" IS '公司';
COMMENT ON COLUMN "public"."assessment_user"."job" IS '职位';
COMMENT ON COLUMN "public"."assessment_user"."address" IS '居住地址';
COMMENT ON COLUMN "public"."assessment_user"."go_abroad" IS '出国情况';
COMMENT ON COLUMN "public"."assessment_user"."chief_assessment_name" IS '首席评估用户名';
COMMENT ON COLUMN "public"."assessment_user"."chief_assessment_job" IS '首席评估职位';
COMMENT ON COLUMN "public"."assessment_user"."chief_assessment_qualification" IS '首席评估资质';
COMMENT ON COLUMN "public"."assessment_user"."chief_assessment_qualification_code" IS '首席评估资质编码';
COMMENT ON COLUMN "public"."assessment_user"."chief_assessment_institution" IS '首席评估机构';
COMMENT ON COLUMN "public"."assessment_user"."re_check_name" IS '复核用户名';
COMMENT ON COLUMN "public"."assessment_user"."re_check_job" IS '复核职位';
COMMENT ON COLUMN "public"."assessment_user"."re_check_qualification" IS '复核资质';
COMMENT ON COLUMN "public"."assessment_user"."re_check_qualification_code" IS '复核资质编码';
COMMENT ON COLUMN "public"."assessment_user"."re_check_institution" IS '复核机构';
COMMENT ON COLUMN "public"."assessment_user"."assessment_address" IS '评估地址';
COMMENT ON COLUMN "public"."assessment_user"."assessment_environment" IS '评估环境';
COMMENT ON COLUMN "public"."assessment_user"."assessment_time" IS '评估时间';
COMMENT ON COLUMN "public"."assessment_user"."assessment_result" IS '评估结果';
COMMENT ON COLUMN "public"."assessment_user"."graph_feature" IS '图形特征';
COMMENT ON COLUMN "public"."assessment_user"."assessment_condition" IS '评估情况';
COMMENT ON COLUMN "public"."assessment_user"."salary" IS '薪资';
COMMENT ON COLUMN "public"."assessment_user"."project_id" IS '所属案件id';
COMMENT ON COLUMN "public"."assessment_user"."nation" IS '民族';
COMMENT ON TABLE "public"."assessment_user" IS '评测用户表';

-- ----------------------------
-- Table structure for assessment_video
-- ----------------------------
DROP TABLE IF EXISTS "public"."assessment_video";
CREATE TABLE "public"."assessment_video" (
  "id" int4 NOT NULL DEFAULT 0,
  "video" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "note" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "assessment_user_id" int8 NOT NULL DEFAULT 0,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "size" int4 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."assessment_video"."video" IS '视频地址';
COMMENT ON COLUMN "public"."assessment_video"."note" IS '备注';
COMMENT ON COLUMN "public"."assessment_video"."assessment_user_id" IS '所属评测人id';
COMMENT ON COLUMN "public"."assessment_video"."name" IS '默认取文件名';
COMMENT ON COLUMN "public"."assessment_video"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."assessment_video"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."assessment_video"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."assessment_video"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."assessment_video"."size" IS '大小(M)';

-- ----------------------------
-- Table structure for config
-- ----------------------------
DROP TABLE IF EXISTS "public"."config";
CREATE TABLE "public"."config" (
  "id" int8 NOT NULL DEFAULT nextval('upper_computer_id_seq'::regclass),
  "config_key" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "config_value" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "note" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying
)
;
COMMENT ON COLUMN "public"."config"."config_key" IS '上位机UID';
COMMENT ON COLUMN "public"."config"."config_value" IS '上位机名称';
COMMENT ON COLUMN "public"."config"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."config"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."config"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."config"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."config"."note" IS '备注';

-- ----------------------------
-- Table structure for device_data
-- ----------------------------
DROP TABLE IF EXISTS "public"."device_data";
CREATE TABLE "public"."device_data" (
  "time" int8 NOT NULL,
  "ir" float4 NOT NULL,
  "red" float4 NOT NULL,
  "resp" float4 NOT NULL,
  "move" float4 NOT NULL,
  "skin_cond" float4 NOT NULL,
  "skin_r" float8 NOT NULL,
  "skin_temp" float4 NOT NULL,
  "id" int8 NOT NULL,
  "assessment_graph_record_id" int8 NOT NULL,
  "correct" bool NOT NULL DEFAULT false
)
;
COMMENT ON COLUMN "public"."device_data"."time" IS '数据时间ms';
COMMENT ON COLUMN "public"."device_data"."ir" IS '红外脉搏波';
COMMENT ON COLUMN "public"."device_data"."red" IS '红光脉搏波';
COMMENT ON COLUMN "public"."device_data"."resp" IS '呼吸波';
COMMENT ON COLUMN "public"."device_data"."move" IS '动作波';
COMMENT ON COLUMN "public"."device_data"."skin_cond" IS '皮导';
COMMENT ON COLUMN "public"."device_data"."skin_r" IS '皮阻';
COMMENT ON COLUMN "public"."device_data"."skin_temp" IS '皮温';
COMMENT ON COLUMN "public"."device_data"."id" IS '主键';
COMMENT ON COLUMN "public"."device_data"."assessment_graph_record_id" IS '所属图谱id';
COMMENT ON COLUMN "public"."device_data"."correct" IS '是否是矫正过的数据';

-- ----------------------------
-- Table structure for menu
-- ----------------------------
DROP TABLE IF EXISTS "public"."menu";
CREATE TABLE "public"."menu" (
  "id" int8 NOT NULL DEFAULT nextval('table_name_id_seq'::regclass),
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "code" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "parent_id" int8 NOT NULL DEFAULT 0,
  "path" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "icon" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "type" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "sort_order" int4 NOT NULL DEFAULT 0,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "level" int4 NOT NULL DEFAULT 1
)
;
COMMENT ON COLUMN "public"."menu"."name" IS '菜单名称';
COMMENT ON COLUMN "public"."menu"."code" IS '菜单编码';
COMMENT ON COLUMN "public"."menu"."parent_id" IS '上级菜单id';
COMMENT ON COLUMN "public"."menu"."path" IS '路径/';
COMMENT ON COLUMN "public"."menu"."icon" IS '图标';
COMMENT ON COLUMN "public"."menu"."type" IS '类型:0菜单，1按钮';
COMMENT ON COLUMN "public"."menu"."sort_order" IS '排序';
COMMENT ON COLUMN "public"."menu"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."menu"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."menu"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."menu"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."menu"."level" IS '级别(一级菜单)';

-- ----------------------------
-- Table structure for metadata
-- ----------------------------
DROP TABLE IF EXISTS "public"."metadata";
CREATE TABLE "public"."metadata" (
  "id" int8 NOT NULL,
  "uid" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "type" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "data" varchar(255) COLLATE "pg_catalog"."default",
  "data_source" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "create_time" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."metadata"."type" IS '元数据类型';
COMMENT ON COLUMN "public"."metadata"."data" IS '元数据值';
COMMENT ON COLUMN "public"."metadata"."data_source" IS 'client/server';

-- ----------------------------
-- Table structure for project
-- ----------------------------
DROP TABLE IF EXISTS "public"."project";
CREATE TABLE "public"."project" (
  "id" int8 NOT NULL DEFAULT 0,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "uid" varchar(256) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "code" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "address" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "create_institution" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "incident_time" int8 DEFAULT 0,
  "court_filing_time" int8 DEFAULT 0,
  "state" int4 DEFAULT 0,
  "assessment_reason" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "entrusted_institution" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "assessment_requirement" varchar(1024) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "report_title" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "note" varchar(1024) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "old_uid" varchar(256) COLLATE "pg_catalog"."default",
  "old_uid_name" varchar(256) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "old_create_time" int8 DEFAULT 0,
  "old_update_time" int8 DEFAULT 0,
  "old_create_user_id" int8 DEFAULT 0,
  "old_update_user_id" int8 DEFAULT 0,
  "uid_name" varchar(32) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "old_id" int8,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."project"."id" IS '主键id';
COMMENT ON COLUMN "public"."project"."name" IS '案件名称';
COMMENT ON COLUMN "public"."project"."uid" IS '所属本地机器uid（做到全球唯一）';
COMMENT ON COLUMN "public"."project"."code" IS '案件编码';
COMMENT ON COLUMN "public"."project"."address" IS '案发地点';
COMMENT ON COLUMN "public"."project"."create_institution" IS '立案单位';
COMMENT ON COLUMN "public"."project"."incident_time" IS '案发时间';
COMMENT ON COLUMN "public"."project"."court_filing_time" IS '立案时间';
COMMENT ON COLUMN "public"."project"."state" IS '案件状态：0侦破中，1结案';
COMMENT ON COLUMN "public"."project"."assessment_reason" IS '测评原因';
COMMENT ON COLUMN "public"."project"."entrusted_institution" IS '委托单位';
COMMENT ON COLUMN "public"."project"."assessment_requirement" IS '测评要求';
COMMENT ON COLUMN "public"."project"."report_title" IS '报告抬头';
COMMENT ON COLUMN "public"."project"."note" IS '案件描述备注';
COMMENT ON COLUMN "public"."project"."old_uid" IS '原始本地机器uid（若是本机创建和uid一致）';
COMMENT ON COLUMN "public"."project"."old_uid_name" IS '原始本地机器uid name';
COMMENT ON COLUMN "public"."project"."old_create_time" IS '创建事件';
COMMENT ON COLUMN "public"."project"."old_update_time" IS '更新时间';
COMMENT ON COLUMN "public"."project"."old_create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."project"."old_update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."project"."uid_name" IS '机器名称';
COMMENT ON COLUMN "public"."project"."old_id" IS '原始数据id，默认和id一致，导出导入id会重新生成，该id不变，项目关联数据引用该id';
COMMENT ON COLUMN "public"."project"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."project"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."project"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."project"."update_user_id" IS '更新用户id';
COMMENT ON TABLE "public"."project" IS '案件表';

-- ----------------------------
-- Table structure for question
-- ----------------------------
DROP TABLE IF EXISTS "public"."question";
CREATE TABLE "public"."question" (
  "id" int8 NOT NULL DEFAULT 0,
  "code" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "type" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "answer" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "question" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "time" int4 NOT NULL DEFAULT 0,
  "interval" int4 NOT NULL DEFAULT 0,
  "note" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "question_template_id" int8 NOT NULL DEFAULT 0,
  "order" int4 NOT NULL DEFAULT 0,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "color" varchar(32) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "score_block" int4 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."question"."code" IS '问题编码';
COMMENT ON COLUMN "public"."question"."type" IS '问题类型';
COMMENT ON COLUMN "public"."question"."answer" IS '答案';
COMMENT ON COLUMN "public"."question"."question" IS '问题内容';
COMMENT ON COLUMN "public"."question"."time" IS '时间';
COMMENT ON COLUMN "public"."question"."interval" IS '间隔';
COMMENT ON COLUMN "public"."question"."note" IS '问题备注';
COMMENT ON COLUMN "public"."question"."question_template_id" IS '所属模板id';
COMMENT ON COLUMN "public"."question"."order" IS '排序';
COMMENT ON COLUMN "public"."question"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."question"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."question"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."question"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."question"."color" IS '颜色';
COMMENT ON COLUMN "public"."question"."score_block" IS '评分区块';
COMMENT ON TABLE "public"."question" IS '问题表';

-- ----------------------------
-- Table structure for question_answer_record
-- ----------------------------
DROP TABLE IF EXISTS "public"."question_answer_record";
CREATE TABLE "public"."question_answer_record" (
  "id" int8 NOT NULL,
  "start_time" int8 NOT NULL,
  "end_time" int8 NOT NULL,
  "ask_time" int8 NOT NULL,
  "answer_code" int4 NOT NULL,
  "question_id" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 0,
  "question_arrange_id" int4 NOT NULL DEFAULT 0,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."question_answer_record"."id" IS '主键id';
COMMENT ON COLUMN "public"."question_answer_record"."start_time" IS '提问开始时间';
COMMENT ON COLUMN "public"."question_answer_record"."end_time" IS '提问结束时间';
COMMENT ON COLUMN "public"."question_answer_record"."ask_time" IS '回答时间';
COMMENT ON COLUMN "public"."question_answer_record"."answer_code" IS '答案编码';
COMMENT ON COLUMN "public"."question_answer_record"."question_id" IS '所属问题id';
COMMENT ON COLUMN "public"."question_answer_record"."question_arrange_id" IS '所属问题编排id';
COMMENT ON COLUMN "public"."question_answer_record"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."question_answer_record"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."question_answer_record"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."question_answer_record"."update_user_id" IS '更新用户id';
COMMENT ON TABLE "public"."question_answer_record" IS '提问回答记录表';

-- ----------------------------
-- Table structure for question_arrange
-- ----------------------------
DROP TABLE IF EXISTS "public"."question_arrange";
CREATE TABLE "public"."question_arrange" (
  "id" int8 NOT NULL DEFAULT 0,
  "question_order" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 0,
  "question_template_id" int8 NOT NULL DEFAULT 0,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "selected" int8 NOT NULL,
  "order" int8 NOT NULL
)
;
COMMENT ON COLUMN "public"."question_arrange"."question_order" IS '问题顺序，问题id 逗号分隔';
COMMENT ON COLUMN "public"."question_arrange"."question_template_id" IS '所属模板id展示根据id升序排列,最小的为第一遍一次内推';
COMMENT ON COLUMN "public"."question_arrange"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."question_arrange"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."question_arrange"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."question_arrange"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."question_arrange"."selected" IS '是否选中';
COMMENT ON COLUMN "public"."question_arrange"."order" IS '顺序';
COMMENT ON TABLE "public"."question_arrange" IS '问题编排表';

-- ----------------------------
-- Table structure for question_template
-- ----------------------------
DROP TABLE IF EXISTS "public"."question_template";
CREATE TABLE "public"."question_template" (
  "id" int8 NOT NULL DEFAULT 0,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "note" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "num" int4 NOT NULL DEFAULT 0,
  "type" int4 NOT NULL DEFAULT 0,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "order" int4 NOT NULL
)
;
COMMENT ON COLUMN "public"."question_template"."name" IS '模板名称';
COMMENT ON COLUMN "public"."question_template"."note" IS '模板备注';
COMMENT ON COLUMN "public"."question_template"."num" IS '问题数目';
COMMENT ON COLUMN "public"."question_template"."type" IS '是否是系统内置0否1是';
COMMENT ON COLUMN "public"."question_template"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."question_template"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."question_template"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."question_template"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."question_template"."order" IS '排序';
COMMENT ON TABLE "public"."question_template" IS '问题模板表';

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS "public"."role";
CREATE TABLE "public"."role" (
  "id" int8 NOT NULL DEFAULT 0,
  "role_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "role_code" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "note" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "uid" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "auth" int2 NOT NULL DEFAULT 1
)
;
COMMENT ON COLUMN "public"."role"."role_name" IS '角色名称';
COMMENT ON COLUMN "public"."role"."role_code" IS '角色编码';
COMMENT ON COLUMN "public"."role"."note" IS '备注';
COMMENT ON COLUMN "public"."role"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."role"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."role"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."role"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."role"."uid" IS 'uid';
COMMENT ON COLUMN "public"."role"."auth" IS '1可编辑 2可删除 3可删除可编辑 ';

-- ----------------------------
-- Table structure for role_menu
-- ----------------------------
DROP TABLE IF EXISTS "public"."role_menu";
CREATE TABLE "public"."role_menu" (
  "id" int8 NOT NULL DEFAULT 0,
  "role_id" int8 NOT NULL DEFAULT 0,
  "menu_id" int8 NOT NULL DEFAULT 0,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 NOT NULL DEFAULT 0,
  "update_user_id" int8 NOT NULL DEFAULT 0,
  "auth" int2 NOT NULL DEFAULT 1
)
;
COMMENT ON COLUMN "public"."role_menu"."role_id" IS '角色id';
COMMENT ON COLUMN "public"."role_menu"."menu_id" IS '菜单id';
COMMENT ON COLUMN "public"."role_menu"."create_time" IS '创建事件';
COMMENT ON COLUMN "public"."role_menu"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."role_menu"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."role_menu"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."role_menu"."auth" IS '1可编辑 2可删除 3可删除可编辑 ';

-- ----------------------------
-- Table structure for sync_table_record
-- ----------------------------
DROP TABLE IF EXISTS "public"."sync_table_record";
CREATE TABLE "public"."sync_table_record" (
  "id" int8 NOT NULL,
  "table_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "last_sync_update_time" int8 NOT NULL DEFAULT 0,
  "remote_server_uid" varchar COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "data_id" int8 NOT NULL DEFAULT 0,
  "time" int4 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."sync_table_record"."table_name" IS '同步表名';
COMMENT ON COLUMN "public"."sync_table_record"."last_sync_update_time" IS '上次同步数据更新时间';
COMMENT ON COLUMN "public"."sync_table_record"."remote_server_uid" IS '远程服务器uid';
COMMENT ON COLUMN "public"."sync_table_record"."data_id" IS '同步数据主键id';
COMMENT ON COLUMN "public"."sync_table_record"."time" IS '同步耗时ms';

-- ----------------------------
-- Table structure for upper_computer_register
-- ----------------------------
DROP TABLE IF EXISTS "public"."upper_computer_register";
CREATE TABLE "public"."upper_computer_register" (
  "id" int8 NOT NULL DEFAULT 0,
  "uid" varchar(256) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "online" bool NOT NULL DEFAULT false,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "ip" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "agree" bool NOT NULL DEFAULT false,
  "token" varchar(64) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "update_time" int8 NOT NULL DEFAULT 0,
  "user_id" int8 NOT NULL,
  "token_expire_time" int8 NOT NULL,
  "source_data" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "expire_cycle_time" int4 NOT NULL DEFAULT 5000,
  "source_status" varchar(255) COLLATE "pg_catalog"."default",
  "source_status_name" varchar(255) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."upper_computer_register"."uid" IS '注册机器uid';
COMMENT ON COLUMN "public"."upper_computer_register"."online" IS '是否在线';
COMMENT ON COLUMN "public"."upper_computer_register"."name" IS '注册机器名称';
COMMENT ON COLUMN "public"."upper_computer_register"."ip" IS '注册机器ip';
COMMENT ON COLUMN "public"."upper_computer_register"."agree" IS '是否同意注册并接受数据';
COMMENT ON COLUMN "public"."upper_computer_register"."token" IS '同意后生成token，携带正确token才处理接受数据';
COMMENT ON COLUMN "public"."upper_computer_register"."user_id" IS '创建的用户id';
COMMENT ON COLUMN "public"."upper_computer_register"."token_expire_time" IS 'token过期时间';
COMMENT ON COLUMN "public"."upper_computer_register"."source_data" IS 'server/client';
COMMENT ON COLUMN "public"."upper_computer_register"."expire_cycle_time" IS '单位为毫秒
单位为毫秒最少2000,最大10000';
COMMENT ON COLUMN "public"."upper_computer_register"."source_status" IS '来源状态';
COMMENT ON COLUMN "public"."upper_computer_register"."source_status_name" IS '来源状态名称';

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS "public"."user_role";
CREATE TABLE "public"."user_role" (
  "id" int8 NOT NULL,
  "user_id" int8,
  "role_id" int8,
  "create_time" int8,
  "update_time" int8,
  "create_user_id" int8,
  "update_user_id" int8,
  "auth" int2 DEFAULT 3
)
;

-- ----------------------------
-- Table structure for user_token_state
-- ----------------------------
DROP TABLE IF EXISTS "public"."user_token_state";
CREATE TABLE "public"."user_token_state" (
  "id" int8 NOT NULL,
  "user_id" int8 NOT NULL,
  "token" varchar(2048) COLLATE "pg_catalog"."default" NOT NULL,
  "create_user_id" int8 DEFAULT 0,
  "update_user_id" int8 DEFAULT 0,
  "create_time" int8 DEFAULT 0,
  "update_time" int8 DEFAULT 0,
  "enable" int2 NOT NULL DEFAULT 1,
  "expire_time" int8 NOT NULL
)
;
COMMENT ON COLUMN "public"."user_token_state"."enable" IS '是否有效,1有效,0无效';
COMMENT ON COLUMN "public"."user_token_state"."expire_time" IS '到期时间';

-- ----------------------------
-- Table structure for yxc_user
-- ----------------------------
DROP TABLE IF EXISTS "public"."yxc_user";
CREATE TABLE "public"."yxc_user" (
  "id" int8 NOT NULL DEFAULT 0,
  "username" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "password" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "note" varchar(255) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "create_time" int8 NOT NULL DEFAULT 0,
  "update_time" int8 NOT NULL DEFAULT 0,
  "create_user_id" int8 DEFAULT 0,
  "update_user_id" int8 DEFAULT 0,
  "phone" varchar(32) COLLATE "pg_catalog"."default" DEFAULT ''::character varying,
  "uid" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "salt" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "nick_name" varchar(255) COLLATE "pg_catalog"."default",
  "avatar" varchar(255) COLLATE "pg_catalog"."default",
  "state" int2 NOT NULL DEFAULT 1,
  "auth" int2 NOT NULL DEFAULT 3
)
;
COMMENT ON COLUMN "public"."yxc_user"."username" IS '用户名';
COMMENT ON COLUMN "public"."yxc_user"."password" IS '密码';
COMMENT ON COLUMN "public"."yxc_user"."note" IS '备注';
COMMENT ON COLUMN "public"."yxc_user"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."yxc_user"."update_time" IS '更新时间';
COMMENT ON COLUMN "public"."yxc_user"."create_user_id" IS '创建用户id';
COMMENT ON COLUMN "public"."yxc_user"."update_user_id" IS '更新用户id';
COMMENT ON COLUMN "public"."yxc_user"."phone" IS '电话';
COMMENT ON COLUMN "public"."yxc_user"."salt" IS '密码加盐值';
COMMENT ON COLUMN "public"."yxc_user"."nick_name" IS '昵称';
COMMENT ON COLUMN "public"."yxc_user"."avatar" IS '头像';
COMMENT ON COLUMN "public"."yxc_user"."state" IS '用户状态(1启用,0停用)';
COMMENT ON COLUMN "public"."yxc_user"."auth" IS '1可编辑 2可删除 3可删除可编辑 ';

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."project_id_seq"
OWNED BY "public"."project"."id";
SELECT setval('"public"."project_id_seq"', 1, false);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
SELECT setval('"public"."table_name_id_seq"', 25, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."upper_computer_id_seq"
OWNED BY "public"."config"."id";
SELECT setval('"public"."upper_computer_id_seq"', 1, false);

-- ----------------------------
-- Primary Key structure for table assessment_file
-- ----------------------------
ALTER TABLE "public"."assessment_file" ADD CONSTRAINT "assseement_video_copy1_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table assessment_graph_data
-- ----------------------------
ALTER TABLE "public"."assessment_graph_data" ADD CONSTRAINT "graph_data_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table assessment_graph_record
-- ----------------------------
ALTER TABLE "public"."assessment_graph_record" ADD CONSTRAINT "graph_record_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table assessment_question
-- ----------------------------
ALTER TABLE "public"."assessment_question" ADD CONSTRAINT "assseement_user_question_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table assessment_report
-- ----------------------------
ALTER TABLE "public"."assessment_report" ADD CONSTRAINT "report_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table assessment_user
-- ----------------------------
ALTER TABLE "public"."assessment_user" ADD CONSTRAINT "user_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table assessment_video
-- ----------------------------
ALTER TABLE "public"."assessment_video" ADD CONSTRAINT "video_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table config
-- ----------------------------
ALTER TABLE "public"."config" ADD CONSTRAINT "upper_computer_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table device_data
-- ----------------------------
ALTER TABLE "public"."device_data" ADD CONSTRAINT "device_data_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table menu
-- ----------------------------
ALTER TABLE "public"."menu" ADD CONSTRAINT "menu_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table metadata
-- ----------------------------
ALTER TABLE "public"."metadata" ADD CONSTRAINT "metadata_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table project
-- ----------------------------
ALTER TABLE "public"."project" ADD CONSTRAINT "project_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table question
-- ----------------------------
ALTER TABLE "public"."question" ADD CONSTRAINT "question_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table question_answer_record
-- ----------------------------
ALTER TABLE "public"."question_answer_record" ADD CONSTRAINT "question_answer_record_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table question_arrange
-- ----------------------------
ALTER TABLE "public"."question_arrange" ADD CONSTRAINT "question_arrange_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table question_template
-- ----------------------------
ALTER TABLE "public"."question_template" ADD CONSTRAINT "question_template_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table role
-- ----------------------------
ALTER TABLE "public"."role" ADD CONSTRAINT "role_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table role_menu
-- ----------------------------
ALTER TABLE "public"."role_menu" ADD CONSTRAINT "user_role_copy1_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table sync_table_record
-- ----------------------------
ALTER TABLE "public"."sync_table_record" ADD CONSTRAINT "sync_table_record_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table upper_computer_register
-- ----------------------------
ALTER TABLE "public"."upper_computer_register" ADD CONSTRAINT "upper_computer_register_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table user_role
-- ----------------------------
ALTER TABLE "public"."user_role" ADD CONSTRAINT "user_role_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table user_token_state
-- ----------------------------
ALTER TABLE "public"."user_token_state" ADD CONSTRAINT "user_token_state_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table yxc_user
-- ----------------------------
ALTER TABLE "public"."yxc_user" ADD CONSTRAINT "user_pkey1" PRIMARY KEY ("id");
