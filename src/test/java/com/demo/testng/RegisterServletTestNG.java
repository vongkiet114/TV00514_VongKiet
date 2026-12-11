package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    private RegisterServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new RegisterServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_05: RegisterServlet.doPost hop le forward login.jsp")
    public void testDoPostSuccess() throws Exception {
        when(req.getParameter("username")).thenReturn("user_ng1");
        when(req.getParameter("email")).thenReturn("ng1@fpt.edu.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");

        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("success"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: RegisterServlet.doPost du lieu sai forward register.jsp")
    public void testDoPostInvalid() throws Exception {
        when(req.getParameter("username")).thenReturn("ab");
        when(req.getParameter("email")).thenReturn("sai");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getParameter("confirmPassword")).thenReturn("123");

        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(req).setAttribute("username", "ab");
        verify(req).setAttribute("email", "sai");
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);
    }
}
