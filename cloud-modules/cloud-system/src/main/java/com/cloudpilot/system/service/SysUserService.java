package com.cloudpilot.system.service;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.entity.SysUser;
import com.cloudpilot.system.model.dto.*;
import com.cloudpilot.system.model.vo.UserDetailVO;
import com.cloudpilot.system.model.vo.UserInfoVO;
import com.cloudpilot.system.model.vo.UserPageVO;

import java.util.List;

/**
 * 用户服务
 */
public interface SysUserService extends BaseService<SysUser> {

    /**
     * 根据账号查询用户
     */
    default SysUser getByAccount(String account) {
        return lambdaQuery().eq(SysUser::getAccount, account).one();
    }

    /**
     * 新增用户，校验账号唯一并对密码加密
     */
    SysUser save(UserSaveDTO dto);

    /**
     * 删除用户，同时清理用户角色关联
     */
    void remove(String id);

    /**
     * 更新用户信息
     */
    SysUser update(UserUpdateDTO dto);

    /**
     * 分页查询用户
     */
    CommonPage<UserPageVO> page(UserPageDTO dto);

    /**
     * 查询用户详情
     */
    UserDetailVO getDetail(String id);

    /**
     * 根据账号查询认证信息（含角色和权限），供认证服务登录使用
     */
    UserAuthDTO getAuthUserByAccount(String account);

    /**
     * 查询用户拥有的指定类型权限，type 为空时查询全部类型
     */
    List<SysPermission> listUserPermissions(String userId, String type);

    /**
     * 查询当前登录用户信息
     */
    UserInfoVO getCurrentUserInfo();

    /**
     * 修改当前登录用户密码
     */
    void changePassword(UserChangePasswordDTO dto);

    /**
     * 管理员重置指定用户密码
     */
    void resetPassword(UserResetPasswordDTO dto);
}
