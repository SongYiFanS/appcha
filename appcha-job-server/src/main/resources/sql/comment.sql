CREATE TABLE `zy_masp_channel_comment` (
  `id` varchar(255) NOT NULL COMMENT '等同于_id uuid 主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid',
  `channel_id` varchar(50) DEFAULT NULL COMMENT '# 渠道id',
  `app_request_id` varchar(255) DEFAULT NULL COMMENT '# 应用编号',
  `total_comment_score` varchar(255) DEFAULT NULL COMMENT '总评论分数',
  `total_comment_people` varchar(255) DEFAULT NULL COMMENT '总评论人数',
  `app_url` text COMMENT '详情页url',
  `spider_time` datetime DEFAULT NULL COMMENT '采集时间  YYYY-MM-DD HH:mm:ss',
  `spider_id` varchar(32) DEFAULT NULL COMMENT '对应爬虫库的uuid,当前页面对应的app的最新版本的采集记录id',
  `total_comment_score_standard` varchar(255) DEFAULT NULL COMMENT '#  总评论分数(标准数据，保留小数点后4位)'
)
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_36` (
  `id` varchar(40) NOT NULL COMMENT '# MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) DEFAULT NULL COMMENT '# 评论打分 ',
  `version_name` varchar(255) DEFAULT NULL COMMENT '# 评论版本 (华为)',
  `comment_phone` varchar(255) DEFAULT NULL COMMENT '# 评论手机型号 (华为)',
  `account_name` varchar(255) DEFAULT NULL COMMENT ' # 评论用户名',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid'
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_26` (
  `id` varchar(40) NOT NULL COMMENT '# 魅族 MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) DEFAULT NULL COMMENT '# 评论打分 ',
  `comment_score_standard` varchar(255) DEFAULT NULL COMMENT '# 评论打分 标准字段',
  `version_name` varchar(255) DEFAULT NULL COMMENT '# 评论版本 (魅族)',
  `comment_province` varchar(255) DEFAULT NULL COMMENT '# 评论省份',
  `account_name` varchar(255) DEFAULT NULL COMMENT ' # 评论用户名',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid',
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_60` (
  `id` varchar(40) NOT NULL COMMENT '# oppo MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) DEFAULT NULL COMMENT '# 评论打分 ',
  `praise_num` int DEFAULT NULL COMMENT '# 赞成评论数',
  `comment_province` varchar(255) DEFAULT NULL COMMENT '# 评论省份',
  `account_name` varchar(255) DEFAULT NULL COMMENT ' # 评论用户名',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid',
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_422` (
  `id` varchar(40) NOT NULL COMMENT '# 苹果 MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info_title` text COMMENT '# 评论标题',
  `comment_info` text NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) DEFAULT NULL COMMENT '# 评论打分 ',
  `version_name` varchar(255) DEFAULT NULL COMMENT '# 评论版本 苹果应用商店',
  `account_name` varchar(255) DEFAULT NULL COMMENT ' # 评论用户名',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid',
)  ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_app` (
  `armp_app_id` varchar(40) NOT NULL COMMENT '# appid',
  `channel_id` varchar(50) NOT NULL COMMENT '# 渠道id',
  `year` int DEFAULT NULL COMMENT '年份',
  `month` smallint DEFAULT NULL COMMENT '月份',
  `total_comment_score_standard` varchar(255) REPLACE COMMENT '#  总评论分数(标准数据，保留小数点后4位)',
) ENGINE=OLAP
AGGREGATE KEY(armp_app_id,channel_id,year,month)
DISTRIBUTED BY HASH(armp_app_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");


CREATE TABLE `zy_masp_channel_comment_3` (
  `id` varchar(40) NOT NULL COMMENT '# MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `praise_num` int DEFAULT NULL COMMENT '# 赞成评论数  豌豆荚',
  `recommend_type` varchar(255) NOT NULL COMMENT '# 是否推荐  豌豆荚',
  `comment_province` varchar(255) DEFAULT NULL COMMENT '# 评论省份，部分为空',
  `account_name` varchar(255) DEFAULT NULL COMMENT '# 评论用户名',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid'
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");


CREATE TABLE `zy_masp_channel_comment_2` (
  `id` varchar(40) NOT NULL COMMENT '# MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) NOT NULL COMMENT '# 评论打分',
  `comment_type` varchar(255) DEFAULT NULL COMMENT '# 评论类型 例如：bad (360) ',
  `comment_province` varchar(255) DEFAULT NULL COMMENT '# 评论省份',
  `account_name` varchar(255) DEFAULT NULL COMMENT '# 评论用户名',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid'
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_1` (
  `id` varchar(40)  NOT NULL COMMENT '# MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255)  NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text  NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) NOT NULL COMMENT '# 评论打分',
  `praise_num` int DEFAULT NULL COMMENT '# 赞成评论数 应用宝',
  `negate_num` int DEFAULT NULL COMMENT '# 不赞成评论数 应用宝',
  `account_name` varchar(255)  DEFAULT NULL COMMENT '# 评论用户名',
  `comment_id` varchar(40)  NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid'
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_4` (
  `id` varchar(40) NOT NULL COMMENT '# MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) DEFAULT NULL COMMENT '# 评论打分 ',
  `account_name` varchar(255) DEFAULT NULL COMMENT ' # 评论用户名',
  `version_name` varchar(255) DEFAULT NULL COMMENT '# 评论版本 (小米应用市场)',
  `praise_num` int DEFAULT NULL COMMENT '赞成评论数',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid'
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_channel_comment_1002` (
  `id` varchar(40) NOT NULL COMMENT '# MD5去重字段  暂时考虑用channel_id+app_request_id+comment+comment_time',
  `channel_id` varchar(255) NOT NULL COMMENT '# 渠道编号 数据来源',
  `spider_time` datetime DEFAULT NULL COMMENT '# 数据更新时间',
  `comment_info` text NOT NULL COMMENT '# 评论 ',
  `comment_time` datetime DEFAULT NULL COMMENT '# 评论时间 ',
  `comment_score` varchar(255) DEFAULT NULL COMMENT '# 评论打分 ',
  `pl_useful_num`  varchar(255) DEFAULT NULL COMMENT ' # 评论用户数',
  `account_name` varchar(255) DEFAULT NULL COMMENT ' # 评论用户名',
  `account_img_url` varchar(255) DEFAULT NULL COMMENT '评论用户名头像链接',
  `comment_id` varchar(40) NOT NULL COMMENT 'zy_masp_channel_comment表主键',
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT '# appid'
) ENGINE=OLAP
UNIQUE KEY(id) DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `pull_hook_interview_evaluate` (
  `company_id` varchar(40) NOT NULL COMMENT 'company的id',
  `company_name` varchar(255) DEFAULT NULL COMMENT '搜索公司名称',
  `company_url` varchar(255) DEFAULT NULL COMMENT '公司详情页链接',
  `interview_evaluate_score` varchar(255) NOT NULL COMMENT '面试评价分',
  `spider_time` datetime DEFAULT NULL COMMENT '采集时间  xxxx-xx-xx xx:xx:xx',
) ENGINE=OLAP
UNIQUE KEY(company_id) DISTRIBUTED BY HASH(company_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `pull_hook_month_evaluate` (
  `company_id` varchar(40) NOT NULL COMMENT 'company的id',
  `company_name` varchar(255) DEFAULT NULL COMMENT '搜索公司名称',
  `year` int DEFAULT NULL COMMENT '年份',
  `month` smallint DEFAULT NULL COMMENT '时间',
  `interview_evaluate_score` varchar(255) REPLACE COMMENT '面试评价分'
) ENGINE=OLAP
AGGREGATE KEY(company_id,company_name,year,month)
DISTRIBUTED BY HASH(company_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_company_index` (
  `armp_company_id` varchar(40) DEFAULT NULL COMMENT 'appid',
  `first_time` datetime DEFAULT NULL COMMENT '起始时间',
  `last_time` datetime DEFAULT NULL COMMENT '结束时间',
  `value` varchar(16) DEFAULT NULL COMMENT '时间内搜索数据的值',
  `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
  `spider_time` datetime DEFAULT NULL COMMENT '抓取时间                                                                                                                                                                           ',
  `key_word` varchar(64) DEFAULT NULL COMMENT '搜索关键词',
) ENGINE=OLAP
DISTRIBUTED BY HASH(armp_company_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_company_brand_index` (
  `armp_company_id` varchar(40) DEFAULT NULL COMMENT 'appid',
  `first_time` datetime DEFAULT NULL COMMENT '起始时间',
  `last_time` datetime DEFAULT NULL COMMENT '结束时间',
  `value` varchar(16) DEFAULT NULL COMMENT '时间内搜索数据的值',
  `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
  `spider_time` datetime DEFAULT NULL COMMENT '抓取时间                                                                                                                                                                           ',
  `key_word` varchar(64) DEFAULT NULL COMMENT '搜索关键词',
) ENGINE=OLAP
DISTRIBUTED BY HASH(armp_company_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");


CREATE TABLE `zy_masp_app_index` (
 `armp_app_id` varchar(40) DEFAULT NULL COMMENT 'appid',
  `first_time` datetime DEFAULT NULL COMMENT '起始时间',
  `last_time` datetime DEFAULT NULL COMMENT '结束时间',
  `value` varchar(16) DEFAULT NULL COMMENT '时间内搜索数据的值',
  `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
  `spider_time` datetime DEFAULT NULL COMMENT '抓取时间                                                                                                                                                                           ',
  `key_word` varchar(64) DEFAULT NULL COMMENT '搜索关键词',
)  ENGINE=OLAP
DISTRIBUTED BY HASH(armp_app_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_industry_index` (
  `armp_industry_id` varchar(40) DEFAULT NULL COMMENT 'industryid',
  `first_time` datetime DEFAULT NULL COMMENT '起始时间',
  `last_time` datetime DEFAULT NULL COMMENT '结束时间',
  `value` varchar(16) DEFAULT NULL COMMENT '时间内搜索数据的值',
  `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
  `spider_time` datetime DEFAULT NULL COMMENT '抓取时间                                                                                                                                                                           ',
  `key_word` varchar(64) DEFAULT NULL COMMENT '搜索关键词',
)  ENGINE=OLAP
DISTRIBUTED BY HASH(armp_industry_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_month_industry` (
   `armp_industry_id` varchar(40) DEFAULT NULL COMMENT 'industryid',
   `year` int DEFAULT NULL COMMENT '年份',
  `month` smallint DEFAULT NULL COMMENT '时间',
  `key_word` varchar(64) DEFAULT NULL COMMENT '搜索关键词',
  `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
  `value` BIGINT SUM  COMMENT '月度值'
) ENGINE=OLAP
AGGREGATE KEY(armp_industry_id,year,month,key_word)
DISTRIBUTED BY HASH(armp_industry_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_month_app` (
  `armp_app_id` varchar(40) DEFAULT NULL COMMENT 'appid',
   `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
   `year` int DEFAULT NULL COMMENT '年份',
  `month` smallint DEFAULT NULL COMMENT '时间',
  `key_word` varchar(64) DEFAULT NULL COMMENT '搜索关键词',
  `value` BIGINT REPLACE COMMENT '月度值'
) ENGINE=OLAP
AGGREGATE KEY(armp_app_id,platform_type,year,month,key_word)
DISTRIBUTED BY HASH(armp_app_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_month_company` (
  `armp_company_id` varchar(40) DEFAULT NULL COMMENT 'appid',
  `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
  `year` int DEFAULT NULL COMMENT '年份',
   `month` smallint DEFAULT NULL COMMENT '时间',
  `value` BIGINT REPLACE  COMMENT '月度值'
) ENGINE=OLAP
AGGREGATE KEY(armp_company_id,platform_type,year,month)
DISTRIBUTED BY HASH(armp_company_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_month_company_brand` (
  `armp_company_id` varchar(40) DEFAULT NULL COMMENT 'appid',
  `platform_type` int(2) DEFAULT NULL COMMENT '1:360\r\n 2:百度',
  `year` int DEFAULT NULL COMMENT '年份',
   `month` smallint DEFAULT NULL COMMENT '时间',
  `value` BIGINT REPLACE  COMMENT '月度值'
) ENGINE=OLAP
AGGREGATE KEY(armp_company_id,platform_type,year,month)
DISTRIBUTED BY HASH(armp_company_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");


CREATE TABLE `zy_masp_app_comment_summary` (
    `armp_app_id` varchar(50) NOT NULL COMMENT '传输过来的',
    `total_bad_comment` BIGINT SUM COMMENT '负面总评论数',
    `total_comment_number` BIGINT SUM COMMENT '总评论条数',
) ENGINE=OLAP
AGGREGATE KEY(armp_app_id)
DISTRIBUTED BY HASH(armp_app_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_app_comment_month_summary` (
    `armp_app_id` varchar(50) NOT NULL COMMENT '传输过来的',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `total_bad_comment` BIGINT SUM,
    `total_comment_number` BIGINT SUM
) ENGINE=OLAP
AGGREGATE KEY(armp_app_id, year, month)
DISTRIBUTED BY HASH(armp_app_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_app_download_month_detail`(
    `id` varchar(50) NOT NULL COMMENT '应用id',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `industry_id` varchar(50) REPLACE COMMENT '行业id',
    `total_download_count` BIGINT REPLACE COMMENT '下载量'
)  ENGINE=OLAP
AGGREGATE KEY(id,industry_id, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_company_download_month_detail`(
    `id` varchar(50) NOT NULL COMMENT '企业id',
    `industry_id` varchar(50) NOT NULL COMMENT '行业id',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `total_download_count` BIGINT REPLACE COMMENT '下载量'
) ENGINE=olap
AGGREGATE KEY(id,industry_id, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `company_industry_month_assets` (
    `id` varchar(50) NOT NULL COMMENT '企业id',
    `industry_id` varchar(50) NOT NULL COMMENT '行业id',
    `industry_name` varchar(255) NOT NULL COMMENT '行业名称',
    `app_type`  varchar(255) NOT NULL COMMENT '应用类型',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `assets_count` int REPLACE COMMENT '资产数',
    `distinct_name_assets_count` int REPLACE COMMENT '去重资产数'
)
AGGREGATE KEY(id, industry_id, industry_name, app_type, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `industry_month_number_assets`(
    `industry_id` varchar(50) NOT NULL COMMENT '行业id',
    `industry_name` varchar(255) NOT NULL COMMENT '行业名称',
    `app_type`  varchar(255) NOT NULL COMMENT '应用类型',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `industry_assets_count` int REPLACE COMMENT '行业数字资产数',
    `industry_company_count` int REPLACE COMMENT '行业企业数',
    `industry_download_count` int REPLACE COMMENT '行业下载量',
    `industry_search_count` int REPLACE COMMENT '行业搜索数',
    `industry_hot_score` FLOAT REPLACE COMMENT '行业热度',
    `industry_hot_ranking` int REPLACE COMMENT '行业热度排行',
    `is_industry_success` int REPLACE COMMENT '是否行业应用生命力已轮询完 0 否 1 是'
) ENGINE=olap
AGGREGATE KEY(industry_id, industry_name, app_type,year,month)
DISTRIBUTED BY HASH(industry_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_app_market_share`(
    `id` varchar(50) NOT NULL COMMENT '应用id',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `market_share` FLOAT REPLACE COMMENT '市场份额'
)  ENGINE=OLAP
AGGREGATE KEY(id, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_app_month_lifetime`(
    `id` varchar(50) NOT NULL COMMENT '应用id',
    `industry_id` varchar(50) NOT NULL COMMENT '行业id',
    `app_type`  varchar(255) NOT NULL COMMENT '应用类型',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `number_assets_lifetime` int REPLACE COMMENT '数字资产存活时间'
)  ENGINE=OLAP
AGGREGATE KEY(id, industry_id, app_type,year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `company_month_various_indicators_score`(
    `id` varchar(50) NOT NULL COMMENT '企业id',
    `industry_id` varchar(50) NOT NULL COMMENT '行业id',
    `register_time` datetime DEFAULT NULL COMMENT '注册时间 YYYY-MM-DD HH:mm:ss',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `company_life_score` FLOAT REPLACE COMMENT '企业生命力得分',
    `company_risk_score` FLOAT REPLACE COMMENT '企业风险得分',
    `company_digital_tension_score` FLOAT REPLACE COMMENT '企业扩张力得分',
    `company_influence_score` FLOAT REPLACE COMMENT '企业影响力得分',
    `company_competitiveness_score` FLOAT REPLACE COMMENT '企业竞争力得分'
) ENGINE=olap
AGGREGATE KEY(id,industry_id, register_time,year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

-- 生产企业月度指数从周索引表中汇总数据
INSERT INTO zy_masp_month_company
    SELECT * FROM (
        WITH date_ranges AS (
            SELECT
                armp_company_id,
                platform_type,
                first_time,
                last_time,
                value,
                YEAR(first_time) AS year,
                MONTH(first_time) AS month,
                CASE WHEN YEAR(first_time) = YEAR(last_time) AND MONTH(first_time) = MONTH(last_time)
                     THEN 0 ELSE 1 END AS is_cross_month,
                LAST_DAY(first_time) AS month_end,
                DATE_ADD(LAST_DAY(first_time), INTERVAL 1 DAY) AS next_month_start,
                DATEDIFF(LAST_DAY(first_time), first_time) + 1 AS days_to_month_end,
                DATEDIFF(last_time, DATE_ADD(LAST_DAY(first_time), INTERVAL 1 DAY)) AS days_from_next_month_start
            FROM zy_masp_company_index
            WHERE platform_type = 1
        ),
        monthly_values AS (
            -- 当月数据
            SELECT
                armp_company_id,
                platform_type,
                YEAR(first_time) AS year,
                MONTH(first_time) AS month,
                CASE
                    WHEN is_cross_month = 0 THEN CAST(value AS DECIMAL(18,6))
                    ELSE CAST((value / 6) * days_to_month_end AS DECIMAL(18,6))
                END AS calculated_value
            FROM date_ranges
            UNION ALL
            -- 下月数据
            SELECT
                armp_company_id,
                platform_type,
                YEAR(next_month_start) AS year,
                MONTH(next_month_start) AS month,
                CAST((value / 6) * days_from_next_month_start AS DECIMAL(18,6)) AS calculated_value
            FROM date_ranges
            WHERE is_cross_month = 1
        )
        SELECT
            armp_company_id,
            platform_type,
            year,
            month,
            ROUND(SUM(calculated_value), 0) AS value
        FROM monthly_values
        GROUP BY armp_company_id, platform_type, year, month
    ) AS result;

---- 生产应用月度指数从周索引表中汇总数据
INSERT INTO zy_masp_month_app
    SELECT * FROM (
        WITH date_ranges AS (
            SELECT
                armp_app_id,
                platform_type,
                first_time,
                last_time,
                value,
                YEAR(first_time) AS year,
                MONTH(first_time) AS month,
                key_word,
                CASE WHEN YEAR(first_time) = YEAR(last_time) AND MONTH(first_time) = MONTH(last_time)
                     THEN 0 ELSE 1 END AS is_cross_month,
                LAST_DAY(first_time) AS month_end,
                DATE_ADD(LAST_DAY(first_time), INTERVAL 1 DAY) AS next_month_start,
                DATEDIFF(LAST_DAY(first_time), first_time) + 1 AS days_to_month_end,
                DATEDIFF(last_time, DATE_ADD(LAST_DAY(first_time), INTERVAL 1 DAY)) AS days_from_next_month_start
            FROM zy_masp_app_index
            WHERE platform_type = 2
        ),
        monthly_values AS (
            -- 当月数据
            SELECT
                armp_app_id,
                platform_type,
                YEAR(first_time) AS year,
                MONTH(first_time) AS month,
                key_word,
                CASE
                    WHEN is_cross_month = 0 THEN CAST(value AS DECIMAL(18,6))
                    ELSE CAST((value / 6) * days_to_month_end AS DECIMAL(18,6))
                END AS calculated_value
            FROM date_ranges
            UNION ALL
            -- 下月数据
            SELECT
                armp_app_id,
                platform_type,
                YEAR(next_month_start) AS year,
                MONTH(next_month_start) AS month,
                key_word,
                CAST((value / 6) * days_from_next_month_start AS DECIMAL(18,6)) AS calculated_value
            FROM date_ranges
            WHERE is_cross_month = 1
        )
        SELECT
            armp_app_id,
            platform_type,
            year,
            month,
            key_word,
            ROUND(SUM(calculated_value), 0) AS value
        FROM monthly_values
        GROUP BY armp_app_id, platform_type, year, month, key_word
    ) AS result;

insert into industry_month_number_assets  (industry_id,industry_name,app_type,year,month,industry_assets_count,industry_company_count,
                                           industry_download_count,industry_search_count,industry_hot_score,industry_hot_ranking,is_industry_success)
                                           select industry_id,industry_name,app_type,year,month,industry_assets_count,industry_company_count,
                                          industry_download_count,industry_search_count,industry_hot_score,industry_hot_ranking,0 as is_industry_success from industry_month_number_assets
                                                   where year = 2025 and month  = 10

CREATE TABLE `zy_masp_app_month_user_add_speed`(
    `id` varchar(50) NOT NULL COMMENT '应用id',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `industry_id` varchar(50) REPLACE DEFAULT NULL COMMENT '行业id',
    `user_add_speed` DECIMAL(12, 6) REPLACE COMMENT '用户增长速度'
)  ENGINE=OLAP
AGGREGATE KEY(id, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_app_month_number_assets_lifetime`(
    `id` varchar(50) NOT NULL COMMENT '应用id',
    `industry_id` varchar(50) NOT NULL COMMENT '行业id',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `number_assets_lifetime` DECIMAL(12, 6) REPLACE COMMENT '数字资产生存力',
    `app_type` VARCHAR(10) REPLACE COMMENT '应用类型'
)  ENGINE=OLAP
AGGREGATE KEY(id,industry_id, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_app_month_market_share`(
    `id` varchar(50) NOT NULL COMMENT '应用id',
    `industry_id` varchar(50) NOT NULL COMMENT '行业id',
    `year` int NOT NULL COMMENT '年份',
    `month` smallint NOT NULL COMMENT '月份',
    `market_share` DECIMAL(12, 6) REPLACE COMMENT '市场份额'
)  ENGINE=OLAP
AGGREGATE KEY(id,industry_id, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_company_representative_app`(
    `id` varchar(50) NOT NULL COMMENT '企业id',
    `app_id` varchar(50) NOT NULL COMMENT '代表性应用id',
    `index_type` int NOT NULL COMMENT '指数分类',
    `app_name` varchar(255) REPLACE COMMENT '代表性应用名称',
    `create_time` DATETIME REPLACE COMMENT '创建时间  YYYY-MM-DD HH:mm:ss'
)  ENGINE=OLAP
AGGREGATE KEY(id, app_id, index_type)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");

CREATE TABLE `zy_masp_company_history_download`(
   `id` varchar(50) NOT NULL COMMENT '企业id',
   `year` int NOT NULL COMMENT '年份',
   `month` smallint NOT NULL COMMENT '月份',
   `total_download_count` BIGINT REPLACE COMMENT '下载量'
)  ENGINE=OLAP
AGGREGATE KEY(id, year, month)
DISTRIBUTED BY HASH(id) BUCKETS 10
PROPERTIES ("replication_num" = "1");