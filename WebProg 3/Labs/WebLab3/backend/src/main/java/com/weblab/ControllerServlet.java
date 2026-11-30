package com.weblab;

import java.io.PrintWriter;
import java.io.IOException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ControllerServlet")
public class ControllerServlet extends HttpServlet {

        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
            ServletContext servletContext = getServletContext();
            RequestDispatcher requestDispatcher = servletContext.getRequestDispatcher("/index.jsp");
            requestDispatcher.forward(request, response);
        }

        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
            request.setCharacterEncoding("UTF-8");

            // кнопка Clear: удаляем список результатов из контекста приложения
            if ("clear".equals(request.getParameter("action"))) {
                ServletContext context = getServletContext();
                synchronized (context) {
                    context.removeAttribute("results");
                }
                response.sendRedirect(request.getContextPath() + "/ControllerServlet");
                return;
            }

            String x = request.getParameter("x");
            String y = request.getParameter("y");
            String r = request.getParameter("r");

            String path;

            if (x != null && y != null && r != null) {
                path = "/AreaCheckServlet";
            } else {
                path = "/index.jsp";
            }

            ServletContext servletContext = getServletContext();
            RequestDispatcher requestDispatcher = servletContext.getRequestDispatcher(path);
            requestDispatcher.forward(request, response);

        }

    }


