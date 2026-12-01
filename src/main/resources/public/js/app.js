/*
 * TecnoRescate - app.js
 * ------------------------------------------------------------------
 * Este fichero da vida a las paginas HTML. NO hace falta modificarlo:
 * basta con escribir el HTML usando estos atributos:
 *
 *  <form data-tabla="equipo"> ... <input name="columna"> ... </form>
 *      Formulario de alta / modificacion. Cada campo "name" = columna de la tabla.
 *      Los <select> vacios de columnas ENUM o FOREIGN KEY se rellenan solos.
 *      <select name="id_donante" data-texto="nombre,apellidos">  -> que columnas mostrar
 *
 *  <table data-listado="equipo"></table>
 *      Tabla con los registros. Atributos opcionales:
 *        data-columnas="codigo_qr,tipo,marca"   columnas a mostrar (por defecto, todas)
 *        data-titulos="QR,Tipo,Marca"            textos de la cabecera
 *        data-donde="codigo_qr"                  filtra con el parametro ?codigo_qr=... de la URL
 *        data-acciones="no"                      oculta los botones Editar / Borrar
 *        data-enlace="historial.html?codigo_qr={codigo_qr}"  anade un enlace "Ver" por fila
 *
 *  <input data-filtro="equipo">       caja de busqueda que filtra la tabla de equipos
 *  <span data-contador="equipo"></span>   numero de registros de la tabla
 *  <div data-explorador></div>        explorador generico de todas las tablas (ver explorador.html)
 */
