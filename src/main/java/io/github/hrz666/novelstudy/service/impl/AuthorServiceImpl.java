package io.github.hrz666.novelstudy.service.impl;

import io.github.hrz666.novelstudy.core.common.resp.RestResp;

import io.github.hrz666.novelstudy.dao.entity.AuthorInfo;
import io.github.hrz666.novelstudy.dao.mapper.AuthorInfoMapper;
import io.github.hrz666.novelstudy.dto.AuthorInfoDto;
import io.github.hrz666.novelstudy.dto.req.AuthorRegisterReqDto;
import io.github.hrz666.novelstudy.manager.cache.AuthorInfoCacheManager;
import io.github.hrz666.novelstudy.service.AuthorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ObjectInputStream;
import java.time.LocalDateTime;
import java.util.Objects;

@RequiredArgsConstructor
@Service
@Slf4j
public class AuthorServiceImpl implements AuthorService {

    private final AuthorInfoCacheManager authorInfoCacheManager;
    private final AuthorInfoMapper authorInfoMapper;


    @Override
    public RestResp<Void> register(AuthorRegisterReqDto authorRegisterReqDto) {
        // 先判断此用户是不是作家身份
        AuthorInfoDto author = authorInfoCacheManager.getAuthor(authorRegisterReqDto.getUserId());
        //若是作家直接返回
        if (!Objects.isNull(author)) {
            return RestResp.ok();
        }
        //若不是作家则保存作家信息
        AuthorInfo authorInfo = new AuthorInfo();
        authorInfo.setUserId(authorRegisterReqDto.getUserId());
        authorInfo.setChatAccount(authorRegisterReqDto.getChatAccount());
        authorInfo.setEmail(authorRegisterReqDto.getEmail());
        authorInfo.setInviteCode("0");
        authorInfo.setTelPhone(authorRegisterReqDto.getTelPhone());
        authorInfo.setPenName(authorRegisterReqDto.getPenName());
        authorInfo.setWorkDirection(authorRegisterReqDto.getWorkDirection());
        authorInfo.setCreateTime(LocalDateTime.now());
        authorInfo.setUpdateTime(LocalDateTime.now());
        authorInfoMapper.insert(authorInfo);

        //清除作家缓存
        authorInfoCacheManager.evictAuthorCache();
        return RestResp.ok();
    }

    /**
     * 获取作家状态
     * @param userId
     * @return
     */
    @Override
    public RestResp<Integer> getStatus(Long userId) {
        AuthorInfoDto author = authorInfoCacheManager.getAuthor(userId);
        // 若不是作家则返回NULL，否则返回作家状态
        return Objects.isNull(author) ? RestResp.ok(null) : RestResp.ok(author.getStatus());
    }

}
