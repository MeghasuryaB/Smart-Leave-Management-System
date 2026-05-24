<%-- index.jsp: redirect to login or dashboard --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% response.sendRedirect(request.getContextPath() + "/login"); %>
