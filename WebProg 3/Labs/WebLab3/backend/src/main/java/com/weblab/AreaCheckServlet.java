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
        if (request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI) == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN); // const SC_FORBIDDEN = 403
            return;
        }

        double x, y, r;
        boolean hit;

        try {
            x = Double.parseDouble(request.getParameter("x").trim().replace(",", "."));
            y = Double.parseDouble(request.getParameter("y").trim().replace(",", "."));
            r = Double.parseDouble(request.getParameter("r").trim().replace(",", "."));
        } catch (NumberFormatException e) {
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
        java.util.List<Result> results =
                (java.util.List<Result>) context.getAttribute("results");
        if (results == null) {
            results = new java.util.ArrayList<>();
            context.setAttribute("results", results);
        }
        results.add(result);

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter writer = response.getWriter();
        String ctx = request.getContextPath();

        // вся история (последняя строка - текущий запрос) и точки для выбранного R
        java.util.List<Result> all = (java.util.List<Result>) context.getAttribute("results");
        if (all == null) all = java.util.List.of(result);

        StringBuilder rows = new StringBuilder();
        StringBuilder points = new StringBuilder();
        int n = 1;
        for (Result p : all) {
            rows.append("<tr").append(p == result ? " style=\"font-weight: bold\"" : "").append(">")
                    .append("<td>").append(n++).append("</td>")
                    .append("<td>").append(p.getX()).append("</td>")
                    .append("<td>").append(p.getY()).append("</td>")
                    .append("<td>").append(p.getR()).append("</td>")
                    .append("<td>").append(p.getTime()).append("</td>")
                    .append("<td>").append(p.isHit() ? "Попал" : "Не попал").append("</td>")
                    .append("</tr>\n");
            if (p.getR() == r) {
                points.append("{x:").append(p.getX()).append(",y:").append(p.getY())
                        .append(",hit:").append(p.isHit()).append(",current:").append(p == result).append("},");
            }
        }

        writer.println("""
                <!doctype html>
                <html lang="ru">
                <head>а
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Результат</title>
                  <link rel="stylesheet" href="%s/css/style.css">
                </head>
                <body>

                <header>
                  <p id="FIO"> <a class="yel_text" href="https://isu.ifmo.ru/pls/apex/f?p=2437:7:104703426743199:::::" target="_blank">ФИО: Халкечев Дмитрий Артурович</a></p>
                  <p class="yel_text">Группа: P3209</p>
                  <p>Вариант: 320965</p>
                  <div id="clock"></div>
                </header>

                <div class="canvas">
                  <canvas id="myCanvas" width="300" height="300"></canvas>
                </div>

                <div class="table" id="table_">
                  <table id="tableShot">
                    <tbody id="tbodyShot">
                    <tr>
                      <th colspan="6">Values access shot</th>
                    </tr>
                    <tr style="text-align: center">
                      <td>№</td>
                      <td>X</td>
                      <td>Y</td>
                      <td>R</td>
                      <td>date/time</td>
                      <td>Popadanie</td>
                    </tr>
                    %s
                    </tbody>
                  </table>
                </div>

                <div><a href="%s/ControllerServlet">Новый запрос</a></div>

                <script>
                  const resultData = {r: %s, points: [%s]};
                </script>
                <script src="%s/js/result.js"></script>
                </body>
                </html>
                """.formatted(ctx, rows, ctx, r, points, ctx));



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

