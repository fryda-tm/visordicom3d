import { init as iniciarCore, RenderingEngine, Enums } from '@cornerstonejs/core'
import { init as iniciarCargador, wadors } from '@cornerstonejs/dicom-image-loader'

const estado = document.getElementById('estado')

async function main() {
  // 1. Encender Cornerstone3D y su cargador de DICOM
  await iniciarCore()
  iniciarCargador()

  // 2. Mi endpoint: la lista de cortes (ya ordenada) y los UID
  const respuestaSerie = await fetch('/dicomweb/serie')
  const serie = await respuestaSerie.json()
  const rutaSerie = `/dicom-web/studies/${serie.studyInstanceUid}/series/${serie.seriesInstanceUid}`

  // 3. WADO: metadatos de los 361 cortes, en una sola petición a Orthanc
  const respuestaMeta = await fetch(`${rutaSerie}/metadata`)
  const metadatosSerie = await respuestaMeta.json()

  // Orthanc los manda en su propio orden: los guardo por SOPInstanceUID
  const metadatosPorUid = new Map()
  for (const metadatos of metadatosSerie) {
    metadatosPorUid.set(metadatos['00080018'].Value[0], metadatos)
  }

  // 4. Un imageId por corte, en el orden de MI lista
  const imageIds = serie.cortes.map((corte) => {
    const imageId = `wadors:${window.location.origin}${rutaSerie}/instances/${corte.nombre}/frames/1`
    wadors.metaDataManager.add(imageId, metadatosPorUid.get(corte.nombre))
    return imageId
  })

  // 5. Motor de dibujo y un viewport de tipo "pila de cortes"
  const motor = new RenderingEngine('motor')
  motor.enableElement({
    viewportId: 'corte',
    type: Enums.ViewportType.STACK,
    element: document.getElementById('visor'),
  })
  const viewport = motor.getViewport('corte')

  // 6. Darle la pila de 361 cortes y dibujar el primero
  await viewport.setStack(imageIds)
  viewport.render()

  estado.textContent = `Serie cargada: ${imageIds.length} cortes`
}

main().catch((error) => {
  estado.textContent = `Error: ${error.message}`
  console.error(error)
})