package io.github.hrz666.novelstudy.controller.author;


import io.github.hrz666.novelstudy.core.auth.UserHolder;
import io.github.hrz666.novelstudy.core.common.req.PageReqDto;
import io.github.hrz666.novelstudy.core.common.resp.PageRespDto;
import io.github.hrz666.novelstudy.core.common.resp.RestResp;
import io.github.hrz666.novelstudy.core.constant.ApiRouterConsts;
import io.github.hrz666.novelstudy.dto.req.AuthorRegisterReqDto;
import io.github.hrz666.novelstudy.dto.req.BookAddReqDto;
import io.github.hrz666.novelstudy.dto.req.ChapterAddReqDto;
import io.github.hrz666.novelstudy.dto.req.ChapterUpdateReqDto;
import io.github.hrz666.novelstudy.dto.resp.BookChapterRespDto;
import io.github.hrz666.novelstudy.dto.resp.BookInfoRespDto;
import io.github.hrz666.novelstudy.dto.resp.ChapterContentRespDto;
import io.github.hrz666.novelstudy.service.AuthorService;
import io.github.hrz666.novelstudy.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRouterConsts.API_AUTHOR_URL_PREFIX)
@Slf4j
@RequiredArgsConstructor
@Tag(name = "AuthorController", description = "前端作家接口")
public class AuthorController {

    private final AuthorService authorService;
    private final BookService bookService;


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

    @PostMapping("book")
    @Operation(summary = "作家发布小说接口")
    public RestResp<Void> publishBook(@Valid @RequestBody BookAddReqDto bookAddReqDto){
        return bookService.saveBook(bookAddReqDto);
    }

    @GetMapping("books")
    @Operation(summary = "作者小说列表查询接口")
    public RestResp<PageRespDto<BookInfoRespDto>> listBooks(@ParameterObject PageReqDto pageReqDto){
        return bookService.listAuthorBooks(pageReqDto);
    }

    /**
     * 小说章节发布接口
     */
    @Operation(summary = "小说章节发布接口")
    @PostMapping("book/chapter/{bookId}")
    public RestResp<Void> publishBookChapter(@Parameter(description = "小说ID") @PathVariable("bookId") Long bookId,
            @Valid @RequestBody ChapterAddReqDto dto) {

        dto.setBookId(bookId);
        return bookService.saveBookChapter(dto);
    }

    /**
     * 小说章节列表查询接口
     */
    @GetMapping("book/chapters/{bookId}")
    @Operation(summary = "小说章节列表查询接口")
    public RestResp<PageRespDto<BookChapterRespDto>> listBookChapters(@Parameter(description = "小说ID") @PathVariable("bookId") Long bookId,
            @ParameterObject PageReqDto pageReqDto) {
        return bookService.listBookChapters(bookId,pageReqDto);
    }

    /**
     * 小说章节内容查询接口
     */
    @GetMapping("book/chapter/{chapterId}")
    @Operation(summary = "小说章节内容查询接口") //小说发布修改页回显
    public RestResp<ChapterContentRespDto> getBookChapter(@PathVariable Long chapterId){
        return bookService.getBookChapter(chapterId);
    }

    /**
     * 小说章节内容更新接口
     */
    @PutMapping("book/chapter/{chapterId}")
    @Operation(summary = "小说章节内容更新接口")
    public RestResp<Void> updateBookChapter(@PathVariable Long chapterId, @Valid @RequestBody ChapterUpdateReqDto dto){
        return bookService.updateBookChapter(chapterId, dto);
    }

    /**
     * 小说章节删除接口
     */
    @DeleteMapping("book/chapter/{chapterId}")
    @Operation(summary = "小说章节删除接口")
    public RestResp<Void> deleteBookChapter(@PathVariable Long chapterId){
        return bookService.deleteBookChapter(chapterId);
    }
}


