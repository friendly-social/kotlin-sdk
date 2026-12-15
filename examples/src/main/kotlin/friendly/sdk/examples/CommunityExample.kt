package friendly.sdk.examples

import friendly.sdk.Authorization
import friendly.sdk.CommunityPostPayload
import friendly.sdk.CommunityPostReply
import friendly.sdk.CommunityPostRichPayload
import friendly.sdk.CursorId
import friendly.sdk.Field
import friendly.sdk.FriendlyCommunityClient
import friendly.sdk.Interest
import friendly.sdk.InterestList
import friendly.sdk.Nickname
import friendly.sdk.RichEntityId
import friendly.sdk.RichPayload
import friendly.sdk.UserDescription

suspend fun communityExample() {
    val poster = client.auth.generate(
        nickname = Nickname.orThrow("y9san9"),
        description = UserDescription.orThrow("Phronology Evangelist"),
        interests = InterestList.orThrow(
            Interest.orThrow("phronology"),
        ),
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Poster ===")
    println(poster)
    println()
    val viewerAllowed = client.auth.generate(
        nickname = Nickname.orThrow("Friend of y9san9"),
        description = UserDescription.orThrow("Phronology Evangelist"),
        interests = InterestList.orThrow(
            Interest.orThrow("phronology"),
        ),
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Viewer Allowed ===")
    println(viewerAllowed)
    println()
    val viewerForbidden = client.auth.generate(
        nickname = Nickname.orThrow("Not friend of y9san9"),
        description = UserDescription.orThrow("Phronology Evangelist"),
        interests = InterestList.orThrow(
            Interest.orThrow("phronology"),
        ),
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Viewer Forbidden ===")
    println(viewerForbidden)
    println()
    val addFriendFirst = client.friends.request(
        authorization = poster,
        userId = viewerAllowed.id,
        userAccessHash = viewerAllowed.accessHash,
    ).orThrow()
    println("=== Add Friend First ===")
    println(addFriendFirst)
    println()
    val addFriendBack = client.friends.request(
        authorization = viewerAllowed,
        userId = poster.id,
        userAccessHash = poster.accessHash,
    ).orThrow()
    println("=== Add Friend Back ===")
    println(addFriendBack)
    println()
    val priorPosts = client.community.list(
        authorization = viewerAllowed,
        cursorId = null,
    ).orThrow()
    require(priorPosts.data.isEmpty())
    println("=== Prior posts ===")
    println(priorPosts)
    println()
    val post = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("Hello, World!"),
        ),
    ).orThrow()
    println("=== Post ===")
    println(post)
    println()
    val secondPost = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("Hello, Paging!"),
        ),
    ).orThrow()
    println("=== Second Post ===")
    println(secondPost)
    println()
    val afterPosts = client.community.list(
        authorization = viewerAllowed,
        cursorId = null,
    ).orThrow()
    require(afterPosts.data.size == 2)
    println("=== After posts ===")
    println(afterPosts)
    println()
    val forbiddenPosts = client.community.list(
        authorization = viewerForbidden,
        cursorId = null,
    ).orThrow()
    require(forbiddenPosts.data.isEmpty())
    println("=== Forbidden posts ===")
    println(forbiddenPosts)
    println()
    val selfPosts = client.community.list(
        authorization = poster,
        cursorId = null,
    ).orThrow()
    require(selfPosts.data.size == 2)
    require(selfPosts.data.all { post -> post.owner.id == poster.id })
    println("=== Self posts ===")
    println(selfPosts)
    println()
    val pagedPosts = client.community.list(
        authorization = poster,
        cursorId = CursorId(selfPosts.data.first().id.long.toString()),
    ).orThrow()
    require(pagedPosts.data.size == 1)
    require(pagedPosts.nextId == null)
    println("=== Paged Posts Check ===")
    println(pagedPosts)
    println()
    val delete = client.community.delete(
        authorization = poster,
        id = selfPosts.data.first().id,
    ).orThrow()
    println("=== Delete ===")
    println(delete)
    println()
    val afterDelete = client.community.list(
        authorization = poster,
        cursorId = null,
    ).orThrow()
    require(afterDelete.data.first().id == selfPosts.data.last().id)
    println("=== After Delete ===")
    println(afterDelete)
    println()
    val editText = CommunityPostRichPayload.orThrow("edited")
    val edit = client.community.edit(
        authorization = poster,
        id = selfPosts.data.last().id,
        rich = Field(editText),
    ).orThrow()
    println("=== Edit ===")
    println(edit)
    println()
    val afterEdit = client.community.list(
        authorization = poster,
        cursorId = null,
    ).orThrow()
    require(afterEdit.data.first().rich.markdown == editText.markdown)
    require(afterEdit.data.first().edited)
    println("=== After Edit ===")
    println(afterEdit)
    println()
    val reply = client.community.post(
        authorization = viewerAllowed,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("reply!"),
            replyTo = CommunityPostPayload.ReplyTo(
                post = afterEdit.data.first().descriptor,
                continueThread = false,
            ),
        ),
    ).orThrow()
    println("=== Reply ===")
    println(reply)
    println()
    val getReply = client.community.replies(
        authorization = poster,
        replyTo = afterEdit.data.first().descriptor,
        cursorId = null,
    ).orThrow()
    require(getReply.data.first().id == reply.id)
    println("=== Get Reply ===")
    println(getReply)
    println()
    val afterReply = client.community.list(
        authorization = poster,
        cursorId = null,
    ).orThrow()
    require(afterReply.data.first().replyPreviews.size == 1)
    require(
        afterReply.data.first().replyPreviews.first().id == viewerAllowed.id,
    )
    require(afterReply.data.first().newUnreadId == reply.id)
    println("=== After Reply ===")
    println(afterReply)
    println()
    val view = client.community.read(
        authorization = poster,
        descriptor = afterReply.data.first().descriptor,
    ).orThrow()
    println("=== View ===")
    println(view)
    println()
    val afterView = client.community.list(
        authorization = poster,
        cursorId = null,
    ).orThrow()
    require(afterView.data.first().newUnreadId == null)
    println("=== After View ===")
    println(afterView)
    println()
    communityFromExample(poster, viewerAllowed)
    communityGetExample(poster)
    val thread = client.community.post(
        authorization = viewerAllowed,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("thread!"),
            replyTo = CommunityPostPayload.ReplyTo(
                post = getReply.data.first().descriptor,
                continueThread = false,
            ),
        ),
    ).orThrow()
    println("=== Thread ===")
    println(thread)
    println()
    val afterThread = client.community.details2(
        authorization = viewerAllowed,
        descriptor = afterEdit.data.first().descriptor,
    ).orThrow()
    val threadReply = afterThread.replies.data.first()
    require(threadReply is CommunityPostReply.Thread)
    require(threadReply.thread.size == 2)
    println("=== After thread ===")
    println(afterThread.replies)
    println()
    communityContinueThreadExample()
    communityEntitiesExample()
    communityPrivateExample()
    communityShareExample()
}

