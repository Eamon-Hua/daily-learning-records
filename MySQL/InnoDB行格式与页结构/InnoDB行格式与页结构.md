# MySQL InnoDB 行格式与数据页结构

记于 2026.12.22

## 行格式

InnoDB 支持 COMPACT、REDUNDANT、DYNAMIC、COMPRESSED 四种行格式，8.0 默认 DYNAMIC。一行记录由额外信息与真实数据组成：

- 变长字段长度列表：逆序存放 VARCHAR/VARBINARY/TEXT/BLOB 等变长字段的字节数；若字节数小于 128 用 1 字节，否则 2 字节，且不超过 2 字节（超出部分由溢出页存储）。
- NULL 值列表：每个允许 NULL 的列占 1 bit，逆序排列，1 表示该列为 NULL；全部列 NOT NULL 时省略该列表。
- 记录头信息（5 字节）：含 delete_mask、min_rec_mask、n_owned、heap_no、record_type、next_record 等。
- 隐藏列：DB_ROW_ID（无显式主键且无唯一非空索引时自动 6 字节生成）、DB_TRX_ID（6 字节事务 ID）、DB_ROLL_PTR（7 字节回滚指针）。
- 真实数据：主键列、其余列；COMPACT/DYNAMIC 会把 CHAR 的固定长度不足部分用空格补齐，utf8mb4 下 CHAR(n) 至少占 4n 字节。

## 行溢出

- 页大小默认 16KB，单行数据超过页可用空间时把大字段放到溢出页（off-page），原记录只留 20 字节指针。
- COMPACT 在变长列超过 768 字节时只把前 768 字节存本页，其余放溢出页；DYNAMIC 直接全部放溢出页，本页只留指针，因此更适合大 TEXT/BLOB。
- COMPRESSED 在 DYNAMIC 基础上对页与溢出页做 zlib 压缩，CPU 开销更高。

## 数据页结构

默认 16KB 的页由 7 部分组成：

| 部分 | 说明 |
|---|---|
| File Header | 38 字节，含页号、前后页指针、页类型、LSN、校验和 |
| Page Header | 56 字节，含记录数、空闲空间起始、最大事务 ID、页目录槽数 |
| Infimum + Supremum | 两条伪记录，构成页内单向链表的头尾 |
| User Records | 实际行记录，按主键顺序以单向链表连接 |
| Free Space | 未分配空间 |
| Page Directory | 槽位数组，按主键顺序记录每组最大记录的偏移，用于二分查找 |
| File Trailer | 8 字节，含校验和与 LSN，与 File Header 校验一致才认为页完整 |

- 页内查找：在 Page Directory 二分定位槽，再沿 next_record 遍历组内少量记录。
- B+Tree 叶子页之间由 File Header 的双向链表连接，支持范围扫描。

## 相关参数与查询

- `innodb_default_row_format` 控制新表默认行格式；建表可 `ROW_FORMAT=DYNAMIC` 显式指定。
- `innodb_page_size` 只能在初始化实例时设定，可选 4K/8K/16K/32K/64K。
- 查看行格式：`SHOW TABLE STATUS LIKE '表名'` 或 `information_schema.INNODB_TABLES` 的 `ROW_FORMAT` 列。
