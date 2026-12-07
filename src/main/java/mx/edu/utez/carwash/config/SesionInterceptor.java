package mx.edu.utez.carwash.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

public class SesionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogueado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return false;
        }

        boolean esAdmin = "ADMIN".equals(session.getAttribute("rolLogueado"));
        boolean rutaAdmin = request.getRequestURI().startsWith(request.getContextPath() + "/admin");

        if (esAdmin && !rutaAdmin) {
            response.sendRedirect(request.getContextPath() + "/admin/ventas");
            return false;
        }

        if (!esAdmin && rutaAdmin) {
            response.sendRedirect(request.getContextPath() + "/inicio");
            return false;
        }

        return true;
    }
}
