// Ayudante: de una lista de textos, un renglón con una celda por texto
function renglon(textos) {
  const tr = document.createElement('tr')
  for (const texto of textos) {
    const td = document.createElement('td')
    td.textContent = texto
    tr.appendChild(td)
  }
  return tr
}

// Paso 1: pedir los estudios a mi backend
const respuestaEstudios = await fetch('/dicomweb/estudios')
const estudios = await respuestaEstudios.json()
const estado = document.getElementById('estado')
const estadoSeries = document.getElementById('estadoSeries') 
// Paso 2: un renglón por estudio en la tabla

const tablaEstudios = document.getElementById('tablaEstudios')
for (const estudio of estudios) {
  const tr = renglon([
    estudio.nombrePaciente,
    estudio.fechaEstudio,
    estudio.modalidades,
    estudio.totalSeries,
    estudio.totalCortes,
    estudio.medicoSolicitante,
  ])
  tr.style.cursor = 'pointer'                    // (a)
  tr.addEventListener('click', async () => {         // (b) el timbre de este renglón
    estadoSeries.textContent = `Elegiste a ${estudio.nombrePaciente}`   // (c)
    // Paso 4: pedir las series de ESTE estudio
    const respuestaSeries = await fetch(`/dicomweb/estudios/${estudio.studyInstanceUid}/series`)
    const series = await respuestaSeries.json()
    // Paso 5: un renglón por serie en la tabla de abajo
    const tablaSeries = document.getElementById('tablaSeries')
    tablaSeries.replaceChildren()   // borro las series del clic anterior
    for (const serie of series) {
      const trSerie = renglon([serie.numeroSerie, '', serie.modalidad, serie.totalCortes])

      // Paso 6: la descripción es una liga al visor
      const liga = document.createElement('a')                 // pieza "liga"
      liga.href = `/visor.html?estudio=${estudio.studyInstanceUid}&serie=${serie.seriesInstanceUid}`   // a dónde lleva (tu URL)
      liga.textContent = serie.descripcion                     // lo que se lee: "COU IV"
      trSerie.children[1].appendChild(liga)                    // la encajo en la 2ª celda

      tablaSeries.appendChild(trSerie)
    }
  })
  tablaEstudios.appendChild(tr)
}
estado.textContent = `${estudios.length} estudio(s) encontrado(s). Da clic en uno para ver sus series.`

