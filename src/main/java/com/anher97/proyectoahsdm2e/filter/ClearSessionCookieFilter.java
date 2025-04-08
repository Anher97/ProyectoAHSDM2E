package com.anher97.proyectoahsdm2e.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

public class ClearSessionCookieFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Verificar si la cookie JSESSIONID existe
        Cookie sessionCookie = getCookie((HttpServletRequest) request, "JSESSIONID");
        if (sessionCookie != null) {
            System.out.println("Eliminando cookie JSESSIONID");
            sessionCookie.setMaxAge(0);  // Eliminar la cookie
            sessionCookie.setPath("/");  // Asegurar que se borra en todo el dominio
            httpResponse.addCookie(sessionCookie);
        } else {
            System.out.println("No se encontró la cookie JSESSIONID");
        }

        chain.doFilter(request, response);  // Continuar con la cadena de filtros
    }

    private Cookie getCookie(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie;
                }
            }
        }
        return null;
    }
}