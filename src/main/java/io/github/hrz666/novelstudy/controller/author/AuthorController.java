package io.github.hrz666.novelstudy.controller.author;


import io.github.hrz666.novelstudy.core.auth.UserHolder;
import io.github.hrz666.novelstudy.core.common.resp.RestResp;
import io.github.hrz666.novelstudy.core.constant.ApiRouterConsts;
import io.github.hrz666.novelstudy.dto.req.AuthorRegisterReqDto;
import io.github.hrz666.novelstudy.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRouterConsts.API_AUTHOR_URL_PREFIX)
@Slf4j
@RequiredArgsConstructor
@Tag(name = "AuthorController", description = "前端作家接口")
public class AuthorController {

    private final AuthorService authorService;

    /**
     * 注册
     * @param authorRegisterReqDto
     * @return
     */
    @PostMapping("register")
    @Operation(summary = "作家登录注册接口")
    public RestResp<Void> register(@Valid @RequestBody AuthorRegisterReqDto authorRegisterReqDto){
        authorRegisterReqDto.setUserId(UserHolder.getUserId());
        return authorService.register(authorRegisterReqDto);
    }

    @GetMapping("status")
    @Operation(summary = "获取作家状态接口")
    public RestResp<Integer> getStatus(){
        return authorService.getStatus(UserHolder.getUserId());
    }
}
