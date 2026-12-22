package com.cloudpilot.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpilot.system.entity.SysLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 日志 Mapper
 */
public interface SysLogMapper extends BaseMapper<SysLog> {

    /**
     * 删除过期日志，单次最多 1000 条
     */
    @Delete("DELETE FROM sys_log WHERE time < #{thresholdTime} LIMIT 1000")
    int deleteByExpiredTime(@Param("thresholdTime") LocalDateTime thresholdTime);
}
