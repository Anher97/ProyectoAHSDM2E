package com.anher97.proyectoahsdm2e.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Filtro que elimina la cookie de sesión JSESSIONID en las respuestas HTTP.
 * Este filtro es útil para limpiar la cookie de sesión después de que el usuario haya cerrado sesión
 * o para asegurar que no persista la sesión en el navegador.
 *
 * La cookie JSESSIONID es comúnmente usada por los servidores Java para rastrear las sesiones de usuario.
 * Este filtro se asegura de eliminarla de la respuesta HTTP.
 */
public class ClearSessionCookieFilter implements Filter {

    /**
     * Filtra la solicitud y respuesta HTTP para eliminar la cookie JSESSIONID.
     * Este método se invoca para cada solicitud que pasa por el filtro. Si la cookie JSESSIONID está presente
     * en la solicitud, se eliminará en la respuesta HTTP.
     *
     * @param request La solicitud HTTP que contiene la posible cookie de sesión.
     * @param response La respuesta HTTP en la que se eliminará la cookie si se encuentra.
     * @param chain La cadena de filtros a la que se debe pasar la solicitud y respuesta después de realizar
     *              la acción de este filtro.
     * @throws IOException Si ocurre un error de entrada/salida durante el filtrado de la solicitud o respuesta.
     * @throws ServletException Si ocurre un error durante el filtrado de la solicitud o respuesta.
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Verificar si la cookie JSESSIONID existe
        Cookie sessionCookie = getCookie((HttpServletRequest) request, "JSESSIONID");
        if (sessionCookie != null) {
            // Eliminar la cookie JSESSIONID
            System.out.println("Eliminando cookie JSESSIONID");
            sessionCookie.setMaxAge(0);  // Establecer la edad máxima en 0 para eliminar la cookie
            sessionCookie.setPath("/");  // Asegurar que se borra en todo el dominio
            httpResponse.addCookie(sessionCookie);  // Añadir la cookie modificada en la respuesta
        } else {
            System.out.println("No se encontró la cookie JSESSIONID");
        }

        // Continuar con la cadena de filtros
        chain.doFilter(request, response);
    }

    /**
     * Obtiene una cookie específica del conjunto de cookies en la solicitud HTTP.
     *
     * @param request La solicitud HTTP que contiene las cookies.
     * @param cookieName El nombre de la cookie que se desea obtener.
     * @return La cookie correspondiente si se encuentra, o null si no se encuentra.
     */
    private Cookie getCookie(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie;  // Retornar la cookie encontrada
                }
            }
        }
        return null;  // Retornar null si la cookie no se encuentra
    }
}
