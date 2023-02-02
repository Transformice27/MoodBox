package com.tomuli.core;

import com.tomuli.helper.LetterFilter;
import com.tomuli.interfaces.ListShow;
import com.tomuli.models.LettersBean;
import com.tomuli.models.NovelBean;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.functions.Function;

/**
 * 默认Mapper，从列表中隐藏掉包含“已屏蔽tag”的作品
 * @param <T>
 */
public class Mapper<T extends ListShow<?>> implements Function<T, T> {

    @Override
    public T apply(T t) {
        List<Object> dash = new ArrayList<>();
        for (Object o : t.getList()) {
            if (o instanceof LettersBean) {
                boolean isTagBanned = LetterFilter.judgeTag((LettersBean) o);
                boolean isIdBanned = LetterFilter.judgeID((LettersBean) o);
                boolean isUserBanned = LetterFilter.judgeUserID((LettersBean) o);
                if (isTagBanned || isIdBanned || isUserBanned) {
                    dash.add(o);
                }
            }
/*            if (o instanceof NovelBean) {
                boolean isTagBanned = LetterFilter.judgeTag((NovelBean) o);
                boolean isIdBanned = LetterFilter.judgeID((NovelBean) o);
                boolean isUserBanned = LetterFilter.judgeUserID((NovelBean) o);
                boolean isR18FilterBanned = LetterFilter.judgeR18Filter((NovelBean) o);
                if (isTagBanned || isIdBanned || isUserBanned || isR18FilterBanned) {
                    dash.add(o);
                }
            }*/
        }

        if (t.getList() != null && dash.size() != 0) {
            t.getList().removeAll(dash);
        }
        return t;
    }
}
