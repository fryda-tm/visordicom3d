// Bloque 1: pedir la serie al backend
async function cargarSerie() {
  const estado = document.getElementById("estado");

  try {
    const r = await fetch("http://localhost:8080/serie");
    if (!r.ok) throw new Error(`Error HTTP: ${r.status}`);
    const serie = await r.json();

    // Bloque 2: datos de la serie (una sola vez)
    document.getElementById("uid").textContent       = serie.seriesInstanceUid;
    document.getElementById("modalidad").textContent = serie.modalidad;
    document.getElementById("total").textContent     = serie.totalCortes;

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

cargarSerie();
