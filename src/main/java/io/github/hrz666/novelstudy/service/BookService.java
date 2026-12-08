package io.github.hrz666.novelstudy.service;


import io.github.hrz666.novelstudy.core.common.req.PageReqDto;
import io.github.hrz666.novelstudy.core.common.resp.PageRespDto;
import io.github.hrz666.novelstudy.core.common.resp.RestResp;
import io.github.hrz666.novelstudy.dto.req.BookAddReqDto;
import io.github.hrz666.novelstudy.dto.req.ChapterAddReqDto;
import io.github.hrz666.novelstudy.dto.req.ChapterUpdateReqDto;
import io.github.hrz666.novelstudy.dto.resp.*;
import jakarta.validation.Valid;

import java.security.NoSuchAlgorithmException;
import java.util.List;

public interface BookService {
    /**
     * 小说分类列表查询接口
     */
    RestResp<List<BookCategoryRespDto>> listCategory(Integer workDirection);

    /**
     * 小说信息查询接口
     */
    RestResp<BookInfoRespDto> getBookById(Long bookId);

    /**
     * 小说访问次数统计接口
     */
    RestResp<Void> addVisitCount(Long bookId);

    /**
     * 最后一章信息查询接口
     */
    RestResp<BookChapterAboutRespDto> getLastChapterAbout(Long bookId);

    /**
     * 推荐小说列表查询接口
     */
    RestResp<List<BookInfoRespDto>> listRecBooks(Long bookId) throws NoSuchAlgorithmException;

    /**
     * 小说章节列表查询接口
     */
    RestResp<List<BookChapterRespDto>> listChapters(Long bookId);

    /**
     * 小说内容查询接口
     */
    RestResp<BookContentAboutRespDto> getBookContentAbout(Long chapterId);


    /**
     * 获取上一章ID
     */
    RestResp<Long> getPreChapterId(Long chapterId);

    /**
     * 获取下一章ID
     */
    RestResp<Long> getNextChapterId(Long chapterId);

    /**
     * 获取小说访问排名列表
     */
    RestResp<List<BookRankRespDto>> listVisitRankBooks();


    /**
     * 获取小说最新上传列表
     */
    RestResp<List<BookRankRespDto>> listNewestRankBooks();


    /**
     * 获取小说更新排名列表
     */
    RestResp<List<BookRankRespDto>> listUpdateRankBooks();

    /**
     * 获取小说评论列表
     */
    RestResp<PageRespDto<UserCommentRespDto>> listComments(Long userId, PageReqDto pageReqDto);


    /**
     * 获取小说最新评论
     */
    RestResp<BookCommentRespDto> listNewestComments(Long bookId);

    /**
     * 保存小说信息,发布小说
     */
    RestResp<Void> saveBook(@Valid BookAddReqDto bookAddReqDto);

    /**
     * 获取作者小说列表
     */
    RestResp<PageRespDto<BookInfoRespDto>> listAuthorBooks(PageReqDto pageReqDto);

    /**
     * 保存小说章节信息,发布章节
     */
    RestResp<Void> saveBookChapter(@Valid ChapterAddReqDto dto);

    /**
     * 获取小说章节列表
     */
    RestResp<PageRespDto<BookChapterRespDto>> listBookChapters(Long bookId, PageReqDto pageReqDto);

    /**
     * 获取小说章节内容
     */
    RestResp<ChapterContentRespDto> getBookChapter(Long chapterId);

    /**
     * 修改小说章节信息
     */
    RestResp<Void> updateBookChapter(Long chapterId, @Valid ChapterUpdateReqDto dto);

    /**
     * 删除小说章节
     */
    RestResp<Void> deleteBookChapter(Long chapterId);
}
