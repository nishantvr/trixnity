package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.plugins.*
import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.createMatrixRateLimitConfig
import net.folivo.trixnity.clientserverapi.model.authentication.*
import net.folivo.trixnity.clientserverapi.model.keys.*
import net.folivo.trixnity.clientserverapi.model.media.*
import net.folivo.trixnity.clientserverapi.model.push.SetPushRule
import net.folivo.trixnity.clientserverapi.model.push.SetPushers
import net.folivo.trixnity.clientserverapi.model.rooms.*
import net.folivo.trixnity.clientserverapi.model.server.GetCapabilities
import net.folivo.trixnity.clientserverapi.model.server.Search
import net.folivo.trixnity.clientserverapi.model.users.SearchUsers
import net.folivo.trixnity.clientserverapi.model.users.SetAvatarUrl
import net.folivo.trixnity.clientserverapi.model.users.SetDisplayName
import net.folivo.trixnity.clientserverapi.model.users.SetPresence
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds


// this matches the rate limiting that dendrite uses for all of its endpoints
// https://github.com/element-hq/dendrite/blob/add73ec8661b2a156f6d217594fe3471951cfb08/dendrite-sample.yaml#L215
// trixnity currently uses it for rate limits when
val genericRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 20, refillPeriod = 10.seconds)
    // TODO we should probably key by user instead!
    requestKey { it.request.origin.remoteAddress }
}

val disabledRateLimitConfig: RateLimitProviderConfig.() -> Unit = { RateLimiter.Unlimited }

// these default rate limits are a best-effort attempt to emulate the rate limits of synapse
// see: https://element-hq.github.io/synapse/latest/usage/configuration/config_documentation.html#ratelimiting
// Ktor's plugin doesn't currently support a burst-throttle mechanism, so there are some differences,
// but these rate limits try to get the same average number of requests over time as synapse does

val messageRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 10, refillPeriod = 50.seconds)
    requestKey {
        // key should be based on user
        // TODO should we make consumers use a particular principal that allows us to get that information?
    }
}

val registrationRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 3, refillPeriod = (3 / 0.17).seconds)
    requestKey {
        it.request.origin.remoteAddress
    }
}

val registrationTokenRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 5, refillPeriod = 50.seconds)
    requestKey {
        it.request.origin.remoteAddress
    }
}


// TODO separate for account and address
val loginAddressRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 5, refillPeriod = (5 / 0.003).seconds)
    requestKey {
        it.request.origin.remoteAddress
    }
}

val loginAccountRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 5, refillPeriod = (5 / 0.003).seconds)
    // TODO key by account
}

val loginFailedRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 3, refillPeriod = (3 / 0.17).seconds)
    // TODO key by attempted account???
}

// By default, synapse uses the same configuration parameters here as message unless specified otherwise
val adminRedactionRateLimitConfig: RateLimitProviderConfig.() -> Unit = messageRateLimitConfig


// synapse supports knowing if a join is local or remote, and has different rate limits accordingly
// we currently don't do that, so instead pick a rate limit in between the two
val joinRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 10, refillPeriod = 5.minutes)
    // TODO account!
}

val threePidValidationRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 5, refillPeriod = (5 / 0.003).seconds)
    requestKey {
        it.request.origin.remoteAddress
    }
}

// TODO!
//    per user vs per issuer vs per room?
val inviteRateLimitConfig: RateLimitProviderConfig.() -> Unit = genericRateLimitConfig

val thirdPartyInviteRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 10, refillPeriod = 50.seconds)
    // TODO account
}

val mediaCreateRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 50, refillPeriod = 5.seconds)
    // TODO account
}

