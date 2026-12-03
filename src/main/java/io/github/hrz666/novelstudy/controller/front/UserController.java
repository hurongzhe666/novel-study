package io.github.hrz666.novelstudy.controller.front;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.github.hrz666.novelstudy.core.auth.UserHolder;
import io.github.hrz666.novelstudy.core.common.constant.CommonConsts;
import io.github.hrz666.novelstudy.core.common.req.PageReqDto;
import io.github.hrz666.novelstudy.core.common.resp.PageRespDto;
import io.github.hrz666.novelstudy.core.common.resp.RestResp;
import io.github.hrz666.novelstudy.core.constant.ApiRouterConsts;
import io.github.hrz666.novelstudy.core.constant.DatabaseConsts;
import io.github.hrz666.novelstudy.core.constant.SystemConfigConsts;
import io.github.hrz666.novelstudy.dao.entity.BookComment;
import io.github.hrz666.novelstudy.dao.entity.UserBookshelf;
import io.github.hrz666.novelstudy.dao.mapper.UserBookshelfMapper;
import io.github.hrz666.novelstudy.dto.UserInfoDto;
import io.github.hrz666.novelstudy.dto.req.UserCommentReqDto;
import io.github.hrz666.novelstudy.dto.req.UserInfoUptReqDto;
import io.github.hrz666.novelstudy.dto.req.UserLoginReqDto;
import io.github.hrz666.novelstudy.dto.req.UserRegisterReqDto;
import io.github.hrz666.novelstudy.dto.resp.*;
import io.github.hrz666.novelstudy.service.BookService;
import io.github.hrz666.novelstudy.service.UserService;
import io.github.hrz666.novelstudy.service.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Tag(name = "UserController", description = "前台门户-会员模块")
@SecurityRequirement(name = SystemConfigConsts.HTTP_AUTH_HEADER_NAME) //在 Swagger 接口文档页面上加一把“小锁”图标，告诉文档读者“这个接口要带 token 才能调”
@RestController
@RequestMapping(ApiRouterConsts.API_FRONT_USER_URL_PREFIX)
@RequiredArgsConstructor
@Slf4j
public class UserController {


    private final UserService userService;
    private final UserBookshelfMapper userBookshelfMapper;
    private final BookService bookService;


    /**
     * 用户注册
     * @param userRegisterReqDto
     * @return
     */
    @Operation(summary = "用户注册接口")
    @PostMapping("register") //@Valid 让 DTO 字段上写好的校验规则真正生效。
    public RestResp<UserRegisterRespDto> register(@Valid @RequestBody UserRegisterReqDto userRegisterReqDto){
        log.info("用户注册: {}", userRegisterReqDto);
        return userService.register(userRegisterReqDto);
    }

    /**
     * 用户登录
     * @param userLoginReqDto
     * @return
     */
    @Operation(summary = "用户登录接口")
    @PostMapping("login")
    public RestResp<UserLoginRespDto> login(@Valid @RequestBody UserLoginReqDto userLoginReqDto){
        log.info("用户登录: {}", userLoginReqDto);
        return userService.login(userLoginReqDto);
    }

    /**
     * 获取用户信息
     * @return
     */
    @Operation(summary = "获取用户信息接口")
    @GetMapping
    public RestResp<UserInfoRespDto> getUserInfo() {
        return userService.getUserInfo(UserHolder.getUserId());
    }

    /**
     * 更新用户信息
     * @param userInfoUptReqDto
     * @return
     */
    @Operation(summary = "更新用户信息接口")
    @PutMapping
    public RestResp<Void> updateUserInfo(@Valid @RequestBody UserInfoUptReqDto userInfoUptReqDto){
        userInfoUptReqDto.setUserId(UserHolder.getUserId());
        return userService.updateUserInfo(userInfoUptReqDto);
    }

    /**
     * 提交反馈
     * @param content
     * @return
     */
    @Operation(summary = "提交反馈接口")
    @PostMapping("feedback")
    public RestResp<Void> submitFeedback(@RequestBody String content){
        Long userId = UserHolder.getUserId();
        return userService.saveFeedback(content,userId);
    }

    /**
     * 删除反馈
     * @param id
     * @return
     */
    @Operation(summary="删除反馈接口")
    @DeleteMapping("feedback/{id}")
    public RestResp<Void> deleteFeedback(@PathVariable Long id){
        Long userId=UserHolder.getUserId();
        return userService.deleteFeedback(id,userId);
    }

    /**
     * 查询书架状态接口 0-不在书架 1-已在书架
     */
    @Operation(summary = "查询书架状态接口")
    @GetMapping("bookshelf_status")
    public RestResp<Integer> getBookshelfStatus(@Parameter(description = "小说ID")@RequestBody Long bookId) {
        return userService.getBookshelfStatus(UserHolder.getUserId(), bookId);
    }

    /**
     * 提交评论
     * @param userCommentReqDto
     * @return
     */
    @Operation(summary = "提交评论接口")
    @PostMapping("comment")
    public RestResp<Void> comment(@Valid @RequestBody UserCommentReqDto userCommentReqDto){
        // 用户身份必须以后端登录态为准，不能信任前端传的 userId（防伪造）
        userCommentReqDto.setUserId(UserHolder.getUserId());
        return userService.saveComment(userCommentReqDto);
    }

    /**
     * 更新评论
     * @param id
     * @return
     */
    @Operation(summary = "更新评论接口")
    @PutMapping("comment/{id}")
    public RestResp<Void> updateComment(@PathVariable Long id,@RequestBody String content){
        Long userId=UserHolder.getUserId();
        return userService.updateComment(userId,id,content);
    }

    /**
     * 删除评论
     * @param id
     * @return
     */
    @Operation(summary = "删除评论接口")
    @DeleteMapping("comment/{id}")
    public RestResp<Void> deleteComment(@PathVariable Long id){
        Long userId=UserHolder.getUserId();
        return userService.deleteComment(userId,id);
    }

    /**
     * 分页查询评论
     */
    @Operation(summary = "查询个人所有评论列表接口")
    @GetMapping("comments")
    public RestResp<PageRespDto<UserCommentRespDto>> listComments(PageReqDto pageReqDto) {
        return bookService.listComments(UserHolder.getUserId(), pageReqDto);
    }

}
