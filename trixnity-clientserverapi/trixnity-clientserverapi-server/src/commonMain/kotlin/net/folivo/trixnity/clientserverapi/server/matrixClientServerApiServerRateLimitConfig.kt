package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.createMatrixRateLimitConfig
import net.folivo.trixnity.api.server.genericRateLimitConfig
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


// these rate limits are a best-effort attempt to emulate the rate limits of synapse
// see: https://element-hq.github.io/synapse/latest/usage/configuration/config_documentation.html#ratelimiting
// Ktor's plugin doesn't currently support a burst-throttle mechanism, so there are some differences,
// but these rate limits try to get the same average number of requests over time as synapse does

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


val loginAddressRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 5, refillPeriod = (5 / 0.003).seconds)
    requestKey {
        it.request.origin.remoteAddress
    }
}

// synapse supports knowing if a join is local or remote, and has different rate limits accordingly
// we currently don't do that, so instead pick a rate limit in between the two
val joinRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 10, refillPeriod = 5.minutes)
    // TODO KTOR currently does not support getting auth results in rate limiting, because the rate limit logic is handled first
    // using ip as a fallback until principal can be used
    // see https://youtrack.jetbrains.com/issue/KTOR-8032/RateLimit-Allow-limit-requests-based-on-authentication-result
    requestKey { it.principal<UserIdPrincipal>()?.name ?: it.request.origin.remoteAddress }
}

val threePidValidationRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 5, refillPeriod = (5 / 0.003).seconds)
    requestKey {
        it.request.origin.remoteAddress
    }
}

val inviteRateLimitConfig: RateLimitProviderConfig.() -> Unit = genericRateLimitConfig

val mediaCreateRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 50, refillPeriod = 5.seconds)
    // TODO KTOR currently does not support getting auth results in rate limiting, because the rate limit logic is handled first
    // using ip as a fallback until principal can be used
    // see https://youtrack.jetbrains.com/issue/KTOR-8032/RateLimit-Allow-limit-requests-based-on-authentication-result
    requestKey { it.principal<UserIdPrincipal>()?.name ?: it.request.origin.remoteAddress }
}

val DefaultClientServerApiRateLimitConfig = createMatrixRateLimitConfig {
    // media rate limits
    // assuming all uploads are shared
    of(UploadMedia::class, UploadMediaByContentUri::class, CreateMedia::class, config = mediaCreateRateLimitConfig)

    of<GetMediaConfig>(genericRateLimitConfig)
    of<GetUrlPreview>(genericRateLimitConfig)

    of<DownloadMediaLegacy>(genericRateLimitConfig)
    of<DownloadThumbnailLegacy>(genericRateLimitConfig)
    of<GetMediaConfigLegacy>(genericRateLimitConfig)
    of<GetUrlPreviewLegacy>(genericRateLimitConfig)

    of<DownloadMedia>(genericRateLimitConfig)
    of<DownloadThumbnail>(genericRateLimitConfig)
    of<DownloadMediaWithFileName>(genericRateLimitConfig)

    // rooms key rate limits
    of<GetRoomsKeyBackup>(genericRateLimitConfig)
    of<SetRoomsKeyBackup>(genericRateLimitConfig)
    of<DeleteRoomsKeyBackup>(genericRateLimitConfig)

    // room key rate limits
    of<GetRoomKeyBackup>(genericRateLimitConfig)
    of(GetRoomKeyBackupVersionByVersion::class, GetRoomKeyBackupVersion::class, config = genericRateLimitConfig)
    of<GetRoomKeyBackupData>(genericRateLimitConfig)

    of<SetRoomKeyBackup>(genericRateLimitConfig)
    of(SetRoomKeyBackupVersion::class, SetRoomKeyBackupVersionByVersion::class, config = genericRateLimitConfig)
    of<SetRoomKeyBackupData>(genericRateLimitConfig)

    of(
        DeleteRoomKeyBackup::class,
        DeleteRoomKeyBackupData::class,
        DeleteRoomKeyBackupVersion::class,
        config = genericRateLimitConfig
    )

    // room rate limits
    of<KnockRoom>(joinRateLimitConfig)
    of<JoinRoom>(joinRateLimitConfig)

    of<GetRoomAliases>(genericRateLimitConfig)

    of<LeaveRoom>(genericRateLimitConfig)
    of<ForgetRoom>(genericRateLimitConfig)

    of<TimestampToEvent>(genericRateLimitConfig)
    of<SetReceipt>(genericRateLimitConfig)
    of<InviteUser>(inviteRateLimitConfig)
    of<GetHierarchy>(genericRateLimitConfig)
    of<SetReadMarkers>(genericRateLimitConfig)
    of<SetTyping>(genericRateLimitConfig)
    of<GetThreads>(genericRateLimitConfig)

    // auth rate limits
    of<IsUsernameAvailable>(registrationRateLimitConfig)
    of<Register>(registrationRateLimitConfig)
    of<Refresh>(registrationTokenRateLimitConfig)
    of<GetToken>(registrationTokenRateLimitConfig)
    of<GetLoginTypes>(genericRateLimitConfig)
    of<DeactivateAccount>(genericRateLimitConfig)
    of<Login>(loginAddressRateLimitConfig)
    of<AddThirdPartyIdentifiers>(threePidValidationRateLimitConfig)
    of<GetOIDCRequestToken>(loginAddressRateLimitConfig)
    of<BindThirdPartyIdentifiers>(threePidValidationRateLimitConfig)
    of<IsRegistrationTokenValid>(registrationTokenRateLimitConfig)
    of<ChangePassword>(genericRateLimitConfig)
    of<WhoAmI>(genericRateLimitConfig)


    // users rate limits
    of<SearchUsers>(genericRateLimitConfig)
    of<SetAvatarUrl>(genericRateLimitConfig)
    of<SetDisplayName>(genericRateLimitConfig)
    of<SetPresence>(genericRateLimitConfig)

    // push rate limits
    of<SetPushers>(genericRateLimitConfig)
    of<SetPushRule>(genericRateLimitConfig)

    of<Search>(genericRateLimitConfig)
    of<GetCapabilities>(genericRateLimitConfig)
}
