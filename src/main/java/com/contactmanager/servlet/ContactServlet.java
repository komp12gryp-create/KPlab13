package com.contactmanager.servlet;

import com.contactmanager.dao.JdbcContactDao;
import com.contactmanager.model.Contact;
import com.contactmanager.service.ContactService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

public class ContactServlet extends HttpServlet {

    private ContactService contactService;

    @Override
    public void init() throws ServletException {
        contactService = new ContactService(new JdbcContactDao());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            listContacts(request, response);
        } else if ("delete".equals(action)) {
            deleteContact(request, response);
        } else if ("edit".equals(action)) {
            showEditForm(request, response);
        } else if ("create".equals(action)) {
            showCreateForm(request, response);
        } else {
            listContacts(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");

        try {
            if (idParam == null || idParam.isEmpty()) {
                contactService.addContact(name, phone, email);
            } else {
                int id = Integer.parseInt(idParam);
                contactService.updateContact(id, name, phone, email);
            }
            response.sendRedirect("contacts");
        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", ex.getMessage());
            request.setAttribute("name", name);
            request.setAttribute("phone", phone);
            request.setAttribute("email", email);

            if (idParam != null && !idParam.isEmpty()) {
                request.setAttribute("contactId", idParam);
            }

            request.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(request, response);
        }
    }

    private void listContacts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Contact> contacts = contactService.getAllContacts();
        request.setAttribute("contacts", contacts);
        request.getRequestDispatcher("/WEB-INF/views/list.jsp").forward(request, response);
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = Integer.parseInt(request.getParameter("id"));
        Contact contact = contactService.getContactById(id);

        if (contact != null) {
            request.setAttribute("contactId", contact.getId());
            request.setAttribute("name", contact.getName());
            request.setAttribute("phone", contact.getPhone());
            request.setAttribute("email", contact.getEmail());
        }

        request.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(request, response);
    }

    private void deleteContact(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = Integer.parseInt(request.getParameter("id"));
        contactService.deleteContact(id);
        response.sendRedirect("contacts");
    }
}
