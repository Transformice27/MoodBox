package com.tomuli.repo


import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListFollows
import io.reactivex.Observable

open class MoodBoxRepo(
    private val dataType: String?,
    private val isHorizontal: Boolean
) : RemoteRepo<ListFollows>() {

    override fun initApi(): Observable<ListFollows> {
        return Retro.getAppApi().getFollows(token())
    }

    override fun initNextApi(): Observable<ListFollows>? {
        if (isHorizontal) {
            return null
        }
        return Retro.getAppApi().getNextArticles(nextUrl)
    }
}
