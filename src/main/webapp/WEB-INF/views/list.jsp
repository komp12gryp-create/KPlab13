<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Контакти — Список</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="container">
    <h1>Список контактів</h1>

    <a href="contacts?action=create" class="btn btn-add">+ Додати контакт</a>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Ім'я</th>
            <th>Телефон</th>
            <th>Email</th>
            <th>Дії</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="contact" items="${contacts}">
            <tr>
                <td>${contact.id}</td>
                <td>${contact.name}</td>
                <td>${contact.phone}</td>
                <td>${contact.email}</td>
                <td class="actions">
                    <a href="contacts?action=edit&id=${contact.id}" class="btn btn-edit">Редагувати</a>
                    <a href="contacts?action=delete&id=${contact.id}" class="btn btn-delete"
                       onclick="return confirm('Видалити контакт?')">Видалити</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty contacts}">
            <tr>
                <td colspan="5" class="empty-message">Контактів не знайдено</td>
            </tr>
        </c:if>
        </tbody>
    </table>
</div>

</body>
</html>
