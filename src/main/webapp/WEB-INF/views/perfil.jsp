<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="rutaInicioRol" value="${sessionScope.usuarioActivo.rol == 'Administrador' ? '/admin' : (sessionScope.usuarioActivo.rol == 'Cajero' ? '/cajero' : '/cliente')}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mi Perfil — PuntoCafé UTEZ</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/img/favicon.svg">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/estilos.css" rel="stylesheet">
</head>
<body>

<header class="navbar-puntocafe">
    <a href="${pageContext.request.contextPath}${rutaInicioRol}" class="navbar-brand-group">
        <div class="navbar-logo-circle">
            <i class="bi bi-cup-hot-fill"></i>
        </div>
        <span class="navbar-title">PuntoCafé UTEZ</span>
        <span class="badge-rol-beige">
            <c:out value="${sessionScope.usuarioActivo.rol == 'Estudiante' ? 'Estudiante / Cliente' : sessionScope.usuarioActivo.rol}"/>
        </span>
    </a>

    <div class="navbar-actions-right">
        <a href="${pageContext.request.contextPath}/perfil" class="user-profile-pill">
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

<div class="subheader-perfil">
    <div class="subheader-perfil-inner">
        <a href="${pageContext.request.contextPath}${rutaInicioRol}" class="btn-volver-perfil">
            Volver
        </a>
        <h1 class="h5 fw-bold mb-0">Mi Perfil y Configuración de Cuenta</h1>
    </div>
</div>

<main class="main-container-cafe">

    <c:if test="${not empty sessionScope.exitoPerfil}">
        <div class="alert alert-success alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
            <i class="bi bi-check-circle-fill me-1"></i>
            <c:out value="${sessionScope.exitoPerfil}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
        </div>
        <c:remove var="exitoPerfil" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.errorPerfil}">
        <div class="alert alert-danger alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-1"></i>
            <c:out value="${sessionScope.errorPerfil}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
        </div>
        <c:remove var="errorPerfil" scope="session"/>
    </c:if>

    <div class="row g-4">

        <div class="col-lg-5">
            <div class="perfil-left-card">
                <div class="perfil-banner-top"></div>

                <div class="perfil-left-body">
                    <div class="d-flex justify-content-between align-items-start mb-3">
                        <div class="perfil-avatar-grande">
                            <c:out value="${sessionScope.usuarioActivo.iniciales}"/>
                        </div>
                        <span class="badge rounded-pill border text-secondary bg-light px-3 py-2 mt-3" style="font-size: 0.76rem;">
                            <c:out value="${sessionScope.usuarioActivo.rol == 'Estudiante' ? 'Estudiante / Cliente' : sessionScope.usuarioActivo.rol}"/>
                        </span>
                    </div>

                    <h2 class="h4 fw-bold mb-1">
                        <c:out value="${sessionScope.usuarioActivo.nombreCompleto}"/>
                    </h2>
                    <p class="text-muted small mb-4">
                        <c:out value="${sessionScope.usuarioActivo.correo}"/>
                    </p>

                    <div class="perfil-info-row">
                        <span class="text-muted">Teléfono:</span>
                        <span class="fw-bold"><c:out value="${sessionScope.usuarioActivo.telefono}"/></span>
                    </div>

                    <div class="perfil-info-row">
                        <span class="text-muted">Grado y Grupo:</span>
                        <span class="fw-bold"><c:out value="${sessionScope.usuarioActivo.gradoGrupo}"/></span>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-lg-7">
            <div class="card-blanca">
                <h2 class="titulo-seccion mb-4">Editar Información Personal</h2>

                <form action="${pageContext.request.contextPath}/perfil" method="post">
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="inputNombreCompleto" class="form-label fw-bold small text-secondary mb-1">
                                Nombre Completo *
                            </label>
                            <input type="text" id="inputNombreCompleto" name="nombreCompleto"
                                   class="input-cafe"
                                   value="<c:out value='${sessionScope.usuarioActivo.nombreCompleto}'/>" required>
                        </div>

                        <div class="col-md-6">
                            <label for="inputCorreo" class="form-label fw-bold small text-secondary mb-1">
                                Correo Institucional (@utez.edu.mx) *
                            </label>
                            <input type="email" id="inputCorreo" name="correo"
                                   class="input-cafe"
                                   value="<c:out value='${sessionScope.usuarioActivo.correo}'/>" required>
                        </div>
                    </div>

                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label for="inputTelefono" class="form-label fw-bold small text-secondary mb-1">
                                Teléfono de Contacto
                            </label>
                            <input type="text" id="inputTelefono" name="telefono"
                                   class="input-cafe"
                                   value="<c:out value='${sessionScope.usuarioActivo.telefono}'/>">
                        </div>
                    </div>

                    <div class="border-top pt-3 mb-3">
                        <span class="label-campo-upper mb-0">SEGURIDAD Y CONTRASEÑA (OPCIONAL)</span>
                    </div>

                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label for="inputPassActual" class="form-label fw-bold small text-secondary mb-1">
                                Contraseña Actual
                            </label>
                            <input type="password" id="inputPassActual" name="passwordActual"
                                   class="input-cafe" placeholder="••••••••">
                        </div>

                        <div class="col-md-6">
                            <label for="inputPassNueva" class="form-label fw-bold small text-secondary mb-1">
                                Nueva Contraseña
                            </label>
                            <input type="password" id="inputPassNueva" name="passwordNueva"
                                   class="input-cafe" placeholder="Mínimo 6 caracteres">
                        </div>
                    </div>

                    <div class="d-flex justify-content-end gap-2 pt-2">
                        <a href="${pageContext.request.contextPath}${rutaInicioRol}" class="btn-descartar">
                            Descartar Cambios
                        </a>
                        <button type="submit" class="btn-guardar-perfil">
                            Guardar Cambios en Perfil
                        </button>
                    </div>
                </form>
            </div>
        </div>

    </div>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
