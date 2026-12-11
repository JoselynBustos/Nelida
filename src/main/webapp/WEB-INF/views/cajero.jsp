<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PuntoCafé UTEZ — Cajero</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/img/favicon.svg">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/estilos.css" rel="stylesheet">
</head>
<body>

<header class="navbar-puntocafe">
    <a href="${pageContext.request.contextPath}/cajero" class="navbar-brand-group">
        <div class="navbar-logo-circle">
            <i class="bi bi-cup-hot-fill"></i>
        </div>
        <span class="navbar-title">PuntoCafé UTEZ</span>
        <span class="badge-rol-beige">Cajero</span>
    </a>

    <div class="navbar-actions-right">

        <a href="${pageContext.request.contextPath}/perfil" class="user-profile-pill" title="Ir a Mi Perfil">
            <span class="user-initials-circle">
                <c:out value="${sessionScope.usuarioActivo.iniciales}"/>
            </span>
            <span><c:out value="${sessionScope.usuarioActivo.nombreCompleto}"/></span>
        </a>

        <a href="${pageContext.request.contextPath}/logout" class="btn-cerrar-sesion">
            Cerrar Sesión
        </a>
    </div>
</header>

<main class="main-container-cafe">

    <c:if test="${not empty sessionScope.mensajeCajero}">
        <div class="alert ${sessionScope.mensajeCajero.startsWith('ERROR') ? 'alert-danger' : 'alert-success'} alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
            <i class="bi ${sessionScope.mensajeCajero.startsWith('ERROR') ? 'bi-exclamation-triangle-fill' : 'bi-check-circle-fill'} me-1"></i>
            <c:out value="${sessionScope.mensajeCajero}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
        </div>
        <c:remove var="mensajeCajero" scope="session"/>
    </c:if>

    <div class="row g-4">

        <div class="col-lg-8">

            <div class="card-blanca mb-4">
                <h2 class="titulo-seccion">Menú de Cafetería</h2>

                <div class="filtros-categorias">
                    <button type="button" class="btn-filtro-cat active" onclick="filtrarCategoria('Todos', this)">
                        Todos
                    </button>
                    <button type="button" class="btn-filtro-cat" onclick="filtrarCategoria('Bebidas', this)">
                        Bebidas
                    </button>
                    <button type="button" class="btn-filtro-cat" onclick="filtrarCategoria('Comida', this)">
                        Comida
                    </button>
                    <button type="button" class="btn-filtro-cat" onclick="filtrarCategoria('Postres', this)">
                        Postres
                    </button>
                </div>

                <div class="row g-3" id="gridProductos">
                    <c:forEach var="item" items="${itemsMenu}">
                        <div class="col-md-6 col-xl-4 item-menu-col" data-categoria="${item.categoria}">
                            <div class="producto-card">
                                <div>
                                    <div class="d-flex justify-content-between align-items-center">
                                        <span class="badge-cat-producto">
                                            [${item.indice}] • <c:out value="${item.categoria}"/>
                                        </span>
                                        <span class="precio-producto">
                                            $<fmt:formatNumber value="${item.precio}" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                    </div>
                                    <h3 class="nombre-producto"><c:out value="${item.nombre}"/></h3>
                                </div>

                                <div>
                                    <div class="divisor-producto"></div>
                                    <div class="d-flex justify-content-between align-items-center">
                                        <span class="badge-stock ${item.stockActual <= 0 ? 'badge-stock-agotado' : ''}">
                                            Stock: <c:out value="${item.stockActual}"/> uds.
                                        </span>
                                        <c:if test="${item.stockActual > 0}">
                                            <button type="button"
                                                    class="btn btn-sm btn-light border fw-semibold py-0 px-2"
                                                    style="font-size: 0.76rem; color: #233329;"
                                                    onclick="agregarProductoDesdeMenu('<c:out value="${item.nombre}"/>')">
                                                + Agregar a venta
                                            </button>
                                        </c:if>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <div class="card-blanca mb-4" id="formCaja">
                <c:choose>
                    <c:when test="${not empty pedidoEditar}">
                        <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
                            <h2 class="titulo-seccion mb-0">
                                Modificar Orden #<c:out value="${pedidoEditar.id}"/>
                            </h2>
                            <a href="${pageContext.request.contextPath}/cajero" class="btn btn-sm btn-outline-secondary rounded-pill px-3">
                                Cancelar edición
                            </a>
                        </div>

                        <form action="${pageContext.request.contextPath}/cajero" method="post">
                            <input type="hidden" name="accion" value="modificar">
                            <input type="hidden" name="id" value="${pedidoEditar.id}">

                            <div class="mb-3">
                                <label class="form-label small fw-bold text-secondary mb-1">Nombre del Cliente:</label>
                                <input type="text" name="nombreCliente" class="input-cafe"
                                       value="<c:out value='${pedidoEditar.nombreCliente}'/>" required>
                            </div>

                            <label class="form-label small fw-bold text-secondary mb-2">
                                Productos en la orden:
                            </label>
                            <div id="contenedorFilasProductos" class="d-flex flex-column gap-2 mb-3">
                                <c:forEach var="det" items="${pedidoEditar.detalles}">
                                    <div class="row g-2 align-items-center fila-producto-orden">
                                        <div class="col-7 col-md-8">
                                            <select name="producto" class="input-cafe select-prod-orden" onchange="recalcularTotalOrden()" required>
                                                <option value="" data-precio="0">— Selecciona un producto —</option>
                                                <c:forEach var="item" items="${itemsMenu}">
                                                    <option value="${item.nombre}"
                                                            data-precio="${item.precio}"
                                                            ${det.producto == item.nombre ? 'selected' : ''}>
                                                        <c:out value="${item.nombre}"/> — $<fmt:formatNumber value="${item.precio}" minFractionDigits="2"/> (${item.stockActual} disp.)
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div class="col-3 col-md-2">
                                            <input type="number" name="cantidad" min="1" max="20"
                                                   value="${det.cantidad}"
                                                   class="input-cafe text-center input-cant-orden"
                                                   oninput="recalcularTotalOrden()" required>
                                        </div>
                                        <div class="col-2 col-md-2 text-end">
                                            <button type="button" class="btn btn-outline-danger btn-sm w-100 py-2"
                                                    onclick="quitarFilaProducto(this)">
                                                <i class="bi bi-x-lg"></i>
                                            </button>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>

                            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 pt-2 border-top">
                                <button type="button" class="btn btn-sm btn-outline-dark rounded-pill px-3 fw-semibold"
                                        onclick="agregarFilaProducto()">
                                    <i class="bi bi-plus-circle me-1"></i> Agregar otro producto
                                </button>

                                <div class="d-flex align-items-center gap-3">
                                    <span class="fw-bold">
                                        Total: <span id="spanTotalOrden" class="precio-producto">$0.00</span>
                                    </span>
                                    <button type="submit" class="btn-pedir-turno" style="width: auto;">
                                        Guardar Cambios
                                    </button>
                                </div>
                            </div>
                        </form>
                    </c:when>

                    <c:otherwise>
                        <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
                            <h2 class="titulo-seccion mb-0">Registrar Venta en Caja</h2>

                            <c:if test="${not empty ultimoEnPila}">
                                <form action="${pageContext.request.contextPath}/cajero" method="post" class="m-0">
                                    <input type="hidden" name="accion" value="deshacer">
                                    <button type="submit" class="btn btn-sm btn-outline-danger rounded-pill px-3 fw-semibold">
                                        <i class="bi bi-arrow-counterclockwise me-1"></i> Deshacer último registro
                                    </button>
                                </form>
                            </c:if>
                        </div>

                        <form action="${pageContext.request.contextPath}/cajero" method="post">
                            <input type="hidden" name="accion" value="registrar">

                            <div class="mb-3">
                                <label class="form-label small fw-bold text-secondary mb-1">Nombre del Cliente:</label>
                                <input type="text" name="nombreCliente" class="input-cafe"
                                       placeholder="Nombre del estudiante o cliente..." required>
                            </div>

                            <label class="form-label small fw-bold text-secondary mb-2">
                                Productos de la venta (puedes agregar varios en la misma orden):
                            </label>
                            <div id="contenedorFilasProductos" class="d-flex flex-column gap-2 mb-3">
                                <div class="row g-2 align-items-center fila-producto-orden">
                                    <div class="col-7 col-md-8">
                                        <select name="producto" class="input-cafe select-prod-orden" onchange="recalcularTotalOrden()" required>
                                            <option value="" data-precio="0" selected>— Selecciona un producto —</option>
                                            <c:forEach var="item" items="${itemsMenu}">
                                                <option value="${item.nombre}"
                                                        data-precio="${item.precio}"
                                                        ${item.stockActual <= 0 ? 'disabled' : ''}>
                                                    <c:out value="${item.nombre}"/> — $<fmt:formatNumber value="${item.precio}" minFractionDigits="2"/> (${item.stockActual} disp.)
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-3 col-md-2">
                                        <input type="number" name="cantidad" min="1" max="20" value="1"
                                               class="input-cafe text-center input-cant-orden"
                                               oninput="recalcularTotalOrden()" required>
                                    </div>
                                    <div class="col-2 col-md-2 text-end">
                                        <button type="button" class="btn btn-outline-danger btn-sm w-100 py-2"
                                                onclick="quitarFilaProducto(this)">
                                            <i class="bi bi-x-lg"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>

                            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 pt-2 border-top">
                                <button type="button" class="btn btn-sm btn-outline-dark rounded-pill px-3 fw-semibold"
                                        onclick="agregarFilaProducto()">
                                    <i class="bi bi-plus-circle me-1"></i> Agregar otro producto
                                </button>

                                <div class="d-flex align-items-center gap-3">
                                    <span class="fw-bold">
                                        Total: <span id="spanTotalOrden" class="precio-producto">$0.00</span>
                                    </span>
                                    <button type="submit" class="btn-pedir-turno" style="width: auto;">
                                        Registrar Orden
                                    </button>
                                </div>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="card-blanca">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <h2 class="titulo-seccion mb-0">Historial de Órdenes y Cobros</h2>

                    <div class="d-flex flex-wrap gap-2">
                        <form action="${pageContext.request.contextPath}/cajero" method="get" class="d-flex gap-2">
                            <input type="text" name="buscar" class="input-cafe py-1 px-3"
                                   placeholder="Buscar por #ID o cliente..."
                                   value="<c:out value='${terminoBusqueda}'/>" style="width: 215px;">
                            <button type="submit" class="btn btn-sm btn-dark rounded-3 px-3">Buscar</button>
                            <c:if test="${not empty terminoBusqueda}">
                                <a href="${pageContext.request.contextPath}/cajero" class="btn btn-sm btn-outline-secondary rounded-3">Limpiar</a>
                            </c:if>
                        </form>

                        <form action="${pageContext.request.contextPath}/cajero" method="post" class="m-0">
                            <input type="hidden" name="accion" value="ordenar">
                            <button type="submit" class="btn btn-sm btn-outline-success rounded-3 fw-semibold">
                                <i class="bi bi-sort-alpha-down"></i> Ordenar A-Z
                            </button>
                        </form>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>#</th>
                                <th>Cliente</th>
                                <th>Orden</th>
                                <th>Total</th>
                                <th>Hora</th>
                                <th>Estado</th>
                                <th class="text-end">Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty listaPedidos}">
                                    <tr>
                                        <td colspan="7" class="text-center text-muted py-4">No hay órdenes registradas.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="p" items="${listaPedidos}">
                                        <tr>
                                            <td class="fw-bold">#<c:out value="${p.id}"/></td>
                                            <td class="fw-semibold"><c:out value="${p.nombreCliente}"/></td>
                                            <td><c:out value="${p.producto}"/></td>
                                            <td class="fw-bold text-success">$<fmt:formatNumber value="${p.precio}" minFractionDigits="2"/></td>
                                            <td class="text-muted small"><c:out value="${p.hora}"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${p.estado == 'Esperando'}">
                                                        <span class="badge-esperando-amarillo">⏳ Esperando</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge-stock">✅ Cobrado</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end">
                                                <c:if test="${p.estado == 'Esperando'}">
                                                    <form action="${pageContext.request.contextPath}/cajero" method="post" class="d-inline m-0 me-1">
                                                        <input type="hidden" name="accion" value="cobrarId">
                                                        <input type="hidden" name="id" value="${p.id}">
                                                        <button type="submit" class="btn btn-sm btn-success px-2 py-1" title="Cobrar y entregar">
                                                            <i class="bi bi-cash-coin"></i>
                                                        </button>
                                                    </form>
                                                </c:if>
                                                <a href="${pageContext.request.contextPath}/cajero?editarId=${p.id}#formCaja"
                                                   class="btn btn-sm btn-light border text-primary px-2 py-1 me-1" title="Editar orden">
                                                    <i class="bi bi-pencil-square"></i>
                                                </a>
                                                <form action="${pageContext.request.contextPath}/cajero" method="post" class="d-inline m-0">
                                                    <input type="hidden" name="accion" value="eliminar">
                                                    <input type="hidden" name="id" value="${p.id}">
                                                    <button type="submit" class="btn btn-sm btn-light border text-danger px-2 py-1" title="Cancelar orden">
                                                        <i class="bi bi-trash"></i>
                                                    </button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>

        </div>

        <div class="col-lg-4">

            <div class="card-blanca mb-4">
                <h2 class="titulo-seccion">Corte de Caja</h2>
                <div class="box-esperando-contador mb-2">
                    <span class="fw-bold small">Total cobrado hoy:</span>
                    <span class="precio-producto">$<fmt:formatNumber value="${totalVendidoDia}" minFractionDigits="2"/></span>
                </div>
                <div class="box-esperando-contador mb-0">
                    <span class="fw-bold small">Órdenes atendidas:</span>
                    <span class="numero-esperando-badge"><c:out value="${pedidosAtendidosDia}"/></span>
                </div>
            </div>

            <div class="card-blanca">
                <h2 class="titulo-seccion">Fila de Atención</h2>

                <div class="box-esperando-contador">
                    <span class="fw-bold small">Estudiantes esperando:</span>
                    <span class="numero-esperando-badge"><c:out value="${clientesEsperando}"/></span>
                </div>

                <c:if test="${not empty filaAtencion}">
                    <form action="${pageContext.request.contextPath}/cajero" method="post" class="mb-3">
                        <input type="hidden" name="accion" value="atender">
                        <button type="submit" class="btn-entrar-sistema m-0">
                            <i class="bi bi-cash-stack me-1"></i>
                            Cobrar Turno #1: <c:out value="${siguienteEnFila.nombreCliente}"/>
                            ($<fmt:formatNumber value="${siguienteEnFila.precio}" minFractionDigits="2"/>)
                        </button>
                    </form>
                </c:if>

                <div class="mb-3">
                    <label for="inputUbicarFilaCajero" class="fw-bold small d-block mb-2">
                        Ubicar cliente en fila
                    </label>
                    <input type="text" id="inputUbicarFilaCajero" class="input-cafe"
                           placeholder="Escribe nombre o producto..."
                           oninput="filtrarFilaAtencion(this.value)">
                </div>

                <div id="listaFilaAtencion">
                    <c:choose>
                        <c:when test="${empty filaAtencion}">
                            <div class="text-center text-muted small py-4">
                                No hay clientes esperando en la fila.
                            </div>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="p" items="${filaAtencion}" varStatus="st">
                                <div class="turno-item-card fila-turno-item"
                                     data-nombre="<c:out value='${p.nombreCliente}'/>"
                                     data-producto="<c:out value='${p.producto}'/>">
                                    <div class="d-flex align-items-center gap-3">
                                        <span class="turno-circulo">${st.index + 1}</span>
                                        <div>
                                            <div class="fw-bold small text-dark"><c:out value="${p.nombreCliente}"/></div>
                                            <div class="text-muted" style="font-size: 0.78rem;">
                                                <c:out value="${p.producto}"/> •
                                                <strong>$<fmt:formatNumber value="${p.precio}" minFractionDigits="2"/></strong> •
                                                <c:out value="${p.hora}"/>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="d-flex align-items-center gap-1">
                                        <a href="${pageContext.request.contextPath}/cajero?editarId=${p.id}#formCaja"
                                           class="btn btn-sm btn-light border text-primary px-2 py-1"
                                           title="Modificar orden">
                                            <i class="bi bi-pencil-square"></i>
                                        </a>
                                        <form action="${pageContext.request.contextPath}/cajero" method="post" class="m-0 d-inline">
                                            <input type="hidden" name="accion" value="eliminar">
                                            <input type="hidden" name="id" value="${p.id}">
                                            <button type="submit" class="btn btn-sm btn-light border text-danger px-2 py-1"
                                                    title="Cancelar orden">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

        </div>

    </div>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>    function filtrarCategoria(categoria, btnEl) {
        const botones = document.querySelectorAll('.btn-filtro-cat');
        for (let i = 0; i < botones.length; i++) {
            botones[i].classList.remove('active');
        }
        btnEl.classList.add('active');

        const tarjetas = document.querySelectorAll('.item-menu-col');
        for (let i = 0; i < tarjetas.length; i++) {
            const catItem = tarjetas[i].getAttribute('data-categoria');
            if (categoria === 'Todos' || catItem === categoria) {
                tarjetas[i].style.display = '';
            } else {
                tarjetas[i].style.display = 'none';
            }
        }
    }

    function filtrarFilaAtencion(texto) {
        const criterio = (texto || '').trim().toLowerCase();
        const items = document.querySelectorAll('.fila-turno-item');
        for (let i = 0; i < items.length; i++) {
            const nombre = (items[i].getAttribute('data-nombre') || '').toLowerCase();
            const prod = (items[i].getAttribute('data-producto') || '').toLowerCase();
            if (criterio === '' || nombre.indexOf(criterio) !== -1 || prod.indexOf(criterio) !== -1) {
                items[i].style.display = '';
            } else {
                items[i].style.display = 'none';
            }
        }
    }

    function agregarFilaProducto(nombrePreseleccionado) {
        const contenedor = document.getElementById('contenedorFilasProductos');
        const primeraFila = contenedor.querySelector('.fila-producto-orden');
        if (!primeraFila) return;

        const clon = primeraFila.cloneNode(true);
        const select = clon.querySelector('.select-prod-orden');
        const inputCant = clon.querySelector('.input-cant-orden');
        select.selectedIndex = 0;
        inputCant.value = 1;

        if (nombrePreseleccionado) {
            for (let i = 0; i < select.options.length; i++) {
                if (select.options[i].value === nombrePreseleccionado) {
                    select.selectedIndex = i;
                    break;
                }
            }
        }
        contenedor.appendChild(clon);
        recalcularTotalOrden();
    }

    function quitarFilaProducto(btnEl) {
        const contenedor = document.getElementById('contenedorFilasProductos');
        const filas = contenedor.querySelectorAll('.fila-producto-orden');
        const fila = btnEl.closest('.fila-producto-orden');
        if (!fila) return;

        if (filas.length <= 1) {
            const sel = fila.querySelector('.select-prod-orden');
            const cant = fila.querySelector('.input-cant-orden');
            if (sel) sel.selectedIndex = 0;
            if (cant) cant.value = 1;
            recalcularTotalOrden();
            return;
        }
        fila.remove();
        recalcularTotalOrden();
    }

    function agregarProductoDesdeMenu(nombreProducto) {
        const contenedor = document.getElementById('contenedorFilasProductos');
        const filas = contenedor.querySelectorAll('.fila-producto-orden');

        for (let i = 0; i < filas.length; i++) {
            const sel = filas[i].querySelector('.select-prod-orden');
            const cant = filas[i].querySelector('.input-cant-orden');
            if (sel && sel.value === nombreProducto) {
                cant.value = parseInt(cant.value || '1', 10) + 1;
                recalcularTotalOrden();
                document.getElementById('formCaja').scrollIntoView({behavior: 'smooth'});
                return;
            }
        }

        for (let i = 0; i < filas.length; i++) {
            const sel = filas[i].querySelector('.select-prod-orden');
            const cant = filas[i].querySelector('.input-cant-orden');
            if (sel && sel.value === '') {
                for (let j = 0; j < sel.options.length; j++) {
                    if (sel.options[j].value === nombreProducto) {
                        sel.selectedIndex = j;
                        break;
                    }
                }
                if (cant) cant.value = 1;
                recalcularTotalOrden();
                document.getElementById('formCaja').scrollIntoView({behavior: 'smooth'});
                return;
            }
        }

        agregarFilaProducto(nombreProducto);
        document.getElementById('formCaja').scrollIntoView({behavior: 'smooth'});
    }

    function recalcularTotalOrden() {
        const contenedor = document.getElementById('contenedorFilasProductos');
        if (!contenedor) return;
        const filas = contenedor.querySelectorAll('.fila-producto-orden');
        let total = 0;
        for (let i = 0; i < filas.length; i++) {
            const sel = filas[i].querySelector('.select-prod-orden');
            const cantInput = filas[i].querySelector('.input-cant-orden');
            if (sel && sel.selectedIndex >= 0 && cantInput) {
                const opt = sel.options[sel.selectedIndex];
                const precio = parseFloat(opt.getAttribute('data-precio') || '0');
                const cant = Math.max(1, parseInt(cantInput.value || '1', 10));
                total += precio * cant;
            }
        }
        const spanTotal = document.getElementById('spanTotalOrden');
        if (spanTotal) {
            spanTotal.textContent = '$' + total.toFixed(2);
        }
    }

    document.addEventListener('DOMContentLoaded', recalcularTotalOrden);
</script>
</body>
</html>
