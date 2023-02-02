package com.tomuli.repo

import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListLetter
import io.reactivex.Observable

class RankLetterRepo(
    private val mode: String?,
    private val date: String?
) : RemoteRepo<ListLetter>() {

    override fun initApi(): Observable<ListLetter> {
        return Retro.getAppApi().getRank(mode, date)
    }

    override fun initNextApi(): Observable<ListLetter> {
        return Retro.getAppApi().getNextLetter(token(), nextUrl)
    }
}
