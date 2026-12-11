package com.demo.junit;

import com.demo.model.Book;
import com.demo.repository.DataStore;
import com.demo.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bookService = new BookService();
    }

    @Test
    @DisplayName("TC_JU_07: Them sach moi thanh cong, chuan hoa ma viet hoa va bien copies=0")
    void testCreateBookSuccess() {
        Book book = bookService.create("bk-009", "Clean Architecture", 25_000, 0, "Software");
        assertNotNull(book);
        assertEquals("BK-009", book.getCode());
        assertEquals(0, book.getCopies());
    }

    @ParameterizedTest
    @CsvSource({
            "AB, Clean Code, 20000, 5, Software",
            "BK-010, A, 20000, 5, Software",
            "BK-011, Clean Code, 0, 5, Software",
            "BK-012, Clean Code, 1000001, 5, Software",
            "BK-013, Clean Code, 20000, -1, Software",
            "BK-014, Clean Code, 20000, 1001, Software",
            "BK-015, Clean Code, 20000, 5, X",
            "BK-001, Trung Ma, 20000, 5, Software"
    })
    @DisplayName("TC_JU_08: Them sach that bai khi vi pham gia tri bien hoac trung ma")
    void testCreateBookInvalid(String code, String title, double price, int copies, String category) {
        assertThrows(IllegalArgumentException.class,
                () -> bookService.create(code, title, price, copies, category));
    }

    @Test
    @DisplayName("TC_JU_09: Cap nhat sach thanh cong va nem loi khi ID khong ton tai")
    void testUpdateBook() {
        Book updated = bookService.update(1, "BK-001", "Clean Code Updated", 30_000, 10, "Programming");
        assertEquals("Clean Code Updated", updated.getTitle());

        assertThrows(IllegalArgumentException.class,
                () -> bookService.update(9999, "BK-999", "Khong Ton Tai", 10_000, 1, "Tech"));
    }

    @Test
    @DisplayName("TC_JU_10: Tim kiem sach khong phan biet hoa thuong va xoa sach")
    void testSearchAndDeleteBook() {
        assertEquals(5, bookService.search("").size());

        List<Book> found = bookService.search("bk-001");
        assertEquals(1, found.size());
        assertEquals("BK-001", found.get(0).getCode());

        bookService.delete(found.get(0).getId());
        assertNull(bookService.findById(found.get(0).getId()));
    }
}
