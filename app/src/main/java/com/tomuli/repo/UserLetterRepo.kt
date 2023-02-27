package com.tomuli.repo

import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListLetter
import com.tomuli.utils.Params
import io.reactivex.Observable

class UserLetterRepo(private val userID: Int) : RemoteRepo<ListLetter>() {

    override fun initApi(): Observable<ListLetter> {
        return Retro.getAppApi().getUserSubmitLetter(token(), userID)
    }

    override fun initNextApi(): Observable<ListLetter> {
        return Retro.getAppApi().getNextLetter(token(), nextUrl)
    }
}
