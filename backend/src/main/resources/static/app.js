// Bloque 1: pedir la serie al backend
async function cargarSerie() {
  const estado = document.getElementById("estado");

  try {
    const r = await fetch("/dicomweb/serie");
    if (!r.ok) throw new Error(`Error HTTP: ${r.status}`);
    const serie = await r.json();

    // Bloque 2: datos de la serie (una sola vez)
    document.getElementById("uid").textContent       = serie.seriesInstanceUid;
    document.getElementById("modalidad").textContent = serie.modalidad;
    document.getElementById("total").textContent     = serie.totalCortes;
    totalCortes = serie.totalCortes;
    document.getElementById("deslizador").max = totalCortes;
    document.getElementById("totalCortes").textContent = totalCortes;

    // Bloque 3: una fila de la tabla por cada corte
    const tbody = document.getElementById("cortes");
    for (const corte of serie.cortes) {
      const fila = tbody.insertRow();
      fila.insertCell().textContent = corte.nombre;
      fila.insertCell().textContent = corte.numero;
      fila.insertCell().textContent = corte.z;
    }

    estado.textContent = "";
  } catch (e) {
    estado.textContent = `No se pudo cargar la serie: ${e.message}`;
  }
}

// Bloque 4: recorrer los cortes
let corteActual = 1;
let totalCortes = 1;   // se actualiza cuando llega la serie

function mostrarCorte(n) {
  document.getElementById("imagenCorte").src = `/dicomweb/serie/cortes/${n}/imagen`;
  document.getElementById("numeroCorte").textContent = n;
  document.getElementById("deslizador").value = n;
  document.getElementById("imagenCorte").alt = "Corte " + n + " de la serie";
}

document.getElementById("anterior").addEventListener("click", () => {
  if (corteActual > 1) corteActual = corteActual - 1;
  mostrarCorte(corteActual);
});

document.getElementById("siguiente").addEventListener("click", () => {
  if (corteActual < totalCortes) corteActual = corteActual + 1;
  mostrarCorte(corteActual);
});

const deslizador = document.getElementById("deslizador");

deslizador.addEventListener("input", () => {
  corteActual = Number(deslizador.value);
  mostrarCorte(corteActual);
});

// Al abrir la página: mostrar el corte inicial y pedir la serie
mostrarCorte(corteActual);
cargarSerie();
