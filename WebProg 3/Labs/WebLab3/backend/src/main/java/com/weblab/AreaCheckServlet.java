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

@WebServlet("/AreaCheckServlet")
public class AreaCheckServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // сервлет вызывается только через ControllerServlet (forward), напрямую - нельзя
        if (request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI) == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        double x, y, r;
        boolean hit;

        // разбор параметров: пустое значение или не число -> страница с ошибкой
        try {
            x = Double.parseDouble(request.getParameter("x").trim().replace(",", "."));
            y = Double.parseDouble(request.getParameter("y").trim().replace(",", "."));
            r = Double.parseDouble(request.getParameter("r").trim().replace(",", "."));
        } catch (NumberFormatException | NullPointerException e) {
            sendError(request, response, "format");
            return;
        }

        // validation

        if (!(x >= -5 && x <= 3 )) {sendError(request, response, "x"); return;}
        if (!(y >= -5 && y <= 5 )) {sendError(request, response, "y"); return;}
        if (!(r == 1 || r == 1.5 || r == 2 || r == 2.5 || r == 3)) {sendError(request, response, "r"); return;}


        hit = calc(x, y, r);

        String time = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Result result = new Result(x, y, r, hit, time);

        ServletContext context = getServletContext();
        synchronized (context) {
            @SuppressWarnings("unchecked")
            java.util.List<Result> results =
                    (java.util.List<Result>) context.getAttribute("results");
            if (results == null) {
                // CopyOnWriteArrayList: index.jsp читает список, пока другие запросы в него пишут
                results = new java.util.concurrent.CopyOnWriteArrayList<>();
                context.setAttribute("results", results);
            }
            results.add(result);
        }

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter writer = response.getWriter();
        String ctx = request.getContextPath();

        writer.println("<!doctype html>");
        writer.println("<html lang=\"ru\"><head><meta charset=\"UTF-8\"><title>Результат</title>");
        writer.println("<link rel=\"stylesheet\" href=\"" + ctx + "/css/style.css\"></head><body>");

        writer.println("<table>");
        writer.println("<tr><th>X</th><th>Y</th><th>R</th><th>Результат</th></tr>");
        writer.println("<tr><td>" + x + "</td><td>" + y + "</td><td>" + r + "</td><td>"
                + (hit ? "Попал" : "Не попал") + "</td></tr>");
        writer.println("</table>");

        writer.println("<a href=\"" + ctx + "/ControllerServlet\">Новый запрос</a>");
        writer.println("</body></html>");



    }

    public static boolean calc(double x, double y, double r) {

        if (x >= 0 && y >= 0 && x <= r && y <= r) {
            return true;
        }

        else if (x <= 0 && y >= 0 && x * x + y * y <= r * r) {
            return true;
        }

        else if (x <= 0 && y <= 0 && x + y >= -r / 2) {
            return true;
        }

        else return false;
    }

    private void sendError(HttpServletRequest req, HttpServletResponse resp, String param) throws ServletException, IOException {
        String range = null;
        if ("x".equals(param)) range = "[-5; 3]";
        if ("y".equals(param)) range = "[-5; 5]";
        if ("r".equals(param)) range = "{1, 1.5, 2, 2.5, 3}";

        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter writer = resp.getWriter();
        String ctx = req.getContextPath();

        writer.println("<!doctype html>");
        writer.println("<html lang=\"ru\"><head><meta charset=\"UTF-8\"><title>Результат</title>");
        writer.println("<link rel=\"stylesheet\" href=\"" + ctx + "/css/style.css\"></head><body>");

        if ("format".equals(param)) {
            writer.println("<p>Ошибка: X, Y и R должны быть числами</p>");
        } else {
            writer.println(String.format("<p>Ошибка: %s вне диапазона %s </p>", param, range));
        }
        writer.println("<a href=\"" + ctx + "/ControllerServlet\">Новый запрос</a>");
        writer.println("</body></html>");
    }

}