suspend fun communityFromExample(
    poster: Authorization,
    viewer: Authorization,
) {
    val fromPoster = client.community.from(
        authorization = poster,
        userDescriptor = poster.descriptor,
        cursorId = null,
    ).orThrow()
    require(fromPoster.data.size == 1)
    println("=== From Poster ===")
    println(fromPoster)
    println()
    val fromViewer = client.community.from(
        authorization = poster,
        userDescriptor = viewer.descriptor,
        cursorId = null,
    ).orThrow()
    require(fromViewer.data.isEmpty())
    println("=== From Viewer ===")
    println(fromViewer)
    println()
}

suspend fun communityGetExample(poster: Authorization) {
    val fromPoster = client.community.from(
        authorization = poster,
        userDescriptor = poster.descriptor,
        cursorId = null,
    ).orThrow()
    require(fromPoster.data.size == 1)
    println("=== From Poster ===")
    println(fromPoster)
    println()
    val replies = client.community.replies(
        authorization = poster,
        replyTo = fromPoster.data.first().descriptor,
        cursorId = null,
    ).orThrow()
    require(replies.data.size == 1)
    println("=== Replies ===")
    println(replies)
    println()
    val getReplies = client.community.details(
        authorization = poster,
        descriptor = fromPoster.data.first().descriptor,
    ).orThrow()
    require(getReplies.post == fromPoster.data.first())
    require(getReplies.replies == replies)
    println("=== Get Replies ===")
    println(getReplies)
    println()
    val getUpstream = client.community.details(
        authorization = poster,
        descriptor = replies.data.first().descriptor,
    ).orThrow()
    require(getUpstream.upstream.size == 1)
    require(getUpstream.upstream.first() == fromPoster.data.first())
    println("=== Get Upstream ===")
    println(getUpstream)
    println()
}

