package io.github.hrz666.novelstudy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.hrz666.novelstudy.core.auth.UserHolder;
import io.github.hrz666.novelstudy.core.common.constant.ErrorCodeEnum;
import io.github.hrz666.novelstudy.core.common.exception.BusinessException;
import io.github.hrz666.novelstudy.core.common.req.PageReqDto;
import io.github.hrz666.novelstudy.core.common.resp.PageRespDto;
import io.github.hrz666.novelstudy.core.common.resp.RestResp;
import io.github.hrz666.novelstudy.core.constant.DatabaseConsts;
import io.github.hrz666.novelstudy.dao.entity.*;
import io.github.hrz666.novelstudy.dao.mapper.BookChapterMapper;
import io.github.hrz666.novelstudy.dao.mapper.BookCommentMapper;
import io.github.hrz666.novelstudy.dao.mapper.BookInfoMapper;
import io.github.hrz666.novelstudy.dto.resp.*;
import io.github.hrz666.novelstudy.manager.cache.*;
import io.github.hrz666.novelstudy.manager.dao.UserDaoManager;
import io.github.hrz666.novelstudy.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookServiceImpl implements BookService {
    private final BookCategoryCacheManager bookCategoryCacheManager;
    private final BookInfoCacheManager bookInfoCacheManager;
    private final BookInfoMapper bookInfoMapper;
    private final BookChapterCacheManager bookChapterCacheManager;
    private final BookContentCacheManager bookContentCacheManager;
    private final BookChapterMapper bookChapterMapper;
    private final BookRankCacheManager bookRankCacheManager;
    private final BookCommentMapper bookCommentMapper;
    private final UserDaoManager userDaoManager;


    // 推荐小说数量
    private static final Integer REC_BOOK_COUNT = 4;

    /**
     * 小说分类列表查询接口
     */
    @Override
    public RestResp<List<BookCategoryRespDto>> listCategory(Integer workDirection) {
        return RestResp.ok(bookCategoryCacheManager.listCategory(workDirection));
    }

    /**
     * 小说信息查询接口
     */
    @Override
    public RestResp<BookInfoRespDto> getBookById(Long bookId) {
        return RestResp.ok(bookInfoCacheManager.getBookInfo(bookId));
    }

    /**
     * 小说访问次数统计接口
     */
    @Override
    public RestResp<Void> addVisitCount(Long bookId) {
        bookInfoMapper.addVisitCount(bookId);
        return RestResp.ok();
    }

    /**
     * 最后一章信息查询接口
     */
    @Override
    public RestResp<BookChapterAboutRespDto> getLastChapterAbout(Long bookId) {
        //先根据传进来的id查询到小说信息
        BookInfoRespDto bookInfo = bookInfoCacheManager.getBookInfo(bookId);

        //再根据小说信息查询到最新一章信息
        BookChapterRespDto bookChapterRespDto = bookChapterCacheManager.getChapter(bookInfo.getLastChapterId());

        //获取到章节内容
        String content = bookContentCacheManager.getBookContent(bookChapterRespDto.getId());

        // 查询章节总数
        QueryWrapper<BookChapter> chapterQueryWrapper = new QueryWrapper<>();
        chapterQueryWrapper.eq(DatabaseConsts.BookChapterTable.COLUMN_BOOK_ID, bookId);
        Long chapterTotal = bookChapterMapper.selectCount(chapterQueryWrapper);


        return RestResp.ok(BookChapterAboutRespDto.builder()
                .chapterInfo(bookChapterRespDto)
                .chapterTotal(chapterTotal)
                .contentSummary(content.substring(0, 30))
                .build());
    }

    /**
     * 推荐小说列表查询接口
     */
    @Override
    public RestResp<List<BookInfoRespDto>> listRecBooks(Long bookId)
            throws NoSuchAlgorithmException {
        //通过小说id查询出小说信息,获取小说类别
        Long categoryId = bookInfoCacheManager.getBookInfo(bookId).getCategoryId();
        //通过小说类别查询出该类别下最新更新的500本小说的id
        List<Long> lastUpdateIdList = bookInfoCacheManager.getLastUpdateIdList(categoryId);

        // 检查列表是否为空或不足
        if (CollectionUtils.isEmpty(lastUpdateIdList)) {
            return RestResp.ok(Collections.emptyList());
        }

        // 排除当前书籍，同时确保有足够的推荐书籍用于展示
        List<Long> candidateIdList = lastUpdateIdList.stream()
                .filter(id -> !Objects.equals(id, bookId))
                .toList();

        if (candidateIdList.isEmpty()) {
            return RestResp.ok(Collections.emptyList());
        }

        // 确定实际推荐的书籍数量最大为4，最小为现有数量
        int actualRecCount = Math.min(REC_BOOK_COUNT, candidateIdList.size());

        // 随机推荐4本小说，反复随机抽下标，抽到没抽过的就取那本书，抽够 4 本就停。
        List<BookInfoRespDto> respDtoList = new ArrayList<>();  // 最终要返回的结果（挑中的书）
        Set<Integer> recIdIndexSet = new HashSet<>();  // 记录已抽中的下标
        Random rand = SecureRandom.getInstanceStrong();  // 随机数生成器

        // 使用 Set 提高查找效率，同时修复bug防止无限循环
        while (respDtoList.size() < actualRecCount && recIdIndexSet.size() < candidateIdList.size()) {
            // 随机抽取一个下标
            int recIdIndex = rand.nextInt(candidateIdList.size());
            // 判断是否出现过，没有出现过则添加到结果列表中
            if (!recIdIndexSet.contains(recIdIndex)) {
                // 添加到已抽中下标集合中
                recIdIndexSet.add(recIdIndex);
                // 获取抽中的小说id
                Long recBookId = candidateIdList.get(recIdIndex);
                // 获取抽中的小说信息
                BookInfoRespDto bookInfo = bookInfoCacheManager.getBookInfo(recBookId);
                // 添加到结果列表中
                respDtoList.add(bookInfo);
            }
        }

        return RestResp.ok(respDtoList);
    }

    /**
     * 小说章节列表查询接口
     */
    @Override
    public RestResp<List<BookChapterRespDto>> listChapters(Long bookId) {
        //根据传入的小说id查询出章节列表并且按照章节编号排序
        QueryWrapper<BookChapter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(DatabaseConsts.BookChapterTable.COLUMN_BOOK_ID, bookId)
                .orderByAsc(DatabaseConsts.BookChapterTable.COLUMN_CHAPTER_NUM);

        return RestResp.ok(bookChapterMapper.selectList(queryWrapper).stream()
                .map(v -> BookChapterRespDto.builder()
                        .id(v.getId())
                        .chapterName(v.getChapterName())
                        .isVip(v.getIsVip())
                        .build()).toList());
    }

    /**
     * 小说章节内容查询接口
     */
    @Override
    public RestResp<BookContentAboutRespDto> getBookContentAbout(Long chapterId) {
        log.debug("userId:{}", UserHolder.getUserId());
        // 查询章节信息
        BookChapterRespDto bookChapter = bookChapterCacheManager.getChapter(chapterId);

        /* VIP 章节需要校验当前用户是否已购买该章节，未登录或未购买均不允许查看章节内容
        if (Objects.equals(bookChapter.getIsVip(), DatabaseConsts.BookChapterTable.VIP_CHAPTER_YES)) {
            Long userId = UserHolder.getUserId();
            if (Objects.isNull(userId) || !hasPurchasedChapter(userId, chapterId)) {
                throw new BusinessException(ErrorCodeEnum.USER_UN_AUTH);
            }
        }

         */

        // 查询章节内容
        String content = bookContentCacheManager.getBookContent(chapterId);

        // 查询小说信息
        BookInfoRespDto bookInfo = bookInfoCacheManager.getBookInfo(bookChapter.getBookId());

        // 组装数据并返回
        return RestResp.ok(BookContentAboutRespDto.builder()
                .bookInfo(bookInfo)
                .chapterInfo(bookChapter)
                .bookContent(content)
                .build());
    }

    @Override
    public RestResp<Long> getPreChapterId(Long chapterId) {
        // 查询小说ID 和 章节号
        BookChapterRespDto chapter = bookChapterCacheManager.getChapter(chapterId);
        Long bookId = chapter.getBookId();
        Integer chapterNum = chapter.getChapterNum();

        // 查询上一章信息并返回章节ID
        QueryWrapper<BookChapter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(DatabaseConsts.BookChapterTable.COLUMN_BOOK_ID, bookId)
                .lt(DatabaseConsts.BookChapterTable.COLUMN_CHAPTER_NUM, chapterNum)
                .orderByDesc(DatabaseConsts.BookChapterTable.COLUMN_CHAPTER_NUM)
                .last(DatabaseConsts.SqlEnum.LIMIT_1.getSql());
        return RestResp.ok(
                Optional.ofNullable(bookChapterMapper.selectOne(queryWrapper))
                        .map(BookChapter::getId)
                        .orElse(null)
        );
    }

    @Override
    public RestResp<Long> getNextChapterId(Long chapterId) {
        // 查询小说ID 和 章节号
        BookChapterRespDto chapter = bookChapterCacheManager.getChapter(chapterId);
        Long bookId = chapter.getBookId();
        Integer chapterNum = chapter.getChapterNum();

        // 查询下一章信息并返回章节ID
        QueryWrapper<BookChapter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(DatabaseConsts.BookChapterTable.COLUMN_BOOK_ID, bookId)
                .gt(DatabaseConsts.BookChapterTable.COLUMN_CHAPTER_NUM, chapterNum)
                .orderByAsc(DatabaseConsts.BookChapterTable.COLUMN_CHAPTER_NUM)
                .last(DatabaseConsts.SqlEnum.LIMIT_1.getSql());
        return RestResp.ok(
                Optional.ofNullable(bookChapterMapper.selectOne(queryWrapper))
                        .map(BookChapter::getId)
                        .orElse(null)
        );
    }

    /**
     * 获取访问量排行榜小说列表查询接口
     */
    @Override
    public RestResp<List<BookRankRespDto>> listVisitRankBooks() {
        return RestResp.ok(bookRankCacheManager.listVisitRankBooks());
    }

    /**
     * 获取最新上传排行榜小说列表查询接口
     */
    @Override
    public RestResp<List<BookRankRespDto>> listNewestRankBooks() {
        return RestResp.ok(bookRankCacheManager.listNewestRankBooks());
    }

    /**
     * 获取最新上传排行榜小说列表查询接口
     */
    @Override
    public RestResp<List<BookRankRespDto>> listUpdateRankBooks() {
        return RestResp.ok(bookRankCacheManager.listUpdateRankBooks());
    }

    /**
     * 获取用户评论列表查询接口
     */
    @Override
    public RestResp<PageRespDto<UserCommentRespDto>> listComments(Long userId, PageReqDto pageReqDto) {
        //设置好分页参数
        IPage<BookComment> page = new Page<>();
        page.setCurrent(pageReqDto.getPageNum());
        page.setSize(pageReqDto.getPageSize());

        //查询此用户所有评论列表
        QueryWrapper<BookComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(DatabaseConsts.BookCommentTable.COLUMN_USER_ID, userId)
                .orderByDesc(DatabaseConsts.CommonColumnEnum.UPDATE_TIME.getName());
        IPage<BookComment> bookCommentPage = bookCommentMapper.selectPage(page, queryWrapper);
        List<BookComment> comments = bookCommentPage.getRecords();


        List<UserCommentRespDto> commentRespDtoList = Collections.emptyList();

        if (!CollectionUtils.isEmpty(comments)) {
            List<Long> bookIds = comments.stream()
                    .map(BookComment::getBookId)
                    .toList();

            QueryWrapper<BookInfo> bookInfoQueryWrapper = new QueryWrapper<>();
            bookInfoQueryWrapper.in(DatabaseConsts.CommonColumnEnum.ID.getName(), bookIds);
            Map<Long, BookInfo> bookInfoMap = bookInfoMapper.selectList(bookInfoQueryWrapper)
                    .stream()
                    // 使用 Function.identity() 作为值的映射函数，意思是值就是流传入的值自己
                    .collect(Collectors.toMap(BookInfo::getId, Function.identity()));

            commentRespDtoList = comments.stream()
                    .map(v -> {
                BookInfo bookInfo = bookInfoMap.get(v.getBookId());
                return UserCommentRespDto.builder()
                        .commentContent(v.getCommentContent())
                        .commentBook(bookInfo != null ? bookInfo.getBookName() : null)
                        .commentBookPic(bookInfo != null ? bookInfo.getPicUrl() : null)
                        .commentTime(v.getCreateTime())
                        .build();
            }).toList();
        }
        return RestResp.ok(PageRespDto.of(pageReqDto.getPageNum(), pageReqDto.getPageSize(),
                page.getTotal(), commentRespDtoList));
    }

    /**
     * 获取最新评论列表查询接口
     */
    @Override
    public RestResp<BookCommentRespDto> listNewestComments(Long bookId) {
        // 查询评论总数
        QueryWrapper<BookComment> commentCountQueryWrapper = new QueryWrapper<>();
        commentCountQueryWrapper.eq(DatabaseConsts.BookCommentTable.COLUMN_BOOK_ID, bookId);
        Long commentTotal = bookCommentMapper.selectCount(commentCountQueryWrapper);
        BookCommentRespDto bookCommentRespDto = BookCommentRespDto.builder()
                .commentTotal(commentTotal).build();
        if (commentTotal > 0) {

            // 查询最新的评论列表
            QueryWrapper<BookComment> commentQueryWrapper = new QueryWrapper<>();
            commentQueryWrapper.eq(DatabaseConsts.BookCommentTable.COLUMN_BOOK_ID, bookId)
                    .orderByDesc(DatabaseConsts.CommonColumnEnum.CREATE_TIME.getName())
                    .last(DatabaseConsts.SqlEnum.LIMIT_5.getSql());
            List<BookComment> bookComments = bookCommentMapper.selectList(commentQueryWrapper);

            // 查询评论用户信息，并设置需要返回的评论用户名
            List<Long> userIds = bookComments.stream()
                    .map(BookComment::getUserId)
                    .toList();

            List<UserInfo> userInfos = userDaoManager.listUsers(userIds);
            Map<Long, UserInfo> userInfoMap = userInfos
                    .stream()
                    .collect(Collectors.toMap(UserInfo::getId, Function.identity()));

            List<BookCommentRespDto.CommentInfo> commentInfos = bookComments
                    .stream()
                    .map(v -> BookCommentRespDto.CommentInfo.builder()
                            .id(v.getId())
                            .commentUserId(v.getUserId())
                            .commentUser(userInfoMap.get(v.getUserId()).getUsername())
                            .commentUserPhoto(userInfoMap.get(v.getUserId()).getUserPhoto())
                            .commentContent(v.getCommentContent())
                            .commentTime(v.getCreateTime()).build()).toList();
            bookCommentRespDto.setComments(commentInfos);
        } else {
            //这本书一条评论都没有时，给 DTO 的 comments 字段显式塞一个空列表
            bookCommentRespDto.setComments(Collections.emptyList());
        }
        return RestResp.ok(bookCommentRespDto);
    }
}
