-- 修改logistics表的recipient字段类型为VARCHAR
ALTER TABLE logistics MODIFY COLUMN recipient VARCHAR(50) NOT NULL COMMENT '收件人姓名';
