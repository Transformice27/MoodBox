package com.tomuli.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

//推荐页面保存列表数据，调试用,免得每次都去请求接口，慢的一比
@Dao
public interface LetterRecmdDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(LetterRecmdEntity userEntity);

    @Insert
    void insertAll(List<LetterRecmdEntity> userEntities);

    @Delete
    void delete(LetterRecmdEntity userEntity);


    @Query("SELECT * FROM (SELECT * FROM letter_recmd_table ORDER BY time DESC LIMIT 20) ORDER BY time")
    List<LetterRecmdEntity> getAll();

}
