[HELP.md](https://github.com/user-attachments/files/22093948/HELP.md)
## 英语词汇量估算工具

1. **项目设计**

（1）  概述

本项目为英语词汇量估算工具，用于测试使用者的词汇量水平

（2）  实现功能

随机提供两组单词，根据用户所认识的单词数，估算用户的词汇量

（3）  未实现功能

登录系统，用户无需登录即可测评

（4）  组件图

![](E:\Markdown\学业\1.png)

（5）  序列图

![](E:\Markdown\学业\2.png)

（6）  技术栈：

  后端：Spring Boot 3.2.x + Spring Data JPA

  前端：HTML + Thymeleaf + Bootstrap 5 + Chart.js

  数据库：MySQL 8.x

  验证工具：Selenium 

构建工具：Maven

2. **数据库设计**

word表

![](E:\Markdown\学业\3.png)

此表用于存储词汇数据

frequency字段为单词的使用频数，relativefrequency字段为单词的使用频率

difficulty_level字段用于判断单词的难度等级，由于数据库内词汇id是按 frequency和relativefrequency进行排序，因此difficulty_level的划分与id有关

is_common字段用于判断单词是否为常用词，

当difficulty_level<0.5时，is_common为true，反之为false

 

test_result表

![](E:\Markdown\学业\4.png)

此表用于存储测试记录

3. **核心算法描述**

   ​	这部分算法主要通过分析用户认识的单词来估算其整体词汇量，基于单词难度分级，采用多维度计算方法，结合统计和机器学习思想，最终输出计算的词汇量数值。

   ​	主估算方法advancedEstimate，整合了整个流程，即“数据整合→分频段统计→权重计算→深度修正→对数优化”
