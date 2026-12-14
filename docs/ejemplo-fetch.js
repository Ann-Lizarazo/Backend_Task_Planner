const direccionTareas = 'http://localhost:8080/api/tasks';

export async function cargarTareas() {
  const respuesta = await fetch(direccionTareas);
  if (!respuesta.ok) {
    throw new Error('No se pudieron cargar las tareas.');
  }
  return respuesta.json();
}

export async function crearTarea(tarea) {
  const respuesta = await fetch(direccionTareas, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(tarea),
  });
  if (!respuesta.ok) {
    throw new Error('No se pudo crear la tarea.');
  }
  return respuesta.json();
}

export async function actualizarTarea(id, tarea) {
  const respuesta = await fetch(direccionTareas + '/' + id, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(tarea),
  });
  if (!respuesta.ok) {
    throw new Error('No se pudo actualizar la tarea.');
  }
  return respuesta.json();
}

export async function eliminarTarea(id) {
  const respuesta = await fetch(direccionTareas + '/' + id, {
    method: 'DELETE',
  });
  if (!respuesta.ok) {
    throw new Error('No se pudo eliminar la tarea.');
  }
}
