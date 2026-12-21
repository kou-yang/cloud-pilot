package com.cloudpilot.system.service;

import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysLog;
import com.cloudpilot.system.model.dto.LogCursorPageDTO;
import com.cloudpilot.system.model.dto.LogPageDTO;
import com.cloudpilot.system.model.vo.LogCursorVO;
import com.cloudpilot.system.model.vo.LogPageVO;

import java.util.List;

/**
 * 日志服务
 */
public interface SysLogService extends BaseService<SysLog> {

    /**
     * 游标分页每页条数
     */
    int CURSOR_PAGE_SIZE = 20;

    /**
     * 分页查询日志
     */
    CommonPage<LogPageVO> page(LogPageDTO dto);

    /**
     * 按游标查询日志
     */
    LogCursorVO pageByCursor(LogCursorPageDTO dto);

    /**
     * 根据主键删除日志
     */
    void remove(String id);

    /**
     * 根据主键批量删除日志
     */
    void removeBatch(List<String> ids);
}
