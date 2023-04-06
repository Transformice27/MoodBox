package com.tomuli.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface IMessageDao {
    /**
     * 新增一个浏览历史
     *
     * @param iMessageEntity
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(IMessageEntity iMessageEntity);

    @Query("SELECT * FROM imessage_table WHERE userID == :userID ORDER BY time DESC")
    List<IMessageEntity> getAllIMessagesByUserId(int userID);
}
