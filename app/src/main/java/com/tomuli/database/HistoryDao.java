package com.tomuli.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.tomuli.feature.FeatureEntity;

import java.util.List;

@Dao
public interface HistoryDao {
    /**
     * 新增一个浏览历史
     *
     * @param letterHistoryEntity
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(LetterHistoryEntity letterHistoryEntity);

    /**
     * 删除一个浏览历史
     *
     * @param userEntity
     */
    @Delete
    void delete(LetterHistoryEntity userEntity);

    /**
     *
     */
    @Query("DELETE FROM letter_table")
    void deleteAllHistory();

    /**
     * 分页查询所有浏览历史
     *
     * @param limit
     * @param offset
     * @return
     */
    @Query("SELECT * FROM letter_table ORDER BY time DESC LIMIT :limit OFFSET :offset")
    List<LetterHistoryEntity> getAllViewHistory(int limit, int offset);

    /**
     * 查询所有浏览历史
     *
     * @return
     */
    @Query("SELECT * FROM letter_table")
    List<LetterHistoryEntity> getAllViewHistoryEntities();

    /**
     * 新增一个用户
     *
     * @param userEntity
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(UserEntity userEntity);

    /**
     * 删除一个用户
     *
     * @param userEntity
     */
    @Delete
    void deleteUser(UserEntity userEntity);

    @Query("SELECT * FROM user_table ORDER BY loginTime DESC")
    List<UserEntity> getAllUser();

    @Query("SELECT * FROM user_table limit 1")
    UserEntity getCurrentUser();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertFeature(FeatureEntity holder);
}
