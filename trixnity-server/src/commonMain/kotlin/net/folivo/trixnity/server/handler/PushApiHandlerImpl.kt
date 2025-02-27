package net.folivo.trixnity.server.handler

import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.push.*
import net.folivo.trixnity.clientserverapi.server.PushApiHandler
import net.folivo.trixnity.core.model.push.PushRule

class PushApiHandlerImpl : PushApiHandler {
    override suspend fun getPushers(context: MatrixEndpointContext<GetPushers, Unit, GetPushers.Response>): GetPushers.Response {
        TODO("Not yet implemented")
    }

    override suspend fun setPushers(context: MatrixEndpointContext<SetPushers, SetPushers.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getNotifications(context: MatrixEndpointContext<GetNotifications, Unit, GetNotifications.Response>): GetNotifications.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getPushRules(context: MatrixEndpointContext<GetPushRules, Unit, GetPushRules.Response>): GetPushRules.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getPushRule(context: MatrixEndpointContext<GetPushRule, Unit, PushRule>): PushRule {
        TODO("Not yet implemented")
    }

    override suspend fun setPushRule(context: MatrixEndpointContext<SetPushRule, SetPushRule.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun deletePushRule(context: MatrixEndpointContext<DeletePushRule, Unit, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getPushRuleActions(context: MatrixEndpointContext<GetPushRuleActions, Unit, GetPushRuleActions.Response>): GetPushRuleActions.Response {
        TODO("Not yet implemented")
    }

    override suspend fun setPushRuleActions(context: MatrixEndpointContext<SetPushRuleActions, SetPushRuleActions.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getPushRuleEnabled(context: MatrixEndpointContext<GetPushRuleEnabled, Unit, GetPushRuleEnabled.Response>): GetPushRuleEnabled.Response {
        TODO("Not yet implemented")
    }

    override suspend fun setPushRuleEnabled(context: MatrixEndpointContext<SetPushRuleEnabled, SetPushRuleEnabled.Request, Unit>) {
        TODO("Not yet implemented")
    }


}