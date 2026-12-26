package com.dataease.sqlbot.storage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dataease.sqlbot.storage.entity.ChatRecordEntity;
import org.apache.ibatis.annotations.Mapper;

/** ChatRecord 的基础 CRUD Mapper；业务编排仍由应用层负责。 */
@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecordEntity> {
}
