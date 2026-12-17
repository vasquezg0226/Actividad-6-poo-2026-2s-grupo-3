Agenda de contactos 

Actividad 6 de Programación Orientada a Objetos 2026-2S grupo 3
Universidad Nacional de Colombia sede Medellín.

Descripcion

Desarrollé en Java una aplicación de escritorio con interfaz gráfica que administra una agenda de contactos. Cada contacto tiene un nombre y un teléfono. 

El programa está en un solo archivo, `Main.java`, que contiene cuatro clases:

Cómo funciona

**Create:** se escribe el nombre y el teléfono y se presiona el botón. El contacto se agrega al final del archivo y la tabla se actualiza. No deja crear dos contactos con el mismo nombre.
**Read:** lee el archivo completo y muestra todos los contactos en la tabla. Abajo de la ventana aparece cuántos contactos se leyeron y la ruta del archivo.
**Update:** se escribe el nombre de un contacto que ya existe y el nuevo teléfono. El programa lee todos los contactos, cambia el teléfono del que coincide con ese nombre y reescribe el archivo completo.
**Delete:** se escribe el nombre del contacto, el programa pide confirmación y, si se acepta, lo quita de la lista.

El programa también valida los datos. El nombre no puede estar vacío ni tener el carácter `;`, y el teléfono debe tener solo números, entre 7 y 15 dígitos. Si se intenta actualizar o eliminar un contacto que no existe, muestra un aviso. Si hay un problema al leer o escribir el archivo, muestra un mensaje de error.
