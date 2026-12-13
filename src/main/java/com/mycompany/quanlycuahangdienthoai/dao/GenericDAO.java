package com.mycompany.quanlycuahangdienthoai.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Giao diện DAO dùng chung cho các thao tác CRUD và tìm kiếm trên CSDL.
 *
 * @param <T>  Kiểu lớp Model
 * @param <ID> Kiểu khóa chính
 */
public interface GenericDAO<T, ID> {

    List<T> findAll() throws SQLException;

    Optional<T> findById(ID id) throws SQLException;

    List<T> search(String keyword) throws SQLException;

    boolean insert(T entity) throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(ID id) throws SQLException;
}
