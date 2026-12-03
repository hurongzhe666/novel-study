package io.github.hrz666.novelstudy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.github.hrz666.novelstudy.core.common.resp.RestResp;
import io.github.hrz666.novelstudy.dao.entity.UserInfo;
import io.github.hrz666.novelstudy.dto.req.UserCommentReqDto;
import io.github.hrz666.novelstudy.dto.req.UserInfoUptReqDto;
import io.github.hrz666.novelstudy.dto.req.UserLoginReqDto;
import io.github.hrz666.novelstudy.dto.req.UserRegisterReqDto;
import io.github.hrz666.novelstudy.dto.resp.UserInfoRespDto;
import io.github.hrz666.novelstudy.dto.resp.UserLoginRespDto;
import io.github.hrz666.novelstudy.dto.resp.UserRegisterRespDto;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;


public interface UserService {

    /**
     * 用户登录
     *
     * @param userLoginReqDto
     * @return
     */
    RestResp<UserLoginRespDto> login(UserLoginReqDto userLoginReqDto);

    /**
     * 用户注册
     *
     * @param userRegisterReqDto
     * @return
     */
    RestResp<UserRegisterRespDto> register(UserRegisterReqDto userRegisterReqDto);

    /**
     * 获取用户信息
     *
     * @return
     */
    RestResp<UserInfoRespDto> getUserInfo(Long userId);

    /**
     * 更新用户信息
     *
     * @param userInfoUptReqDto
     * @return
     */
    RestResp<Void> updateUserInfo(@Valid UserInfoUptReqDto userInfoUptReqDto);

    /**
     * 提交反馈
     *
     * @param content
     * @return
     */
    RestResp<Void> saveFeedback(String content, Long userId);

    /**
     * 删除反馈
     *
     * @param id
     * @return
     */
    RestResp<Void> deleteFeedback(Long id, Long userId);

    /**
     * 获取书架状态
     *
     * @param userId
     * @param bookId
     * @return
     */
    RestResp<Integer> getBookshelfStatus(Long userId, Long bookId);

    /**
     * 保存评论
     *
     * @param userCommentReqDto
     * @return
     */
    RestResp<Void> saveComment(@Valid UserCommentReqDto userCommentReqDto);

    /**
     * 更新评论
     *
     * @param id
     * @param content
     * @return
     */
    RestResp<Void> updateComment(Long userId,Long id, String content);

    /**
     * 删除评论
     *
     * @param id
     * @return
     */
    RestResp<Void> deleteComment(Long userId, Long id);
}