// TODO these defaults probably need to change!
val DefaultClientServerApiRateLimitConfig = createMatrixRateLimitConfig {
    // assuming all uploads are shared
    of(UploadMedia::class, UploadMediaByContentUri::class, CreateMedia::class, config = mediaCreateRateLimitConfig)

    of<GetMediaConfig>(config = genericRateLimitConfig)
    of<GetUrlPreview>(config = genericRateLimitConfig)

    of<DownloadMediaLegacy>(config = genericRateLimitConfig)
    of<DownloadThumbnailLegacy>(config = genericRateLimitConfig)
    of<GetMediaConfigLegacy>(config = genericRateLimitConfig)
    of<GetUrlPreviewLegacy>(config = genericRateLimitConfig)

    // TODO should download have the same rate limits as upload?
    of<DownloadMedia>(config = genericRateLimitConfig)
    of<DownloadThumbnail>(config = genericRateLimitConfig)

    of<SetRoomsKeyBackup>(config = genericRateLimitConfig)

    of(GetRoomKeyBackupVersionByVersion::class, GetRoomKeyBackupVersion::class, config = genericRateLimitConfig)
    of<GetRoomKeyBackup>(config = genericRateLimitConfig)

    of<GetRoomsKeyBackup>(config = genericRateLimitConfig)

    // group deletes
    of(
        DeleteRoomKeyBackup::class,
        DeleteRoomKeyBackupData::class,
        DeleteRoomKeyBackupVersion::class,
        config = genericRateLimitConfig
    )

    of<DeleteRoomsKeyBackup>(config = genericRateLimitConfig)

    of<SetRoomKeyBackup>(config = genericRateLimitConfig)
    of(SetRoomKeyBackupVersion::class, SetRoomKeyBackupVersionByVersion::class, config = genericRateLimitConfig)
    of<SetRoomKeyBackupData>(config = genericRateLimitConfig)

    of<GetRoomKeyBackupData>(config = genericRateLimitConfig)

    of<TimestampToEvent>(config = genericRateLimitConfig)

    of<LeaveRoom>(config = genericRateLimitConfig)

    of<AddThirdPartyIdentifiers>(config = threePidValidationRateLimitConfig)

    of<SearchUsers>(config = genericRateLimitConfig)

    of<SetReceipt>(config = genericRateLimitConfig)

    of<SetAvatarUrl>(config = genericRateLimitConfig)

    of<GetToken>(config = registrationTokenRateLimitConfig)

    of<SetDisplayName>(config = genericRateLimitConfig)

    of<ForgetRoom>(config = genericRateLimitConfig)

    // registration rate limits
    of<IsUsernameAvailable>(config = registrationRateLimitConfig)
    of<Register>(config = registrationRateLimitConfig)

    of<InviteUser>(config = inviteRateLimitConfig)

    of<GetHierarchy>(config = genericRateLimitConfig)

    of<GetLoginTypes>(config = genericRateLimitConfig)

    of<SetReadMarkers>(config = genericRateLimitConfig)

    of<SetPresence>(config = genericRateLimitConfig)

    of<JoinRoom>(config = joinRateLimitConfig)
    of<KnockRoom>(config = joinRateLimitConfig)

    of<DeactivateAccount>(config = genericRateLimitConfig)

    of<GetRoomAliases>(config = genericRateLimitConfig)

    of<SetPushers>(config = genericRateLimitConfig)

    of<Search>(config = genericRateLimitConfig)
    of<GetCapabilities>(config = genericRateLimitConfig)

    of<SetPushRule>(config = genericRateLimitConfig)

    of<SetTyping>(config = genericRateLimitConfig)

    of<GetThreads>(config = genericRateLimitConfig)

    of<Refresh>(config = registrationTokenRateLimitConfig)
    of<Login>(config = loginAddressRateLimitConfig)

    of<GetOIDCRequestToken>(config = loginAddressRateLimitConfig)

    of<BindThirdPartyIdentifiers>(config = threePidValidationRateLimitConfig)

    of<IsRegistrationTokenValid>(config = registrationTokenRateLimitConfig)

    of<ChangePassword>(config = genericRateLimitConfig)

    of<WhoAmI>(config = genericRateLimitConfig)
}
