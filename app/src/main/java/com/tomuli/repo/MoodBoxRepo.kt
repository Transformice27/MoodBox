package com.tomuli.repo


import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListArticle
import io.reactivex.Observable

open class MoodBoxRepo(
    private val dataType: String?,
    private val isHorizontal: Boolean
) : RemoteRepo<ListArticle>() {

    override fun initApi(): Observable<ListArticle> {
        return Retro.getAppApi().getArticles(dataType)
    }

    override fun initNextApi(): Observable<ListArticle>? {
        if (isHorizontal) {
            return null
        }
        return Retro.getAppApi().getNextArticles(nextUrl)
    }
}
