package com.tomuli.repo

import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListIMoodBox
import io.reactivex.Observable

class MoodBoxListRepo(private val userID: Int) : RemoteRepo<ListIMoodBox>() {
    override fun initApi(): Observable<ListIMoodBox> {
        return Retro.getAppApi().getUserMoodBox(token(), userID)
    }

    override fun initNextApi(): Observable<out ListIMoodBox> {
        return Retro.getAppApi().getNextMoodBox(token(), nextUrl)
    }
}