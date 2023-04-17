package com.tomuli.core;


import com.tomuli.activities.Shaft;
import com.tomuli.model.ListComment;

public class CommentFilterMapper extends Mapper<ListComment> {

    @Override
    public ListComment apply(ListComment listComment) {

/*        if (Shaft.sSettings.isFilterComment()) {
            listComment.getComments().removeIf(CommentFilter::judge);
        }*/

        return listComment;
    }
}
