package com.tomuli.repo


import com.tomuli.core.CommentFilterMapper
import com.tomuli.core.RemoteRepo
import com.tomuli.http.Retro
import com.tomuli.model.ListComment
import com.tomuli.utils.Params
import io.reactivex.Observable
import io.reactivex.functions.Function

class CommentRepo(
    private val workId: Int,
    private val dataType: String
) : RemoteRepo<ListComment>() {

    override fun initApi(): Observable<ListComment> {
        return Retro.getAppApi().getLetterComment(token(), workId)
    }

    override fun initNextApi(): Observable<ListComment> {
        return Retro.getAppApi().getNextComment(token(), nextUrl)
    }

    override fun mapper(): Function<in ListComment, ListComment> {
        return CommentFilterMapper()
    }
}
