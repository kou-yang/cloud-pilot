package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.system.entity.SysLog;
import com.cloudpilot.system.mapper.SysLogMapper;
import com.cloudpilot.system.model.dto.LogCursorPageDTO;
import com.cloudpilot.system.model.dto.LogPageDTO;
import com.cloudpilot.system.model.vo.LogCursorVO;
import com.cloudpilot.system.model.vo.LogPageVO;
import com.cloudpilot.system.service.SysLogService;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 日志服务实现
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Override
    public CommonPage<LogPageVO> page(LogPageDTO dto) {
        Page<SysLog> page = dto.startMpPage(SysLog.class);
        LambdaQueryChainWrapper<SysLog> wrapper = lambdaQuery();
        wrapper.eq(StringUtils.isNotBlank(dto.getTraceId()), SysLog::getTraceId, dto.getTraceId());
        wrapper.eq(StringUtils.isNotBlank(dto.getLevel()), SysLog::getLevel, dto.getLevel());
        wrapper.like(StringUtils.isNotBlank(dto.getContent()), SysLog::getContent, dto.getContent());
        wrapper.between(ObjectUtils.allNotNull(dto.getStartTime(), dto.getEndTime()), SysLog::getTime,
                dto.getStartTime(), dto.getEndTime());
        wrapper.orderByDesc(SysLog::getTime);
        page = wrapper.page(page);
        return CommonPage.restPage(toVoList(page.getRecords()), page.getTotal());
    }

    @Override
    public LogCursorVO pageByCursor(LogCursorPageDTO dto) {
        LambdaQueryChainWrapper<SysLog> wrapper = lambdaQuery();
        wrapper.eq(StringUtils.isNotBlank(dto.getTraceId()), SysLog::getTraceId, dto.getTraceId());
        wrapper.eq(StringUtils.isNotBlank(dto.getLevel()), SysLog::getLevel, dto.getLevel());
        wrapper.like(StringUtils.isNotBlank(dto.getContent()), SysLog::getContent, dto.getContent());
        wrapper.between(ObjectUtils.allNotNull(dto.getStartTime(), dto.getEndTime()), SysLog::getTime,
                dto.getStartTime(), dto.getEndTime());
        wrapper.lt(StringUtils.isNotBlank(dto.getCursor()), SysLog::getId, dto.getCursor());
        wrapper.orderByDesc(SysLog::getId);
        wrapper.last("LIMIT " + (CURSOR_PAGE_SIZE + 1));
        List<SysLog> logs = wrapper.list();
        boolean hasMore = logs.size() > CURSOR_PAGE_SIZE;
        List<SysLog> pageLogs = hasMore ? logs.subList(0, CURSOR_PAGE_SIZE) : logs;
        String nextCursor = hasMore ? pageLogs.get(pageLogs.size() - 1).getId() : null;
        LogCursorVO vo = new LogCursorVO();
        vo.setLogs(toVoList(pageLogs));
        vo.setNextCursor(nextCursor);
        vo.setHasMore(hasMore);
        return vo;
    }

    @Override
    public void remove(String id) {
        if (!this.removeById(id)) {
            throw new BusinessException(CommonErrorEnum.DELETE_ERROR);
        }
    }

    @Override
    public void removeBatch(List<String> ids) {
        if (!this.removeByIds(ids)) {
            throw new BusinessException(CommonErrorEnum.DELETE_ERROR);
        }
    }

    private List<LogPageVO> toVoList(List<SysLog> logs) {
        return CollStreamUtils.toList(logs, log -> {
            LogPageVO vo = new LogPageVO();
            BeanUtils.copyProperties(log, vo);
            return vo;
        });
    }
}
