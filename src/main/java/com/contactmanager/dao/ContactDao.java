package com.contactmanager.dao;

import com.contactmanager.model.Contact;
import java.util.List;

public interface ContactDao {

    void add(Contact contact);

    Contact getById(int id);

    List<Contact> getAll();

    void update(Contact contact);

    void delete(int id);

    int getNextId();

    List<Contact> filterExact(String field, String value);

    List<Contact> filterLike(String field, String value);
}
