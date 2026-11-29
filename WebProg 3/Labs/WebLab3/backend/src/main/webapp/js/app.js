const canvas = document.getElementById("myCanvas");
const ctx = canvas.getContext("2d");

// центр координат на canvas и масштаб: R = 100 пикселей
const CX = 150;
const CY = 150;
const UNIT = 100;

function getSelectedR() {
  const checked = document.querySelectorAll('input[name="r"]:checked');
  return checked.length === 1 ? Number(checked[0].value) : null;
}

function createRCheckboxes() {
  const box = document.getElementById("r");
  const values = [1, 1.5, 2, 2.5, 3];
  values.forEach(function (v, i) {
    box.innerHTML += `<input type="checkbox" id="${v}r" class="r" name="r" value="${v}"${i === 0 ? " checked" : ""}>
                      <label for="${v}r">${v}</label>`;
  });

  document.querySelectorAll('input[name="r"]').forEach(function (cb) {
    cb.addEventListener("change", function () {
      if (cb.checked) {
        document.querySelectorAll('input[name="r"]').forEach(function (other) {
          if (other !== cb) other.checked = false;
        });
      }
      drawScene();
    });
  });
}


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

function drawPoints() {
  if (typeof points === "undefined") return;

  const R = getSelectedR();
  if (R === null) return;

  points.forEach(function (p) {
    if (p.r !== R) return; // область нарисована под текущий R

    const px = CX + p.x / R * UNIT;
    const py = CY - p.y / R * UNIT;

    ctx.beginPath();
    ctx.arc(px, py, 4, 0, 2 * Math.PI);
    ctx.fillStyle = p.hit ? "green" : "red";
    ctx.fill();
    ctx.strokeStyle = "black";
    ctx.lineWidth = 1;
    ctx.stroke();
  });
}

function drawScene() {
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  drawArea();
  drawAxes();
  drawPoints();
}

function drawCrosshair(px, py) {
  ctx.save();
  ctx.strokeStyle = "#555";
  ctx.lineWidth = 1;
  ctx.setLineDash([4, 4]);
  ctx.beginPath();
  ctx.moveTo(px, 0);  ctx.lineTo(px, canvas.height);
  ctx.moveTo(0, py);  ctx.lineTo(canvas.width, py);
  ctx.stroke();
  ctx.restore();
}

function getPosMouse(e) {
  const rect = canvas.getBoundingClientRect();
  return {
    x: (e.clientX - rect.left) * (canvas.width / rect.width),
    y: (e.clientY - rect.top) * (canvas.height / rect.height)
  };
}

canvas.addEventListener("mousemove", function (e) {
  const pos = getPosMouse(e);
  drawScene();
  drawCrosshair(pos.x, pos.y);
});

canvas.addEventListener("mouseleave", function () {
  drawScene();
});

canvas.addEventListener("click", function (e) {
  const R = getSelectedR();
  if (R === null) {
    document.getElementById("error").innerHTML =
      "<b>Выберите R, иначе координаты определить нельзя</b>";
    return;
  }

  const pos = getPosMouse(e);
  const x = ((pos.x - CX) / UNIT * R).toFixed(2);
  const y = ((CY - pos.y) / UNIT * R).toFixed(2);

  document.getElementById("x").value = x;
  document.getElementById("y").value = y;

  // requestSubmit запускает событие submit, а значит и validate()
  document.getElementById("pointForm").requestSubmit();
});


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

function validate() {
  const error = document.getElementById("error");
  const x = document.getElementById("x").value.trim().replace(",", ".");
  const y = document.getElementById("y").value.trim().replace(",", ".");
  const R_check = document.querySelectorAll('input[name="r"]:checked');

  if (R_check.length === 0) {
    error.innerHTML = "<b>Выберите значение R!</b>";
    return false;
  }

  if (R_check.length > 1) {
    error.innerHTML = "<b>Можно выбрать только одно значение R!</b>";
    return false;
  }

  const R = Number(R_check[0].value);

  // Y
  if (!/^-?\d+(\.\d+)?$/.test(y)) {
    error.innerHTML = "<b>Введены некорректные данные в поле Y</b>";
    return false;
  }
  const val_y = Number(y);
  if (val_y < -5 || val_y > 5) {
    error.innerHTML = "<b>Значение Y лежит вне указанного диапазона</b>";
    return false;
  }

  // X
  if (!/^-?\d+(\.\d+)?$/.test(x)) {
    error.innerHTML = "<b>Введены некорректные данные в поле X</b>";
    return false;
  }
  const val_x = Number(x);
  if (val_x < -5 || val_x > 3) {
    error.innerHTML = "<b>Значение X лежит вне указанного диапазона</b>";
    return false;
  }

  // R
  const allowedR = [1, 1.5, 2, 2.5, 3];
  if (!allowedR.includes(R)) {
    error.innerHTML = "<b>Некорректное значение R</b>";
    return false;
  }

  error.innerHTML = "";
  document.getElementById("x").value = x;
  document.getElementById("y").value = y;
  return true;
}

document.getElementById("pointForm").addEventListener("submit", function (e) {
  if (!validate()) {
    e.preventDefault(); // ошибка: форма не уходит на сервер
  }
});


clock();
createRCheckboxes();
drawScene();
