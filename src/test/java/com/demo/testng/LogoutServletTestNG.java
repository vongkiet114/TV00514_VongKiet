package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LogoutServletTestNG {

    private LogoutServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        servlet = new LogoutServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"regression"}, description = "TC_NG_07: LogoutServlet.doGet huy session va redirect /login")
    public void testDoGetLogout() throws Exception {
        when(req.getSession(false)).thenReturn(session);

        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }
}
