CREATE TABLE `zy_masp_appcha_channel_downloads`(
   `channel_id` varchar(50) NOT NULL COMMENT '# 渠道id',
   `channel_name` varchar(255) NOT NULL COMMENT '渠道名称',
   `every_day` DATE NOT NULL COMMENT '当天日期',
   `total_download_count` BIGINT SUM COMMENT '下载量'
)  ENGINE=OLAP
AGGREGATE KEY(channel_id,channel_name,every_day)
DISTRIBUTED BY HASH(channel_id) BUCKETS 10
PROPERTIES ("replication_num" = "1");