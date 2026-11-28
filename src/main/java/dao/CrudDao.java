package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak CRUD generik untuk semua data master (Materi 06 interface + generics).
 */
public interface CrudDao<T> {

    List<T> findAll() throws SQLException;

    T findById(int id) throws SQLException;

    void insert(T data) throws SQLException;

    void update(T data) throws SQLException;

    void delete(int id) throws SQLException;

    /** Aturan 7: data master yang sudah dipakai transaksi tidak boleh dihapus. */
    boolean isDipakai(int id) throws SQLException;
}
