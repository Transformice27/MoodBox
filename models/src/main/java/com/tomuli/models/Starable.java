package com.tomuli.models;

/**
 * 可点赞的
 */
public interface Starable {

    int getItemID();

    void setItemID(int id);

    boolean isItemLiked();

    void setItemLiked(boolean isLiked);
}
