<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>
        <c:choose>
            <c:when test="${not empty contactId}">Редагування контакту</c:when>
            <c:otherwise>Додавання контакту</c:otherwise>
        </c:choose>
    </title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="container">
    <h1>
        <c:choose>
            <c:when test="${not empty contactId}">Редагування контакту</c:when>
            <c:otherwise>Додавання контакту</c:otherwise>
        </c:choose>
    </h1>

    <c:if test="${not empty error}">
        <div class="error-message">${error}</div>
    </c:if>

    <form action="contacts" method="post" class="contact-form">
        <c:if test="${not empty contactId}">
            <input type="hidden" name="id" value="${contactId}">
        </c:if>

        <div class="form-group">
            <label for="name">Ім'я:</label>
            <input type="text" id="name" name="name" value="${name}" placeholder="Введіть ім'я">
        </div>

        <div class="form-group">
            <label for="phone">Телефон:</label>
            <input type="text" id="phone" name="phone" value="${phone}" placeholder="Введіть телефон">
        </div>

        <div class="form-group">
            <label for="email">Email:</label>
            <input type="text" id="email" name="email" value="${email}" placeholder="Введіть email">
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-save">Зберегти</button>
            <a href="contacts" class="btn btn-cancel">Скасувати</a>
        </div>
    </form>
</div>

</body>
</html>
