package com.tomuli.repo

import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListLetter
import com.tomuli.model.RecmdLetter
import com.tomuli.utils.Common

import io.reactivex.Observable

open class RecmdLetterRepo(
    private val dataType: String?
) : RemoteRepo<ListLetter>() {
    // 根据dataType返回Api
    override fun initApi(): Observable<RecmdLetter> {
        return if ("漫画" == dataType) {
            Retro.getAppApi().getRecmdManga()
        } else {
            Common.showLog("发送请求")
            Retro.getAppApi().getRecmdLetter(token())
        }
    }

    override fun initNextApi(): Observable<ListLetter> {
        Common.showLog("请求下一页" + nextUrl)
        return Retro.getAppApi().getNextLetter(token(), nextUrl)
    }
}
