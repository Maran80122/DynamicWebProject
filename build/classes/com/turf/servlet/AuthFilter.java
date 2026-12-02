  package com.turf.servlet;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter({
    "/Booking.jsp",
    "/Booking.html",
    "/booking.html",
    "/BookingServlet",
    "/paymentpage.jsp",
    "/paymentpage.html",
    "/PaymentServlet"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
              HttpServletRequest req = (HttpServletRequest) request;
              HttpServletResponse res = (HttpServletResponse) response;

        // Prevent caching of protected booking/payment pages
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        boolean loggedIn = false;
        if (session != null) {
            Object uid = session.getAttribute("user_id");
            if (uid == null) {
                uid = session.getAttribute("userId");
            }
            if (uid == null) {
                uid = session.getAttribute("user");
            }
            loggedIn = (uid != null);
        }

        if (!loggedIn) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?msg=login_required");
            return;
        }

        // Route legacy static Booking.html requests to protected Booking.jsp
        String uri = req.getRequestURI();
        if (uri != null && (uri.endsWith("/Booking.html") || uri.endsWith("/booking.html"))) {
            res.sendRedirect(req.getContextPath() + "/Booking.jsp");
            return;
        }
        if (uri != null && uri.endsWith("/paymentpage.html")) {
            res.sendRedirect(req.getContextPath() + "/paymentpage.jsp");
            return;
        }

        chain.doFilter(request, response);
    }
}
