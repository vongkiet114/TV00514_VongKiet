package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.BookServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class BookServletTestNG {

    private BookServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new BookServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_08: BookServlet.doGet khi chua dang nhap redirect /login")
    public void testDoGetUnauthenticated() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: BookServlet.doPost khi chua dang nhap phai redirect /login (BR-BOOK-01)")
    public void testDoPostUnauthenticated() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("code")).thenReturn("BK-099");
        when(req.getParameter("title")).thenReturn("Sach Chua Login");
        when(req.getParameter("price")).thenReturn("20000");
        when(req.getParameter("copies")).thenReturn("5");
        when(req.getParameter("category")).thenReturn("Tech");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/login");
    }
}
