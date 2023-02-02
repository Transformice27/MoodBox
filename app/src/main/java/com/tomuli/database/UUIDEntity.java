package com.tomuli.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.reflect.TypeToken;
import com.tomuli.activities.Shaft;
import com.tomuli.core.IDWithList;
import com.tomuli.models.LettersBean;

import java.util.List;

@Entity(tableName = "uuid_list_table")
public final class UUIDEntity implements IDWithList<LettersBean> {

    @NonNull
    @PrimaryKey()
    private String uuid;
    private String listJson;

    @NonNull
    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        if (uuid != null) {
            this.uuid = uuid;
        }
    }

    public String getListJson() {
        return listJson;
    }

    public void setListJson(String listJson) {
        this.listJson = listJson;
    }

    @Override
    public String toString() {
        return "UUIDEntity{" +
                "uuid='" + uuid + '\'' +
                ", listJson='" + listJson + '\'' +
                '}';
    }

    @Override
    public String getUUID() {
        return uuid;
    }

    @Override
    public List<LettersBean> getList() {
        return Shaft.sGson.fromJson(listJson, new TypeToken<List<LettersBean>>(){}.getType());
    }
}
