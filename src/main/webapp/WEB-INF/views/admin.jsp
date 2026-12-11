<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PuntoCafé UTEZ — Administrador</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/img/favicon.svg">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/estilos.css" rel="stylesheet">
</head>
<body>

<header class="navbar-puntocafe">
    <a href="${pageContext.request.contextPath}/admin" class="navbar-brand-group">
        <div class="navbar-logo-circle">
            <i class="bi bi-cup-hot-fill"></i>
        </div>
        <span class="navbar-title">PuntoCafé UTEZ</span>
        <span class="badge-rol-beige">Administrador</span>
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

    <c:if test="${not empty sessionScope.mensajeAdmin}">
        <div class="alert ${sessionScope.mensajeAdmin.startsWith('ERROR') ? 'alert-danger' : 'alert-success'} alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
            <i class="bi ${sessionScope.mensajeAdmin.startsWith('ERROR') ? 'bi-exclamation-triangle-fill' : 'bi-check-circle-fill'} me-1"></i>
            <c:out value="${sessionScope.mensajeAdmin}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
        </div>
        <c:remove var="mensajeAdmin" scope="session"/>
    </c:if>

    <div class="row g-4">

        <div class="col-lg-8">

            <div class="card-blanca mb-4">
                <h2 class="titulo-seccion">Menú de Cafetería y Control de Stock</h2>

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

                                    <form action="${pageContext.request.contextPath}/admin" method="post"
                                          class="d-flex align-items-center justify-content-between gap-1 mb-2">
                                        <input type="hidden" name="accion" value="ajustarStock">
                                        <input type="hidden" name="indice" value="${item.indice}">
                                        <span class="text-muted" style="font-size: 0.76rem;">Stock:</span>
                                        <input type="number" name="nuevoStock" min="0" max="999"
                                               value="${item.stockActual}"
                                               class="input-cafe text-center py-1 px-2"
                                               style="width: 72px; font-size: 0.82rem; font-weight: 700;">
                                        <button type="submit" class="btn btn-sm btn-dark py-1 px-2" style="font-size: 0.75rem;">
                                            Actualizar
                                        </button>
                                    </form>

                                    <div class="d-flex justify-content-between align-items-center pt-1">
                                        <span class="badge-stock ${item.stockActual <= 0 ? 'badge-stock-agotado' : ''}">
                                            ${item.stockActual <= 0 ? 'Agotado' : 'Disponible'} (${item.stockActual} uds.)
                                        </span>

                                        <div class="d-flex gap-1">
                                            <a href="${pageContext.request.contextPath}/admin?editarProd=${item.indice}#formProducto"
                                               class="btn btn-sm btn-light border text-primary px-2 py-1"
                                               title="Editar nombre, categoría o precio">
                                                <i class="bi bi-pencil-square"></i>
                                            </a>
                                            <form action="${pageContext.request.contextPath}/admin" method="post" class="m-0 d-inline">
                                                <input type="hidden" name="accion" value="eliminarProducto">
                                                <input type="hidden" name="indice" value="${item.indice}">
                                                <button type="submit" class="btn btn-sm btn-light border text-danger px-2 py-1"
                                                        title="Eliminar producto del menú">
                                                    <i class="bi bi-trash"></i>
                                                </button>
                                            </form>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <div class="card-blanca mb-4" id="formProducto">
                <c:choose>
                    <c:when test="${not empty productoEditar}">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="titulo-seccion mb-0">
                                Modificar Producto [<c:out value="${productoEditar.indice}"/>]: <c:out value="${productoEditar.nombre}"/>
                            </h2>
                            <a href="${pageContext.request.contextPath}/admin" class="btn btn-sm btn-outline-secondary rounded-pill px-3">
                                Cancelar edición
                            </a>
                        </div>
                        <form action="${pageContext.request.contextPath}/admin" method="post">
                            <input type="hidden" name="accion" value="modificarProducto">
                            <input type="hidden" name="indice" value="${productoEditar.indice}">
                            <div class="row g-3 align-items-end">
                                <div class="col-md-4">
                                    <label class="form-label small fw-bold text-secondary mb-1">Nombre del Producto</label>
                                    <input type="text" name="nombre" class="input-cafe"
                                           value="<c:out value='${productoEditar.nombre}'/>" required>
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-bold text-secondary mb-1">Categoría</label>
                                    <select name="categoria" class="input-cafe" required>
                                        <option value="Bebidas" ${productoEditar.categoria == 'Bebidas' ? 'selected' : ''}>Bebidas</option>
                                        <option value="Comida" ${productoEditar.categoria == 'Comida' ? 'selected' : ''}>Comida</option>
                                        <option value="Postres" ${productoEditar.categoria == 'Postres' ? 'selected' : ''}>Postres</option>
                                    </select>
                                </div>
                                <div class="col-md-2">
                                    <label class="form-label small fw-bold text-secondary mb-1">Precio ($)</label>
                                    <input type="number" step="0.50" min="0" name="precio" class="input-cafe"
                                           value="${productoEditar.precio}" required>
                                </div>
                                <div class="col-md-3 d-flex gap-2">
                                    <div class="w-50">
                                        <label class="form-label small fw-bold text-secondary mb-1">Stock</label>
                                        <input type="number" min="0" name="stock" class="input-cafe"
                                               value="${productoEditar.stockActual}" required>
                                    </div>
                                    <button type="submit" class="btn-pedir-turno w-50">Guardar</button>
                                </div>
                            </div>
                        </form>
                    </c:when>

                    <c:otherwise>
                        <h2 class="titulo-seccion mb-3">Agregar Nuevo Producto al Menú</h2>
                        <form action="${pageContext.request.contextPath}/admin" method="post">
                            <input type="hidden" name="accion" value="agregarProducto">
                            <div class="row g-3 align-items-end">
                                <div class="col-md-4">
                                    <label class="form-label small fw-bold text-secondary mb-1">Nombre del Producto</label>
                                    <input type="text" name="nombre" class="input-cafe"
                                           placeholder="Ej. Chilaquiles / Capuchino" required>
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-bold text-secondary mb-1">Categoría</label>
                                    <select name="categoria" class="input-cafe" required>
                                        <option value="Bebidas">Bebidas</option>
                                        <option value="Comida">Comida</option>
                                        <option value="Postres">Postres</option>
                                    </select>
                                </div>
                                <div class="col-md-2">
                                    <label class="form-label small fw-bold text-secondary mb-1">Precio ($)</label>
                                    <input type="number" step="0.50" min="0" name="precio" class="input-cafe"
                                           placeholder="35.00" required>
                                </div>
                                <div class="col-md-3 d-flex gap-2">
                                    <div class="w-50">
                                        <label class="form-label small fw-bold text-secondary mb-1">Stock</label>
                                        <input type="number" min="0" name="stock" class="input-cafe"
                                               placeholder="15" required>
                                    </div>
                                    <button type="submit" class="btn-pedir-turno w-50">Agregar</button>
                                </div>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="card-blanca">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <h2 class="titulo-seccion mb-0">Reporte de Ventas y Pedidos del Día</h2>

                    <div class="d-flex flex-wrap gap-2">
                        <form action="${pageContext.request.contextPath}/admin" method="get" class="d-flex gap-2">
                            <input type="text" name="buscar" class="input-cafe py-1 px-3"
                                   placeholder="Buscar por #ID o cliente..."
                                   value="<c:out value='${terminoBusqueda}'/>" style="width: 215px;">
                            <button type="submit" class="btn btn-sm btn-dark rounded-3 px-3">Buscar</button>
                            <c:if test="${not empty terminoBusqueda}">
                                <a href="${pageContext.request.contextPath}/admin" class="btn btn-sm btn-outline-secondary rounded-3">Limpiar</a>
                            </c:if>
                        </form>

                        <form action="${pageContext.request.contextPath}/admin" method="post" class="m-0">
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
                                <th>Productos</th>
                                <th>Total</th>
                                <th>Hora</th>
                                <th>Estado</th>
                                <th class="text-end">Acción</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty listaPedidos}">
                                    <tr>
                                        <td colspan="7" class="text-center text-muted py-4">No hay pedidos registrados.</td>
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
                                                <form action="${pageContext.request.contextPath}/admin" method="post" class="m-0 d-inline">
                                                    <input type="hidden" name="accion" value="eliminarPedido">
                                                    <input type="hidden" name="id" value="${p.id}">
                                                    <button type="submit" class="btn btn-sm btn-light border text-danger px-2 py-1"
                                                            title="Eliminar pedido">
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
                <h2 class="titulo-seccion">Balance de Ventas del Día</h2>

                <div class="box-esperando-contador mb-2">
                    <span class="fw-bold small">Ingresos cobrados hoy:</span>
                    <span class="precio-producto">$<fmt:formatNumber value="${totalVendidoDia}" minFractionDigits="2"/></span>
                </div>
                <div class="box-esperando-contador mb-2">
                    <span class="fw-bold small">Total de órdenes del día:</span>
                    <span class="numero-esperando-badge"><c:out value="${totalPedidos}"/></span>
                </div>
                <div class="box-esperando-contador mb-2">
                    <span class="fw-bold small">Órdenes entregadas:</span>
                    <span class="numero-esperando-badge"><c:out value="${pedidosAtendidosDia}"/></span>
                </div>
                <div class="box-esperando-contador mb-0">
                    <span class="fw-bold small">En fila de espera:</span>
                    <span class="numero-esperando-badge"><c:out value="${clientesEsperando}"/></span>
                </div>
            </div>

            <div class="card-blanca">
                <h2 class="titulo-seccion">Usuarios y Personal</h2>

                <form action="${pageContext.request.contextPath}/admin" method="post" class="mb-3 pb-3 border-bottom">
                    <input type="hidden" name="accion" value="crearUsuario">
                    <div class="mb-2">
                        <input type="text" name="nombreCompleto" class="input-cafe py-2"
                               placeholder="Nombre completo..." required>
                    </div>
                    <div class="mb-2">
                        <input type="email" name="correo" class="input-cafe py-2"
                               placeholder="correo@utez.edu.mx" required>
                    </div>
                    <div class="row g-2 mb-2">
                        <div class="col-6">
                            <select name="rol" class="input-cafe py-2">
                                <option value="Cajero">Rol: Cajero</option>
                                <option value="Administrador">Rol: Administrador</option>
                                <option value="Estudiante">Rol: Estudiante</option>
                            </select>
                        </div>
                        <div class="col-6">
                            <input type="password" name="password" class="input-cafe py-2"
                                   placeholder="Contraseña" required>
                        </div>
                    </div>
                    <button type="submit" class="btn-entrar-sistema py-2 mt-1">
                        Registrar Usuario
                    </button>
                </form>

                <div style="max-height: 330px; overflow-y: auto;">
                    <c:forEach var="u" items="${listaUsuarios}">
                        <div class="turno-item-card">
                            <div>
                                <div class="fw-bold small text-dark"><c:out value="${u.nombreCompleto}"/></div>
                                <div class="text-muted" style="font-size: 0.75rem;"><c:out value="${u.correo}"/></div>
                            </div>
                            <form action="${pageContext.request.contextPath}/admin" method="post" class="m-0">
                                <input type="hidden" name="accion" value="cambiarRolUsuario">
                                <input type="hidden" name="idUsuario" value="${u.id}">
                                <select name="nuevoRol" class="form-select form-select-sm fw-semibold"
                                        style="font-size: 0.75rem; width: auto;" onchange="this.form.submit()">
                                    <option value="Estudiante" ${u.rol == 'Estudiante' ? 'selected' : ''}>Estudiante</option>
                                    <option value="Cajero" ${u.rol == 'Cajero' ? 'selected' : ''}>Cajero</option>
                                    <option value="Administrador" ${u.rol == 'Administrador' ? 'selected' : ''}>Admin</option>
                                </select>
                            </form>
                        </div>
                    </c:forEach>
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
</script>
</body>
</html>
