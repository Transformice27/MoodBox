package com.tomuli.repo

import android.content.Context
import com.scwang.smart.refresh.footer.ClassicsFooter
import com.scwang.smart.refresh.layout.api.RefreshFooter
import com.scwang.smart.refresh.layout.api.RefreshHeader
import com.tomuli.R
import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListLetter
import com.tomuli.view.MyDeliveryHeader
import io.reactivex.Observable
import io.reactivex.functions.Function

class RightRepo(var restrict: String?) : RemoteRepo<ListLetter>() {

    /*override fun initApi(): Observable<ListLetter> {
        return Retro.getAppApi().getFollowUserLetter(token(), restrict)
    }*/

    override fun initApi(): Observable<ListLetter> {
        return Retro.getAppApi().getUserSubmitLetter(token(), currentUserID())
    }

    override fun initNextApi(): Observable<ListLetter> {
        return Retro.getAppApi().getNextLetter(token(), nextUrl)
    }

    override fun getFooter(context: Context): RefreshFooter {
        @Suppress("DEPRECATION")
        return ClassicsFooter(context).setPrimaryColor(context.resources.getColor(R.color.fragment_center))
    }

    override fun getHeader(context: Context): RefreshHeader {
        return MyDeliveryHeader(context)
    }
/*
    override fun mapper(): Function<ListLetter, ListLetter> {
        return FilterMapper()
    }*/

/*    override fun localData(): Boolean {
        return Dev.isDev
    }*/
}
