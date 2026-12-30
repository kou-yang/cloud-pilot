package com.cloudpilot.system.controller;

import com.cloudpilot.api.system.dto.SysLogDTO;
import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.log.reporter.SysLogReporter;
import com.cloudpilot.common.security.annotation.Inner;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.common.web.model.request.PrimaryKeyDTO;
import com.cloudpilot.common.web.model.request.PrimaryKeysDTO;
import com.cloudpilot.system.model.dto.LogCursorPageDTO;
import com.cloudpilot.system.model.dto.LogPageDTO;
import com.cloudpilot.system.model.vo.LogCursorVO;
import com.cloudpilot.system.model.vo.LogPageVO;
import com.cloudpilot.system.service.SysLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 日志管理接口
 */
@Tag(name = "[后台] sys-日志管理")
@RestController
@RequestMapping("/system/log")
@RequiredArgsConstructor
public class LogController {

    private final SysLogService logService;
    private final SysLogReporter sysLogReporter;

    @Inner
    @Operation(summary = "上报操作日志（服务间内部调用）")
    @PostMapping("/report")
    public Result<Void> report(@RequestBody SysLogDTO dto) {
        sysLogReporter.report(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "删除")
    @PreAuth("hasPermission('log:delete')")
    @PostMapping("/delete")
    public Result<Void> delete(@Validated @RequestBody PrimaryKeyDTO dto) {
        logService.remove(dto.id());
        return ResultUtils.success();
    }

    @Operation(summary = "批量删除")
    @PreAuth("hasPermission('log:batchDelete')")
    @PostMapping("/batch/delete")
    public Result<Void> deleteBatch(@Validated @RequestBody PrimaryKeysDTO dto) {
        logService.removeBatch(dto.ids());
        return ResultUtils.success();
    }

    @Operation(summary = "分页查询")
    @PreAuth("hasPermission('log:page')")
    @PostMapping("/page")
    public Result<CommonPage<LogPageVO>> page(@Validated @RequestBody LogPageDTO dto) {
        CommonPage<LogPageVO> page = logService.page(dto);
        return ResultUtils.success(page);
    }

    @Operation(summary = "游标分页查询")
    @PreAuth("hasPermission('log:pageCursor')")
    @PostMapping("/page/cursor")
    public Result<LogCursorVO> pageByCursor(@Validated @RequestBody LogCursorPageDTO dto) {
        LogCursorVO cursor = logService.pageByCursor(dto);
        return ResultUtils.success(cursor);
    }
}
