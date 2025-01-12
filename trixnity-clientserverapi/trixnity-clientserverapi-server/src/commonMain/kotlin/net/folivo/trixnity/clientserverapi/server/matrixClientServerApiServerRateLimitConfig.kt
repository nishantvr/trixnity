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

    of<GetMediaConfig>(genericRateLimitConfig)
    of<GetUrlPreview>(genericRateLimitConfig)

    of<DownloadMediaLegacy>(genericRateLimitConfig)
    of<DownloadThumbnailLegacy>(genericRateLimitConfig)
    of<GetMediaConfigLegacy>(genericRateLimitConfig)
    of<GetUrlPreviewLegacy>(genericRateLimitConfig)

    // TODO should download have the same rate limits as upload?
    of<DownloadMedia>(genericRateLimitConfig)
    of<DownloadThumbnail>(genericRateLimitConfig)

    of<SetRoomsKeyBackup>(genericRateLimitConfig)

    of(GetRoomKeyBackupVersionByVersion::class, GetRoomKeyBackupVersion::class, config = genericRateLimitConfig)
    of<GetRoomKeyBackup>(genericRateLimitConfig)

    of<GetRoomsKeyBackup>(genericRateLimitConfig)

    // group deletes
    of(
        DeleteRoomKeyBackup::class,
        DeleteRoomKeyBackupData::class,
        DeleteRoomKeyBackupVersion::class,
        config = genericRateLimitConfig
    )

    of<DeleteRoomsKeyBackup>(genericRateLimitConfig)

    of<SetRoomKeyBackup>(genericRateLimitConfig)
    of(SetRoomKeyBackupVersion::class, SetRoomKeyBackupVersionByVersion::class, config = genericRateLimitConfig)
    of<SetRoomKeyBackupData>(genericRateLimitConfig)

    of<GetRoomKeyBackupData>(genericRateLimitConfig)

    of<TimestampToEvent>(genericRateLimitConfig)

    of<LeaveRoom>(genericRateLimitConfig)

    of<AddThirdPartyIdentifiers>(threePidValidationRateLimitConfig)

    of<SearchUsers>(genericRateLimitConfig)

    of<SetReceipt>(genericRateLimitConfig)

    of<SetAvatarUrl>(genericRateLimitConfig)

    of<GetToken>(registrationTokenRateLimitConfig)

    of<SetDisplayName>(genericRateLimitConfig)

    of<ForgetRoom>(genericRateLimitConfig)

    // registration rate limits
    of<IsUsernameAvailable>(registrationRateLimitConfig)
    of<Register>(registrationRateLimitConfig)

    of<InviteUser>(inviteRateLimitConfig)

    of<GetHierarchy>(genericRateLimitConfig)

    of<GetLoginTypes>(genericRateLimitConfig)

    of<SetReadMarkers>(genericRateLimitConfig)

    of<SetPresence>(genericRateLimitConfig)

    of<JoinRoom>(joinRateLimitConfig)
    of<KnockRoom>(joinRateLimitConfig)

    of<DeactivateAccount>(genericRateLimitConfig)

    of<GetRoomAliases>(genericRateLimitConfig)

    of<SetPushers>(genericRateLimitConfig)

    of<Search>(genericRateLimitConfig)
    of<GetCapabilities>(genericRateLimitConfig)

    of<SetPushRule>(genericRateLimitConfig)

    of<SetTyping>(genericRateLimitConfig)

    of<GetThreads>(genericRateLimitConfig)

    of<Refresh>(registrationTokenRateLimitConfig)
    of<Login>(loginAddressRateLimitConfig)

    of<GetOIDCRequestToken>(loginAddressRateLimitConfig)

    of<BindThirdPartyIdentifiers>(threePidValidationRateLimitConfig)

    of<IsRegistrationTokenValid>(registrationTokenRateLimitConfig)

    of<ChangePassword>(genericRateLimitConfig)

    of<WhoAmI>(genericRateLimitConfig)
}