(function () {
  "use strict";

  const metaCache = {};

  // ---------------------------------------------------------------- API REST
  async function api(metodo, ruta, cuerpo) {
    const opciones = { method: metodo, headers: {} };
    if (cuerpo !== undefined) {
      opciones.headers["Content-Type"] = "application/json";
      opciones.body = JSON.stringify(cuerpo);
    }
    let respuesta;
    try {
      respuesta = await fetch("/api/" + ruta, opciones);
    } catch (e) {
      throw new Error("No se puede contactar con el servidor Java. ¿Está arrancado?");
    }
    if (respuesta.status === 204) return null;
    const datos = await respuesta.json().catch(() => ({}));
    if (!respuesta.ok) throw new Error(datos.error || "Error " + respuesta.status);
    return datos;
  }

  async function meta(tabla) {
    if (!metaCache[tabla]) metaCache[tabla] = api("GET", "_meta/" + encodeURIComponent(tabla));
    return metaCache[tabla];
  }

  const listar = (tabla, filtros) =>
    api("GET", encodeURIComponent(tabla) + (filtros ? "?" + new URLSearchParams(filtros) : ""));

  // ---------------------------------------------------------------- utilidades
  const bonito = (c) => c.replace(/_/g, " ").replace(/^./, (l) => l.toUpperCase());
  const lista = (texto) => (texto || "").split(",").map((s) => s.trim()).filter(Boolean);

  function mensaje(form, texto, tipo) {
    let caja = form.querySelector("[data-mensajes]");
    if (!caja) {
      caja = document.createElement("div");
      caja.setAttribute("data-mensajes", "");
      form.appendChild(caja);
    }
    caja.className = "mensaje " + (tipo || "");
    caja.textContent = texto;
    if (tipo === "ok") setTimeout(() => { if (caja.textContent === texto) caja.textContent = ""; }, 4000);
  }

  function aviso(texto) {
    alert(texto);
  }

  /** Convierte el valor de MySQL al formato que espera cada tipo de <input>. */
  function valorParaCampo(campo, valor) {
    if (valor === null || valor === undefined) return "";
    if (campo.type === "datetime-local") return valor.replace(" ", "T").substring(0, 16);
    if (campo.type === "date") return valor.substring(0, 10);
    return valor;
  }

  // ---------------------------------------------------------------- desplegables
  async function rellenarSelect(select, tabla) {
    const m = await meta(tabla);
    const col = m.columnas.find((c) => c.nombre === select.name);
    if (!col) return;
    const seleccionado = select.value;

    if (col.valoresEnum.length && !select.dataset.autorrelleno && select.options.length === 0) {
      select.dataset.autorrelleno = "enum";
    }
    if (col.referenciaTabla && (select.dataset.opciones || select.options.length === 0 || select.dataset.autorrelleno === "fk")) {
      select.dataset.autorrelleno = "fk";
    }

    if (select.dataset.autorrelleno === "enum") {
      select.innerHTML = "";
      if (col.admiteNulo) select.add(new Option("-- sin indicar --", ""));
      col.valoresEnum.forEach((v) => select.add(new Option(v, v)));
    } else if (select.dataset.autorrelleno === "fk") {
      const tablaRef = select.dataset.opciones || col.referenciaTabla;
      const colRef = col.referenciaColumna || (await meta(tablaRef)).clavePrimaria;
      const filas = await listar(tablaRef);
      let mostrar = lista(select.dataset.texto);
      if (!mostrar.length) {
        const mr = await meta(tablaRef);
        mostrar = mr.columnas.filter((c) => c.nombre !== colRef).slice(0, 2).map((c) => c.nombre);
      }
      select.innerHTML = "";
      select.add(new Option("-- elige --", ""));
      filas.forEach((f) => {
        const texto = [f[colRef]].concat(mostrar.map((c) => f[c])).filter((x) => x !== null && x !== "").join(" - ");
        select.add(new Option(texto, f[colRef]));
      });
    }
    if (seleccionado) select.value = seleccionado;
  }

  // ---------------------------------------------------------------- formularios
  function datosFormulario(form) {
    const datos = {};
    for (const campo of form.elements) {
      if (!campo.name || campo.type === "submit" || campo.type === "button") continue;
      if (campo.type === "checkbox") datos[campo.name] = campo.checked ? "1" : "0";
      else if (campo.type === "radio") { if (campo.checked) datos[campo.name] = campo.value; }
      else datos[campo.name] = campo.value;
    }
    return datos;
  }

  async function prepararFormulario(form) {
    const tabla = form.dataset.tabla;
    try {
      await meta(tabla);
    } catch (e) {
      mensaje(form, e.message, "error");
      return;
    }
    for (const select of form.querySelectorAll("select[name]")) {
      rellenarSelect(select, tabla).catch((e) => mensaje(form, e.message, "error"));
    }
    form.addEventListener("submit", async (ev) => {
      ev.preventDefault();
      const id = form.dataset.editando;
      try {
        if (id) await api("PUT", encodeURIComponent(tabla) + "/" + encodeURIComponent(id), datosFormulario(form));
        else await api("POST", encodeURIComponent(tabla), datosFormulario(form));
        form.reset(); // el evento "reset" termina la edicion
        mensaje(form, id ? "Cambios guardados correctamente" : "Guardado correctamente", "ok");
        refrescar(tabla);
      } catch (e) {
        mensaje(form, e.message, "error");
      }
    });
    form.addEventListener("reset", () => terminarEdicion(form));
  }

  async function editar(tabla, id) {
    const form = document.querySelector('form[data-tabla="' + tabla + '"]');
    if (!form) return;
    try {
      const [registro, m] = await Promise.all([
        api("GET", encodeURIComponent(tabla) + "/" + encodeURIComponent(id)), meta(tabla)]);
      for (const campo of form.elements) {
        if (!campo.name || !(campo.name in registro)) continue;
        if (campo.type === "checkbox") campo.checked = registro[campo.name] === "1" || registro[campo.name] === "true";
        else if (campo.type === "radio") campo.checked = campo.value === registro[campo.name];
        else campo.value = valorParaCampo(campo, registro[campo.name]);
        if (campo.name === m.clavePrimaria) {
          if (campo.tagName === "SELECT") campo.disabled = true;
          else campo.readOnly = true;
        }
      }
      form.dataset.editando = id;
      form.classList.add("editando");
      const boton = form.querySelector('[type="submit"], button:not([type])');
      if (boton) {
        if (!boton.dataset.textoOriginal) boton.dataset.textoOriginal = boton.textContent;
        boton.textContent = "Guardar cambios";
      }
      if (!form.querySelector("[data-cancelar]")) {
        const cancelar = document.createElement("button");
        cancelar.type = "reset";
        cancelar.textContent = "Cancelar edición";
        cancelar.setAttribute("data-cancelar", "");
        cancelar.className = "secundario";
        (boton ? boton.parentNode : form).insertBefore(cancelar, boton ? boton.nextSibling : null);
      }
      mensaje(form, "Editando registro " + id, "info");
      form.scrollIntoView({ behavior: "smooth" });
    } catch (e) {
      aviso(e.message);
    }
  }

  function terminarEdicion(form) {
    delete form.dataset.editando;
    form.classList.remove("editando");
    for (const campo of form.elements) {
      campo.readOnly = false;
      if (campo.tagName === "SELECT") campo.disabled = false;
    }
    const boton = form.querySelector('[type="submit"], button:not([type])');
    if (boton && boton.dataset.textoOriginal) boton.textContent = boton.dataset.textoOriginal;
    const cancelar = form.querySelector("[data-cancelar]");
    if (cancelar) cancelar.remove();
    const caja = form.querySelector("[data-mensajes]");
    if (caja && caja.classList.contains("info")) caja.textContent = "";
  }

  async function borrar(tabla, id) {
    if (!confirm("¿Seguro que quieres borrar el registro " + id + "?")) return;
    try {
      await api("DELETE", encodeURIComponent(tabla) + "/" + encodeURIComponent(id));
      refrescar(tabla);
    } catch (e) {
      aviso(e.message);
    }
  }

  // ---------------------------------------------------------------- tablas
  async function pintarTabla(tablaHtml) {
    const tabla = tablaHtml.dataset.listado;
    try {
      const m = await meta(tabla);
      const filtros = {};
      const params = new URLSearchParams(location.search);
      for (const c of lista(tablaHtml.dataset.donde)) filtros[c] = params.get(c) || "";
      const filas = await listar(tabla, Object.keys(filtros).length ? filtros : undefined);

      const columnas = lista(tablaHtml.dataset.columnas).length
        ? lista(tablaHtml.dataset.columnas) : m.columnas.map((c) => c.nombre);
      const titulos = lista(tablaHtml.dataset.titulos);
      const hayForm = !!document.querySelector('form[data-tabla="' + tabla + '"]');
      const conAcciones = tablaHtml.dataset.acciones !== "no" && m.clavePrimaria;

      tablaHtml.innerHTML = "";
      const cabecera = tablaHtml.createTHead().insertRow();
      columnas.forEach((c, i) => {
        const th = document.createElement("th");
        th.textContent = titulos[i] || bonito(c);
        cabecera.appendChild(th);
      });
      if (conAcciones || tablaHtml.dataset.enlace) cabecera.appendChild(document.createElement("th"));

      const cuerpo = tablaHtml.createTBody();
      if (!filas.length) {
        const celda = cuerpo.insertRow().insertCell();
        celda.colSpan = columnas.length + 1;
        celda.className = "vacio";
        celda.textContent = "No hay registros";
      }
      for (const f of filas) {
        const fila = cuerpo.insertRow();
        for (const c of columnas) fila.insertCell().textContent = f[c] === null || f[c] === undefined ? "" : f[c];
        if (conAcciones || tablaHtml.dataset.enlace) {
          const acciones = fila.insertCell();
          acciones.className = "acciones";
          if (tablaHtml.dataset.enlace) {
            const a = document.createElement("a");
            a.href = tablaHtml.dataset.enlace.replace(/\{(\w+)\}/g, (_, col) => encodeURIComponent(f[col] || ""));
            a.textContent = tablaHtml.dataset.enlaceTexto || "Ver";
            acciones.appendChild(a);
          }
          if (conAcciones) {
            const id = f[m.clavePrimaria];
            if (hayForm) acciones.appendChild(boton("Editar", "secundario", () => editar(tabla, id)));
            acciones.appendChild(boton("Borrar", "peligro", () => borrar(tabla, id)));
          }
        }
      }
      aplicarFiltros();
    } catch (e) {
      tablaHtml.innerHTML = "";
      const celda = tablaHtml.insertRow().insertCell();
      celda.className = "mensaje error";
      celda.textContent = e.message;
    }
  }

  function boton(texto, clase, accion) {
    const b = document.createElement("button");
    b.type = "button";
    b.textContent = texto;
    b.className = clase;
    b.addEventListener("click", accion);
    return b;
  }

  function aplicarFiltros() {
    for (const caja of document.querySelectorAll("input[data-filtro]")) {
      const texto = caja.value.trim().toLowerCase();
      const selector = 'table[data-listado="' + caja.dataset.filtro + '"] tbody tr';
      for (const fila of document.querySelectorAll(selector)) {
        fila.hidden = texto !== "" && !fila.textContent.toLowerCase().includes(texto);
      }
    }
  }

  async function pintarContador(el) {
    try {
      el.textContent = (await listar(el.dataset.contador)).length;
    } catch (e) {
      el.textContent = "?";
      el.title = e.message;
    }
  }

  /** Vuelve a cargar todo lo que depende de una tabla tras un cambio. */
  function refrescar(tabla) {
    document.querySelectorAll('table[data-listado="' + tabla + '"]').forEach(pintarTabla);
    document.querySelectorAll('[data-contador="' + tabla + '"]').forEach(pintarContador);
    document.querySelectorAll("form[data-tabla] select[name]").forEach((s) => {
      if (s.dataset.autorrelleno === "fk") rellenarSelect(s, s.form.dataset.tabla).catch(() => {});
    });
  }

  // ---------------------------------------------------------------- explorador
  function campoPara(col) {
    let campo;
    if (col.valoresEnum.length || col.referenciaTabla) {
      campo = document.createElement("select");
    } else if (col.tipo === "text" || col.tipo === "mediumtext" || col.tipo === "longtext") {
      campo = document.createElement("textarea");
    } else {
      campo = document.createElement("input");
      const t = col.tipo;
      if (col.tipoCompleto.startsWith("tinyint(1)") || t === "boolean" || t === "bit") campo.type = "checkbox";
      else if (["int", "tinyint", "smallint", "mediumint", "bigint"].includes(t)) campo.type = "number";
      else if (["decimal", "float", "double"].includes(t)) { campo.type = "number"; campo.step = "any"; }
      else if (t === "date") campo.type = "date";
      else if (t === "datetime" || t === "timestamp") campo.type = "datetime-local";
      else campo.type = "text";
    }
    campo.name = col.nombre;
    if (!col.admiteNulo && !col.tieneDefecto && campo.type !== "checkbox") campo.required = true;
    return campo;
  }

  async function explorador(contenedor) {
    let tablas;
    try {
      tablas = await api("GET", "_meta");
    } catch (e) {
      contenedor.textContent = e.message;
      return;
    }
    const nav = document.createElement("nav");
    nav.className = "pestanas";
    const zona = document.createElement("div");
    contenedor.append(nav, zona);
    if (!tablas.length) zona.textContent = "La base de datos no tiene tablas todavía. Ejecuta tu DDL.";

    async function abrir(tabla) {
      nav.querySelectorAll("button").forEach((b) => b.classList.toggle("activa", b.textContent === tabla));
      delete metaCache[tabla];
      const m = await meta(tabla);
      zona.innerHTML = "";
      const h = document.createElement("h2");
      h.textContent = "Tabla " + tabla;
      const form = document.createElement("form");
      form.dataset.tabla = tabla;
      form.className = "tarjeta";
      for (const col of m.columnas) {
        if (col.autoIncremento) continue;
        const etiqueta = document.createElement("label");
        etiqueta.textContent = col.nombre + " ";
        const tipo = document.createElement("small");
        tipo.textContent = col.tipoCompleto + (col.referenciaTabla ? " → " + col.referenciaTabla : "");
        etiqueta.append(tipo, campoPara(col));
        form.appendChild(etiqueta);
      }
      const enviar = document.createElement("button");
      enviar.type = "submit";
      enviar.textContent = "Guardar";
      const fila = document.createElement("div");
      fila.className = "botones";
      fila.appendChild(enviar);
      form.appendChild(fila);
      const tablaHtml = document.createElement("table");
      tablaHtml.dataset.listado = tabla;
      zona.append(h, form, tablaHtml);
      await prepararFormulario(form);
      pintarTabla(tablaHtml);
    }

    for (const t of tablas) nav.appendChild(boton(t, "secundario", () => abrir(t)));
    if (tablas.length) abrir(tablas[0]);
  }

  // ---------------------------------------------------------------- arranque
  document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("[data-explorador]").forEach(explorador);
    document.querySelectorAll("form[data-tabla]").forEach(prepararFormulario);
    document.querySelectorAll("table[data-listado]").forEach(pintarTabla);
    document.querySelectorAll("[data-contador]").forEach(pintarContador);
    document.querySelectorAll("input[data-filtro]").forEach((c) => c.addEventListener("input", aplicarFiltros));
  });
})();
