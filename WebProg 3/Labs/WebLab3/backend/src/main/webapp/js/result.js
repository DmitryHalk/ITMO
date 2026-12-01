// Рисунок для страницы результата (AreaCheckServlet).
// Данные приходят из страницы: const resultData = {r: ..., points: [{x, y, hit, current}, ...]}

const canvas = document.getElementById("myCanvas");
const ctx = canvas.getContext("2d");

const CX = 150;
const CY = 150;
const UNIT = 100; // R = 100 пикселей

function drawArea() {
  ctx.fillStyle = "rgb(77, 151, 247)";

  ctx.fillRect(150, 50, 100, 100);

  ctx.beginPath();
  ctx.moveTo(150, 150);
  ctx.arc(150, 150, 100, Math.PI, 1.5 * Math.PI);
  ctx.closePath();
  ctx.fill();

  ctx.beginPath();
  ctx.moveTo(100, 150);
  ctx.lineTo(150, 150);
  ctx.lineTo(150, 200);
  ctx.closePath();
  ctx.fill();
}

function drawAxes() {
  ctx.fillStyle = "black";
  ctx.strokeStyle = "black";
  ctx.lineWidth = 1;

  ctx.beginPath();

  ctx.moveTo(0, 150);
  ctx.lineTo(300, 150);
  ctx.lineTo(290, 147);
  ctx.moveTo(300, 150);
  ctx.lineTo(290, 153);
  ctx.moveTo(150, 300);
  ctx.lineTo(150, 0);
  ctx.lineTo(147, 10);
  ctx.moveTo(150, 0);
  ctx.lineTo(153, 10);

  ctx.moveTo(153, 50);  ctx.lineTo(147, 50);
  ctx.moveTo(153, 100); ctx.lineTo(147, 100);
  ctx.moveTo(153, 200); ctx.lineTo(147, 200);
  ctx.moveTo(153, 250); ctx.lineTo(147, 250);

  ctx.moveTo(50, 147);  ctx.lineTo(50, 153);
  ctx.moveTo(100, 147); ctx.lineTo(100, 153);
  ctx.moveTo(200, 147); ctx.lineTo(200, 153);
  ctx.moveTo(250, 147); ctx.lineTo(250, 153);
  ctx.stroke();

  ctx.font = "12px Serif";
  ctx.fillText("x", 293, 145);
  ctx.fillText("y", 160, 10);
  ctx.fillText("R", 248, 145);
  ctx.fillText("R/2", 193, 145);
  ctx.fillText("-R/2", 90, 145);
  ctx.fillText("-R", 48, 145);

  ctx.fillText("R", 160, 55);
  ctx.fillText("R/2", 160, 105);
  ctx.fillText("-R/2", 160, 205);
  ctx.fillText("-R", 160, 255);
}

// все точки для этого R: зелёные попали, красные нет; текущая рисуется крупнее
function drawPoints() {
  const R = resultData.r;

  resultData.points.forEach(function (p) {
    const px = CX + p.x / R * UNIT;
    const py = CY - p.y / R * UNIT;

    ctx.beginPath();
    ctx.arc(px, py, p.current ? 6 : 4, 0, 2 * Math.PI);
    ctx.fillStyle = p.hit ? "green" : "red";
    ctx.fill();
    ctx.strokeStyle = "black";
    ctx.lineWidth = p.current ? 2 : 1;
    ctx.stroke();
  });
}

function get_time() {
  const date = new Date();
  let hours = date.getHours();
  let mins = date.getMinutes();
  let secs = date.getSeconds();
  if (hours < 10) { hours = "0" + hours; }
  if (mins < 10) { mins = "0" + mins; }
  if (secs < 10) { secs = "0" + secs; }
  return `${hours}:${mins}:${secs}`;
}

function clock() {
  document.getElementById("clock").innerHTML = get_time();
  setTimeout(clock, 1000);
}

drawArea();
drawAxes();
drawPoints();
clock();
