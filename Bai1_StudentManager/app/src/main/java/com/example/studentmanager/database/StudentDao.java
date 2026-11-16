package com.example.studentmanager.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studentmanager.models.Student;
import java.util.List;

@Dao
public interface StudentDao {

    @Query("SELECT * FROM students ORDER BY id ASC")
    List<Student> getAll();

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    Student getById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Student> students);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Student student);

    @Update
    void update(Student student);

    @Delete
    void delete(Student student);

    @Query("DELETE FROM students WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM students")
    void deleteAll();
}
