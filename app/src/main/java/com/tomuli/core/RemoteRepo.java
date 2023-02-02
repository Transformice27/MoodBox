package com.tomuli.core;

import com.tomuli.http.NullCtrl;
import com.tomuli.interfaces.ListShow;
import com.tomuli.utils.Common;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

/**
 * 加载路由导航
 * @param <Response>
 */
public abstract class RemoteRepo<Response extends ListShow<?>> extends BaseRepo {

    private Observable<? extends Response> mApi;
    private final Function<? super Response, Response> mFunction;
    protected String nextUrl = "";

    public RemoteRepo() {
        mFunction = mapper();
    }

    public abstract Observable<? extends Response> initApi();

    public abstract Observable<? extends Response> initNextApi();

    public void getFirstData(NullCtrl<Response> nullCtrl) {
        mApi = initApi();
        Common.showLog(mApi);
        if (mApi != null) {
        Common.showLog("mApi不为空");
            mApi.subscribeOn(Schedulers.newThread())
                    .map(mFunction)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(nullCtrl);
        }
    }

    public void getNextData(NullCtrl<Response> nullCtrl) {
        mApi = initNextApi();
        if (mApi != null) {
            mApi.subscribeOn(Schedulers.newThread())
                    .map(mFunction)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(nullCtrl);
        }
    }

    public Function<? super Response, Response> mapper() {
        return new Mapper<>();
    }

    public String getNextUrl() {
        return nextUrl;
    }

    public void setNextUrl(String nextUrl) {
        this.nextUrl = nextUrl;
    }

    public boolean hasEffectiveUserFollowStatus() {
        return true;
    }
}