suspend fun communityContinueThreadExample() {
    val poster = client.auth.generate(
        nickname = Nickname.orThrow("poster"),
        description = UserDescription.orThrow("omit"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Generate poster ===")
    println(poster)
    println()
    val replier = client.auth.generate(
        nickname = Nickname.orThrow("replier"),
        description = UserDescription.orThrow("omit"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Generate replier ===")
    println(replier)
    println()
    val firstPost = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("First post"),
        ),
    ).orThrow().descriptor
    println("=== First post ===")
    println(firstPost)
    println()
    val unexpectedPost = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("Unexpected post"),
            replyTo = CommunityPostPayload.ReplyTo(
                post = firstPost,
                continueThread = false,
            ),
        ),
    ).orThrow().descriptor
    println("=== Unexpected post ===")
    println(unexpectedPost)
    println()
    val unexpectedPost2 = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("Unexpected post 2"),
            replyTo = CommunityPostPayload.ReplyTo(
                post = unexpectedPost,
                continueThread = false,
            ),
        ),
    ).orThrow().descriptor
    println("=== Unexpected post 2 ===")
    println(unexpectedPost2)
    println()
    val continueThread = client.community.post(
        authorization = replier,
        payload = CommunityPostPayload(
            rich = CommunityPostRichPayload.orThrow("Continue thread"),
            replyTo = CommunityPostPayload.ReplyTo(
                post = firstPost,
                continueThread = true,
            ),
        ),
    ).orThrow().descriptor
    println("=== Continue thread ===")
    println(continueThread)
    println()
    val continueThreadDetails = client.community.details2(
        authorization = replier,
        descriptor = continueThread,
    ).orThrow()
    println("=== Continue thread details ===")
    println(continueThreadDetails)
    println()
    require(continueThreadDetails.upstream.last().descriptor == unexpectedPost2)
}

