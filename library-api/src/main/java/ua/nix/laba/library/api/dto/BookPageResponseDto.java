package ua.nix.laba.library.api.dto;

import ua.nix.laba.library.api.entity.Book;

import java.util.List;

public class BookPageResponseDto {
    private List<Book> books;
    private String nextPageToken;
    private int pageSize;
    private boolean hasMore;

    public BookPageResponseDto() {
    }

    public BookPageResponseDto(List<Book> books, String nextPageToken, int pageSize, boolean hasMore) {
        this.books = books;
        this.nextPageToken = nextPageToken;
        this.pageSize = pageSize;
        this.hasMore = hasMore;
    }

    public List<Book> getBooks() {
        return books;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }

    public String getNextPageToken() {
        return nextPageToken;
    }

    public void setNextPageToken(String nextPageToken) {
        this.nextPageToken = nextPageToken;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }
}
