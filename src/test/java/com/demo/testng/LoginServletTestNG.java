package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    private LoginServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new LoginServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: LoginServlet.doGet khi chua dang nhap")
    public void testDoGetUnauthenticated() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi da dang nhap redirect /books")
    public void testDoGetAuthenticated() throws Exception {
        User user = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(user);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/books");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_03: LoginServlet.doPost hop le luu session va redirect /books")
    public void testDoPostSuccess() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute(eq("currentUser"), any(User.class));
        verify(resp).sendRedirect("/books");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost sai mat khau forward login.jsp")
    public void testDoPostWrongPassword() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("WrongPass");

        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }
}
