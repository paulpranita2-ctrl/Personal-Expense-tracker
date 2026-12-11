package com.pets.storage;

import com.pets.exception.StorageException;
import java.util.List;

/** Generic storage contract so the file store could later be swapped for JDBC. */
public interface DataStore<T> {
    List<T> loadAll() throws StorageException;
    void saveAll(List<T> items) throws StorageException;
}
