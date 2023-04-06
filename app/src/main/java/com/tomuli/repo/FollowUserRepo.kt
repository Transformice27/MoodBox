package com.tomuli.repo

import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListUser
import io.reactivex.Observable

class FollowUserRepo(
    private val userID: Int,
    private val starType: String?
) : RemoteRepo<ListUser>() {

    override fun initApi(): Observable<ListUser> {
        return Retro.getAppApi().getFollowUser(token(), userID)
    }

    override fun initNextApi(): Observable<ListUser> {
        return Retro.getAppApi().getNextUser(token(), nextUrl)
    }
}
