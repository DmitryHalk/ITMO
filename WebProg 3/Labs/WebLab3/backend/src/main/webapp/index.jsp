<%@ page contentType="text/html;charset=UTF-8" language="java" import="java.util.List, com.weblab.Result" %>


<!doctype html>
<html lang="">

<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>LolLabaPoWebu</title>
  <link rel="stylesheet" href="css/style.css">
  <meta name="description" content="">

  <meta property="og:title" content="">
  <meta property="og:type" content="">
  <meta property="og:url" content="">
  <meta property="og:image" content="">
  <meta property="og:image:alt" content="">

  <link rel="icon" href="favicon.ico" sizes="any">
  <link rel="icon" href="icon.svg" type="image/svg+xml">
  <link rel="apple-touch-icon" href="icon.png">

  <link rel="manifest" href="site.webmanifest">
  <meta name="theme-color" content="#fafafa">

</head>

<body>

<header>
  <p id="FIO"> <a class="yel_text" href="https://isu.ifmo.ru/pls/apex/f?p=2437:7:104703426743199:::::" target="_blank">ФИО: Халкечев Дмитрий Артурович</a></p>
  <p class="yel_text">Группа: P3209</p>
  <p>Вариант: 12651</p>
  <div id="clock"></div>
</header>




<div class="canvas">
  <canvas id="myCanvas" width="300" height="300"></canvas>
</div>

<form id="pointForm" method="post" action="ControllerServlet">
  <div>
    <label for="x">X:</label>
    <input id="x" name="x" type="text" placeholder="(-5 ... 3)" required>
  </div>
  <div>
    <label for="y">Y:</label>
    <input id="y" name="y" type="text" placeholder="(-5 ... 5)" required>
    <div id="error"></div>
  </div>
  <div id="r">R:
    <input type="checkbox" id="r1" name="r" value="1"><label for="r1">1</label>
    <input type="checkbox" id="r15" name="r" value="1.5"><label for="r15">1.5</label>
    <input type="checkbox" id="r2" name="r" value="2"><label for="r2">2</label>
    <input type="checkbox" id="r25" name="r" value="2.5"><label for="r25">2.5</label>
    <input type="checkbox" id="r3" name="r" value="3"><label for="r3">3</label>
  </div>
  <div>
    <input id="send" type="submit" value="Submit">
    <span id="status"></span>
  </div>
</form>


<div class="table" id="table_">
  <table id="tableShot">
    <tbody id="tbodyShot">
    <tr>
      <th colspan="6">Values access shot</th>
    </tr>
    <tr style="text-align: center">
      <td>№</td>
    <td> X</td>
    <td>Y</td>
    <td>R</td>
      <td>date/time</td>
      <td>Popadanie</td>
    </tr>

    <%
      @SuppressWarnings("unchecked")
      List<Result> results = (List<Result>) application.getAttribute("results");
      int n = 1;
      if (results != null) {
        for (Result item : results) {
    %>
      <tr>
        <td><%= n++ %></td>
        <td><%= item.getX() %></td>
        <td><%= item.getY() %></td>
        <td><%= item.getR() %></td>
        <td><%= item.getTime() %></td>
        <td><%= item.isHit() ? "Попал" : "Не попал" %></td>
      </tr>
    <%
        }
      }
    %>

    </tbody>
  </table>
  <form method="post" action="ControllerServlet">
    <input type="hidden" name="action" value="clear">
    <input id="button_clear" type="submit" value="Clear">
  </form>
</div>

<!--<form>-->
<!--  <input  id="remove_text" type="text" placeholder="removeByNumberRow">-->
<!--  <input type="button" id="remove_btn" value="OK">-->
<!--</form>-->



<!--<div id="clock"></div>-->


<script>
  const points = [
    <% if (results != null) { for (Result item : results) { %>
      {x: <%= item.getX() %>, y: <%= item.getY() %>, r: <%= item.getR() %>, hit: <%= item.isHit() %>},
    <% } } %>
  ];
  // R последней проверки: форма откроется с тем же радиусом, и точка сразу будет видна
  const lastR = <%= (results != null && !results.isEmpty()) ? String.valueOf(results.get(results.size() - 1).getR()) : "null" %>;
</script>
<script src="js/app.js"></script>
</body>

</html>
