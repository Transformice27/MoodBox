package com.tomuli.repo

import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListTrendingtag
import io.reactivex.Observable

class HotTagRepo(
    private val contentType: String?
) : RemoteRepo<ListTrendingtag>() {

    override fun initApi(): Observable<ListTrendingtag> {
        return Retro.getAppApi().getHotTags(token())
    }

    override fun initNextApi(): Observable<ListTrendingtag>? {
        return null
    }
}
