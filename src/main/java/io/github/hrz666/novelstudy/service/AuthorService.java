package io.github.hrz666.novelstudy.service;


import io.github.hrz666.novelstudy.core.common.resp.RestResp;
import io.github.hrz666.novelstudy.dto.req.AuthorRegisterReqDto;
import io.github.hrz666.novelstudy.dto.req.BookAddReqDto;
import jakarta.validation.Valid;

public interface AuthorService {

    /**
     * 注册
     * @param authorRegisterReqDto
     * @return
     */
    RestResp<Void> register(AuthorRegisterReqDto authorRegisterReqDto);

    /**
     * 获取作家状态
     * @param userId
     * @return
     */
    RestResp<Integer> getStatus(Long userId);

}