suspend fun communityEntitiesExample() {
    println("=== Community Entities Example ===")
    val poster = client.auth.generate(
        nickname = Nickname.orThrow("poster"),
        description = UserDescription.orThrow("omit"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Generate poster ===")
    println(poster)
    println()
    val replier = client.auth.generate(
        nickname = Nickname.orThrow("replier"),
        description = UserDescription.orThrow("omit"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Generate replier ===")
    println(replier)
    println()
    val entities = mapOf(
        RichEntityId(0) to RichPayload.Mention(replier.id),
    )
    val postPayload = CommunityPostPayload(
        rich = CommunityPostRichPayload.orThrow(
            markdown = "Entities example ![](friendly://entity?id=0)",
            entities = entities,
        ),
    )
    val postFailure = client.community.post(
        authorization = poster,
        payload = postPayload,
    )
    println("=== Post Failure ===")
    println(postFailure)
    println()
    require(postFailure is FriendlyCommunityClient.PostResult.EntityNotAllowed)
    val posterRequest = client.friends.request(
        authorization = poster,
        userId = replier.id,
        userAccessHash = replier.accessHash,
    ).orThrow()
    println("=== Poster Request Success ===")
    println(posterRequest)
    println()
    val replierRequest = client.friends.request(
        authorization = replier,
        userId = poster.id,
        userAccessHash = poster.accessHash,
    ).orThrow()
    println("=== Replier Request Success ===")
    println(replierRequest)
    println()
    val post = client.community.post(
        authorization = poster,
        payload = postPayload,
    ).orThrow()
    println("=== Post Success ===")
    println(post)
    println()
    require(post.rich.entities.isNotEmpty())
}

suspend fun communityPrivateExample() {
    val poster = client.auth.generate(
        nickname = Nickname.orThrow("I'm tired of thinking about test names"),
        description = UserDescription.orThrow("GTA VI"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Poster ===")
    println(poster)
    println()
    val viewerAllowed = client.auth.generate(
        nickname = Nickname.orThrow("viewerAllowed"),
        description = UserDescription.orThrow("Phronology hater"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Viewer Allowed ===")
    println(viewerAllowed)
    println()
    val viewerForbidden = client.auth.generate(
        nickname = Nickname.orThrow("viewerForbidden"),
        description = UserDescription.orThrow("I am not sure who I am"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Viewer Forbidden ===")
    println(viewerForbidden)
    println()
    val addFriendFirst = client.friends.request(
        authorization = poster,
        userId = viewerAllowed.id,
        userAccessHash = viewerAllowed.accessHash,
    ).orThrow()
    println("=== Add Friend First ===")
    println(addFriendFirst)
    println()
    val addFriendBack = client.friends.request(
        authorization = viewerAllowed,
        userId = poster.id,
        userAccessHash = poster.accessHash,
    ).orThrow()
    println("=== Add Friend Back ===")
    println(addFriendBack)
    println()
    val addFriendForbidden = client.friends.request(
        authorization = poster,
        userId = viewerForbidden.id,
        userAccessHash = viewerForbidden.accessHash,
    ).orThrow()
    println("=== Add Friend Forbidden ===")
    println(addFriendForbidden)
    println()
    val addFriendForbiddenBack = client.friends.request(
        authorization = viewerForbidden,
        userId = poster.id,
        userAccessHash = poster.accessHash,
    ).orThrow()
    println("=== Add Friend Forbidden Back ===")
    println(addFriendForbiddenBack)
    println()
    val payload = CommunityPostRichPayload.orThrow(
        markdown = "Hello, World! ![](friendly://entity?id=0)",
        entities = mapOf(
            RichEntityId(0) to RichPayload.Mention(userId = viewerAllowed.id),
        ),
    )
    val post = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(
            rich = payload,
            private = true,
        ),
    ).orThrow()
    println("=== Post ===")
    println(post)
    println()
    val selfPosts = client.community.list(
        authorization = poster,
        cursorId = null,
    ).orThrow()
    println("=== Self posts ===")
    println(selfPosts)
    require(selfPosts.data.size == 1)
    val allowedPosts = client.community.list(
        authorization = viewerAllowed,
        cursorId = null,
    ).orThrow()
    println("=== Allowed posts ===")
    println(allowedPosts)
    println()
    require(allowedPosts.data.size == 1)
    val forbiddenPosts = client.community.list(
        authorization = viewerForbidden,
        cursorId = null,
    ).orThrow()
    println("=== Forbidden posts ===")
    println(forbiddenPosts)
    println()
    require(forbiddenPosts.data.isEmpty())
    val delete = client.community.delete(
        authorization = poster,
        id = selfPosts.data.first().id,
    ).orThrow()
    println("=== Delete ===")
    println(delete)
    println()
    val allowedPostsAfterDelete = client.community.list(
        authorization = viewerAllowed,
        cursorId = null,
    ).orThrow()
    println("=== Allowed posts after delete ===")
    println(allowedPostsAfterDelete)
    println()
    require(allowedPostsAfterDelete.data.isEmpty())
}

suspend fun communityShareExample() {
    val poster = client.auth.generate(
        nickname = Nickname.orThrow("I'm tired of thinking about test names"),
        description = UserDescription.orThrow("GTA VI"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Poster ===")
    println(poster)
    println()
    val sharer = client.auth.generate(
        nickname = Nickname.orThrow("sharer"),
        description = UserDescription.orThrow("Phronology hater"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Sharer ===")
    println(sharer)
    println()
    val viewer = client.auth.generate(
        nickname = Nickname.orThrow("viewer"),
        description = UserDescription.orThrow("I am not sure who I am"),
        interests = InterestList.Empty,
        avatar = null,
        socialLink = null,
    ).orThrow()
    println("=== Authorization Viewer ===")
    println(viewer)
    println()
    makeFriends(poster, sharer)
    makeFriends(sharer, viewer)
    val payload = CommunityPostRichPayload.orThrow(
        markdown = "Hello, World!",
    )
    val privatePost = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(
            rich = payload,
            private = true,
        ),
    ).orThrow()
    println("=== Private post ===")
    println(privatePost)
    println()
    val privateShare = client.community.share(
        authorization = sharer,
        post = privatePost.descriptor,
    )
    println("=== Private share ===")
    println(privateShare)
    println()
    require(privateShare is FriendlyCommunityClient.ShareResult.Forbidden)
    val post = client.community.post(
        authorization = poster,
        payload = CommunityPostPayload(payload),
    ).orThrow()
    println("=== Post ===")
    println(post)
    println()
    val noPostsBeforeShare = client.community.list(
        authorization = viewer,
        cursorId = null,
    ).orThrow()
    println("=== No posts before share ===")
    println(noPostsBeforeShare)
    println()
    require(noPostsBeforeShare.data.isEmpty())
    val share = client.community.share(
        authorization = sharer,
        post = post.descriptor,
    ).orThrow()
    println("=== Share ===")
    println(share)
    println()
    val postsAfterShare = client.community.list(
        authorization = viewer,
        cursorId = null,
    ).orThrow()
    println("=== Posts after share ===")
    println(postsAfterShare)
    println()
    require(postsAfterShare.data.isNotEmpty())
    require(postsAfterShare.data.first().sharedBy.single().id == sharer.id)
}

private suspend fun makeFriends(
    authorization1: Authorization,
    authorization2: Authorization,
) {
    client.friends.request(
        authorization = authorization1,
        userId = authorization2.id,
        userAccessHash = authorization2.accessHash,
    ).orThrow()
    client.friends.request(
        authorization = authorization2,
        userId = authorization1.id,
        userAccessHash = authorization1.accessHash,
    ).orThrow()
}
