import { init as iniciarCore, RenderingEngine, Enums } from '@cornerstonejs/core'
import { init as iniciarCargador, wadors } from '@cornerstonejs/dicom-image-loader'
import {
  init as iniciarHerramientas,
  addTool,
  ToolGroupManager,
  PanTool,
  ZoomTool,
  WindowLevelTool,
  Enums as EnumsHerramientas,
} from '@cornerstonejs/tools'

const estado = document.getElementById('estado')

async function main() {
  // 1. Encender Cornerstone3D y su cargador de DICOM
  await iniciarCore()
  iniciarCargador()
  iniciarHerramientas()

  // 2. Mi endpoint: la lista de cortes (ya ordenada) y los UID
  const parametros = new URLSearchParams(window.location.search)
  const estudio = parametros.get('estudio')
  const serieUid = parametros.get('serie')
  const respuestaSerie = await fetch(`/dicomweb/estudios/${estudio}/series/${serieUid}`)
  const serie = await respuestaSerie.json()
  const rutaSerie = `/dicomweb/estudios/${serie.studyInstanceUid}/series/${serie.seriesInstanceUid}`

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
    const imageId = `wadors:${window.location.origin}${rutaSerie}/instancias/${corte.nombre}/frames/1`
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

  // 7. Barra para elegir el corte
  const barra = document.getElementById('barraCortes')
  const numCorte = document.getElementById('numCorte')
  barra.max = imageIds.length - 1
  // los cortes se cuentan desde 0, así que el último es el 360

  barra.addEventListener('input', () => {
    viewport.setImageIdIndex(Number(barra.value))
  })
  // al mover la barra: "muéstrame la hoja número X del flipbook"

  document.getElementById('visor').addEventListener(Enums.Events.STACK_NEW_IMAGE, () => {
    const i = viewport.getCurrentImageIdIndex()
    barra.value = i
    numCorte.textContent = `Corte ${i + 1} de ${imageIds.length}`
  })
  // cada vez que cambia el corte (por la barra o la rueda), Cornerstone avisa con
  // ese evento: movemos la barra y actualizamos el número (+1 para contar desde 1)

  numCorte.textContent = `Corte 1 de ${imageIds.length}`
  // texto inicial, antes de mover nada

  // 8. Herramientas: registrar, agrupar y asignar a botones del mouse
  addTool(PanTool)
  addTool(ZoomTool)
  addTool(WindowLevelTool)

  const grupo = ToolGroupManager.createToolGroup('herramientas')
  grupo.addTool(PanTool.toolName)
  grupo.addTool(ZoomTool.toolName)
  grupo.addViewport('corte', 'motor')
  grupo.addTool(WindowLevelTool.toolName)

  const { MouseBindings } = EnumsHerramientas
  grupo.setToolActive(ZoomTool.toolName, {
    bindings: [{ mouseButton: MouseBindings.Secondary }],
  })

  // El clic principal lo usa la herramienta elegida con los botones
  function usarConClicPrincipal(herramienta, otra) {
    grupo.setToolPassive(otra)
    grupo.setToolActive(herramienta, {
      bindings: [{ mouseButton: MouseBindings.Primary }],
    })
  }
  document.getElementById('btnVentana').addEventListener('click', () =>
    usarConClicPrincipal(WindowLevelTool.toolName, PanTool.toolName),
  )
  document.getElementById('btnDesplazar').addEventListener('click', () =>
    usarConClicPrincipal(PanTool.toolName, WindowLevelTool.toolName),
  )
  usarConClicPrincipal(WindowLevelTool.toolName, PanTool.toolName) // al inicio: ventana

  // Que el clic derecho no abra el menú de Safari
  document.getElementById('visor').addEventListener('contextmenu', (e) => e.preventDefault())
}

main().catch((error) => {
  estado.textContent = `Error: ${error.message}`
  console.error(error)
})