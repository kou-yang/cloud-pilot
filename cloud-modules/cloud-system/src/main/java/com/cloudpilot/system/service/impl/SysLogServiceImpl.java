package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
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

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日志服务实现
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Override
    public CommonPage<LogPageVO> page(LogPageDTO dto) {
        Page<SysLog> page = dto.startMpPage(SysLog.class);
        LambdaQueryWrapper<SysLog> wrapper = buildQuery(dto.getTraceId(), dto.getLevel(), dto.getContent(),
                dto.getStartTime(), dto.getEndTime());
        wrapper.orderByDesc(SysLog::getTime);
        baseMapper.selectPage(page, wrapper);
        return CommonPage.restPage(toVoList(page.getRecords()), page.getTotal());
    }

    @Override
    public LogCursorVO pageByCursor(LogCursorPageDTO dto) {
        LambdaQueryWrapper<SysLog> wrapper = buildQuery(dto.getTraceId(), dto.getLevel(), dto.getContent(),
                dto.getStartTime(), dto.getEndTime());
        wrapper.lt(StringUtils.isNotBlank(dto.getCursor()), SysLog::getId, dto.getCursor());
        wrapper.orderByDesc(SysLog::getId);
        wrapper.last("LIMIT " + (CURSOR_PAGE_SIZE + 1));
        List<SysLog> logs = baseMapper.selectList(wrapper);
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

    private LambdaQueryWrapper<SysLog> buildQuery(String traceId, String level, String content,
                                                   LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<SysLog> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(StringUtils.isNotBlank(traceId), SysLog::getTraceId, traceId);
        wrapper.eq(StringUtils.isNotBlank(level), SysLog::getLevel, level);
        wrapper.like(StringUtils.isNotBlank(content), SysLog::getContent, content);
        wrapper.between(ObjectUtils.allNotNull(startTime, endTime), SysLog::getTime, startTime, endTime);
        return wrapper;
    }

    private List<LogPageVO> toVoList(List<SysLog> logs) {
        return CollStreamUtils.toList(logs, log -> {
            LogPageVO vo = new LogPageVO();
            BeanUtils.copyProperties(log, vo);
            return vo;
        });
    }
}
