<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar Sesión — PuntoCafé UTEZ</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/img/favicon.svg">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/estilos.css" rel="stylesheet">
</head>
<body>

<div class="login-page-wrapper">
    <div class="login-split-card">

        <div class="login-left-panel">
            <div class="login-logo-circle">
                <i class="bi bi-cup-hot"></i>
            </div>
            <span class="login-badge-universitaria">CAFETERÍA UNIVERSITARIA</span>
            <h1 class="login-brand-title">PuntoCafé UTEZ</h1>
        </div>

        <div class="login-right-panel">

            <div id="panelLogin">
                <h2 class="login-heading mb-4">Iniciar Sesión</h2>

                <c:if test="${not empty errorLogin}">
                    <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3">
                        <i class="bi bi-exclamation-circle-fill me-1"></i>
                        <c:out value="${errorLogin}"/>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/login" method="post">
                    <input type="hidden" name="accion" value="login">

                    <label for="inputCredencial" class="label-campo-upper">
                        CORREO INSTITUCIONAL
                    </label>
                    <div class="input-icon-group">
                        <i class="bi bi-envelope"></i>
                        <input type="email" id="inputCredencial" name="credencial"
                               placeholder="ej. 20243tn045@utez.edu.mx"
                               value="<c:out value='${credencialPrevia}'/>" required>
                    </div>

                    <label for="inputPassword" class="label-campo-upper">
                        CONTRASEÑA
                    </label>
                    <div class="input-icon-group">
                        <i class="bi bi-lock"></i>
                        <input type="password" id="inputPassword" name="password"
                               placeholder="••••••••" required>
                    </div>

                    <button type="submit" class="btn-entrar-sistema">
                        Entrar al Sistema <i class="bi bi-arrow-right ms-1"></i>
                    </button>
                </form>

                <div class="text-center mt-3">
                    <a href="#" class="small fw-semibold text-decoration-none" style="color: #233329;"
                       onclick="mostrarRegistro(true); return false;">
                        ¿No tienes cuenta? Crear cuenta
                    </a>
                </div>
            </div>

            <div id="panelRegistro" style="display: none;">
                <h2 class="login-heading">Crear Cuenta</h2>
                <p class="login-subheading">
                    Registra tus datos institucionales para ingresar.
                </p>

                <form action="${pageContext.request.contextPath}/login" method="post">
                    <input type="hidden" name="accion" value="registro">

                    <label class="label-campo-upper">NOMBRE COMPLETO</label>
                    <div class="input-icon-group">
                        <i class="bi bi-person"></i>
                        <input type="text" name="nombreCompleto"
                               placeholder="ej. Joselyn Eunice Bustos Villasana" required>
                    </div>

                    <label class="label-campo-upper">CORREO INSTITUCIONAL (@UTEZ.EDU.MX)</label>
                    <div class="input-icon-group">
                        <i class="bi bi-envelope"></i>
                        <input type="email" name="correo"
                               placeholder="ej. 20253ds021@utez.edu.mx" required>
                    </div>

                    <label class="label-campo-upper">TELÉFONO</label>
                    <div class="input-icon-group">
                        <i class="bi bi-telephone"></i>
                        <input type="text" name="telefono"
                               placeholder="ej. 777 345 1290">
                    </div>

                    <label class="label-campo-upper">ROL EN EL SISTEMA</label>
                    <div class="mb-3">
                        <select name="rol" class="input-cafe">
                            <option value="Estudiante">Estudiante / Cliente</option>
                            <option value="Cajero">Cajero</option>
                            <option value="Administrador">Administrador</option>
                        </select>
                    </div>

                    <label class="label-campo-upper">CONTRASEÑA</label>
                    <div class="input-icon-group">
                        <i class="bi bi-lock"></i>
                        <input type="password" name="password"
                               placeholder="Mínimo 6 caracteres" required>
                    </div>

                    <button type="submit" class="btn-entrar-sistema">
                        Registrarme y Entrar <i class="bi bi-arrow-right ms-1"></i>
                    </button>
                </form>

                <div class="text-center mt-3">
                    <a href="#" class="small fw-semibold text-decoration-none" style="color: #233329;"
                       onclick="mostrarRegistro(false); return false;">
                        ← Ya tengo cuenta, iniciar sesión
                    </a>
                </div>
            </div>

        </div>

    </div>
</div>

<script>    function mostrarRegistro(verRegistro) {
        document.getElementById('panelLogin').style.display = verRegistro ? 'none' : 'block';
        document.getElementById('panelRegistro').style.display = verRegistro ? 'block' : 'none';
    }
</script>
</body>
</html>
